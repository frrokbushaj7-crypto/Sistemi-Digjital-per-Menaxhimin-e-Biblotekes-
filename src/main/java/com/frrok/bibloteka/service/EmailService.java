package com.frrok.bibloteka.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class EmailService {

    private static final Logger logger =
        LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final String adresaDerguese;

    public EmailService(
            JavaMailSender mailSender,
            @Value("${spring.mail.username:}") String adresaDerguese
    ) {
        this.mailSender = mailSender;
        this.adresaDerguese = adresaDerguese.strip();
    }

    public void dergo(
            String marresi,
            String titulli,
            String teksti
    ) {
        if (adresaDerguese.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Dërgimi i emailit nuk është konfiguruar."
            );
        }

        SimpleMailMessage mesazhi = new SimpleMailMessage();

        mesazhi.setFrom(adresaDerguese);
        mesazhi.setTo(marresi);
        mesazhi.setSubject(titulli);
        mesazhi.setText(teksti);

               try {
            mailSender.send(mesazhi);
        } catch (MailException gabimi) {
            logger.error("Dërgimi i emailit dështoi.", gabimi);

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Emaili nuk u dërgua. Provo përsëri më vonë.",
                    gabimi
            );
        }
    }
}