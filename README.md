# Noticias, videos y revistas UTEQ

Aplicación Android realizada como práctica individual de clase. Consulta Supabase y muestra hasta diez noticias, videos semanales y revistas mensuales recientes.

## Tecnologías

- Kotlin y Android Views con layouts XML y ListView
- Supabase PostgREST y corrutinas de Kotlin
- Glide para las imágenes e Intent para abrir enlaces

## Configuración y ejecución

1. Abre el proyecto en Android Studio.
2. Agrega a `local.properties` la URL y la clave pública (publishable o anon) de tu proyecto Supabase, conservando la configuración del SDK:

   ```properties
   SUPABASE_URL=https://tu-proyecto.supabase.co
   SUPABASE_KEY=tu-clave-publica
   ```

3. Comprueba que existan las tablas `noticias`, `videos_youtube` y `revistas`, y que sus políticas permitan la lectura pública. No uses una clave `service_role`.
4. Sincroniza Gradle y ejecuta la aplicación en un dispositivo con conexión a Internet. Usa los botones superiores para cambiar de sección.

## Datos SQL

Si las tablas aún no existen, ejecuta primero `01_uteq_tablas.sql` en el editor SQL de Supabase. Después ejecuta los archivos de inserción de noticias, videos y revistas, en cualquier orden. Revisa antes su contenido y el estado de tu base: el primer archivo crea tablas y políticas y no está preparado para ejecutarse repetidamente sobre tablas existentes.

El archivo de videos advierte que las fechas `0026-11-17` y `2005-07-01` son sospechosas. Se conservan tal como están; al ordenar por fecha descendente aparecerán como antiguas y probablemente no figuren entre los diez primeros videos. Verifica las fechas originales antes de corregirlas.

No publiques `local.properties` ni claves secretas.

## Capturas de pantalla

### Noticias

![Noticias](img/noticias.png)

### Videos

![Videos](img/videos.png)

### Revistas

![Revistas](img/revistas.png)
