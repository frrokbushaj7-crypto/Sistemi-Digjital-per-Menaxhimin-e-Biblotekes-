package com.frrok.bibloteka.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.HexFormat;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.frrok.bibloteka.model.RegjistrimRequest;

@Service
public class RegjistrimService {

    private final JdbcTemplate jdbc;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final String bazaUrl;

    private final SecureRandom random = new SecureRandom();

    public RegjistrimService(
            JdbcTemplate jdbc,
            PasswordEncoder passwordEncoder,
            EmailService emailService,
            @Value("${app.base-url:http://localhost:8080}")
            String bazaUrl
    ) {
        this.jdbc = jdbc;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.bazaUrl = bazaUrl.strip().replaceAll("/+$", "");
    }

    @Transactional
    public void regjistro(RegjistrimRequest kerkesa) {

        if (!kerkesa.fjalekalimi().equals(
                kerkesa.konfirmimiFjalekalimit()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Fjalëkalimet nuk përputhen."
            );
        }

        if (kerkesa.fjalekalimi()
                .getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Fjalëkalimi është shumë i gjatë për BCrypt."
            );
        }

        String emri = kerkesa.emri().strip();
        String mbiemri = kerkesa.mbiemri().strip();

        String email = kerkesa.email()
                .strip()
                .toLowerCase(Locale.ROOT);

        String fjalekalimiHash = passwordEncoder.encode(
                kerkesa.fjalekalimi()
        );

        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();

        try {
            jdbc.update(connection -> {
                PreparedStatement statement = connection.prepareStatement(
                        """
                        INSERT INTO perdoruesit (
                            emri,
                            mbiemri,
                            email,
                            fjalekalimi_hash,
                            roli,
                            email_verifikuar
                        )
                        VALUES (?, ?, ?, ?, 'LEXUES', 0)
                        """,
                        Statement.RETURN_GENERATED_KEYS
                );

                statement.setString(1, emri);
                statement.setString(2, mbiemri);
                statement.setString(3, email);
                statement.setString(4, fjalekalimiHash);

                return statement;
            }, keyHolder);

        } catch (DuplicateKeyException gabimi) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Kjo adresë emaili është regjistruar. "
                            + "Nëse ke llogari, përdor hyrjen.",
                    gabimi
            );
        }

        Number perdoruesiId = keyHolder.getKey();

        if (perdoruesiId == null) {
            throw new IllegalStateException(
                    "ID-ja e përdoruesit nuk u gjenerua."
            );
        }

        String token = krijoToken();

        jdbc.update(
                """
                INSERT INTO verifikimet_emailit (
                    perdoruesi_id,
                    token_hash,
                    skadon_me
                )
                VALUES (
                    ?,
                    ?,
                    DATE_ADD(CURRENT_TIMESTAMP, INTERVAL 30 MINUTE)
                )
                """,
                perdoruesiId.intValue(),
                hashToken(token)
        );

        String lidhja = bazaUrl
                + "/verifiko-email?token="
                + token;

        String teksti = """
                Përshëndetje %s,

                Për ta aktivizuar llogarinë në Bibliotekën digjitale,
                hape lidhjen dhe konfirmo verifikimin:

                %s

                Lidhja vlen 30 minuta dhe përdoret vetëm një herë.

                Nëse nuk e ke kërkuar këtë regjistrim,
                mund ta shpërfillësh këtë email.
                """.formatted(emri, lidhja);

        emailService.dergo(
                email,
                "Verifiko emailin - Biblioteka digjitale",
                teksti
        );
    }

    @Transactional
    public void verifiko(String token) {

        if (token == null
                || token.length() != 64
                || !token.matches("[0-9a-f]{64}")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Lidhja e verifikimit nuk është e vlefshme."
            );
        }

        int ndryshime = jdbc.update(
                """
                UPDATE perdoruesit p
                JOIN verifikimet_emailit v
                    ON v.perdoruesi_id = p.perdoruesi_id

                SET p.email_verifikuar = 1,
                    v.perdorur_me = CURRENT_TIMESTAMP

                WHERE v.token_hash = ?
                  AND v.perdorur_me IS NULL
                  AND v.skadon_me > CURRENT_TIMESTAMP
                  AND p.email_verifikuar = 0
                  AND p.roli = 'LEXUES'
                """,
                hashToken(token)
        );

        if (ndryshime == 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Lidhja është e pavlefshme, ka skaduar "
                            + "ose është përdorur më herët."
            );
        }
    }

    private String krijoToken() {
        byte[] bajtet = new byte[32];
        random.nextBytes(bajtet);

        return HexFormat.of().formatHex(bajtet);
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException gabimi) {
            throw new IllegalStateException(
                    "SHA-256 nuk është i disponueshëm.",
                    gabimi
            );
        }
    }
}