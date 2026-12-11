# ANALISIS — Taller 4: Perfil en Compose

## Predicciones iniciales (escritas antes de programar)
1. ¿Qué pasa con el estado al rotar la pantalla si uso remember? ¿Y con rememberSaveable?
   - Respuesta: Creo que si uso únicamente `remember`, al rotar la pantalla el estado se va a reiniciar a su valor original porque en Android rotar el teléfono destruye y vuelve a crear la `Activity`, borrando lo que estaba en memoria de esa composición. En cambio, con `rememberSaveable` los valores sí se van a conservar después de girar el dispositivo porque los guarda temporalmente en el estado guardado de la instancia (`Bundle`), aunque imagino que solo funciona directo con tipos simples como `Int`, `Boolean` o `String`.
2. ¿Qué pasa en la UI si guardo las habilidades en un mutableListOf normal y hago .add()?
   - Respuesta: Pienso que aunque el elemento sí se agrega internamente a la lista en memoria, la pantalla no se va a actualizar ni mostrará el nuevo chip de inmediato (o tal vez solo aparezca si otra cosa fuerza a redibujar la pantalla), porque `mutableListOf` es una colección estándar de Kotlin y Compose no tiene forma de enterarse automáticamente de que su contenido interno cambió al llamar `.add()`.

---

## El bug de la lista
Por qué `mutableListOf()` no dispara recomposición al hacer `.add()`, y cómo `mutableStateListOf()` lo resuelve:

- En Jetpack Compose, el motor de recomposición funciona mediante el **Snapshot System** (`Snapshot` / `StateObject`). Un `@Composable` solo se vuelve a ejecutar cuando cambia un objeto de estado observable que fue leído durante su composición (por ejemplo, un `State<T>` creado con `mutableStateOf` o una colección `SnapshotStateList<T>`).
- `mutableListOf<String>()` devuelve un `ArrayList` convencional de Kotlin/Java. Cuando llamamos a `.add("Firebase")` o `.remove(...)`:
  1. La **referencia** del objeto lista sigue siendo exactamente la misma dirección de memoria.
  2. `ArrayList` no notifica al sistema de *snapshots* de Compose cuando mutan sus elementos internos.
  3. Por lo tanto, Compose nunca recibe una señal de invalidación y **la UI no se recompone** (el nuevo chip no aparece en pantalla, o solo aparece accidentalmente si otro estado independiente dispara la recomposición del mismo alcance).
- `mutableStateListOf<String>()` crea una instancia de **`SnapshotStateList<String>`**, la cual implementa `MutableList<String>` y `StateObject`. Cada operación estructural (`.add()`, `.remove()`, `.clear()`, asignación por índice `list[i] = ...`) registra una escritura en el *snapshot* actual de Compose e invalida automáticamente únicamente los bloques `@Composable` que leyeron esa lista (como el `FlowRow` de chips), actualizando la pantalla en tiempo real.

---

## Sobrevivir a la rotación
Diferencia entre `remember` y `rememberSaveable` (dónde vive cada uno y qué pasa al destruirse la `Activity`):

- **`remember`**:
  - **Dónde vive:** almacena el valor en la **memoria RAM de la composición activa** (*Slot Table* del `Composer`), ligada al ciclo de vida de la `Activity` anfitriona.
  - **Al rotar la pantalla:** Android trata el cambio de orientación como un cambio de configuración (*configuration change*), por lo que **destruye la `Activity` actual y crea una nueva instancia**. Con ello se desecha la composición anterior y todo lo guardado solo con `remember` vuelve a su valor inicial.
- **`rememberSaveable`**:
  - **Dónde vive:** además de mantener el valor en la *Slot Table* durante recomposiciones normales, se registra en el `SaveableStateRegistry` conectado al `SavedStateRegistry` de Android, serializando los datos dentro del **`Bundle` de `onSaveInstanceState`**.
  - **Al rotar la pantalla:** antes de destruir la `Activity`, Android guarda ese `Bundle` en memoria del proceso ( e incluso sobrevive a *process death* iniciado por el sistema) y se lo entrega a `onCreate(savedInstanceState)` de la nueva `Activity`. `rememberSaveable` lee la clave correspondiente y restaura los valores intactos (`isFollowing`, `seguidoresCount`, `isLiked`, `likesCount`, `nombre`, `biografia`, `isDarkMode`, etc.).
