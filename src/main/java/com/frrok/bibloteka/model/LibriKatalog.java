package com.frrok.bibloteka.model;

public record LibriKatalog(
        Integer libriId,
        String titulli,
        String permbledhja,
        String gjuha,
        int kopjePerHuazim,
        int kopjeTeDisponueshme
) {
}