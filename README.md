# Medication – App móvil de recordatorio de medicamentos

Aplicación Android para que un **cuidador** registre pacientes y sus medicamentos (dosis, horarios, vigencia) y el **paciente** reciba alarmas y notificaciones aunque no tenga internet. Proyecto final de Programación Móvil – UPChiapas, Ingeniería en Software.

- **Autor:** Wilver Abarca (matrícula 231186) – GitHub: [@wilabarca](https://github.com/wilabarca)
- **Backend (API):** https://github.com/wilabarca/medication-api
- **Versión:** 1.0.0 (versionCode 1) · **applicationId:** `com.example.medication`
- **SDK:** minSdk 24 · targetSdk/compileSdk 37

> Aviso médico: la app es un apoyo de recordatorio; no sustituye la indicación de un profesional de la salud.

## Funcionalidades

- Registro e inicio de sesión del cuidador (JWT).
- Alta, edición y baja de pacientes y medicamentos (horarios, días de la semana, fecha de inicio y fin).
- Vinculación del teléfono del paciente mediante **código de 6 caracteres o QR** (vigencia 10 min).
- Alarmas exactas locales con `AlarmManager.setAlarmClock`, reprogramadas al reiniciar el teléfono.
- Sincronización periódica (WorkManager, 15 min) y **push FCM** inmediato cuando el cuidador cambia algo.
- Funcionamiento sin internet: las alarmas se leen de la base local (Room).
- Alertas visuales por tipo (éxito, error, advertencia, información) y mensajes de error comprensibles.

## Arquitectura (MVVM + Clean Architecture por funcionalidad)

```
app/src/main/java/com/example/medication/
├── core/        database · di · hardware (alarmas) · navigation · network · push · theme · ui · utils · work
└── features/    auth · home · medication · patientprofiles · patients
                 └── cada una: data / domain / presentation (Screen → ViewModel → UseCase → Repository)
```

MVVM separa la UI (Compose) del estado (`ViewModel` + `StateFlow`) y de los datos (repositorios), lo que permite que las alarmas, la red y la base local funcionen sin depender de las pantallas y facilita las pruebas.

## Tecnologías

Kotlin 2.2.10 · Jetpack Compose (BOM 2026.02.01) · Navigation 2.9.0 · Hilt 2.56.2 · Retrofit 2.11.0 / OkHttp 4.12.0 · Room 2.8.4 · WorkManager 2.10.1 · Firebase Cloud Messaging (BOM 35.2.0) · ML Kit Barcode Scanner 16.1.0 · ZXing 3.5.3 · Coroutines 1.10.2 · AGP 9.4.1 · Gradle 9.6.0.

## Permisos

| Permiso | Uso |
|---|---|
| `INTERNET` | Comunicarse con la API |
| `POST_NOTIFICATIONS` | Mostrar la notificación de la toma (Android 13+) |
| `SCHEDULE_EXACT_ALARM` | Alarmas exactas a la hora indicada |
| `RECEIVE_BOOT_COMPLETED` | Reprogramar alarmas tras reiniciar |

`allowBackup=false`; el token del dispositivo se guarda como hash SHA-256 en el servidor.

## Requisitos

- Android Studio (versión reciente) con Android SDK 37 y JDK 17+.
- Teléfono o emulador con Android 7.0 (API 24) o superior.
- API en ejecución (ver repositorio del backend).
- Proyecto de Firebase propio para FCM.

## Cómo ejecutar

```bash
git clone https://github.com/wilabarca/Medication_Movil.git
cd Medication_Movil
```

1. Descarga `google-services.json` desde tu consola de Firebase y colócalo en `app/` (**no se versiona**).
2. (Opcional) Cambia la URL de la API con `api.baseUrl=http://TU_SERVIDOR/` en `local.properties` (debe terminar en `/`; por defecto apunta al servidor desplegado).
3. Compila e instala la versión de depuración:

```bash
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Compilación firmada (APK y AAB)

```bash
cp keystore.properties.example keystore.properties   # completa rutas y contraseñas (no se versiona)
./gradlew clean assembleRelease    # app/build/outputs/apk/release/app-release.apk
./gradlew bundleRelease            # app/build/outputs/bundle/release/app-release.aab
```

Verificación:

```bash
$ANDROID_HOME/build-tools/<versión>/apksigner verify --verbose --print-certs app-release.apk
jarsigner -verify -verbose -certs app-release.aab
```

Guía completa (creación del keystore, huellas, instalación): [`docs/FIRMA_Y_COMPILACION.md`](docs/FIRMA_Y_COMPILACION.md).

## Seguridad y datos sensibles

El `.gitignore` excluye `keystore.properties`, `*.jks`, `google-services.json`, `local.properties`, `.idea/` y los binarios `*.apk` / `*.aab`. Nunca subas llaves ni credenciales.

## Control de versiones

- `main`: versión estable entregable.
- `Abarca`: rama de trabajo de desarrollo; los cambios se integran a `main`.
- Commits descriptivos por cambio; versión publicada mediante etiqueta `v1.0.0` (release con APK firmado).

## Pruebas manuales (resumen)

| ID | Caso | Estado |
|---|---|---|
| P-01 | Instalación limpia del APK firmado | Ejecutada |
| P-02 | Alarma y notificación a la hora indicada | Ejecutada |
| P-03 | Alertas ante datos inválidos / errores | Ejecutada |
| P-04 | Funcionamiento sin internet | Pendiente de documentar |
| P-05 | Persistencia tras cerrar y reabrir | Pendiente de documentar |

Las evidencias (capturas) se adjuntan en el manual técnico y el informe técnico.

## Capturas

_Se agregarán en `docs/capturas/` (vistas de paciente y cuidador)._

## Licencia

Proyecto académico. Uso educativo.
