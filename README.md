# Gestor de Tareas

En este proyecto he partido de una aplicación de consola para gestionar listas de tareas que tenía un problema: todo dependía de tipos primitivos (`long`, `String`, `boolean`, `Map<String, List<Task>>`) metidos dentro de una única clase (`TaskList`). En lugar de trabajar con conceptos reales del problema, el código manejaba datos sueltos por todas partes, lo que hacía difícil ampliarlo sin meter errores.

Mi objetivo ha sido limpiar esa base paso a paso: primero sacar los primitivos del núcleo creando un modelo de dominio claro y, después, ir añadiendo las nuevas funcionalidades apoyándome en pruebas automatizadas para comprobar que nada se rompía.

---

## 1. Organización del trabajo

Para no romper lo que ya funcionaba, seguí siempre el mismo orden:

1. **Limpiar antes de añadir cosas nuevas:** Antes de tocar ningún comando nuevo, extraje los conceptos del dominio a sus propias clases y comprobé que los comandos originales seguían haciendo exactamente lo mismo.
2. **Dejar los primitivos solo en la frontera:** En las clases del dominio ningún método recibe ni devuelve tipos primitivos como datos del negocio (`String`, `long`, etc.). Los primitivos solo se usan dentro de los constructores de los objetos de valor, en sus atributos privados o en `TaskList`, que es la clase que lee y escribe por terminal.
3. **Separar lo que cambia datos de lo que solo consulta (CQS):** Dejé bien separados los métodos que modifican una tarea (como marcarla, ponerle fecha límite o borrarla) de los que únicamente devuelven información para mostrarla (`allByProject()`, `allTasks()`, `isPendingForToday()`).

---

## 2. Toma de decisiones

Dejé todas las clases dentro del paquete `com.codurance.training.tasks` para mantener la estructura sencilla y fácil de navegar.

### A. Objetos de Valor

Metí los datos básicos en clases inmutables (`final`) con atributos `private final`. Así cada dato se valida a sí mismo en cuanto se crea y no puede existir un objeto mal formado dentro del programa:

- **`TaskId.java`**
  - **Qué hace:** Guarda el identificador de cada tarea como un `String` interno y comprueba en el constructor (con la expresión regular `[a-zA-Z0-9]+`) que solo lleve letras o números, sin espacios ni símbolos raros. También tiene `fromNumber(long)` para generar los IDs secuenciales automáticos y sobrescribe `equals` y `hashCode` para poder comparar dos IDs por su contenido.
  - **Por qué:** Al principio el ID era un `long` suelto que se iba sumando en `TaskList`. Al pasarlo a `TaskId`, pude resolver tanto la numeración automática como los IDs alfanuméricos personalizados (`--id`) en un mismo sitio, sin tener que ir comprobando el formato por toda la aplicación.

- **`ProjectName.java`**
  - **Qué hace:** Envuelve el nombre de cada proyecto, revisa en el constructor que no sea nulo ni esté en blanco (`trim().isEmpty()`) e implementa `equals` y `hashCode`.
  - **Por qué:** En el código original se usaba un `String` directamente como clave del mapa de proyectos. Con `ProjectName` me aseguro de que no se creen proyectos vacíos o con espacios sueltos y hago que el repositorio trabaje con objetos propios del dominio.

- **`TaskDate.java`**
  - **Qué hace:** Guarda un `LocalDate` e implementa `Comparable<TaskDate>`. Tiene los métodos `parse(String)` (que comprueba el formato `YYYY-MM-DD`) y `today()`, además de `isToday()` para mirar si una fecha coincide con hoy y `compareTo()` para ordenar tareas por fecha.
  - **Por qué:** Hacía falta controlar tanto el día en que se crea la tarea como su fecha límite (`deadline`). Llevar `isToday()` y las comparaciones dentro de `TaskDate` evita ir pasando `LocalDate` por todo el código y junta todo lo que tiene que ver con fechas en un solo archivo.

---

### B. Entidades y Repositorio

- **`Task.java`**
  - **Qué hace:** Representa una tarea ocultando sus datos internos (`id`, `description`, `createdDate`, `deadline` y `done`). En lugar de tener *getters* y *setters* públicos como venía al principio, tiene métodos pensados para lo que hace una tarea:
    - `hasId(TaskId)`: mira si la tarea tiene el ID que estamos buscando.
    - `check()` y `uncheck()`: la marcan como hecha o pendiente.
    - `assignDeadline(TaskDate)`: le pone o le cambia la fecha límite.
    - `isPendingForToday()`: devuelve `true` solo si sigue pendiente y vence hoy.
    - `compareByCreatedDate(Task)` y `compareByDeadline(Task)`: dicen cómo se ordenan dos tareas por fecha (mandando al final las que todavía no tienen fecha límite).
    - `formatForConsole()`: prepara el texto que sale por pantalla (`[x]` o `[ ]`, ID, descripción y plazo si tiene).
  - **Por qué:** En el proyecto original, `Task` era una clase pasiva llena de *getters* y *setters* (`getId()`, `setDone()`, etc.), y era `TaskList` quien le cambiaba las cosas desde fuera. Ocultar sus atributos y meter esa lógica dentro de `Task` evita que se escapen primitivos y hace que cada tarea gestione sus propios datos.

