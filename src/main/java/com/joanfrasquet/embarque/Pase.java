package com.joanfrasquet.embarque;

import java.time.LocalDateTime;
import java.util.UUID;

public record Pase(UUID id, long salidaId, String pasajero, String matricula, LocalDateTime embarcado) {
}
