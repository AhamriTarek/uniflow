package com.uniflow.exception;

import java.time.LocalDateTime;

public record ErreurReponse(LocalDateTime timestamp, int status, String erreur, String message, String chemin) {
}
