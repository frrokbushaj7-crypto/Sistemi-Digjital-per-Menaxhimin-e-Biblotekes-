package com.frrok.bibloteka.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.frrok.bibloteka.model.Kopja;
import com.frrok.bibloteka.model.KopjeRequest;
import com.frrok.bibloteka.repository.KopjeRepository;
import com.frrok.bibloteka.repository.LibriRepository;

@Service
public class KopjeService {

    private final KopjeRepository kopjeRepository;
    private final LibriRepository libriRepository;

    public KopjeService(
            KopjeRepository kopjeRepository,
            LibriRepository libriRepository
    ) {
        this.kopjeRepository = kopjeRepository;
        this.libriRepository = libriRepository;
    }

    @Transactional
    public Kopja shto(int libriId, KopjeRequest kerkesa) {

        if (libriRepository.gjejSipasId(libriId).isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Libri nuk ekziston."
            );
        }

        String kodi = kerkesa.kodiKopjes().strip();

        try {
            return kopjeRepository.shto(
                    libriId,
                    kodi,
                    kerkesa.destinimi()
            );
        }
        catch (DuplicateKeyException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ky kod i kopjes është përdorur tashmë."
            );
        }
        catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Kopja nuk mund të shtohet me të dhënat aktuale."
            );
        }
    }
}