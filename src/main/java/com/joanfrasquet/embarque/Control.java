package com.joanfrasquet.embarque;

import java.time.LocalDateTime;

/** Lo que ve la puerta después de leer un QR. Si el pase no vale, solo lleva el resultado. */
public record Control(Resultado resultado, String pasajero, String matricula, LocalDateTime embarcado, Salida salida) {

    public enum Resultado { PASA, YA_EMBARCADO, OTRO_BARCO, NO_VALIDO }

    static Control noValido() {
        return new Control(Resultado.NO_VALIDO, null, null, null, null);
    }
}
