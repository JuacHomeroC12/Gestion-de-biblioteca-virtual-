# Pruebas de reglas de negocio de los prototipos

Abren el `index.html` de un prototipo en un navegador simulado (jsdom) y comprueban RN-01 a RN-05,
HU-01 a HU-08, validacion de formatos, copia de seguridad, escape de HTML y persistencia.

```bash
cd pruebas-prototipo
npm install
npm test                                                   # prototipo de Juan David
node probar-reglas.js ../propuestas-prototipo/jhojan-melo/index.html   # prototipo de Melo
```

Requiere Node.js 18 o superior. Termina con codigo 1 si alguna comprobacion falla.
