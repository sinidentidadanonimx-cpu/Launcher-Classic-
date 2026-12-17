# Launcher Classic

Lanzador de aplicaciones Android con cuadrícula de cuatro columnas, filtro local, búsqueda web, selección persistente y detección de apps instaladas en Android Runtime. Los iconos conservan el arte de cada app dentro de tiles uniformes redondeados, con colores suaves y sombra.

## Compatibilidad y límites

- El proyecto nativo Cascades BB10 está separado en `bb10/`; usa el Invocation Framework y requiere BlackBerry Native SDK 10.3.1 para compilarse y probarse en el dispositivo. Su consulta devuelve targets compatibles, no garantiza un inventario completo de apps BAR.

- El APK compila contra Android API 18 y usa API mínima 17 y objetivo 27, como el APK de Google Translate probado en el BlackBerry Classic.
- La app usa solo widgets Android nativos, sin Kotlin ni dependencias AndroidX.
- El workflow de Actions genera una variante release no depurable, firmada con esquema v1 para runtimes Android antiguos, y publica el artefacto `app-release`.
- Es una aplicación Android con aspecto de lanzador; no reemplaza la pantalla de inicio nativa de BB10.
- Solo puede detectar y abrir aplicaciones Android que el PackageManager del Android Runtime expone con una actividad de lanzamiento. Las apps BAR/nativas de BB10 no son visibles ni se pueden abrir desde este APK.
- La instalación directa de APK no está confirmada en todos los firmwares de BB10.3.3. Un build correcto y una firma v1 válida no garantizan que el instalador del BlackBerry Classic acepte el paquete.

## Compilar

Con Gradle 8.2 y JDK 17:

```sh
gradle assembleRelease
```

El APK se genera en `app/build/outputs/apk/release/app-release.apk`. El workflow de GitHub Actions también publica ese archivo como artefacto `app-release`.

## Instalar en el BlackBerry Classic

1. Copia `app-release.apk` al teléfono por USB o microSD.
2. En **Configuración > Administrador de aplicaciones > Instalación de aplicaciones**, activa **Permitir que se instalen aplicaciones de otros orígenes** (el nombre puede variar según el firmware).
3. Abre el APK desde el Administrador de archivos. Si el instalador se cierra, este artefacto no ha sido validado para ese firmware; la verificación de Actions solo comprueba la compilación y la firma.

Esto instala el lanzador dentro del Android Runtime; no reemplaza la pantalla de inicio nativa de BB10.
