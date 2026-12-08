package com.frrok.bibloteka.controller;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.frrok.bibloteka.model.KopjeRequest;
import com.frrok.bibloteka.model.Libri;
import com.frrok.bibloteka.repository.KopjeRepository;
import com.frrok.bibloteka.repository.LibriRepository;
import com.frrok.bibloteka.service.KopjeService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/librat/{libriId}/kopjet")
public class KopjeWebController {

    private final LibriRepository libriRepository;
    private final KopjeRepository kopjeRepository;
    private final KopjeService kopjeService;

    public KopjeWebController(
            LibriRepository libriRepository,
            KopjeRepository kopjeRepository,
            KopjeService kopjeService
    ) {
        this.libriRepository = libriRepository;
        this.kopjeRepository = kopjeRepository;
        this.kopjeService = kopjeService;
    }

    @GetMapping
    public String shfaq(
            @PathVariable("libriId") int libriId,
            Model model
    ) {
        plotesoModelin(libriId, model);

        model.addAttribute(
                "kerkesa",
                new KopjeRequest("", "HUAZIM")
        );

        return "kopjet-librit";
    }

    @PostMapping
    public String shto(
            @PathVariable("libriId") int libriId,
            @Valid @ModelAttribute("kerkesa") KopjeRequest kerkesa,
            BindingResult gabimet,
            Model model,
            RedirectAttributes ridrejtimi
    ) {
        if (gabimet.hasErrors()) {
            plotesoModelin(libriId, model);
            return "kopjet-librit";
        }

        try {
            kopjeService.shto(libriId, kerkesa);
        }
        catch (ResponseStatusException exception) {
            if (exception.getStatusCode().value()
                    != HttpStatus.CONFLICT.value()) {
                throw exception;
            }

            gabimet.reject("kopja", exception.getReason());

            plotesoModelin(libriId, model);
            return "kopjet-librit";
        }

        ridrejtimi.addFlashAttribute(
                "mesazhi",
                "Kopja u ruajt me sukses."
        );

        return "redirect:/librat/" + libriId + "/kopjet";
    }

    private void plotesoModelin(int libriId, Model model) {
        Libri libri = libriRepository.gjejSipasId(libriId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Libri nuk ekziston."
                ));

        model.addAttribute("libri", libri);
        model.addAttribute(
                "kopjet",
                kopjeRepository.gjejPerLibrin(libriId)
        );
    }
}