package com.frrok.bibloteka.controller;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.frrok.bibloteka.model.Huazimi;
import com.frrok.bibloteka.service.HuazimiService;

@RestController
@RequestMapping("/api/huazimet")
public class HuazimiController {

    private final HuazimiService huazimiService;

    public HuazimiController(HuazimiService huazimiService) {
        this.huazimiService = huazimiService;
    }

    @PostMapping("/nga-rezervimi/{rezervimiId}")
    public ResponseEntity<Huazimi> dorezo(
            @PathVariable("rezervimiId") int rezervimiId,
            Principal principal
    ) {
        Huazimi huazimi = huazimiService.dorezo(
                rezervimiId,
                principal.getName()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(huazimi);
    }
    @PostMapping("/{huazimiId}/kthe")
public ResponseEntity<Huazimi> kthe(
        @PathVariable("huazimiId") int huazimiId,
        Principal principal
) {
    Huazimi huazimi = huazimiService.kthe(
            huazimiId,
            principal.getName()
    );

    return ResponseEntity.ok(huazimi);
}
}