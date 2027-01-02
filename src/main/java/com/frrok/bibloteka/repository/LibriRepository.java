package com.frrok.bibloteka.repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.frrok.bibloteka.model.Libri;
import com.frrok.bibloteka.model.LibriKatalog;

@Repository
public class LibriRepository {

    private final JdbcTemplate jdbcTemplate;

    public LibriRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
        public Optional<Libri> perditeso(
                int id,
                String titulli,
                String permbledhja,
                String gjuha
        ) {
        String sql = """
                UPDATE librat
                SET titulli = ?,
                        permbledhja = ?,
                        gjuha = ?
                WHERE libri_id = ?
                """;

        jdbcTemplate.update(
                sql,
                titulli,
                permbledhja,
                gjuha,
                id
        );

        return gjejSipasId(id);
        }

    public List<String> gjejGjuhet() {
    String sql = """
            SELECT DISTINCT TRIM(gjuha) AS gjuha
            FROM librat
            WHERE TRIM(gjuha) <> ''
            ORDER BY gjuha
            """;

    return jdbcTemplate.queryForList(sql, String.class);
}

    public List<Libri> gjejTeGjithe() {
        String sql = """
                SELECT libri_id, titulli, permbledhja, gjuha
                FROM librat
                ORDER BY libri_id
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new Libri(
                        rs.getInt("libri_id"),
                        rs.getString("titulli"),
                        rs.getString("permbledhja"),
                        rs.getString("gjuha")
                )
        );
    }

    public Optional<Libri> gjejSipasId(int id) {
        String sql = """
                SELECT libri_id, titulli, permbledhja, gjuha
                FROM librat
                WHERE libri_id = ?
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new Libri(
                        rs.getInt("libri_id"),
                        rs.getString("titulli"),
                        rs.getString("permbledhja"),
                        rs.getString("gjuha")
                ), id
        ).stream().findFirst();
    }

    public Libri shto(
            String titulli,
            String permbledhja,
            String gjuha
    ) {
        String sql = """
                INSERT INTO librat (titulli, permbledhja, gjuha)
                VALUES (?, ?, ?)
                """;

        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS
            );

            statement.setString(1, titulli);
            statement.setString(2, permbledhja);
            statement.setString(3, gjuha);

            return statement;
        }, keyHolder);

        Number id = keyHolder.getKey();

        if (id == null) {
            throw new IllegalStateException(
                    "ID-ja e librit nuk u gjenerua."
            );
        }

        return new Libri(id.intValue(), titulli, permbledhja, gjuha);
    }

    public List<LibriKatalog> gjejKatalogun() {
    return gjejKatalogun("");
}

public List<LibriKatalog> gjejKatalogun(String kerkimi) {
    return gjejKatalogun(kerkimi, "");
}

public List<LibriKatalog> gjejKatalogun(
        String kerkimi,
        String gjuha
) {
    String gjuhaPastruar = gjuha == null ? "" : gjuha.strip();
    String teksti = kerkimi == null ? "" : kerkimi.strip();
    String modeliKerkimit = "%" + teksti + "%";
    String sql = """
            SELECT l.libri_id,
                   l.titulli,
                   l.permbledhja,
                   l.gjuha,
                   COUNT(k.kopje_id) AS kopje_per_huazim,
                   SUM(
                       CASE
                           WHEN k.gjendja = 'E_DISPONUESHME'
                           THEN 1
                           ELSE 0
                       END
                   ) AS kopje_te_disponueshme
            FROM librat l
            LEFT JOIN kopjet k
                ON k.libri_id = l.libri_id
                        AND k.destinimi = 'HUAZIM'
            WHERE l.titulli LIKE ?
                AND (? = '' OR TRIM(l.gjuha) = ?)
            GROUP BY l.libri_id,               
                     l.titulli,
                     l.permbledhja,
                     l.gjuha
            ORDER BY l.libri_id
            """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new LibriKatalog(
                        rs.getInt("libri_id"),
                        rs.getString("titulli"),
                        rs.getString("permbledhja"),
                        rs.getString("gjuha"),
                        rs.getInt("kopje_per_huazim"),
                        rs.getInt("kopje_te_disponueshme")
                ),
                modeliKerkimit,
                gjuhaPastruar,
                gjuhaPastruar
        );
}
}