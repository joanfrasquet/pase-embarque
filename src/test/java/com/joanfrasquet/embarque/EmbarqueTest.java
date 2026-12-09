package com.joanfrasquet.embarque;

import com.joanfrasquet.embarque.Control.Resultado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"embarque.clave-firma=firma-de-prueba", "embarque.clave-puerta=puerta-de-prueba"})
@AutoConfigureMockMvc
class EmbarqueTest {

    @Autowired Embarque embarque;
    @Autowired MockMvc http;
    @Autowired JdbcClient db;

    long salida;
    long otraSalida;

    @BeforeEach
    void elegirSalidas() {
        List<Salida> proximas = embarque.proximas();
        salida = proximas.get(0).id();
        otraSalida = proximas.get(1).id();
    }

    @Test
    void unPaseSoloEntraUnaVez() {
        String codigo = embarque.sacar(salida, "Lucía", null);
        assertThat(embarque.controlar(codigo, salida).resultado()).isEqualTo(Resultado.PASA);
        Control segundo = embarque.controlar(codigo, salida);
        assertThat(segundo.resultado()).isEqualTo(Resultado.YA_EMBARCADO);
        assertThat(segundo.embarcado()).isNotNull();
    }

    @Test
    void siVeintePuertasLeenElMismoQrSoloPasaUna() throws Exception {
        String codigo = embarque.sacar(salida, "Lucía", null);
        Callable<Resultado> lectura = () -> embarque.controlar(codigo, salida).resultado();
        try (ExecutorService puertas = Executors.newFixedThreadPool(20)) {
            long pasan = 0;
            for (var r : puertas.invokeAll(Collections.nCopies(20, lectura))) {
                if (r.get() == Resultado.PASA) pasan++;
            }
            assertThat(pasan).isEqualTo(1);
        }
    }

    @Test
    void enOtroBarcoNoPasaNiGastaElPase() {
        String codigo = embarque.sacar(salida, "Lucía", null);
        assertThat(embarque.controlar(codigo, otraSalida).resultado()).isEqualTo(Resultado.OTRO_BARCO);
        assertThat(embarque.controlar(codigo, salida).resultado()).isEqualTo(Resultado.PASA);
    }

    @Test
    void unCodigoRetocadoNoVale() {
        String codigo = embarque.sacar(salida, "Lucía", null);
        String retocado = (codigo.charAt(0) == 'A' ? 'B' : 'A') + codigo.substring(1);
        assertThat(embarque.controlar(retocado, salida).resultado()).isEqualTo(Resultado.NO_VALIDO);
        assertThat(embarque.controlar("esto no es un pase", salida).resultado()).isEqualTo(Resultado.NO_VALIDO);
    }

    @Test
    void sinLaClaveLaPuertaNoSeAbre() throws Exception {
        String codigo = embarque.sacar(salida, "Lucía", null);
        String cuerpo = "{\"codigo\":\"%s\",\"salidaId\":%d}".formatted(codigo, salida);
        http.perform(post("/api/puerta").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isUnauthorized());
        http.perform(post("/api/puerta").header("X-Clave-Puerta", "puerta-de-prueba")
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isOk()).andExpect(jsonPath("$.resultado").value("PASA"));
    }

    @Test
    void noSeSacanPasesParaUnBarcoQueYaHaSalido() throws Exception {
        db.sql("insert into salida (destino, codigo, sale) values ('Palma', 'PMI', timestamp '2020-01-01 10:00:00')").update();
        long vieja = db.sql("select min(id) from salida where sale < timestamp '2020-01-02 00:00:00'").query(Long.class).single();
        http.perform(post("/api/pases").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"salidaId\":%d,\"pasajero\":\"Lucía\"}".formatted(vieja)))
                .andExpect(status().isConflict());
    }

    @Test
    void sinNombreNoHayPaseYElQrEsUnSvg() throws Exception {
        http.perform(post("/api/pases").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"salidaId\":%d,\"pasajero\":\" \"}".formatted(salida)))
                .andExpect(status().isBadRequest());
        http.perform(get("/api/pases/{c}/qr.svg", embarque.sacar(salida, "Lucía", "1234 ABC")))
                .andExpect(status().isOk()).andExpect(content().contentTypeCompatibleWith("image/svg+xml"));
    }
}
