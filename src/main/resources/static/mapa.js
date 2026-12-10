// Mismas coordenadas que costa.svg. `caja` es el trozo de mar que se enseña en cada ruta.
const RUTAS = {
  EIV: { caja: '190 305 430 190', linea: 'M215 418C330 452 480 452 522 436S540 410 543 399', fin: [543, 399], letrero: [556, 408] },
  FMT: { caja: '190 305 430 190', linea: 'M215 418C330 452 480 450 538 452', fin: [538, 452], letrero: [556, 494] },
  PMI: { caja: '120 130 860 350', linea: 'M215 418C400 330 700 300 800 250S832 210 838 192', fin: [838, 192], letrero: [862, 190] },
};

/** Dibuja la ruta desde Dénia hasta el destino de la salida. */
export function pintarMapa(svg, { codigo, destino }) {
  if (!RUTAS[codigo]) return svg.replaceChildren();
  const { caja, linea, fin, letrero } = RUTAS[codigo];
  const u = caja.split(' ')[2] / 430; // para que letras y trazos midan lo mismo en todas las rutas
  svg.setAttribute('viewBox', caja);
  svg.innerHTML = `
    <use href="costa.svg#costa"/>
    <path class="ruta" d="${linea}" pathLength="1" stroke-width="${2.6 * u}"/>
    <circle cx="215" cy="418" r="${4.5 * u}"/>
    <circle cx="${fin[0]}" cy="${fin[1]}" r="${4.5 * u}"/>
    <g font-size="${15 * u}">
      <text x="${215 - 22 * u}" y="${418 - 14 * u}">Dénia</text>
      <text x="${letrero[0]}" y="${letrero[1]}"></text>
    </g>`;
  svg.querySelector('text:last-child').textContent = destino;
}
