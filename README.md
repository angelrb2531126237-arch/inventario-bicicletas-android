# Inventario de bicicletas

Aplicación Android en Kotlin y Jetpack Compose para administrar el inventario de una tienda de bicicletas. Guarda los datos de cada modelo en SQLite en el dispositivo.

## Compilación

Abre esta carpeta en Android Studio y sincroniza Gradle. Selecciona la configuración `app` y un emulador o teléfono con Android 7.0 (API 24) o posterior. Desde Windows también puedes ejecutar:

```powershell
.\gradlew.bat assembleDebug
```

El APK de depuración se genera en `app/build/outputs/apk/debug/app-debug.apk`.

## Estructura

- `MainActivity` conecta la interfaz con el almacenamiento local.
- `BicycleApp` contiene el inventario, el formulario reutilizable y el diálogo de confirmación.
- `BicycleDraft` valida modelo, precio en MXN, existencias y nota opcional.
- `BicycleStore` administra la base `bicycles.db` y las operaciones CRUD por identificador.

## Demostración

1. Activa modo avión y desactiva Wi-Fi y datos móviles.
2. Da de alta Ruta Sierra 29 por 8499.50 MXN con 5 unidades y Urbana Centro 26 por 4699.00 MXN con 3 unidades.
3. Consulta la lista y edita la nota de Ruta Sierra 29.
4. Solicita eliminar Urbana Centro 26 y cancela. Comprueba que siguen ambos modelos.
5. Vuelve a solicitar eliminar Urbana Centro 26 y confirma. Comprueba que solo queda Ruta Sierra 29.
6. Fuerza la detención de la aplicación desde Ajustes de Android, vuelve a abrirla y verifica la nota editada y la ausencia del registro eliminado.
7. Intenta guardar un modelo vacío, precio cero y existencias vacías. La app debe señalar los tres campos.
