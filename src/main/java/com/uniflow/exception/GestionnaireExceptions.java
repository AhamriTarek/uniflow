package com.uniflow.exception;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GestionnaireExceptions {

    private static final Logger LOG = LoggerFactory.getLogger(GestionnaireExceptions.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurReponse> validation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + " : " + f.getDefaultMessage())
                .sorted()
                .collect(Collectors.joining(" ; "));
        return reponse(HttpStatus.BAD_REQUEST, message, req);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErreurReponse> requeteIllisible(Exception ex, HttpServletRequest req) {
        return reponse(HttpStatus.BAD_REQUEST, "Requête invalide : corps JSON ou paramètre mal formé", req);
    }

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ResponseEntity<ErreurReponse> introuvable(RessourceIntrouvableException ex, HttpServletRequest req) {
        return reponse(HttpStatus.NOT_FOUND, ex.getMessage(), req);
    }

    @ExceptionHandler(ConflitException.class)
    public ResponseEntity<ErreurReponse> conflit(ConflitException ex, HttpServletRequest req) {
        return reponse(HttpStatus.CONFLICT, ex.getMessage(), req);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErreurReponse> integrite(DataIntegrityViolationException ex, HttpServletRequest req) {
        LOG.warn("Violation d'intégrité : {}", ex.getMostSpecificCause().getMessage());
        return reponse(HttpStatus.CONFLICT, "Opération impossible : contrainte d'unicité ou donnée liée existante", req);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErreurReponse> erreurInterne(Exception ex, HttpServletRequest req) {
        LOG.error("Erreur interne sur {} : {}", req.getRequestURI(), ex.toString(), ex);
        return reponse(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", req);
    }

    private ResponseEntity<ErreurReponse> reponse(HttpStatus status, String message, HttpServletRequest req) {
        ErreurReponse corps = new ErreurReponse(LocalDateTime.now(), status.value(), status.getReasonPhrase(),
                message, req.getRequestURI());
        return ResponseEntity.status(status).body(corps);
    }
}
