package com.frrok.bibloteka.repository;

import java.sql.PreparedStatement;
import java.sql.Statement;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import com.frrok.bibloteka.model.Kopja;
import java.util.List;

@Repository
public class KopjeRepository {

    private final JdbcTemplate jdbc;

    public KopjeRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Kopja shto(
            int libriId,
            String kodiKopjes,
            String destinimi
    ) {
        String sql = """
                INSERT INTO kopjet (
                    libri_id, kodi_kopjes, gjendja, destinimi
                )
                VALUES (?, ?, 'E_DISPONUESHME', ?)
                """;

        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();

        jdbc.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS
            );

            statement.setInt(1, libriId);
            statement.setString(2, kodiKopjes);
            statement.setString(3, destinimi);

            return statement;
        }, keyHolder);

        Number id = keyHolder.getKey();

        if (id == null) {
            throw new IllegalStateException(
                    "ID-ja e kopjes nuk u gjenerua."
            );
        }

        return new Kopja(
                id.intValue(),
                libriId,
                kodiKopjes,
                "E_DISPONUESHME",
                destinimi
        );
    }

    public List<Kopja> gjejPerLibrin(int libriId) {
    String sql = """
            SELECT kopje_id, libri_id, kodi_kopjes,
                   gjendja, destinimi
            FROM kopjet
            WHERE libri_id = ?
            ORDER BY kopje_id
            """;

    return jdbc.query(sql, (rs, rowNum) ->
            new Kopja(
                    rs.getInt("kopje_id"),
                    rs.getInt("libri_id"),
                    rs.getString("kodi_kopjes"),
                    rs.getString("gjendja"),
                    rs.getString("destinimi")
            ),
            libriId
    );
}
}