- **`TaskRepository.java`**
  - **Qué hace:** Guarda los proyectos y sus listas de tareas (`Map<ProjectName, List<Task>>`) y lleva el contador interno `lastId`. Tiene métodos limpios que solo reciben y devuelven objetos del dominio: `addProject`, `hasProject`, `nextId`, `existsId`, `addTask`, `check`, `uncheck`, `setDeadline`, `delete`, `allByProject` y `allTasks`.
  - **Por qué:** Sacar el mapa de tareas fuera de `TaskList` separa el almacenamiento de la parte de consola. Además, buscar o borrar tareas (`delete(TaskId)`) se hace de forma limpia comparando objetos (`hasId`) en vez de andar recorriendo listas desde el controlador.

---

### C. Vistas extensibles

- **`TaskView.java`**
  - **Qué hace:** Es una interfaz funcional con el método `render(TaskRepository, PrintWriter)` y tres métodos de fábrica para cada vista que pide el enunciado:
    - `byProject()`: recorre los proyectos y saca sus tareas indentadas.
    - `byCreatedDate()`: junta todas las tareas y las ordena con `Task::compareByCreatedDate`.
    - `byDeadline()`: junta todas las tareas y las ordena con `Task::compareByDeadline`.
  - **Por qué:** Para hacer `view by project`, `view by date` y `view by deadline` sin llenar `TaskList` de `if` y `switch` gigantes, preferí usar polimorfismo. Así cada vista sabe cómo ordenar o agrupar sus tareas y, si más adelante quisiera añadir otra vista distinta, no tendría que tocar el resto del código.

---

### D. Infraestructura

- **`TaskList.java`**
  - **Qué hace:** Se queda únicamente como interfaz de entrada y salida por terminal (`BufferedReader` y `PrintWriter`). Lee cada línea que escribe el usuario, separa el comando de sus argumentos, crea los objetos de valor (`ProjectName`, `TaskId`, `TaskDate`) y llama a `TaskRepository` o `TaskView`. Si alguna validación del dominio lanza una `IllegalArgumentException`, la captura y muestra el aviso por pantalla.
  - **Por qué:** La consola necesita leer y escribir `String` para comunicarse con el usuario, así que dejé toda esa parte aislada en `TaskList` para que el resto de clases no sepan nada de lectores ni escritores de terminal.

---

## 3. Comandos disponibles

1. **Poner fecha límite (`deadline <ID> <YYYY-MM-DD>`):** Busca la tarea por su `TaskId`, valida la fecha con `TaskDate.parse` y se la asigna.
2. **Ver tareas de hoy (`today`):** Recorre las tareas y muestra solo las que tienen `isPendingForToday()` a `true` (pendientes y con plazo igual a hoy).
3. **IDs personalizados (`add task <proyecto> [--id <idPersonalizado>] <descripción>`):** Permite elegir un ID alfanumérico propio usando `--id`, comprobando que cumpla el formato de `TaskId` y que no exista ya. Si no se pone `--id`, genera automáticamente el siguiente número secuencial.
4. **Borrar tareas (`delete <ID>`):** Elimina para siempre del repositorio la tarea con ese ID.
5. **Vistas (`view by project`, `view by date`, `view by deadline`):** Muestra las tareas usando `TaskView` (manteniendo `show` como alias de `view by project` para no romper lo que ya existía).

---

## 4. Pruebas automatizadas

Para comprobar tanto el funcionamiento completo por consola como las reglas internas del dominio, repartí los tests en dos clases dentro de `src/test/java/com/codurance/training/tasks/`:

- **`ApplicationTest.java` (Pruebas de consola):**
  - **Qué prueba:** Simula sesiones de usuario escribiendo comandos por entrada estándar (`StringReader`) y revisando lo que sale por pantalla (`StringWriter`). Cubre tanto los comandos originales (`add project`, `add task`, `check`, `show`) como los nuevos (`deadline`, `today`, `--id`, `delete`, `view by ...`).
  - **Por qué:** El proyecto base traía esta clase vacía. La rellené para probar la aplicación de principio a fin y asegurarme de que `TaskList` traduce bien lo que escribe el usuario hacia el dominio.

- **`TaskDomainTest.java` (Pruebas unitarias del dominio):**
  - **Qué prueba:** Comprueba de forma rápida y directa las reglas internas sin pasar por la consola: que `TaskId` rechace espacios o caracteres especiales, que `ProjectName` no deje crear nombres vacíos, que `Task` detecte si vence hoy (`isPendingForToday()`), la ordenación por fechas límite y el borrado permanente en `TaskRepository`.
  - **Por qué:** Quería tener tests unitarios rápidos que probaran cada regla por separado, así si algo falla en una validación sé exactamente en qué clase está el problema sin depender de la consola.

Para ejecutar todas las pruebas desde la raíz del proyecto:

```bash
mvn test