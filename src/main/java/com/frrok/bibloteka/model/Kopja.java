package com.frrok.bibloteka.model;

public record Kopja(
        int kopjeId,
        int libriId,
        String kodiKopjes,
        String gjendja,
        String destinimi
) {
}