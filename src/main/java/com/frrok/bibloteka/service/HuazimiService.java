package com.frrok.bibloteka.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.sql.Timestamp;

import com.frrok.bibloteka.model.Rezervimi;
import java.util.List;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDateTime;

import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.transaction.annotation.Transactional;

import com.frrok.bibloteka.model.Huazimi;
import com.frrok.bibloteka.model.HuazimDetaje;

@Service
public class HuazimiService {

    private final JdbcTemplate jdbc;

    public HuazimiService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<HuazimDetaje> listoPerLexuesin(String email) {

    String sql = """
            SELECT h.huazimi_id,
                   p.email AS lexuesi_email,
                   l.titulli,
                   k.kodi_kopjes,
                   h.data_marrjes,
                   h.afati_kthimit,
                   h.data_kthimit
            FROM huazimet h
            JOIN perdoruesit p
                ON p.perdoruesi_id = h.lexuesi_id
            JOIN kopjet k
                ON k.kopje_id = h.kopje_id
            JOIN librat l
                ON l.libri_id = k.libri_id
            WHERE p.email = ?
              AND p.roli = 'LEXUES'
            ORDER BY h.data_marrjes DESC, h.huazimi_id DESC
            """;

    return jdbc.query(sql, (rs, rowNum) -> {
        Timestamp kthimi = rs.getTimestamp("data_kthimit");

        return new HuazimDetaje(
                rs.getInt("huazimi_id"),
                rs.getString("lexuesi_email"),
                rs.getString("titulli"),
                rs.getString("kodi_kopjes"),
                rs.getTimestamp("data_marrjes").toLocalDateTime(),
                rs.getTimestamp("afati_kthimit").toLocalDateTime(),
                kthimi == null ? null : kthimi.toLocalDateTime()
        );
    }, email);
}

@Transactional
public Huazimi kthe(int huazimiId, String email) {

    verifikoBibliotekarin(email);

    Huazimi huazimi = verifikoHuaziminPerKthim(huazimiId);

    Timestamp kohaKthimit = jdbc.queryForObject(
            "SELECT CURRENT_TIMESTAMP",
            Timestamp.class
    );

    if (kohaKthimit == null) {
        throw new IllegalStateException(
                "Koha e databazës nuk u lexua."
        );
    }

    LocalDateTime dataKthimit = kohaKthimit.toLocalDateTime();

    if (dataKthimit.isBefore(huazimi.dataMarrjes())) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Data e kthimit nuk mund të jetë para marrjes së librit."
        );
    }

    int huazimeTeNdryshuara = jdbc.update(
            """
            UPDATE huazimet
            SET data_kthimit = ?
            WHERE huazimi_id = ?
              AND data_kthimit IS NULL
            """,
            kohaKthimit,
            huazimiId
    );

    if (huazimeTeNdryshuara != 1) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Kthimi i huazimit nuk mund të regjistrohet."
        );
    }

    int kopjeTeNdryshuara = jdbc.update(
            """
            UPDATE kopjet
            SET gjendja = 'E_DISPONUESHME'
            WHERE kopje_id = ?
              AND gjendja = 'E_HUAZUAR'
              AND destinimi = 'HUAZIM'
            """,
            huazimi.kopjeId()
    );

    if (kopjeTeNdryshuara != 1) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Gjendja e kopjes nuk lejon regjistrimin e kthimit."
        );
    }

    return new Huazimi(
            huazimi.huazimiId(),
            huazimi.rezervimiId(),
            huazimi.lexuesiId(),
            huazimi.kopjeId(),
            huazimi.dataMarrjes(),
            huazimi.afatiKthimit(),
            dataKthimit
    );
}

private Huazimi verifikoHuaziminPerKthim(int huazimiId) {

    Huazimi huazimi = jdbc.query(
            """
            SELECT huazimi_id,
                   rezervimi_id,
                   lexuesi_id,
                   kopje_id,
                   data_marrjes,
                   afati_kthimit,
                   data_kthimit
            FROM huazimet
            WHERE huazimi_id = ?
            FOR UPDATE
            """,
            (rs, rowNum) -> {
                Timestamp kthimi = rs.getTimestamp("data_kthimit");

                return new Huazimi(
                        rs.getInt("huazimi_id"),
                        rs.getObject("rezervimi_id", Integer.class),
                        rs.getInt("lexuesi_id"),
                        rs.getInt("kopje_id"),
                        rs.getTimestamp("data_marrjes").toLocalDateTime(),
                        rs.getTimestamp("afati_kthimit").toLocalDateTime(),
                        kthimi == null ? null : kthimi.toLocalDateTime()
                );
            },
            huazimiId
    ).stream().findFirst().orElseThrow(
            () -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Huazimi nuk ekziston."
            )
    );

    if (huazimi.dataKthimit() != null) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Kthimi i këtij libri është regjistruar tashmë."
        );
    }

    return huazimi;
}

