package com.frrok.bibloteka.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.frrok.bibloteka.service.HuazimiService;

@Controller
public class HuazimiWebController {

    private final HuazimiService huazimiService;

    public HuazimiWebController(HuazimiService huazimiService) {
        this.huazimiService = huazimiService;
    }

    @GetMapping("/lexuesi/huazimet")
    public String shfaqHuazimetELexuesit(
            Model model,
            Principal principal
    ) {
        model.addAttribute(
                "huazimet",
                huazimiService.listoPerLexuesin(
                        principal.getName()
                )
        );

        return "huazimet-lexuesi";
    }
    @GetMapping("/bibliotekari/huazimet")
public String shfaqHuazimetEBibliotekarit(
        Model model,
        Principal principal
) {
    model.addAttribute(
            "huazimet",
            huazimiService.listoPerBibliotekarin(
                    principal.getName()
            )
    );

    return "huazimet-bibliotekari";
}
}