package com.frrok.bibloteka.controller;
import org.springframework.security.core.Authentication;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.frrok.bibloteka.repository.LibriRepository;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class KatalogController {

    private final LibriRepository libriRepository;

    public KatalogController(LibriRepository libriRepository) {
        this.libriRepository = libriRepository;
    }

    @GetMapping({"/", "/katalogu"})
        public String shfaqKatalogun(
                @RequestParam(name = "q", defaultValue = "") String kerkimi,
                @RequestParam(name = "gjuha", defaultValue = "") String gjuha,
                Model model,
                Authentication authentication
        ) {
            model.addAttribute(
                "librat",
                libriRepository.gjejKatalogun(kerkimi.strip(), gjuha.strip())
        );

            model.addAttribute(
                    "email",
                    authentication == null
                            ? null
                            : authentication.getName()
            );

            boolean bibliotekar = authentication != null
                    && authentication.getAuthorities().stream()
                            .anyMatch(autoritet ->
                                    "ROLE_BIBLIOTEKAR".equals(
                                            autoritet.getAuthority()
                                    )
                            );

            model.addAttribute("bibliotekar", bibliotekar);

            boolean lexues = authentication != null
                    && authentication.getAuthorities().stream()
                            .anyMatch(autoritet ->
                                    "ROLE_LEXUES".equals(
                                            autoritet.getAuthority()
                                    )
                            );

            model.addAttribute("lexues", lexues);

            model.addAttribute("kerkimi", kerkimi.strip());

            model.addAttribute("gjuhet", libriRepository.gjejGjuhet());
            model.addAttribute("gjuhaZgjedhur", gjuha.strip());

                return "katalogu";
        }
    
        @GetMapping("/hyrja")
        public String shfaqHyrjen() {
            return "hyrja";
        }

        @GetMapping("/librat/shto")
        public String shfaqFormularinELibrit() {
            return "shto-librin";
        }
}