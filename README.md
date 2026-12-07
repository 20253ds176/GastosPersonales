# Mis gastos

Aplicación móvil básica para registrar ingresos y gastos personales.

## Funciones
- Registrar movimientos como ingreso o gasto.
- Consultar el total de ingresos y gastos.
- Consultar el balance disponible.
- Guardar los movimientos localmente con SQLite.

## Tecnologías
- Android Studio
- Kotlin
- XML para la interfaz
- SQLite
- Java 17

## Abrir el proyecto
1. Descomprimir la carpeta `GastosPersonales`.
2. En Android Studio, seleccionar **Open** y elegir esta carpeta.
3. Configurar Gradle JDK en **Java 17** si Android Studio lo solicita.
4. Esperar a que termine la sincronización de Gradle.
5. Ejecutar la aplicación en un emulador o dispositivo Android.

## Empaquetado
Desde Android Studio se puede generar un APK de prueba mediante **Build > Build Bundle(s) / APK(s) > Build APK(s)**. Para una publicación en Google Play se debe generar un Android App Bundle (AAB) firmado.