public List<HuazimDetaje> listoPerBibliotekarin(String email) {

    verifikoBibliotekarin(email);

    String sql = """
            SELECT h.huazimi_id,
                   p.email AS lexuesi_email,
                   l.titulli,
                   k.kodi_kopjes,
                   h.data_marrjes,
                   h.afati_kthimit,
                   h.data_kthimit
            FROM huazimet h
            JOIN perdoruesit p
                ON p.perdoruesi_id = h.lexuesi_id
            JOIN kopjet k
                ON k.kopje_id = h.kopje_id
            JOIN librat l
                ON l.libri_id = k.libri_id
            ORDER BY h.data_marrjes DESC, h.huazimi_id DESC
            """;

    return jdbc.query(sql, (rs, rowNum) -> {
        Timestamp kthimi = rs.getTimestamp("data_kthimit");

        return new HuazimDetaje(
                rs.getInt("huazimi_id"),
                rs.getString("lexuesi_email"),
                rs.getString("titulli"),
                rs.getString("kodi_kopjes"),
                rs.getTimestamp("data_marrjes").toLocalDateTime(),
                rs.getTimestamp("afati_kthimit").toLocalDateTime(),
                kthimi == null ? null : kthimi.toLocalDateTime()
        );
    });
}
    @Transactional
