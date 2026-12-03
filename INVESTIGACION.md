# Investigación dirigida — Holocrón Galáctico

## Tema 1 — Arquitectura recomendada por Google

**1. Capas.** Según lo que recomienda Google, una aplicación puede organizarse como mínimo en dos capas. La primera es la **capa de UI**, que es la parte que muestra la información y responde a las acciones del usuario. En mi proyecto esta parte está formada por los Composables y los ViewModels. La segunda es la **capa de datos**, donde se encuentra la lógica para consultar y organizar la información. Para comunicar esos datos con el resto utilizo repositorios.

También existe una **capa de dominio**, pero es opcional. Se puede usar cuando hay lógica más compleja o que se comparte entre varios ViewModels. En este proyecto no la agregué porque por ahora no hace falta.

**2. Fuente única de verdad.** La idea es que cada dato tenga un solo lugar encargado de modificarlo. Los demás componentes pueden consultar ese dato, pero no deberían crear otras versiones que puedan quedar diferentes. En mi aplicación, la capa de datos se encarga de manejar la información y es la única que se comunica con SWAPI. Por otro lado, cada ViewModel controla el estado de su pantalla. De esta forma evito tener datos repetidos o que se contradigan.

**3. Cómo organicé las clases.**

```text
UI      HomeScreen, PersonajesScreen, DetalleScreen, PeliculasScreen, HolocronNavHost
        PersonajesViewModel, DetalleViewModel, PeliculasViewModel (+ sus UiState)
              │ (la dependencia solo va hacia abajo)
DATOS   StarWarsRepository
        StarWarsApiService, RetrofitClient, DTOs  |  Mappers  |  Modelos
              │
        swapi.dev
```

`AppContainer` también participa en la organización: se encarga de crear el repositorio y entregárselo a la UI.

**Fuentes**
- https://developer.android.com/topic/architecture
- https://developer.android.com/topic/architecture/data-layer

## Tema 2 — MVVM y flujo de datos unidireccional

**1. Cómo funciona MVVM en Compose.** En mi proyecto, el **Model** corresponde a los datos y a la forma de conseguirlos. La **View** está formada por las funciones `@Composable`, que muestran la información y reciben los eventos del usuario. Compose actualiza la pantalla cuando cambia el estado; a esto se le llama recomposición.

El **ViewModel** se encarga de guardar el estado de la pantalla y de atender acciones como `cargarMas()` o `buscar()`.

**2. Por qué uso `StateFlow` y no expongo `MutableStateFlow`.** En `PersonajesViewModel` tengo `_uiState` como una variable privada y expongo `uiState` para que la pantalla solamente pueda leerlo. Lo hago así porque no quiero que la UI pueda cambiar el estado por su cuenta. Si pudiera hacerlo, por ejemplo, podría marcar la pantalla como `Success` sin que los datos se hayan cargado o modificar el resultado de una petición.

Con este flujo, el ViewModel modifica el estado y la UI lo recibe. Es decir, los datos bajan hacia la pantalla y los eventos del usuario llegan al ViewModel.

**3. Qué pasa al rotar el dispositivo.** Cuando giro el celular, Android vuelve a crear la Activity y también se crea otra vez la composición de la pantalla.

El ViewModel, en cambio, se mantiene durante los cambios de configuración porque está asociado al `ViewModelStore` del destino de navegación. Así, la pantalla que se vuelve a crear puede recibir la misma instancia del ViewModel y recuperar el estado que ya tenía.

**Fuentes**
- https://developer.android.com/topic/architecture/ui-layer
- https://developer.android.com/topic/libraries/architecture/viewmodel

## Tema 3 — Repository, DTO y Mapper

**1. Para qué sirve el Repository.** El Repository funciona como el punto de acceso a los datos de la aplicación. La ventaja es que la pantalla y el ViewModel no tienen que saber exactamente de dónde viene la información ni cómo se obtiene.

Por ejemplo, mi función `obtenerDetalle` realiza varias peticiones y le entrega al ViewModel un `Result<DetallePersonaje>`. Si más adelante cambio SWAPI por otra API que maneje un JSON diferente, tendría que modificar las clases relacionadas con la conexión, los DTOs y los mappers. En principio, las pantallas y los ViewModels no tendrían que cambiar porque siguen trabajando con los modelos que usa la aplicación.

**2. Diferencia entre DTO y modelo.** El DTO representa la información como llega desde la API. En `PersonajeDto`, el campo `mass` es de tipo `String`, porque SWAPI puede enviar valores como `"77"`, `"unknown"` o `"1,358"`.

En cambio, el modelo de la aplicación guarda la información en un formato más fácil de utilizar. En `DetallePersonaje`, `masaKg` es un `Double?`. El mapper se encarga de convertir los valores: `"77"` pasa a `77.0`, `"1,358"` se convierte en `1358.0` después de quitar la coma y `"unknown"` queda como `null`.

**3. Dónde hago la limpieza de los datos.** La hago en la capa de datos, específicamente en `StarWarsMappers.kt`. No sería buena idea hacerla directamente en un Composable, porque tendría que repetir esa lógica en cada pantalla que necesite el dato.

Por eso, la capa de datos se encarga de convertir los valores y la UI decide cómo mostrarlos.

**Fuentes**
- https://developer.android.com/topic/architecture/data-layer
- https://square.github.io/retrofit/

## Tema 4 — Modelado de estados de UI

