# Publicaciones UTEQ

Aplicación Android de consulta de noticias, videos semanales y revistas mensuales de la Universidad Técnica Estatal de Quevedo. Proyecto académico individual de **Loor Medranda Marlon Taylor** ([mloorm14](https://github.com/mloorm14)).

| Noticias | Videos | Revistas |
| --- | --- | --- |
| ![Feed de noticias](img/noticias.png) | ![Videos semanales](img/videos.png) | ![Biblioteca de revistas](img/revistas.png) |

## Lectura y navegación

La barra inferior permite alternar entre las tres colecciones y recuperar la posición de lectura. Noticias destaca la publicación más reciente. Videos muestra miniaturas panorámicas y Revistas conserva las proporciones de cada portada. Al tocar una publicación se abre su enlace en una aplicación externa.

Cada sección consulta hasta diez registros de Supabase. Noticias y Videos se ordenan por fecha descendente. Revistas se ordena por año y mes descendentes. La interfaz sigue el tema claro u oscuro del dispositivo e incluye estados de carga, colección vacía y reintento de conexión.

## Tecnología

Kotlin, Android Views con XML y ListView, Material Components, Glide, corrutinas y Supabase PostgREST. El inicio usa AndroidX Core SplashScreen. El logotipo horizontal y el escudo proceden del [portal de la UTEQ](https://www.uteq.edu.ec/es/). Este proyecto académico no implica respaldo institucional.

## Configuración

1. Clona el repositorio y abre la carpeta raíz en Android Studio. Instala el SDK de Android 37.
2. Conserva la ruta de SDK en `local.properties` y añade estas dos propiedades con los valores de tu proyecto:

   ```properties
   SUPABASE_URL=https://tu-proyecto.supabase.co
   SUPABASE_KEY=tu-clave-publica
   ```

3. Usa una clave pública *publishable* o *anon* y políticas de lectura adecuadas para las tablas `noticias`, `videos_youtube` y `revistas`. La clave de cliente se incluye en la aplicación. Mantén las claves privadas y de servicio fuera del cliente y del repositorio.
4. Sincroniza Gradle y ejecuta el módulo **app** en un dispositivo con Android 7.0 o superior y conexión a Internet. En Windows puedes compilar con `.\gradlew.bat :app:assembleDebug` y ejecutar las pruebas locales con `.\gradlew.bat :app:testDebugUnitTest`. En macOS o Linux usa `./gradlew`.

## Notas sobre los datos académicos

Si utilizas los scripts SQL originales de la práctica, el orden previsto es `01_uteq_tablas.sql` seguido de los scripts de inserción. Los scripts se distribuyen por separado. El primero crea tablas y políticas y debe revisarse antes de utilizarlo sobre una base existente.

El material de videos incluye dos fechas que requieren revisión en origen, `0026-11-17` y `2005-07-01`. La aplicación respeta esos valores y el orden cronológico de la consulta.
