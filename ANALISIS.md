# Experimentos y pruebas de robustez

Ejecutados el 3 de diciembre de 2026 en un emulador Pixel 9 Pro, contra `https://swapi.dev/api/`. El modo avión se activó con `adb shell cmd connectivity airplane-mode enable`.

## E1 — Sin internet desde el inicio

- **(a) Esperaba:** `ErrorView` con mensaje de conexión y que "Reintentar" cargara la lista al volver la red.
- **(b) Pasó:** igual a lo esperado. Logcat mostró `Fallo de red: UnknownHostException`. Tras desactivar el modo avión y pulsar "Reintentar", la lista cargó.
- **(c) Bug:** no hubo.

| Sin conexión | Después de "Reintentar" |
|---|---|
| ![E1 error](screenshots/e1a_sin_internet.png) | ![E1 reintento](screenshots/e1b_reintentar.png) |

## E2 — Se cae la red al paginar

- **(a) Esperaba:** conservar la lista y ver el error junto al botón.
- **(b) Pasó:** los 10 personajes siguieron en pantalla y apareció el mensaje de `errorPaginacion`. Al volver la red, "Cargar más" trajo la página 2.
- **(c) Bug:** no hubo.

| Error al paginar | Reintento con red |
|---|---|
| ![E2 error](screenshots/e2a_error_paginacion.png) | ![E2 reintento](screenshots/e2b_reintento_paginacion.png) |

## E3 — Búsqueda sin resultados

- **(a) Esperaba:** estado vacío con la consulta.
- **(b) Pasó:** "Ningún registro del Holocrón coincide con «xyz»", sin cierres ni pantalla en blanco.
- **(c) Bug:** no hubo.

![E3](screenshots/e3_busqueda_xyz.png)

## E4 — Recurso inexistente

- **(a) Esperaba:** mensaje de "no encontrado".
- **(b) Pasó:** con un botón temporal en Home hacia `detalle/17` apareció "No encontramos ese registro en el Holocrón." y Logcat registró `HttpException`. El botón se retiró después de la prueba.
- **(c) Bug:** no hubo.

![E4](screenshots/e4_detalle_17_404.png)

## E5 — Rotación durante la carga

- **(a) Esperaba:** conservar el estado y no duplicar la petición.
- **(b) Pasó:** la red respondía en unos 300 ms, muy rápido para rotar a mano, y limitar la velocidad del emulador (`network speed gsm`) no cambió los tiempos. Por eso añadí **temporalmente** un `delay(8000)` y un log de inicio en `obtenerDetalle`. Roté con el indicador en pantalla: siguió cargando y terminó en éxito. Logcat mostró un solo inicio y un solo final:

```
12-03 08:58:43.295 D Holocron: Inicio detalle 1
12-03 08:58:51.538 D Holocron: Detalle 1 en 8243 ms
```

- **(c) Bug:** no hubo; `cargar(id)` ignora el id que ya está cargando. El retraso y el log se eliminaron.

| Cargando (vertical) | Cargando (rotado) | Éxito |
|---|---|---|
| ![E5 a](screenshots/e5a_cargando.png) | ![E5 b](screenshots/e5b_rotado_cargando.png) | ![E5 c](screenshots/e5c_rotado_exito.png) |

## E6 — Secuencial contra paralelo

Detalle de Luke Skywalker (id 1), reiniciando la app antes de cada intento. El tiempo incluye la petición del personaje.

| Intento | Secuencial (ms) | Paralelo (ms) |
|---|---|---|
| 1 | 480 | 251 |
| 2 | 489 | 278 |
| 3 | 506 | 181 |
| **Promedio** | **492** | **237** |

Registro de Logcat:

```
09:00:14.741 D Holocron: SECUENCIAL detalle 1 en 480 ms
09:00:31.808 D Holocron: SECUENCIAL detalle 1 en 489 ms
09:00:48.268 D Holocron: SECUENCIAL detalle 1 en 506 ms
08:59:17.367 D Holocron: Detalle 1 en 251 ms
08:59:33.682 D Holocron: Detalle 1 en 278 ms
08:59:53.102 D Holocron: Detalle 1 en 181 ms
```

![Detalle de Luke](screenshots/06_detalle_luke.png)

**Comparación con la estimación.** Estimé 1800 ms en secuencia y 600 ms en paralelo suponiendo 300 ms por petición. Lo medido fue mucho menor (492 y 237 ms) y la mejora fue de unas 2,1 veces, no de 3. Explicaciones probables:

- Las peticiones tardaron menos de 300 ms.
- La primera petición (el personaje) paga abrir la conexión y va sola en ambas versiones; las siguientes pueden reutilizar conexiones.
- En paralelo se espera a la más lenta, y varias peticiones simultáneas pueden necesitar abrir conexiones nuevas.
- La red varía entre intentos.

La versión secuencial se eliminó del código.

## Otros hallazgos

- La búsqueda muestra solo la primera página de resultados (máximo 10): el taller pide `hayMas = false` al buscar. Con `sky` (3 resultados) no se nota; con consultas amplias sí.
- Los droides llegan con `gender: "n/a"`; el mapper lo trata como dato ausente y la UI muestra "Desconocido".
