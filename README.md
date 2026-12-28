# Clima — Weather App

Aplicación Android desarrollada en Kotlin y Jetpack Compose para buscar ubicaciones mediante WeatherAPI y consultar el clima actual junto con el pronóstico de hoy y los dos días siguientes.

Incluye búsqueda en tiempo real, cancelación de peticiones, caché offline con Room, manejo de errores, reintentos y una interfaz adaptable a cambios de orientación.

## Capturas

### Splash, búsqueda y detalle

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/splash.png" alt="Splash de Weather App" width="240"></td>
    <td align="center"><img src="docs/screenshots/search.png" alt="Búsqueda de ubicaciones" width="240"></td>
    <td align="center"><img src="docs/screenshots/detail-portrait.png" alt="Pronóstico en orientación vertical" width="240"></td>
  </tr>
  <tr>
    <td align="center">Splash</td>
    <td align="center">Búsqueda de ubicaciones</td>
    <td align="center">Detalle en portrait</td>
  </tr>
</table>

### Detalle en landscape

<img src="docs/screenshots/detail-landscape.png" alt="Pronóstico en orientación horizontal" width="700">

## Tecnologías

- Kotlin y Jetpack Compose Material 3.
- MVVM y flujo unidireccional de datos con `StateFlow`.
- Hilt para inyección de dependencias.
- Retrofit, OkHttp y kotlinx.serialization.
- Room para ubicaciones recientes y pronósticos offline.
- Corrutinas y Flow.
- Navigation 3.
- Coil para imágenes del clima.
- JUnit, MockK, Turbine y MockWebServer para pruebas.

## Requisitos

- Android Studio con soporte para AGP 9.4.1.
- Android SDK 37.
- JDK 21 para iniciar Gradle. El wrapper está configurado para descargar el toolchain JDK 25 automáticamente.
- Una API key de [WeatherAPI](https://www.weatherapi.com/).
- SDK mínimo: Android 8.0 / API 26.

## Configuración

Agrega la API key al archivo `local.properties` en la raíz del proyecto. Este archivo está excluido de Git:

```properties
WEATHER_API_KEY=tu_api_key
```

También puedes proporcionarla mediante la propiedad de Gradle o la variable de entorno `WEATHER_API_KEY`.

## Build

```bash
./gradlew :app:assembleDebug
```

El APK se genera en:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Para instalarlo en un emulador o dispositivo conectado:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Pruebas y calidad

```bash
# Pruebas unitarias JVM
./gradlew :app:testDebugUnitTest
```

## Arquitectura

```text
UI Compose → ViewModel → Casos de uso → Contratos de dominio
                                      ↑
                         Retrofit / Room / ConnectivityManager
                         Implementaciones en data + Hilt
```

- `data/remote`: Retrofit, DTOs y mapeadores de WeatherAPI.
- `data/local`: Room, entidades, DAOs y persistencia transaccional.
- `data/repository`: coordinación entre red, caché y errores.
- `domain`: modelos, contratos y casos de uso sin dependencias Android.
- `presentation`: ViewModels con corrutinas, Flow y `StateFlow` inmutable.
- `ui`: pantallas stateless en Compose y Navigation 3.
- `di`: módulos Hilt para red, base de datos y repositorios.

## Búsqueda y rendimiento

La búsqueda normaliza el texto, exige dos caracteres y aplica un debounce de 400 ms. `flatMapLatest` cancela el trabajo obsoleto cuando una consulta nueva reemplaza a la anterior.

Las listas usan claves estables, Coil administra las imágenes y `SavedStateHandle` conserva la consulta durante cambios de configuración.

## Comportamiento offline

- Room muestra hasta diez ubicaciones seleccionadas recientemente.
- Las búsquedas remotas no llenan recientes: solamente se guarda la ubicación que el usuario abre.
- Si falla la red durante una búsqueda, se consultan coincidencias almacenadas y se identifica el origen local.
- El detalle observa primero el pronóstico guardado y después intenta actualizarlo.
- Si la actualización falla con caché disponible, el contenido permanece visible con un aviso.
- Si no hay caché ni conexión, se muestra un error con opciones de reintento y regreso.
- La última actualización del pronóstico se muestra en el detalle.