**1. Por qué utilizo `sealed interface`.** La uso para tener definidos los estados que puede mostrar una pantalla. Como esos estados están agrupados en un tipo cerrado, el compilador puede ayudarme a comprobar que estoy teniendo en cuenta todos los casos cuando utilizo un `when`.

Además, cada estado puede guardar la información que necesita. Me parece más ordenado que manejar varias variables separadas, como `isLoading`, `hasError` y una lista, porque tendría que asegurarme manualmente de que todas estén coordinadas.

**2. Estados de la lista de personajes.**

1. `Loading`: se muestra mientras se realiza la primera carga o una búsqueda.
2. `Success` con más páginas (`hayMas = true`).
3. `Success` mientras se carga otra página (`cargandoMas = true`).
4. `Success` con un error al paginar (`errorPaginacion`): se conserva la lista.
5. `Success` sin más páginas (`hayMas = false`): significa que ya se llegó a la última página o que la búsqueda terminó.
6. `Empty(consulta)`: la búsqueda no encontró personajes.
7. `Error(mensaje)`: ocurrió un error y no hay información para mostrar.

**3. Qué es un estado imposible.** Es una combinación de valores que no debería ocurrir, pero que podría aparecer si el estado se maneja con variables independientes. Por ejemplo, una pantalla podría quedar marcada como cargando y con error al mismo tiempo, o indicar que la lista está vacía aunque tenga datos.

Si utilizara tres valores booleanos, tendría ocho combinaciones posibles y algunas no tendrían sentido. Al utilizar una `sealed interface`, la pantalla solo puede estar en uno de los estados definidos.

**Fuentes**
- https://developer.android.com/topic/architecture/ui-layer
- https://kotlinlang.org/docs/sealed-classes.html

## Tema 5 — Coroutines

**1. Concurrencia estructurada.** Significa que las coroutines se ejecutan dentro de un alcance que se encarga de ellas.

En mi proyecto utilizo `viewModelScope`, que cancela las tareas cuando se destruye el ViewModel. También uso `coroutineScope { }` en `obtenerDetalle`. Ese bloque espera a que terminen las tareas que se lanzaron con `async`. Si una de ellas falla, las demás se cancelan.

**2. Diferencia entre `launch` y `async`.** `launch` se utiliza cuando necesito iniciar una tarea, pero no necesito que me devuelva un resultado. Retorna un `Job` y lo utilizo en los ViewModels.

`async` devuelve un `Deferred<T>`, que permite obtener el resultado de la tarea. Lo utilizo en el Repository cuando necesito hacer varias peticiones al mismo tiempo.

**3. Tiempo estimado para Luke.**

- **En secuencia:** las cinco peticiones adicionales tardarían 5 × 300 = **1500 ms**. Sumando los 300 ms del personaje, serían **1800 ms**.
- **En paralelo:** las cinco peticiones adicionales tardarían lo que demore la más lenta: **300 ms**. Sumando la consulta del personaje, serían unos **600 ms**.

Primero se consulta el personaje porque de ahí se obtienen las URLs del planeta y de las películas.

**4. Para qué sirve `CancellationException`.** Es la excepción que indica que una coroutine fue cancelada. Si utilizo un `catch (e: Exception)` y no tengo cuidado, puedo capturar también esa excepción y evitar que la cancelación siga su curso. Esto podría provocar que la aplicación muestre un error aunque el usuario simplemente haya salido de la pantalla.

Por esa razón, en `safeCall` vuelvo a lanzar la `CancellationException`.

**Fuentes**
- https://developer.android.com/kotlin/coroutines
- https://developer.android.com/kotlin/coroutines/coroutines-best-practices
- https://kotlinlang.org/docs/composing-suspending-functions.html

## Tema 6 — Manejo de errores en red

**1. Diferencia entre `IOException` y `HttpException`.** `IOException` ocurre cuando falla la comunicación. Puede pasar porque no hay internet, porque no se puede encontrar el servidor (`UnknownHostException`) o porque se acaba el tiempo de espera (`SocketTimeoutException`). En estos casos no se obtiene una respuesta válida.

`HttpException` es diferente porque significa que el servidor sí respondió, pero devolvió un código que indica un error. Por ejemplo, si se intenta consultar `people/17/` y el servidor responde con un 404, se genera una `HttpException`. Si el problema es que no hay conexión a internet, normalmente se produce una `IOException`.

**2. Ventaja de utilizar `Result<T>`.** Con `Result<T>` puedo manejar tanto los resultados correctos como los errores sin tener que repetir el mismo `try/catch` en todos los ViewModels. En mi caso, esa parte está centralizada en `safeCall`, y desde el ViewModel puedo utilizar `fold` para decidir qué hacer si la operación salió bien o si falló.

**3. Mensajes que se muestran según el error.**

| Caso | Mensaje |
|---|---|
| Sin internet | "Sin conexión. Revisa tu internet e inténtalo de nuevo." |
| No encontrado (404) | "No encontramos ese registro en el Holocrón." |
| Error del servidor (5xx) | "El servidor tuvo un problema (código). Inténtalo en un momento." |

Estos mensajes están definidos en `ui/MensajesError.kt`. Los dejo en la capa de UI porque son textos que verá el usuario. La capa de datos se encarga de entregar la excepción y la interfaz decide cómo comunicar el problema.

**Fuentes**
- https://developer.android.com/topic/architecture/data-layer
- https://square.github.io/retrofit/
- https://developer.android.com/kotlin/coroutines/coroutines-best-practices
