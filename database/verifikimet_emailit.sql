CREATE TABLE IF NOT EXISTS verifikimet_emailit (
    verifikimi_id INT NOT NULL AUTO_INCREMENT,
    perdoruesi_id INT NOT NULL,

    token_hash CHAR(64)
        CHARACTER SET ascii
        COLLATE ascii_bin NOT NULL,

    skadon_me DATETIME NOT NULL,
    perdorur_me DATETIME DEFAULT NULL,
    krijuar_me DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (verifikimi_id),

    UNIQUE KEY uq_verifikimi_perdoruesi (perdoruesi_id),
    UNIQUE KEY uq_verifikimi_token (token_hash),

    CONSTRAINT fk_verifikimi_perdoruesi
        FOREIGN KEY (perdoruesi_id)
        REFERENCES perdoruesit (perdoruesi_id)
        ON DELETE CASCADE
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;