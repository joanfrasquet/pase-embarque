package com.joanfrasquet.embarque;

import com.joanfrasquet.embarque.Control.Resultado;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class Embarque {

    private final JdbcClient db;
    private final Claves claves;
    private final Clock reloj;

    public Embarque(JdbcClient db, Claves claves, Clock reloj) {
        this.db = db;
        this.claves = claves;
        this.reloj = reloj;
    }

    List<Salida> proximas() {
        return db.sql("select * from salida where sale > ? order by sale").param(ahora()).query(Salida.class).list();
    }

    Salida salida(long id) {
        return db.sql("select * from salida where id = ?").param(id).query(Salida.class).optional()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Esa salida no existe"));
    }

    String sacar(long salidaId, String pasajero, String matricula) {
        if (!salida(salidaId).sale().isAfter(ahora())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese barco ya ha salido");
        }
        UUID id = UUID.randomUUID();
        db.sql("insert into pase (id, salida_id, pasajero, matricula) values (?, ?, ?, ?)")
                .params(id, salidaId, pasajero, matricula).update();
        return claves.codigo(id);
    }

    Optional<Pase> pase(String codigo) {
        return claves.leer(codigo)
                .flatMap(id -> db.sql("select * from pase where id = ?").param(id).query(Pase.class).optional());
    }

    /**
     * Deja pasar una sola vez. Quien decide es el update: si dos puertas leen el mismo QR a la vez,
     * la base de datos solo cambia la fila para una de ellas.
     */
    Control controlar(String codigo, long salidaPuerta) {
        Pase pase = pase(codigo).orElse(null);
        if (pase == null) {
            return Control.noValido();
        }
        Salida salida = salida(pase.salidaId());
        if (pase.salidaId() != salidaPuerta) {
            return new Control(Resultado.OTRO_BARCO, pase.pasajero(), pase.matricula(), null, salida);
        }
        LocalDateTime ahora = ahora();
        int cambiadas = db.sql("update pase set embarcado = ? where id = ? and embarcado is null")
                .params(ahora, pase.id()).update();
        if (cambiadas == 1) {
            return new Control(Resultado.PASA, pase.pasajero(), pase.matricula(), ahora, salida);
        }
        LocalDateTime antes = pase(codigo).map(Pase::embarcado).orElse(null);
        return new Control(Resultado.YA_EMBARCADO, pase.pasajero(), pase.matricula(), antes, salida);
    }

    private LocalDateTime ahora() {
        return LocalDateTime.now(reloj);
    }
}