- **Solución elegida para la lista de habilidades (`listSaver`):**
  - Un `SnapshotStateList<String>` no es directamente `Parcelable` ni un tipo primitivo aceptado por un `Bundle`, por lo que pasar `mutableStateListOf(...)` directamente a `rememberSaveable` sin un `Saver` lanzaría `IllegalArgumentException`.
  - Elegí crear `HabilidadesListSaver` usando **`listSaver<SnapshotStateList<String>, String>`**:
    - En `save = { stateList -> stateList.toList() }`, convierte el `SnapshotStateList<String>` en una `List<String>` estándar que `rememberSaveable` empaqueta fácilmente en el `Bundle` (como lista de `String`).
    - En `restore = { savedList -> savedList.toMutableStateList() }`, toma la lista recuperada tras la rotación y la reconvierte en un `SnapshotStateList<String>` reactivo para que siga disparando recomposiciones al agregar o eliminar chips en horizontal o vertical.

---

## Orden de Modifier
En Jetpack Compose los `Modifier` se evalúan **secuencialmente de afuera hacia adentro** (de izquierda a derecha / de arriba hacia abajo): cada modificador envuelve al siguiente modificador y afecta las restricciones de tamaño, el área de dibujo o el recorte de todo lo que viene **después** de él.

1. **`Modifier.padding(16.dp).background(Color.Blue)` vs. `Modifier.background(Color.Blue).padding(16.dp)`**:
   - **`Modifier.padding(16.dp).background(Color.Blue)`** *(margen exterior)*: primero reserva un espacio vacío transparente de `16.dp` alrededor y **luego** pinta de azul únicamente el área interior restante. Visualmente el `padding` actúa como un **margen externo** fuera de la caja azul, pegando el texto a los bordes del fondo azul:
     ```text
     +--------------------------+
     |      16.dp vacío         |
     |   +------------------+   |
     |   |FONDO AZUL + TEXTO|   |
     |   +------------------+   |
     |      16.dp vacío         |
     +--------------------------+
     ```
   - **`Modifier.background(Color.Blue).padding(16.dp)`** *(relleno interior)*: primero pinta de azul **toda** la superficie disponible del componente y **después** empuja el contenido hijo `16.dp` hacia adentro. Visualmente el fondo azul cubre también los `16.dp` de respiro interno (como el `padding` clásico de CSS):
     ```text
     +--------------------------+
     |        FONDO AZUL        |
     |      (16.dp azules)      |
     |       TEXTO INTERNO      |
     |      (16.dp azules)      |
     +--------------------------+
     ```

2. **`Modifier.size(80.dp).clip(CircleShape)` vs. `Modifier.clip(CircleShape).size(80.dp)`**:
   - **`Modifier.size(80.dp).clip(CircleShape)`** *(orden recomendado, usado en el avatar del perfil)*: primero fija las restricciones de medición del nodo en un cuadrado exacto de `80.dp × 80.dp`, y luego aplica la máscara circular (`CircleShape`) sobre ese lienzo ya dimensionado de `80.dp × 80.dp`, produciendo un círculo perfecto de `80.dp` de diámetro.
   - **`Modifier.clip(CircleShape).size(80.dp)`**: `clip(CircleShape)` se coloca en la capa exterior **antes** de restringir el tamaño a `80.dp`. Si el contenedor padre impone restricciones distintas (por ejemplo `fillMaxWidth()`, un `Box` más grande o `wrapContent` rectangular antes del `size`), la máscara `CircleShape` se calcula con el tamaño que recibe el nodo externo en ese punto de la cadena (pudiendo recortar un óvalo/círculo desalineado o de distinto tamaño al cuadrado interno de `80.dp`). Por eso en Compose siempre debemos **definir primero la geometría (`size`) y después recortar (`clip`) y bordear (`border`)**, tal como hicimos en el avatar: `Modifier.size(88.dp).clip(CircleShape).background(...).border(3.dp, ..., CircleShape)`.

---

## Árbol de composables

