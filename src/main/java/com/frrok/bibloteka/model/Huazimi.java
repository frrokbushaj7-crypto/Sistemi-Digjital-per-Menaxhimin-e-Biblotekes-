package com.frrok.bibloteka.model;

import java.time.LocalDateTime;

public record Huazimi(
        int huazimiId,
        Integer rezervimiId,
        int lexuesiId,
        int kopjeId,
        LocalDateTime dataMarrjes,
        LocalDateTime afatiKthimit,
        LocalDateTime dataKthimit
) {
}