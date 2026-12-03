# Investigación dirigida — Holocrón Galáctico

## Tema 1 — Arquitectura recomendada por Google

**1. Capas.** Google recomienda como mínimo dos. La **capa de UI** muestra los datos en pantalla y reacciona a lo que hace el usuario: en mi app son los Composables y los ViewModels. La **capa de datos** contiene las reglas para obtener y transformar la información y la expone al resto de la app mediante repositorios. Hay una **capa de dominio** opcional, para lógica compleja o reutilizada entre varios ViewModels; no la usé porque aquí no la necesito.

**2. Fuente única de verdad.** Cada dato tiene un solo dueño que puede modificarlo; los demás solo lo leen. La capa de datos es la dueña de los datos de la app: nadie más habla con SWAPI. El estado de cada pantalla, a su vez, solo lo modifica su ViewModel. Así no hay dos copias que se contradigan.

**3. Mis clases.**

```
UI      HomeScreen, PersonajesScreen, DetalleScreen, PeliculasScreen, HolocronNavHost
        PersonajesViewModel, DetalleViewModel, PeliculasViewModel (+ sus UiState)
              │ (la dependencia solo va hacia abajo)
DATOS   StarWarsRepository
        StarWarsApiService, RetrofitClient, DTOs  |  Mappers  |  Modelos
              │
        swapi.dev
```

`AppContainer` es transversal: crea el repositorio y lo entrega a la UI.

**Fuentes**
- https://developer.android.com/topic/architecture
- https://developer.android.com/topic/architecture/data-layer

## Tema 2 — MVVM y flujo de datos unidireccional

**1. En Compose.** El **Model** son los datos y cómo se consiguen (`StarWarsRepository` y los modelos como `Personaje`). La **View** son funciones `@Composable` que dibujan un estado y avisan de eventos; no hay XML ni `findViewById`: cuando el estado cambia, Compose vuelve a ejecutar la función (recomposición). El **ViewModel** guarda el estado de la pantalla y convierte eventos (`cargarMas()`, `buscar()`) en llamadas al Model.

**2. `StateFlow` y no `MutableStateFlow`.** En `PersonajesViewModel` el flujo mutable `_uiState` es privado y publico `uiState` de solo lectura. Si la pantalla pudiera escribirlo, habría varios sitios modificando lo mismo: podría poner `Success` sin haber cargado nada, pisar el resultado de una petición o saltarse reglas como "no pedir dos páginas a la vez". Los errores serían difíciles de rastrear. Con UDF el estado baja y los eventos suben.

**3. Rotación.** Al rotar, Android destruye y vuelve a crear la Activity, y con ella la composición: lo guardado solo con `remember` se pierde. El ViewModel se guarda en un `ViewModelStore` asociado al destino de navegación, que sobrevive a ese cambio de configuración. La nueva pantalla recibe la misma instancia y lee el estado que ya existía. Solo se destruye cuando el destino sale definitivamente de la pila.

**Fuentes**
- https://developer.android.com/topic/architecture/ui-layer
- https://developer.android.com/topic/libraries/architecture/viewmodel

## Tema 3 — Repository, DTO y Mapper

**1. Qué resuelve el Repository.** Es la única puerta a los datos. Esconde de dónde vienen y cómo se combinan: mi `obtenerDetalle` hace varias peticiones y el ViewModel solo ve un `Result<DetallePersonaje>`. Si mañana cambio SWAPI por una API con otro JSON, cambian `RetrofitClient`, el `ApiService`, los DTOs y los mappers. Los ViewModels y las pantallas no se tocan, porque dependen de mis modelos de dominio.

**2. DTO contra modelo.** El DTO copia el JSON tal cual llega: en `PersonajeDto`, `mass` es `String` porque la API manda `"77"`, `"unknown"` o `"1,358"`. El modelo de dominio expresa lo que la app necesita: `DetallePersonaje.masaKg` es `Double?`. El mapper hace el paso: `"77"` → `77.0`, `"1,358"` → quita la coma → `1358.0`, `"unknown"` → `null`.

**3. Dónde limpiar.** En la capa de datos, en `StarWarsMappers.kt`. Si lo hiciera en el Composable, cada pantalla repetiría la limpieza, se ejecutaría en cada recomposición, costaría probarla y la UI dependería de las rarezas de una API concreta. La UI solo decide cómo **presentar** la ausencia: `null` se muestra como "Desconocido". Son dos responsabilidades distintas: la de datos decide *qué* falta y la de UI decide *cómo decirlo*.

**Fuentes**
- https://developer.android.com/topic/architecture/data-layer
- https://square.github.io/retrofit/

