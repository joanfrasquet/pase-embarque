const OLVIDO = 1500; // ms sin ver el QR para dar por hecho que esa persona ya se ha ido

/** Decide qué hacer con cada imagen de la cámara: comprobar el código, borrar el resultado o nada. */
export function crearLector() {
  let ultimo = '';
  let visto = 0;
  return {
    mirar(codigo, ahora) {
      if (codigo) {
        visto = ahora;
        if (codigo === ultimo) return;
        ultimo = codigo;
        return 'comprobar';
      }
      if (ultimo && ahora - visto >= OLVIDO) {
        ultimo = '';
        return 'borrar';
      }
    },
    /** Si el servidor tarda, el resultado también tiene que verse un rato. */
    respondido(ahora) {
      visto = ahora;
    },
    olvidar() {
      ultimo = '';
    },
  };
}
