# README — Prueba 

## Descripción de la solución

Aplicación Android en **Kotlin + Jetpack Compose** que:

* Captura el **rostro** usando la **UI de FaceSDK** (v7.x) a través de una **actividad puente** (`FaceCaptureActivity`) y devuelve un `Bitmap`.
* Permite **seleccionar** una imagen desde galería (Photo Picker en Android 13+ o `GetContent()` en APIs previas).
* **Compara** ambas imágenes con `FaceSDK.matchFaces(...)` y muestra la **similitud en %**.
* Maneja **permisos**, **errores** y **reinicio** del flujo.
* **Inicializa** el SDK en `Application` (`App`) y ofrece una API de alto nivel en `FaceSdkManager`.

### Flujo de usuario

1. Tap **“Capturar rostro”** → se abre la UI nativa del FaceSDK → devuelve `Bitmap`.
2. Tap **“Seleccionar imagen”** → elige foto de galería.
3. Tap **“Comparar”** → se calcula similitud y se muestra `%`.
4. **“Reiniciar”** limpia el estado para repetir el proceso.

---

## Patrones utilizados

* **MVVM (ligero)**:

  * `MainViewModel` (estado y orquestación)
  * `FaceScreen` (UI Compose)
* **Activity Result API** (moderna):

  * `FaceCaptureContract` (custom) para encapsular el lanzamiento/resultado de `FaceCaptureActivity`.
  * `PickVisualMedia` / `GetContent` para la galería.
* **Wrapper/Facade** sobre SDK externo:

  * `FaceSdkManager` abstrae inicialización, *match* y tipos de FaceSDK.
* **Suspensión de callbacks** (Coroutines):

  * `suspendCancellableCoroutine` para exponer `matchFaces(...)` como función `suspend`.
* **Single-Activity + Compose**:

  * UI declarativa, sin fragments, con estado inmutable en `UiState`.
* **Separation of Concerns**:

  * `FaceCaptureActivity` sólo hace de **puente** a la UI del SDK y retorna el resultado.

---

## Decisiones técnicas destacadas

* **Actividad puente (`FaceCaptureActivity`)**:
  En vez de acoplar la UI del SDK directamente al árbol Compose, se usa una actividad simple que invoca `presentFaceCaptureActivity(...)` y retorna el `Bitmap`.
  *Ventajas*: desacopla la UI del proveedor, facilita testear el “puente” y evita mezclar ciclos de vida complejos con Compose.
* **`AndroidViewModel` para `MainViewModel`**:
  Se necesita un `Context` **de aplicación** para `matchFaces(context, request)`; esto evita fugas y `LocalContext` en la UI.
* **Conversión de similitud a %**:
  `similarity ∈ [0..1]` → `% = similarity * 100`. Se muestra con 2 decimales y se hace `coerceIn(0..100)`.
* **Permisos y readiness del SDK**:
  La inicialización se hace en `App.onCreate()`. (Si se necesitara robustez total, añadiríamos un flag “SDK listo” antes de permitir la captura.)
* **Compatibilidad galería**:
  Se usan **dos contracts**: Photo Picker en 33+ y `GetContent()` en APIs previas.
* **Kotlin DSL (Gradle)** y repos de Regula configurados para 7.x (grupo `com.regula.face:*`).
* **Errores propagados a UI**:
  `FaceCaptureActivity` reenvía `face_capture_error` si el SDK reporta excepción; el `ViewModel` lo muestra en pantalla.

---

## Estructura de archivos (resumen)

```
app/
 ├─ src/main/java/com/example/testo/
 │   ├─ App.kt                        // Application: init SDK
 │   ├─ MainActivity.kt               // UI Compose + contracts
 │   ├─ FaceCaptureActivity.kt        // Puente a UI FaceSDK; retorna Bitmap
 │   ├─ FaceCaptureContract.kt        // ActivityResultContract<Unit, Bitmap?>
 │   ├─ FaceSdkManager.kt             // Wrapper FaceSDK (init + match + helpers)
 │   └─ ui/
 │       ├─ MainViewModel.kt          // MVVM state + lógica comparación
 │       └─ UiState.kt                // estado inmutable de pantalla
 └─ AndroidManifest.xml               // declara App y FaceCaptureActivity
```

