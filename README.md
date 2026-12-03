# FNF Conversor

App Android que convierte charts de **Leather Engine** a **Psych Engine** para Friday Night Funkin'.

> ⚠️ **Estado: beta.** La app todavía puede fallar al convertir algunos charts. Haz siempre una copia de tus archivos originales antes de convertir.

## Características

- Convierte charts de Leather Engine al formato de Psych Engine.
- Funciona directamente en el teléfono, sin necesidad de PC.
- Código abierto, hecho con Kotlin.

## Instalación

1. Ve a la sección [Releases](../../releases) del repositorio.
2. Descarga el archivo `.apk` más reciente.
3. Ábrelo en tu Android y permite la instalación de orígenes desconocidos si te lo pide.

## Uso

1. Abre la app.
2. Selecciona el chart de Leather Engine (`.json`).
3. Pulsa **Convertir**.
4. Guarda el archivo resultante y colócalo en la carpeta de charts de tu mod de Psych Engine.

## Compilar desde el código

Requisitos: JDK 17 y Android SDK.

```bash
git clone https://github.com/Nareto022/Fnf-conversor-.git
cd Fnf-conversor-
cp .env.example .env   # configura las variables necesarias
./gradlew assembleDebug
```

El APK se genera en `app/build/outputs/apk/debug/`.

## Problemas conocidos

- Algunos charts con eventos personalizados pueden no convertirse bien.
- Charts muy grandes pueden tardar o cerrar la app.

Si encuentras un fallo, abre un [issue](../../issues) con el chart que falló y una descripción del error.

## Contribuir
Los pull requests son bienvenidos. Para cambios grandes, abre primero un issue para comentarlo.

## Créditos

- Creado por [Nareto022](https://github.com/Nareto022).
- Friday Night Funkin', Leather Engine y Psych Engine pertenecen a sus respectivos autores. Este proyecto no está afiliado a ellos.
