import test from 'node:test';
import assert from 'node:assert/strict';
import { crearLector } from '../../main/resources/static/lector.js';

test('mientras el mismo QR sigue delante solo se comprueba una vez', () => {
  const lector = crearLector();
  assert.equal(lector.mirar('A', 0), 'comprobar');
  assert.equal(lector.mirar('A', 150), undefined);
  assert.equal(lector.mirar(undefined, 300), undefined); // una imagen borrosa no cuenta
  assert.equal(lector.mirar('A', 450), undefined);
});

test('si se va y alguien enseña el mismo QR, se vuelve a comprobar', () => {
  const lector = crearLector();
  lector.mirar('A', 0);
  assert.equal(lector.mirar(undefined, 1499), undefined);
  assert.equal(lector.mirar(undefined, 1500), 'borrar');
  assert.equal(lector.mirar(undefined, 1650), undefined);
  assert.equal(lector.mirar('A', 1800), 'comprobar');
});

test('otro QR se comprueba sin esperar', () => {
  const lector = crearLector();
  lector.mirar('A', 0);
  assert.equal(lector.mirar('B', 150), 'comprobar');
});

test('si el servidor tarda, el resultado no se borra nada más salir', () => {
  const lector = crearLector();
  lector.mirar('A', 0);
  lector.respondido(5000);
  assert.equal(lector.mirar(undefined, 5150), undefined);
  assert.equal(lector.mirar(undefined, 6500), 'borrar');
});

test('al cambiar de clave o de barco se comprueba otra vez', () => {
  const lector = crearLector();
  lector.mirar('A', 0);
  lector.olvidar();
  assert.equal(lector.mirar('A', 150), 'comprobar');
});
