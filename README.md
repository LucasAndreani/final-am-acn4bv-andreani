# Informe – Aplicaciones Móviles (Final)

## General
La aplicación es una agenda personal pensada para organizar bloques de hábitos y tareas de forma simple. El usuario inicia sesión o se registra con Firebase Auth, se mueve entre días, agrega tareas con hora y descripción, las edita, las elimina y realiza búsquedas. También puede explorar un catálogo de hábitos guardado en Firestore y sumarlos a su día. Incluye una pantalla de perfil editable, una guía de ayuda y almacenamiento SQLite.

## Pantallas y Flujos

### MainActivity (Login)
Pantalla inicial de la app. Diseño en ConstraintLayout con algunos detalles decorativos y el formulario dentro de un LinearLayout. El usuario escribe su email y contraseña y toca “Ingresar”, que valida las credenciales con Firebase Auth. Si algún campo está vacío o el login falla, aparece un mensaje con un Toast. También hay una opción de “Olvidé mi contraseña” que envía un mail para restablecerla, y un acceso a la pantalla de registro. Cuando el login es correcto se trae el documento del usuario desde Firestore y se pasa su nombre y email a la AgendaActivity por medio de extras en un Bundle. Si ya había una sesión iniciada, entra directo a la agenda.

<img src="docs/capturas/login.png" alt="Pantalla de login" width="250">

### RegisterActivity (Registro)
Pantalla para crear una cuenta nueva. Tiene campos para nombre, email, contraseña y confirmación, con validaciones (email válido, contraseña de al menos 6 caracteres y que ambas coincidan). Al tocar “Crear cuenta” se crea el usuario en Firebase Auth, se envía un mail de verificación y se guarda el documento del usuario en la colección `users` de Firestore. Después se pasa directo a la AgendaActivity con los datos del usuario.

<img src="docs/capturas/registro.png" alt="Pantalla de registro" width="250">

### AgendaActivity (Pantalla principal)
Pantalla central donde se ve la agenda. Recibe el nombre del usuario por extras y lo muestra en el toolbar como saludo. El toolbar tiene acceso al perfil, al catálogo de hábitos, la búsqueda y la ayuda. El contenido principal se muestra dentro de un fragmento. También hay un botón para cerrar sesión, que pide confirmación y vuelve al login limpiando la navegación. Desde esta pantalla se accede a casi todo lo demás, y al volver del perfil o del catálogo se actualizan el saludo o la lista del día.

<img src="docs/capturas/agenda.png" alt="Pantalla principal" width="250">

### TasksListFragment (Listado de tareas)
En este fragmento se muestran las tareas del día seleccionado, ordenadas por horario. Arriba se ve la fecha para cambiar de día y la cantidad de bloques planificados. La lista se maneja con un RecyclerView, y se puede agregar o editar un bloque. Cada bloque tiene título, descripción y hora. Todas las operaciones (agregar, editar, borrar) se guardan en SQLite. Si el día no tiene bloques se muestra un mensaje invitando a crear uno. La búsqueda aplica filtros sobre la lista que ya está cargada. Los mensajes y avisos se muestran con Toasts.

<img src="docs/capturas/lista_bloques.png" alt="Listado de bloques del día" width="250">

### ProfileActivity (Perfil)
Muestra un resumen del usuario y permite editar sus datos. Se ve un avatar, un saludo con su nombre y su email, que llegan primero por extras y después se completan con el documento del usuario traído desde Firestore. El usuario puede modificar su nombre y su objetivo personal y guardarlos en Firestore con “Guardar cambios”; el nombre actualizado se devuelve a la AgendaActivity. También muestra datos sacados de SQLite, como la cantidad total de bloques registrados, y cuántos hábitos del catálogo sumó. Tiene un botón para cerrar sesión.

<img src="docs/capturas/perfil.png" alt="Pantalla de perfil" width="250">

### HabitsActivity (Explorar hábitos)
Catálogo de hábitos reales (meditación, desayuno, entrenamiento, descanso, etc.) que se trae de la colección `habits` de Firestore. Cada hábito se muestra en una tarjeta con su imagen, que se descarga desde una URL usando la biblioteca Glide, junto con la categoría, el horario sugerido, la duración y una descripción corta. Si la colección está vacía, la app la carga con el catálogo inicial. Mientras carga se ve un ProgressBar y si hay un error aparece un mensaje con un botón para reintentar. Al tocar un hábito se abre su detalle.

<img src="docs/capturas/catalogo.png" alt="Catálogo de hábitos" width="250">

### HabitDetailActivity (Detalle de hábito)
Recibe el hábito completo como Parcelable dentro de un Bundle, junto con la fecha que el usuario estaba viendo en la agenda. Muestra la imagen grande, la categoría, el título, el horario sugerido y la descripción completa. El botón “Agregar a mi día” guarda el hábito como un bloque en SQLite para esa fecha y registra en Firestore que el usuario lo sumó. Se avisa con un Toast y al volver la agenda se actualiza.

<img src="docs/capturas/detalle.png" alt="Detalle de un hábito" width="250">

### HelpActivity (Ayuda)
Guía simple para explicar cómo usar la app. Tiene un switch para activar o desactivar el modo oscuro y la elección queda guardada en SharedPreferences. También muestra una lista de tips hecha a partir de un string-array, donde se reemplaza un placeholder con el nombre del usuario.

<img src="docs/capturas/ayuda.png" alt="Pantalla de ayuda" width="250">

### Diálogos auxiliares
Esta aplicacion usa dos diálogos principales. Uno es para agregar o editar un bloque, con un formulario dispuesto en un LinearLayout y validaciones para evitar campos vacíos. El otro diálogo es para la búsqueda y permite filtrar resultados según distintos criterios, actualizando directamente lo que se muestra en el fragmento.

<img src="docs/capturas/dialogo_bloque.png" alt="Diálogo para agregar un bloque" width="250">
<img src="docs/capturas/dialogo_busqueda.png" alt="Diálogo de búsqueda" width="250">

## Funcionalidad
La app está dividida en varias pantallas conectadas entre sí y usa tanto ConstraintLayout como LinearLayout según el caso. Los botones y textos están presentes en todas las pantallas para facilitar la interacción. El login y el registro se hacen con Firebase Auth, y los datos personales del usuario y el catálogo de hábitos se guardan en Cloud Firestore. Las imágenes del catálogo se descargan desde URL con Glide. Para guardar información básica del usuario, como su nombre o el modo oscuro, se usan SharedPreferences. Las tareas se manejan con SQLite, lo que permite agregar, editar, borrar y consultar datos de forma local. La lista de bloques del día y el catálogo están implementados con RecyclerView y Adapters. Los datos se pasan entre activities con extras, incluyendo un objeto Parcelable para el hábito. El código está organizado en paquetes: `model` para las clases de datos (Task, Habit, UserProfile) y `data` para el acceso a SQLite y Firebase (DatabaseHelper, UserRepository, HabitRepository). Las operaciones se notifican al usuario con Toasts. Los recursos de la app, como colores, textos, dimensiones y temas, están organizados dentro de la carpeta values para mantener todo ordenado.
