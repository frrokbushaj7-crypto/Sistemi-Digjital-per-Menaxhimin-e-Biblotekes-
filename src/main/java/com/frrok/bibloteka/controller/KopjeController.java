package com.frrok.bibloteka.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.frrok.bibloteka.model.Kopja;
import com.frrok.bibloteka.model.KopjeRequest;
import com.frrok.bibloteka.service.KopjeService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/librat/{libriId}/kopjet")
public class KopjeController {

    private final KopjeService kopjeService;

    public KopjeController(KopjeService kopjeService) {
        this.kopjeService = kopjeService;
    }

    @PostMapping
    public ResponseEntity<Kopja> shto(
            @PathVariable("libriId") int libriId,
            @Valid @RequestBody KopjeRequest kerkesa
    ) {
        Kopja kopja = kopjeService.shto(libriId, kerkesa);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(kopja);
    }
}