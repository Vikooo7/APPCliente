# AGENTS.md · RutaLog Cliente

Reglas para los agentes de IA que trabajen en este proyecto (Gemini Agent Mode en Android Studio, Claude Code, Codex). Gemini lo lee en cada consulta; se sube a Git para que todo el equipo comparta las reglas.

## Qué es

App del **remitente** de RutaLog Perú (caso 14): registra envíos y genera la guía, paga con Banco Andino por QR, sigue el envío con su línea de tiempo y la llegada estimada (ML-02) y recibe avisos push en tiempo real.

## Arquitectura (no se cambia sin aprobación)

- Kotlin + Jetpack Compose + Material 3, patrón **MVVM**:
  `ui/screens` → `viewmodel` → `data/repository` → `data/local` (Room) y `data/remote` (Retrofit).
- Dependencias creadas a mano en `di/AppContainer.kt` (sin Hilt).
- La app **solo habla con la API** (`https://app-api-rutalog.vercel.app`). Nunca se conecta directo a la base de datos.
- Primero sin conexión: cada cambio se guarda en Room y en una cola; `worker/SyncWorker` lo envía con WorkManager cuando hay señal. Cada operación lleva `uuidOperacion` para que la API no la repita.
- Firebase: inicio de sesión con Google y avisos push (`util/PushService.kt`, canal `envios_tiempo_real`).

## Reglas para el agente

1. Antes de editar, **muestra el plan** y la lista de archivos que vas a tocar. No edites sin preguntar.
2. Nombres de clases, funciones, variables y textos de pantalla **en español**, como el resto del código.
3. No cambies la arquitectura MVVM, no agregues librerías y no cambies versiones de Gradle sin preguntar.
3b. Room: **no modifiques** migraciones existentes ni los JSON de `app/schemas`. Si cambia una entidad, sube la versión
    de la base, agrega la `Migration` y deja que Room exporte el esquema nuevo.
4. La URL de la API no se escribe en el código: se pasa al compilar con `-PurlApi=http://...` (pruebas en la PC).
5. Nunca leas ni copies claves: `local.properties`, keystore, `.env`, `google-services.json` (ver `.aiexclude`).
6. Una tarea está terminada solo si **compila y pasan todos los tests**.
7. Commits: una sola línea de título en español, sin cuerpo.

## Compilar y probar

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest
```

## Valores de control

Si un cambio altera alguno de estos resultados, el cambio está mal:

- `NumeroGuia.generar(300030, 2026)` = `"RLP-26-300030-6"` (dígito verificador).
- Teléfono válido: 9 dígitos que empiezan en 9 (`"912345678"`); `"812345678"` se rechaza.
- Monto contraentrega `"189,456"` → `189.46`; `"0"` y `"20000"` se rechazan.
