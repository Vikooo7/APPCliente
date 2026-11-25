# Journeys · RutaLog Cliente

Pruebas de interfaz en lenguaje natural para **Journeys de Android Studio** (Gemini). El agente las ejecuta en el emulador o en el celular y dice si pasan o fallan.

**Cómo crear cada una:** clic derecho en el módulo `app` → **New → Journey Test**, ponle el nombre del journey y copia los pasos y las verificaciones. Android Studio guarda el archivo `.journey.xml` en `app/src/journeysTest/`. Ejecútalas otra vez después de cada cambio grande.

Usan las cuentas de prueba del README contra la API publicada.

**Ya creado y probado:** `app/src/journeysTest/Rastrear_un_envio_por_guia.journey.xml` pasó sus 7 pasos en un emulador Pixel 8 (25/11/2026). Ejecútalos en un **emulador**: en celulares Xiaomi con HyperOS fallan con `APP_DID_NOT_START`, porque el sistema no deja que otra app abra la app. Al terminar, Android Studio desinstala la app del dispositivo.

## Rastrear un envío por guía

1. Abre la app y espera que termine el splash.
2. Escribe cliente@rutalog.pe en Correo electrónico y 1234 en Contraseña.
3. Toca Ingresar.
4. En Inicio, toca el primer número de guía que aparece debajo de "Tus guías".

**Verificar:**

- Se abre la pantalla Seguimiento con ese número de guía en el título.
- La línea de tiempo muestra los pasos Recogido, En tránsito, En reparto y Entregado.

## Registrar un envío

1. Inicia sesión con cliente@rutalog.pe y la contraseña 1234.
2. Toca Registrar en la barra inferior.
3. En "Ruta del envío (25 regiones)" elige la primera ruta de la lista.
4. Escribe 2 en Peso.
5. Escribe Ana Ruiz en "Nombre de quien recibe", 912345678 en Celular y Av. Arequipa 123 en "Dirección de entrega".
6. Toca "Registrar y generar guía".

**Verificar:**

- Aparece "¡Envío registrado!" y debajo de "Tu número de guía es:" un número con el formato RLP-26-XXXXXX-X.

## Teléfono inválido

1. Inicia sesión con cliente@rutalog.pe y la contraseña 1234.
2. Toca Registrar en la barra inferior.
3. Elige la primera ruta, escribe 2 en Peso, Ana Ruiz en "Nombre de quien recibe" y Av. Arequipa 123 en "Dirección de entrega".
4. Escribe 812345678 en Celular y toca "Registrar y generar guía".

**Verificar:**

- La app muestra un error en el celular y no aparece "¡Envío registrado!".

