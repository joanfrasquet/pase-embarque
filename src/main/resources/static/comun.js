const hora = new Intl.DateTimeFormat('es', { hour: '2-digit', minute: '2-digit' });
const dia = new Intl.DateTimeFormat('es', { weekday: 'long', day: 'numeric', month: 'long' });

export const verHora = (fecha) => hora.format(new Date(fecha));
export const verDia = (fecha) => dia.format(new Date(fecha));
export const $ = (id) => document.getElementById(id);

const SIN_CONEXION = 'No se ha podido conectar. Vuelve a intentarlo.';

export async function api(ruta, cuerpo, cabeceras = {}) {
  const respuesta = await fetch('api/' + ruta, cuerpo && {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...cabeceras },
    body: JSON.stringify(cuerpo),
  }).catch(() => { throw new Error(SIN_CONEXION); });
  const datos = await respuesta.json().catch(() => ({}));
  if (respuesta.status === 400) throw new Error('Revisa los datos.');
  if (!respuesta.ok) throw new Error(datos.detail ?? SIN_CONEXION);
  return datos;
}
