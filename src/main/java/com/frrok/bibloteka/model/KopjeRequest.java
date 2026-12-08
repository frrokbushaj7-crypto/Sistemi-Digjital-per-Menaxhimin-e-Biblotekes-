package com.frrok.bibloteka.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record KopjeRequest(
        @NotBlank(message = "Kodi i kopjes është i detyrueshëm.")
        @Size(max = 50, message = "Kodi lejon deri në 50 karaktere.")
        String kodiKopjes,

        @NotBlank(message = "Destinimi është i detyrueshëm.")
        @Pattern(
                regexp = "HUAZIM|SHITJE",
                message = "Destinimi duhet të jetë HUAZIM ose SHITJE."
        )
        String destinimi
) {
}