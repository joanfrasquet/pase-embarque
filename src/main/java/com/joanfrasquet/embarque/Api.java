package com.joanfrasquet.embarque;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class Api {

    record Peticion(long salidaId,
                    @NotBlank @Size(max = 60) String pasajero,
                    @Pattern(regexp = "[A-Za-z0-9 -]{0,12}") String matricula) {
    }

    record PaseVisto(String pasajero, String matricula, boolean embarcado, Salida salida) {
    }

    record Lectura(@NotBlank @Size(max = 100) String codigo, long salidaId) {
    }

    private final Embarque embarque;
    private final Claves claves;

    public Api(Embarque embarque, Claves claves) {
        this.embarque = embarque;
        this.claves = claves;
    }

    @GetMapping("/salidas")
    List<Salida> salidas() {
        return embarque.proximas();
    }

    @PostMapping("/pases")
    @ResponseStatus(HttpStatus.CREATED)
    Map<String, String> sacar(@Valid @RequestBody Peticion p) {
        String matricula = p.matricula() == null || p.matricula().isBlank() ? null : p.matricula().strip().toUpperCase();
        return Map.of("codigo", embarque.sacar(p.salidaId(), p.pasajero().strip(), matricula));
    }

    @GetMapping("/pases/{codigo}")
    PaseVisto ver(@PathVariable String codigo) {
        Pase p = buscar(codigo);
        return new PaseVisto(p.pasajero(), p.matricula(), p.embarcado() != null, embarque.salida(p.salidaId()));
    }

    @GetMapping(value = "/pases/{codigo}/qr.svg", produces = "image/svg+xml")
    String qr(@PathVariable String codigo) throws WriterException {
        buscar(codigo);
        BitMatrix m = new QRCodeWriter().encode(codigo, BarcodeFormat.QR_CODE, 0, 0, Map.of(EncodeHintType.MARGIN, 0));
        StringBuilder puntos = new StringBuilder();
        for (int y = 0; y < m.getHeight(); y++) {
            for (int x = 0; x < m.getWidth(); x++) {
                if (m.get(x, y)) {
                    puntos.append('M').append(x).append(' ').append(y).append("h1v1h-1z");
                }
            }
        }
        return "<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 %d %d\" shape-rendering=\"crispEdges\"><path d=\"%s\"/></svg>"
                .formatted(m.getWidth(), m.getHeight(), puntos);
    }

    @PostMapping("/puerta")
    Control controlar(@RequestHeader(value = "X-Clave-Puerta", required = false) String clave, @Valid @RequestBody Lectura l) {
        if (!claves.abrePuerta(clave)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "La clave de la puerta no es correcta");
        }
        return embarque.controlar(l.codigo(), l.salidaId());
    }

    private Pase buscar(String codigo) {
        return embarque.pase(codigo).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ese pase no existe"));
    }
}
