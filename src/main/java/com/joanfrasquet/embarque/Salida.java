package com.joanfrasquet.embarque;

import java.time.LocalDateTime;

public record Salida(long id, String destino, String codigo, LocalDateTime sale) {
}
