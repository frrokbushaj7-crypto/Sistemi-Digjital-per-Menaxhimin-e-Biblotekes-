package com.frrok.bibloteka.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import com.frrok.bibloteka.model.RegjistrimRequest;
import com.frrok.bibloteka.service.RegjistrimService;

import jakarta.validation.Valid;

@Controller
public class RegjistrimWebController {

    private final RegjistrimService regjistrimService;

    public RegjistrimWebController(
            RegjistrimService regjistrimService
    ) {
        this.regjistrimService = regjistrimService;
    }

    @GetMapping("/regjistrimi")
    public String shfaqRegjistrimin(Model model) {

        model.addAttribute(
                "kerkesa",
                new RegjistrimRequest("", "", "", "", "")
        );

        return "regjistrimi";
    }

    @PostMapping("/regjistrimi")
    public String regjistro(
            @Valid @ModelAttribute("kerkesa")
            RegjistrimRequest kerkesa,
            BindingResult gabimet,
            Model model
    ) {
        if (gabimet.hasErrors()) {
            return "regjistrimi";
        }

        try {
            regjistrimService.regjistro(kerkesa);
        } catch (ResponseStatusException gabimi) {
            model.addAttribute("gabimi", gabimi.getReason());
            return "regjistrimi";
        }

        return "redirect:/regjistrimi?derguar";
    }

    @GetMapping("/verifiko-email")
    public String shfaqVerifikimin(
            @RequestParam(name = "token", defaultValue = "")
            String token,
            Model model
    ) {
        model.addAttribute("token", token);

        if (token.isBlank()) {
            model.addAttribute(
                    "gabimi",
                    "Lidhja e verifikimit nuk është e plotë."
            );
        }

        return "verifiko-email";
    }

    @PostMapping("/verifiko-email")
    public String verifiko(
            @RequestParam("token") String token,
            Model model
    ) {
        try {
            regjistrimService.verifiko(token);
        } catch (ResponseStatusException gabimi) {
            model.addAttribute("gabimi", gabimi.getReason());
            model.addAttribute("token", token);

            return "verifiko-email";
        }

        return "redirect:/hyrja?verifikuar";
    }
}