import { $, api, verDia, verHora } from './comun.js';
import { pintarMapa } from './mapa.js';

// El código va detrás de # para que no viaje al servidor con la dirección de la página
const codigo = encodeURIComponent(location.hash.slice(1));

try {
  if (!codigo) throw new Error('Falta el código del pase.');
  const pase = await api('pases/' + codigo);
  document.body.classList.add(pase.salida.codigo);
  $('hora').textContent = verHora(pase.salida.sale);
  $('destino').textContent = pase.salida.destino;
  $('dia').textContent = verDia(pase.salida.sale);
  $('pasajero').textContent = pase.pasajero;
  $('matricula').textContent = pase.matricula;
  $('coche').hidden = !pase.matricula;
  $('usado').hidden = !pase.embarcado;
  $('qr').src = `api/pases/${codigo}/qr.svg`;
  pintarMapa($('mapa'), pase.salida);
  $('pase').hidden = false;
} catch (e) {
  $('error').textContent = e.message;
}