```text
TallerClase5Theme (darkTheme = isDarkMode)
 └─ PerfilScreen
     └─ Scaffold
         ├─ topBar: TopAppBar
         │   ├─ title: Text ("Mi Perfil")
         │   └─ actions: Row
         │       ├─ Text ("Modo claro" / "Modo oscuro")
         │       ├─ Spacer
         │       └─ Switch (alterna tema claro / oscuro)
         └─ content: BoxWithConstraints (adaptativo Vertical / Horizontal)
             └─ Column (en vertical) / Row de 2 Column (en horizontal)
                 ├─ CabeceraPerfil (Column / Row)
                 │   ├─ Box (avatar circular con size + clip + background + border)
                 │   │   └─ Icon (PersonVector)
                 │   ├─ Text (nombre dinámico)
                 │   ├─ Text (carrera y rol)
                 │   └─ Surface (cápsula de estado)
                 │       └─ Row
                 │           ├─ Badge (punto verde)
                 │           └─ Text ("Disponible")
                 ├─ BotonesAccionPerfil (Column)
                 │   ├─ Row
                 │   │   ├─ Button ("Seguir" / "Siguiendo" + Icon CheckVector)
                 │   │   └─ OutlinedButton ("Me gusta (N)" + Icon HeartVector)
                 │   └─ OutlinedButton ("Editar perfil" + Icon EditVector)
                 ├─ [Condicional si isEditing == true] FormularioEdicionPerfil (Card)
                 │   └─ Column
                 │       ├─ Text ("Editar perfil")
                 │       ├─ OutlinedTextField (Nombre, isError = nombreVacio)
                 │       ├─ [Si nombreVacio] Text ("El nombre no puede estar vacío", en rojo)
                 │       ├─ OutlinedTextField (Biografía)
                 │       └─ Row
                 │           ├─ OutlinedButton ("Cancelar")
                 │           └─ Button ("Guardar", enabled = !nombreVacio)
                 ├─ EstadisticasCard (ElevatedCard)
                 │   └─ Row
                 │       ├─ EstadisticaColumna [Modifier.weight(1f)] ("14" / "Proyectos")
                 │       ├─ EstadisticaColumna [Modifier.weight(1f)] (seguidoresCount / "Seguidores")
                 │       └─ EstadisticaColumna [Modifier.weight(1f)] ("95" / "Siguiendo")
                 ├─ SobreMiCard (Card)
                 │   └─ Column
                 │       ├─ Text ("Sobre mí")
                 │       ├─ HorizontalDivider
                 │       └─ Text (biografia dinámica)
                 └─ HabilidadesCard (Card)
                     └─ Column
                         ├─ Text ("Habilidades")
                         ├─ HorizontalDivider
                         ├─ FlowRow
                         │   └─ [Por cada habilidad] AssistChip
                         │       ├─ label: Text (habilidad)
                         │       └─ trailingIcon: Icon (CloseVector, elimina habilidad)
                         └─ Row
                             ├─ OutlinedTextField ("Nueva habilidad...")
                             └─ Button ("+ Agregar")
```

---

## Reflexión
Ventajas de la programación declarativa (Jetpack Compose) frente a XML imperativo (`View` system):

1. **Fuente única de verdad ($UI = f(estado)$):** en XML imperativo teníamos que mantener sincronizados manualmente los datos en Kotlin y los widgets en pantalla mediante `findViewById` o `ViewBinding` (`button.text = ...`, `textView.visibility = View.VISIBLE`, `errorText.setTextColor(...)`), lo que facilitaba estados inconsistentes. En Compose declaramos *qué* debe verse para cada estado (`if (isEditing)`, `enabled = !nombreVacio`) y el framework actualiza la vista automáticamente.
2. **Adiós a `RecyclerView.Adapter` para colecciones dinámicas:** mostrar una cuadrícula fluida de chips que se agregan y eliminan en tiempo real en XML requería inflar vistas manualmente dentro de un `ChipGroup` y gestionar `addView()` / `removeView()`. En Compose basta con recorrer `habilidades.forEach` dentro de un `FlowRow` respaldado por `SnapshotStateList`.
3. **Cohesión en un solo lenguaje (Kotlin):** diseño, lógica de validación, animaciones y temas (`TallerClase5Theme` con cambio inmediato a modo oscuro mediante un estado booleano) viven en Kotlin con tipado fuerte, sin saltar entre archivos `.xml`, `styles.xml`, `colors-night.xml` y clases `Activity`/`Fragment`.
4. **Reutilización y composición sencilla:** extraer componentes como `EstadisticaColumna`, `CabeceraPerfil` o adaptar toda la pantalla entre retrato y paisaje con `BoxWithConstraints` requiere pocas líneas reutilizables en lugar de duplicar archivos `layout/` y `layout-land/`.

---

## Comparación con mis predicciones
- **Qué acerté:**
  - Acerté que con `remember` el estado se pierde al rotar la pantalla porque Android destruye y recrea la `Activity`, mientras que `rememberSaveable` conserva los tipos primitivos y `String` apoyándose en el `Bundle` de estado guardado.
  - También acerté que usar `mutableListOf` normal y llamar `.add()` modifica la lista en memoria pero **no** actualiza los chips en la UI de inmediato (salvo que otro estado fuerce una recomposición), porque `ArrayList` no es observable por Compose.
- **Qué profundicé o no había contemplado del todo:**
  - En mi predicción pensé que `rememberSaveable` solo servía para tipos simples y no tenía claro cómo combinar la reactividad de `mutableStateListOf` con la rotación. Al implementarlo comprobé que `mutableStateListOf` resuelve la recomposición gracias a `SnapshotStateList` y al sistema de *snapshots*, pero por sí solo no entra en un `Bundle`; la pieza clave que completó mi entendimiento fue usar **`listSaver`** para serializar el `SnapshotStateList<String>` como `List<String>` al rotar y reconstruirlo con `.toMutableStateList()` al restaurar, logrando **tanto** recomposición en tiempo real **como** persistencia ante rotación.
