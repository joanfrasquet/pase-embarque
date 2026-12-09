package com.joanfrasquet.embarque;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

/** Firma los códigos de los QR y comprueba la clave de la puerta. */
@Component
public class Claves {

    private static final Logger log = LoggerFactory.getLogger(Claves.class);
    private static final Base64.Encoder BASE64 = Base64.getUrlEncoder().withoutPadding();
    private static final int BYTES_ID = 16;
    private static final int BYTES_FIRMA = 16;

    private final byte[] claveFirma;
    private final byte[] clavePuerta;

    public Claves(@Value("${embarque.clave-firma}") String firma, @Value("${embarque.clave-puerta}") String puerta) {
        claveFirma = (firma.isBlank() ? aleatoria(32) : firma).getBytes(StandardCharsets.UTF_8);
        if (puerta.isBlank()) {
            puerta = aleatoria(6);
            log.info("Clave de la puerta para esta ejecución: {}", puerta);
        }
        clavePuerta = puerta.getBytes(StandardCharsets.UTF_8);
    }

    /** El código lleva el número del pase y su firma: si alguien cambia el número, la firma deja de cuadrar. */
    String codigo(UUID pase) {
        byte[] id = bytes(pase);
        return BASE64.encodeToString(ByteBuffer.allocate(BYTES_ID + BYTES_FIRMA).put(id).put(firma(id)).array());
    }

    Optional<UUID> leer(String codigo) {
        byte[] todo;
        try {
            todo = Base64.getUrlDecoder().decode(codigo);
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
        if (todo.length != BYTES_ID + BYTES_FIRMA) {
            return Optional.empty();
        }
        byte[] id = Arrays.copyOf(todo, BYTES_ID);
        if (!MessageDigest.isEqual(firma(id), Arrays.copyOfRange(todo, BYTES_ID, todo.length))) {
            return Optional.empty();
        }
        ByteBuffer b = ByteBuffer.wrap(id);
        return Optional.of(new UUID(b.getLong(), b.getLong()));
    }

    boolean abrePuerta(String clave) {
        return clave != null && MessageDigest.isEqual(clavePuerta, clave.getBytes(StandardCharsets.UTF_8));
    }

    private byte[] firma(byte[] id) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(claveFirma, "HmacSHA256"));
            return Arrays.copyOf(mac.doFinal(id), BYTES_FIRMA);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    private static byte[] bytes(UUID id) {
        return ByteBuffer.allocate(BYTES_ID).putLong(id.getMostSignificantBits()).putLong(id.getLeastSignificantBits()).array();
    }

    private static String aleatoria(int bytes) {
        byte[] b = new byte[bytes];
        new SecureRandom().nextBytes(b);
        return BASE64.encodeToString(b);
    }
}
