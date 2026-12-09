import { $, api, verDia, verHora } from './comun.js';
import { pintarMapa } from './mapa.js';

const form = $('form');

function elegir(salida) {
  document.body.className = salida.codigo;
  pintarMapa($('mapa'), salida);
}

try {
  const salidas = await api('salidas');
  let anterior;
  for (const [i, s] of salidas.entries()) {
    if (verDia(s.sale) !== anterior) {
      const titulo = document.createElement('h2');
      titulo.textContent = anterior = verDia(s.sale);
      $('salidas').append(titulo);
    }
    const opcion = document.createElement('label');
    opcion.className = 'salida ' + s.codigo;
    const radio = Object.assign(document.createElement('input'), {
      type: 'radio', name: 'salidaId', value: s.id, required: true, checked: i === 0,
    });
    const hora = document.createElement('span');
    hora.textContent = verHora(s.sale);
    const destino = document.createElement('strong');
    destino.textContent = s.destino;
    radio.addEventListener('change', () => elegir(s));
    opcion.append(radio, hora, destino);
    $('salidas').append(opcion);
  }
  if (salidas.length) elegir(salidas[0]);
} catch (e) {
  $('error').textContent = e.message;
}

form.addEventListener('submit', async (evento) => {
  evento.preventDefault();
  $('error').textContent = '';
  try {
    const { salidaId, pasajero, matricula } = Object.fromEntries(new FormData(form));
    const { codigo } = await api('pases', { salidaId: Number(salidaId), pasajero, matricula });
    location.href = 'pase.html#' + codigo;
  } catch (e) {
    $('error').textContent = e.message;
  }
});
