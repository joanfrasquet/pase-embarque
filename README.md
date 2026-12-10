# Pase de embarque

Sacas un pase con QR para un barco y en la puerta lo leen con la cámara.

![Pase para el barco de las 08:30 a Eivissa](capturas/pase.png)

Cada destino tiene un color y en el mapa sale la ruta desde Dénia. En la puerta, la pantalla entera cambia según el resultado, para no tener que pararse a leer:

![Los tres resultados de la puerta: pasa, ya ha entrado y otro barco](capturas/puerta.png)

## Arrancarlo

Hace falta Java 21 o más nuevo.

```
./mvnw spring-boot:run
```

- `http://localhost:8080` para sacar un pase.
- `http://localhost:8080/puerta.html` para controlar la puerta. La clave sale en la consola al arrancar.

Los horarios son inventados, la ruta es orientativa y los datos se borran al parar la aplicación.

## Cómo funciona

**El QR no se puede falsificar.** Lleva el número del pase y una firma HMAC-SHA256. Si alguien cambia el número, la firma deja de cuadrar. Está en `Claves.java`.

**Un pase entra una sola vez.** No se mira primero si está usado y se apunta después, porque dos puertas podrían colarse entre los dos pasos. Se hace en una sola orden y decide la base de datos:

```sql
update pase set embarcado = ? where id = ? and embarcado is null
```

Hay una prueba con veinte puertas leyendo el mismo QR a la vez.

**Equivocarse de barco no gasta el pase.** La puerta avisa y dice cuál es el suyo.

La puerta también funciona con un lector USB, que escribe el código como si fuera un teclado.

## Configuración

| Variable | Para qué sirve | Si falta |
|---|---|---|
| `EMBARQUE_CLAVE_FIRMA` | Firmar los QR | Se genera una al arrancar |
| `EMBARQUE_CLAVE_PUERTA` | Entrar en la puerta | Se genera y sale en la consola |

## Lo que le falta

- La base de datos es H2 en memoria. Para usarlo de verdad haría falta PostgreSQL o similar.
- En la puerta solo se pueden elegir barcos que aún no han salido, así que no contempla retrasos.
- La cámara solo funciona en `localhost` o con HTTPS. Es una norma de los navegadores.

## De dónde sale el mapa

La costa de `costa.svg` está hecha con los datos de [Natural Earth](https://www.naturalearthdata.com/), que son de dominio público.

## Pruebas

```
./mvnw test
node --test src/test/js/lector.test.mjs
```
