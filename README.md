# RutaLog Perú · App Cliente (remitente)

App del **remitente** del caso 14 (proyecto final): registra envíos con o sin cobro contraentrega, paga el envío con
QR de Banco Andino, sigue la guía (eventos, intentos, avisos, foto y firma de la entrega, **llegada estimada** con
ML-02) y ve sus cobros y liquidaciones. Funciona sin conexión y sincroniza al volver.

```
App Cliente (Compose · MVVM · Room) → API RutaLog (Vercel) → Neon (PostgreSQL) · Banco Andino (por la API)
```

La documentación completa está en [app/src/main/java/com/example/rutalogcliente/README.md](app/src/main/java/com/example/rutalogcliente/README.md).

## Arquitectura

Patrón **MVVM** con una sola fuente de verdad local: la pantalla observa al ViewModel, el ViewModel pide los datos al repositorio y el repositorio decide si lee de **Room** (sin conexión) o de la **API** (Retrofit). Lo que se registra sin señal queda en una cola con `uuidOperacion` y **WorkManager** lo envía al volver la conexión; el servidor no lo registra dos veces.

```mermaid
flowchart LR
  UI["ui/screens<br>(Jetpack Compose)"] --> VM["viewmodel<br>(StateFlow)"]
  VM --> REPO["data/repository"]
  REPO --> ROOM[("data/local<br>Room + cola de operaciones")]
  REPO --> API["data/remote<br>Retrofit"]
  W["worker<br>WorkManager"] --> REPO
  API -->|HTTPS + JWT| VERCEL["API RutaLog<br>(Vercel)"]
  VERCEL --> NEON[("Neon<br>PostgreSQL")]
  VERCEL --> BANCO["Banco Andino<br>/banco"]
  VERCEL -->|push| FCM["Firebase<br>Cloud Messaging"]
```

| Capa | Carpeta | Ejemplo |
|---|---|---|
| Pantallas | `ui/screens` | `FormScreen.kt` (registrar envío), `PagosScreens.kt` (pago QR), `DetailScreen.kt` (seguimiento) |
| ViewModel | `viewmodel` | Estado de cada pantalla con `StateFlow` |
| Repositorio | `data/repository` | `EnvioRepository.kt` (guarda en Room y en la cola), `SyncRepository.kt` (`sincronizar()`) |
| Local | `data/local` | Room: envíos, operaciones pendientes y metadatos de sincronización |
| Remoto | `data/remote` | Retrofit contra la API publicada |
| Reglas | `model` | `NumeroGuia.kt` (guía con dígito verificador, generada sin internet), `Destinatario.kt` (`ReglasEnvio`), `RutaTarifa.kt` |
| Segundo plano | `worker` | `SyncWorker`: envía la cola al volver la señal |

## Capturas

| Registrar envío | Pagar con QR | Prueba de entrega | Llegada estimada (ML-02) |
|---|---|---|---|
| <img src="docs/capturas/08-registro-formulario.jpg" width="200"> | <img src="docs/capturas/11-pago-qr-envio.jpg" width="200"> | <img src="docs/capturas/32-cliente-prueba-entrega.jpg" width="200"> | <img src="docs/capturas/60-cliente-llegada-estimada.jpg" width="200"> |

> Capturas de las pruebas en celular (18/11/2026), antes del rediseño visual final; el flujo es el mismo.

## Cómo ejecutarla

**Instalar (lo más rápido):** descargar `RutaLog-Cliente.apk` desde **Releases** (columna derecha de esta página) en
un celular con Android 10 o superior, permitir "instalar apps de origen desconocido" y abrirla. Con este APK funciona
todo, incluido **Entrar con Google**.

**O compilarla:** abrir esta carpeta en Android Studio y pulsar **Run**. Antes, copiar `app/google-services.json` (proyecto Firebase `rutalog-peru`): **no se sube a GitHub** porque contiene la clave del proyecto Firebase; se descarga en la consola de Firebase → Configuración del proyecto → Tus apps, o se pide al autor. Los APK de Releases ya lo traen, así que para instalar y probar no hace falta. En un APK compilado en otra PC, *Entrar con Google* necesita que la huella
SHA-1 de esa PC se registre en Firebase; el ingreso con correo y clave (y *Crear cuenta*) funciona siempre.

La app usa la API publicada (`https://app-api-rutalog.vercel.app`): no hace falta levantar ningún servidor.

## Cuentas de prueba

| App | Usuario | Clave | Rol |
|---|---|---|---|
| Cliente | `cliente@rutalog.pe` | `1234` | Remitente: Distribuidora Andina SAC |
| Cliente | `cliente2@rutalog.pe` | `1234` | Remitente: Textiles Gamarra EIRL |
| Admin | `supervisor@rutalog.pe` | `1234` | Operador |
| Admin | `operador@rutalog.pe` | `1234` | Administrador (aprueba liquidaciones, Mi crédito) |
| Courier | `courier1@rutalog.pe` … `courier10@rutalog.pe` | `1234` | Courier (cada uno ve lo que se le asignó) |
| Billetera Banco Andino | `andina` | `banco2026` | Paga los envíos de `cliente@rutalog.pe` y recibe su liquidación |
| Billetera Banco Andino | `cliente1` | `banco2026` | Destinatario: paga el contraentrega en la puerta |
| Web del comité | `https://app-api-rutalog.vercel.app/banco/comite` | `comite2026` | Aprueba o rechaza Mi crédito |

## Repositorios del proyecto

`APPApi` (API y núcleo de Banco Andino) · `APPCliente` · `APPAdmin` · `AppCourier` · `BancoAndino` (billetera).