public Huazimi dorezo(int rezervimiId, String email) {

    verifikoBibliotekarin(email);

    Rezervimi rezervimi = verifikoRezervimin(rezervimiId);

    verifikoKopjen(rezervimi);

    int ditet = gjejAfatinHuazimit(rezervimi.lexuesiId());

    Timestamp kohaMarrjes = jdbc.queryForObject(
            "SELECT CURRENT_TIMESTAMP",
            Timestamp.class
    );

    if (kohaMarrjes == null) {
        throw new IllegalStateException(
                "Koha e databazës nuk u lexua."
        );
    }

    LocalDateTime dataMarrjes = kohaMarrjes.toLocalDateTime();

    if (!rezervimi.afatiMarrjes().isAfter(dataMarrjes)) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Afati për marrjen e librit ka përfunduar."
        );
    }

    LocalDateTime afatiKthimit = dataMarrjes.plusDays(ditet);

    GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();

    jdbc.update(connection -> {
        PreparedStatement statement = connection.prepareStatement(
                """
                INSERT INTO huazimet (
                    rezervimi_id,
                    lexuesi_id,
                    kopje_id,
                    data_marrjes,
                    afati_kthimit
                )
                VALUES (?, ?, ?, ?, ?)
                """,
                Statement.RETURN_GENERATED_KEYS
        );

        statement.setInt(1, rezervimi.rezervimiId());
        statement.setInt(2, rezervimi.lexuesiId());
        statement.setInt(3, rezervimi.kopjeId());
        statement.setTimestamp(4, kohaMarrjes);
        statement.setTimestamp(5, Timestamp.valueOf(afatiKthimit));

        return statement;
    }, keyHolder);

    int kopjeTeNdryshuara = jdbc.update(
            """
            UPDATE kopjet
            SET gjendja = 'E_HUAZUAR'
            WHERE kopje_id = ?
              AND gjendja = 'E_REZERVUAR'
              AND destinimi = 'HUAZIM'
            """,
            rezervimi.kopjeId()
    );

    if (kopjeTeNdryshuara != 1) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Gjendja e kopjes nuk mund të përditësohet."
        );
    }

    int rezervimeTeNdryshuara = jdbc.update(
            """
            UPDATE rezervimet
            SET statusi = 'PERFUNDUAR'
            WHERE rezervimi_id = ?
              AND statusi = 'MIRATUAR'
              AND kopje_id = ?
              AND afati_marrjes > ?
              AND EXISTS (
                  SELECT 1
                  FROM abonimet a
                  JOIN paketat p ON p.paketa_id = a.paketa_id
                  WHERE a.lexuesi_id = ?
                    AND a.statusi = 'AKTIV'
                    AND a.data_fillimit <= ?
                    AND a.data_perfundimit > ?
                    AND p.afati_huazimit_dite = ?
              )
            """,
            rezervimi.rezervimiId(),
            rezervimi.kopjeId(),
            kohaMarrjes,
            rezervimi.lexuesiId(),
            kohaMarrjes,
            kohaMarrjes,
            ditet
    );

    if (rezervimeTeNdryshuara != 1) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Rezervimi ose abonimi nuk është më i vlefshëm."
        );
    }

    Number id = keyHolder.getKey();

    if (id == null) {
        throw new IllegalStateException(
                "ID-ja e huazimit nuk u gjenerua."
        );
    }

    return new Huazimi(
            id.intValue(),
            rezervimi.rezervimiId(),
            rezervimi.lexuesiId(),
            rezervimi.kopjeId(),
            dataMarrjes,
            afatiKthimit,
            null
    );
}
    private void verifikoBibliotekarin(String email) {

    Integer numri = jdbc.queryForObject(
            """
            SELECT COUNT(*)
            FROM perdoruesit
            WHERE email = ?
              AND roli = 'BIBLIOTEKAR'
              AND email_verifikuar = 1
            """,
            Integer.class,
            email
    );

    if (numri == null || numri == 0) {
        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Ky veprim lejohet vetëm për bibliotekarin."
        );
    }
   }
   private Rezervimi verifikoRezervimin(int rezervimiId) {

    Rezervimi rezervimi = jdbc.query(
            """
            SELECT rezervimi_id, lexuesi_id, libri_id,
                   kopje_id, statusi, data_kerkeses, afati_marrjes
            FROM rezervimet
            WHERE rezervimi_id = ?
            FOR UPDATE
            """,
            (rs, rowNum) -> {
                Timestamp afati = rs.getTimestamp("afati_marrjes");

                return new Rezervimi(
                        rs.getInt("rezervimi_id"),
                        rs.getInt("lexuesi_id"),
                        rs.getInt("libri_id"),
                        rs.getObject("kopje_id", Integer.class),
                        rs.getString("statusi"),
                        rs.getTimestamp("data_kerkeses").toLocalDateTime(),
                        afati == null ? null : afati.toLocalDateTime()
                );
            },
            rezervimiId
    ).stream().findFirst().orElseThrow(
            () -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Rezervimi nuk ekziston."
            )
  );

    if (!"MIRATUAR".equals(rezervimi.statusi())
            || rezervimi.kopjeId() == null
            || rezervimi.afatiMarrjes() == null) {

        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Rezervimi nuk është i vlefshëm për dorëzim."
        );
    }

    Timestamp tani = jdbc.queryForObject(
            "SELECT CURRENT_TIMESTAMP",
            Timestamp.class
    );

    if (tani == null) {
        throw new IllegalStateException(
                "Koha e databazës nuk u lexua."
        );
    }

    if (!rezervimi.afatiMarrjes().isAfter(tani.toLocalDateTime())) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Afati për marrjen e librit ka përfunduar."
        );
    }

    return rezervimi;
    }

    private int gjejAfatinHuazimit(int lexuesiId) {

    List<Integer> afatet = jdbc.query(
            """
            SELECT p.afati_huazimit_dite
            FROM abonimet a
            JOIN paketat p ON p.paketa_id = a.paketa_id
            WHERE a.lexuesi_id = ?
              AND a.statusi = 'AKTIV'
              AND a.data_fillimit <= CURRENT_TIMESTAMP
              AND a.data_perfundimit > CURRENT_TIMESTAMP
            FOR UPDATE
            """,
            (rs, rowNum) -> rs.getInt("afati_huazimit_dite"),
            lexuesiId
    );

    if (afatet.isEmpty()) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Lexuesi nuk ka abonim aktiv."
        );
    }

    if (afatet.size() > 1) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Lexuesi ka disa abonime aktive. Kontrollo abonimet."
        );
    }

    int ditet = afatet.get(0);

    if (ditet <= 0) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Paketa nuk ka afat huazimi të vlefshëm."
        );
    }

    return ditet;
 }
  private void verifikoKopjen(Rezervimi rezervimi) {

    List<Integer> kopjet = jdbc.query(
            """
            SELECT kopje_id
            FROM kopjet
            WHERE kopje_id = ?
              AND libri_id = ?
              AND gjendja = 'E_REZERVUAR'
              AND destinimi = 'HUAZIM'
            FOR UPDATE
            """,
            (rs, rowNum) -> rs.getInt("kopje_id"),
            rezervimi.kopjeId(),
            rezervimi.libriId()
    );

    if (kopjet.isEmpty()) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Kopja e rezervuar nuk mund të dorëzohet."
        );
    }

    List<Integer> huazimeAktive = jdbc.query(
            """
            SELECT huazimi_id
            FROM huazimet
            WHERE kopje_id = ?
              AND data_kthimit IS NULL
            LIMIT 1
            FOR UPDATE
            """,
            (rs, rowNum) -> rs.getInt("huazimi_id"),
            rezervimi.kopjeId()
    );

    if (!huazimeAktive.isEmpty()) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Kjo kopje ka tashmë një huazim aktiv."
        );
    }
 }
}