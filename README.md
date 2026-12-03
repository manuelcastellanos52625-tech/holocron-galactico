# Holocrón Galáctico

App Android en Kotlin + Jetpack Compose + MVVM que consume [SWAPI](https://swapi.dev/api/): lista de personajes con búsqueda y paginación, detalle con planeta y películas, y lista de películas. Sin persistencia local.

**API usada:** `https://swapi.dev/api/`

## Pantallas

| Home | Personajes | Detalle | Películas |
|---|---|---|---|
| ![Home](screenshots/01_home.png) | ![Personajes](screenshots/02_personajes.png) | ![Detalle](screenshots/06_detalle_luke.png) | ![Películas](screenshots/09_peliculas.png) |

| Cargar más | Buscar "sky" | Búsqueda vacía | Peso desconocido | Peso con miles |
|---|---|---|---|---|
| ![Cargar más](screenshots/03_cargar_mas.png) | ![sky](screenshots/04_buscar_sky.png) | ![xyz](screenshots/05_busqueda_vacia_xyz.png) | ![Tarkin](screenshots/07_detalle_tarkin.png) | ![Jabba](screenshots/08_detalle_jabba.png) |

## Cómo ejecutar

Abrir la carpeta en Android Studio y ejecutar el módulo `app` (minSdk 26). Desde la terminal:

```
./gradlew testDebugUnitTest assembleDebug
```

## Arquitectura

UI (Compose + ViewModel + `StateFlow`) → `StarWarsRepository` → Retrofit y mappers. Las dependencias se crean en `AppContainer`. La investigación está en [INVESTIGACION.md](INVESTIGACION.md) y las pruebas en [ANALISIS.md](ANALISIS.md).

## Contrato de la API

Datos observados contra la API en vivo el 3 de diciembre de 2026.

### 1. Campos de `people`

| Campo | Tipo en el JSON (ejemplos) | Modelo de dominio |
|---|---|---|
| `name` | String (`"Luke Skywalker"`) | `nombre: String` |
| `height` | String (`"172"`) | `alturaCm: Int?` |
| `mass` | String (`"77"`, `"unknown"`, `"1,358"`) | `masaKg: Double?` |
| `birth_year` | String (`"19BBY"`, `"unknown"`) | `anioNacimiento: String` (vacío = desconocido) |
| `gender` | String (`"male"`, `"female"`, `"hermaphrodite"`) | `genero: String` (vacío = desconocido) |
| `homeworld` | String URL (`".../planets/1/"`) | `planetaNatal: String` (nombre) |
| `films` | Lista de URL | `peliculas: List<String>` (títulos) |
| `url` | String URL (`".../people/1/"`) | `id: Int` |

### 2. Paginación

`people/?page=1` trae `count: 82` y `next` apuntando a la página 2. `people/?page=9` devuelve `"next": null` y `"previous": ".../people/?page=8"`: es la última página. La app usa `hayMas = next != null` y oculta "Cargar más". `people/?page=99` responde **404**.

### 3. Ids

`people/17/` responde **HTTP 404** con `{"detail":"Not found."}`, aunque `people/16/` (Jabba) sí existe. Los ids no son consecutivos: el id se extrae del campo `url` y nunca se usa la posición en la lista.

![people/17](screenshots/api_people17_404.png)

La búsqueda sin resultados devuelve una lista vacía, no un error:

![search=xyz](screenshots/api_search_xyz.png)

### 4. Orden de las películas

`films/` las entrega con `episode_id` 4, 5, 6, 1, 2, 3. El Repository las ordena y la app las muestra 1, 2, 3, 4, 5, 6.

## Video

[Recorrido de la app](video/video_holocron.mp4): Home, personajes, búsqueda, "Cargar más", detalle, películas, modo avión y "Reintentar".
