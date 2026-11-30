# Firma y compilación de Medication (APK y AAB)

## 1. Generar el keystore (una sola vez)
```bash
mkdir -p keystore
keytool -genkeypair -v \
  -keystore keystore/medication-release.jks \
  -alias medication \
  -keyalg RSA -keysize 2048 -validity 10000
```
Responde las preguntas (nombre, organización: UPChiapas, etc.) y **guarda la contraseña**.
Respalda el `.jks` fuera del repositorio: si se pierde, no se puede actualizar la app en Play Store.

## 2. Configurar `keystore.properties`
```bash
cp keystore.properties.example keystore.properties
```
Edita `storePassword` y `keyPassword`. El archivo y el `.jks` están en `.gitignore`.

## 3. Compilar
```bash
./gradlew clean
./gradlew assembleRelease      # APK  -> app/build/outputs/apk/release/app-release.apk
./gradlew bundleRelease        # AAB  -> app/build/outputs/bundle/release/app-release.aab
```
Para depuración: `./gradlew assembleDebug`.

## 4. Verificar la firma
```bash
# APK
$ANDROID_HOME/build-tools/<version>/apksigner verify --verbose --print-certs app/build/outputs/apk/release/app-release.apk
# AAB
jarsigner -verify -verbose -certs app/build/outputs/bundle/release/app-release.aab
# Huella del certificado
keytool -list -v -keystore keystore/medication-release.jks -alias medication
```

## 5. Instalar el APK en el teléfono
```bash
adb install -r app/build/outputs/apk/release/app-release.apk
```

## Versionado
`versionCode` (entero, sube en cada publicación) y `versionName` (texto visible) están en `app/build.gradle.kts`.
Actual: versionCode 1, versionName 1.0.0.

## Archivos que nunca se suben
`keystore.properties`, `*.jks`, `*.keystore`, `app/google-services.json`, llaves de servicio de Firebase y `.env`.
