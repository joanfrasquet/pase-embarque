package com.joanfrasquet.embarque;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;

/** Horarios inventados para hoy y mañana, para poder probar la aplicación nada más arrancarla. */
@Component
class SalidasDeEjemplo implements ApplicationRunner {

    private final JdbcClient db;
    private final Clock reloj;

    SalidasDeEjemplo(JdbcClient db, Clock reloj) {
        this.db = db;
        this.reloj = reloj;
    }

    @Override
    public void run(ApplicationArguments args) {
        LocalDate hoy = LocalDate.now(reloj);
        for (LocalDate dia : new LocalDate[]{hoy, hoy.plusDays(1)}) {
            crear("Eivissa", "EIV", dia, "08:30");
            crear("Palma", "PMI", dia, "12:15");
            crear("Formentera", "FMT", dia, "17:00");
            crear("Eivissa", "EIV", dia, "20:45");
        }
    }

    private void crear(String destino, String codigo, LocalDate dia, String hora) {
        db.sql("insert into salida (destino, codigo, sale) values (?, ?, ?)")
                .params(destino, codigo, dia.atTime(LocalTime.parse(hora))).update();
    }
}
