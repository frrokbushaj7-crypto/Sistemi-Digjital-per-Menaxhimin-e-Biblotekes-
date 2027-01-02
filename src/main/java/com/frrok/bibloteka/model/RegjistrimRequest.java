package com.frrok.bibloteka.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegjistrimRequest(

        @NotBlank(message = "Emri është i detyrueshëm.")
        @Size(
                max = 100,
                message = "Emri lejon deri në 100 karaktere."
        )
        String emri,

        @NotBlank(message = "Mbiemri është i detyrueshëm.")
        @Size(
                max = 100,
                message = "Mbiemri lejon deri në 100 karaktere."
        )
        String mbiemri,

        @NotBlank(message = "Emaili është i detyrueshëm.")
        @Email(message = "Shkruaj një adresë emaili të vlefshme.")
        @Size(
                max = 255,
                message = "Emaili lejon deri në 255 karaktere."
        )
        String email,

        @NotBlank(message = "Fjalëkalimi është i detyrueshëm.")
        @Size(
                min = 8,
                max = 72,
                message = "Fjalëkalimi duhet të ketë 8–72 karaktere."
        )
        String fjalekalimi,

        @NotBlank(message = "Konfirmo fjalëkalimin.")
        @Size(
                max = 72,
                message = "Konfirmimi lejon deri në 72 karaktere."
        )
        String konfirmimiFjalekalimit
) {
}