## Tema 4 — Modelado de estados de UI

**1. Por qué `sealed interface`.** Reúne en un tipo cerrado todo lo que la pantalla puede mostrar. El compilador conoce todos los casos, así que un `when` me obliga a cubrirlos, y cada estado lleva solo sus datos (`Error` tiene mensaje, `Success` tiene lista). Con `isLoading`, `hasError` y una lista suelta tendría que mantener a mano la coherencia entre variables.

**2. Estados de la lista de personajes.**
1. `Loading`: primera carga o búsqueda.
2. `Success` con más páginas (`hayMas = true`): botón "Cargar más".
3. `Success` cargando la siguiente página (`cargandoMas = true`): lista más indicador pequeño.
4. `Success` con fallo al paginar (`errorPaginacion`): se conserva la lista.
5. `Success` sin más páginas (`hayMas = false`): última página o resultado de búsqueda.
6. `Empty(consulta)`: la búsqueda no encontró nada.
7. `Error(mensaje)`: no hay nada que mostrar; botón "Reintentar".

**3. Estado imposible.** Es una combinación que no tiene sentido pero que el código permite, como "cargando y con error a la vez" o "lista vacía y con datos". Con tres booleanos hay ocho combinaciones y varias son absurdas. Con la `sealed interface` la pantalla está en **un solo** estado a la vez, así que esas combinaciones no se pueden construir. La paginación vive dentro de `Success` porque solo tiene sentido cuando ya hay lista.

**Fuentes**
- https://developer.android.com/topic/architecture/ui-layer
- https://kotlinlang.org/docs/sealed-classes.html

## Tema 5 — Coroutines

**1. Concurrencia estructurada.** Toda coroutine nace dentro de un alcance que responde por ella: el padre espera a sus hijas y cancelarlo las cancela. `viewModelScope` cancela todo cuando el ViewModel se destruye. `coroutineScope { }` en `obtenerDetalle` no retorna hasta que terminan sus `async`, y si una falla cancela las demás.

**2. `launch` y `async`.** `launch` devuelve un `Job` y sirve para lanzar una tarea sin esperar un valor: la uso en los ViewModels. `async` devuelve un `Deferred<T>` y sirve cuando necesito el resultado: la uso en el Repository para pedir planeta y películas a la vez.

**3. Estimación para Luke** (planeta + 4 películas, ~300 ms cada una, después del personaje):
- En secuencia: 5 × 300 = **1500 ms** (1800 ms contando el personaje).
- En paralelo: ≈ la más lenta = **300 ms** (600 ms con el personaje).

El personaje va primero porque sin él no conozco las URLs; las otras cinco no dependen entre sí.

**4. `CancellationException`.** Es la señal con la que se cancela una coroutine. Si un `catch (e: Exception)` se la traga, la coroutine sigue como si nada y además podría mostrar un error cuando el usuario solo salió de la pantalla. Por eso `safeCall` la relanza.

**Fuentes**
- https://developer.android.com/kotlin/coroutines
- https://developer.android.com/kotlin/coroutines/coroutines-best-practices
- https://kotlinlang.org/docs/composing-suspending-functions.html

## Tema 6 — Manejo de errores en red

**1. `IOException` y `HttpException`.** `IOException` significa que la comunicación falló: no hay internet, no se resuelve el nombre (`UnknownHostException`) o se agotó el tiempo (`SocketTimeoutException`). No llegó una respuesta utilizable. `HttpException` significa que el servidor **sí respondió**, pero con un código que no es de éxito. Pedir `people/17/` produce `HttpException` con 404. Sin internet ocurre una `IOException`.

**2. Ventaja de `Result<T>`.** El fallo queda escrito en el tipo de retorno: el ViewModel tiene que decidir qué hacer en éxito y en error (uso `fold`). El `try/catch` está en un solo lugar (`safeCall`), no repetido en cada ViewModel, y una excepción olvidada no cierra la app.

**3. Mensajes propuestos.**

| Caso | Mensaje |
|---|---|
| Sin internet | "Sin conexión. Revisa tu internet e inténtalo de nuevo." |
| No encontrado (404) | "No encontramos ese registro en el Holocrón." |
| Error del servidor (5xx) | "El servidor tuvo un problema (código). Inténtalo en un momento." |

Están implementados en `ui/MensajesError.kt`. Viven en la capa de UI porque son texto para personas; la capa de datos solo entrega la excepción.

**Fuentes**
- https://developer.android.com/topic/architecture/data-layer
- https://square.github.io/retrofit/
- https://developer.android.com/kotlin/coroutines/coroutines-best-practices
