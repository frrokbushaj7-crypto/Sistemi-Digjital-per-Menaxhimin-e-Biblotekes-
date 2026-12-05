package com.frrok.bibloteka.model;

import java.time.LocalDateTime;

public record HuazimDetaje(
        int huazimiId,
        String lexuesiEmail,
        String titulli,
        String kodiKopjes,
        LocalDateTime dataMarrjes,
        LocalDateTime afatiKthimit,
        LocalDateTime dataKthimit
) {
}