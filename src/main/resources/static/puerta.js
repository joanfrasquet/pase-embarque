import { $, api, verDia, verHora } from './comun.js';

const TITULOS = { PASA: 'Pasa', YA_EMBARCADO: 'Ya ha entrado', OTRO_BARCO: 'Otro barco', NO_VALIDO: 'No vale' };
const video = $('video');
let ultimo = '';

$('clave').value = sessionStorage.getItem('clave') ?? '';

try {
  for (const s of await api('salidas')) {
    $('salida').add(new Option(`${verHora(s.sale)} ${s.destino}, ${verDia(s.sale).split(' de ')[0]}`, s.id));
  }
} catch (e) {
  $('error').textContent = e.message;
}

async function comprobar(codigo) {
  $('error').textContent = '';
  try {
    const r = await api('puerta', { codigo, salidaId: Number($('salida').value) }, { 'X-Clave-Puerta': $('clave').value });
    sessionStorage.setItem('clave', $('clave').value);
    mostrar(r);
  } catch (e) {
    $('error').textContent = e.message;
  }
}

function mostrar({ resultado, pasajero, matricula, embarcado, salida }) {
  const detalle = {
    PASA: matricula && `Coche ${matricula}`,
    YA_EMBARCADO: embarcado && `Entró a las ${verHora(embarcado)}`,
    OTRO_BARCO: salida && `El suyo es el de las ${verHora(salida.sale)} a ${salida.destino}`,
    NO_VALIDO: 'El código no es de ningún pase',
  }[resultado];
  const lineas = [['h1', TITULOS[resultado]], ['p', pasajero], ['p', detalle]].filter(([, texto]) => texto);
  $('resultado').replaceChildren(...lineas.map(([tag, textContent]) => Object.assign(document.createElement(tag), { textContent })));
  $('puerta').dataset.resultado = resultado;
  navigator.vibrate?.(resultado === 'PASA' ? 80 : [200, 80, 200]);
}

// Los lectores de mano USB escriben el código y pulsan Intro, así que usan este mismo formulario
$('form').addEventListener('submit', (evento) => {
  evento.preventDefault();
  const codigo = $('codigo').value.trim();
  if (codigo) comprobar(codigo);
  $('codigo').value = '';
  $('codigo').focus();
});

$('camara').addEventListener('click', async () => {
  if (!$('form').reportValidity()) return;
  try {
    video.srcObject = await navigator.mediaDevices.getUserMedia({ video: { facingMode: 'environment' } });
    video.hidden = false;
    $('camara').hidden = true;
    await video.play();
    leer();
  } catch {
    $('error').textContent = 'No puedo usar la cámara. Revisa el permiso o escribe el código.';
  }
});

const lienzo = document.createElement('canvas');
const dibujo = lienzo.getContext('2d', { willReadFrequently: true });

async function leer() {
  if (video.videoWidth) {
    lienzo.width = video.videoWidth;
    lienzo.height = video.videoHeight;
    dibujo.drawImage(video, 0, 0);
    const imagen = dibujo.getImageData(0, 0, lienzo.width, lienzo.height);
    const codigo = jsQR(imagen.data, imagen.width, imagen.height)?.data;
    // Mientras el mismo QR siga delante de la cámara no se vuelve a comprobar
    if (codigo && codigo !== ultimo) {
      ultimo = codigo;
      await comprobar(codigo);
    }
  }
  setTimeout(leer, 150);
}
