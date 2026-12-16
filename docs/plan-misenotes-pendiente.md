# Misenotes: plan de lo que falta (para revisión)

Documento para revisar y para que un subagente lo audite y proponga cambios. Solo cubre lo pendiente; lo ya hecho está resumido en "Punto de partida".

> Revisión 1 (auditoría contra el código, 2026-12-11): las correcciones están aplicadas en el texto y listadas en "Registro de cambios" al final. Lo que es propuesta del revisor y no decisión del autor va marcado **(propuesta)**.
>
> Revisión 2 (2026-12-15): el autor renombró todo el código a inglés. Los nombres de clases, propiedades, tablas y rutas de este documento se actualizaron a los nombres nuevos.

## 1. Cómo usar este documento (instrucciones para el subagente)

Tu tarea es **revisar el plan, no construir la app todavía**.

1. Lee este documento completo y, después, el código real del proyecto (`app/src/main/java/com/example/misenotes/`).
2. Verifica que las suposiciones de la sección 3 coincidan con el código. Donde no coincidan, **el código manda**: corrige el plan.
3. Busca en el plan: huecos, fases mal ordenadas, riesgos no considerados, tareas demasiado grandes y criterios de "listo" que no se puedan comprobar.
4. Si propones cambios, hazlos directamente en este archivo y añade al final una sección "Registro de cambios" con qué cambiaste y por qué (una línea por cambio).
5. No inventes APIs ni versiones de librerías. Si dudas de una versión o de una API, márcalo como "por verificar" en lugar de afirmarlo.
6. No modifiques código del proyecto en esta pasada.

Formato de la respuesta final: lista corta de hallazgos ordenados por gravedad, y el plan ya corregido.

## 2. Punto de partida (ya hecho) — corregido según el código

- `./gradlew :app:compileDebugKotlin` termina en **BUILD SUCCESSFUL** (2026-12-15). Un aviso de Kotlin: `fallbackToDestructiveMigration()` sin argumentos está deprecada (`RecipesDatabase.kt:42`); la sobrecarga `fallbackToDestructiveMigration(dropAllTables: Boolean)` existe en Room 2.8.5 (verificado en las fuentes). AGP avisa que se recomienda un AGP más nuevo para compileSdk 37.1. `:app:testDebugUnitTest` pasa (solo `ExampleUnitTest`). `:app:lintDebug`: 0 errores, 24 avisos (versiones nuevas disponibles, `UseTomlInstead`, `colors.xml` sin usar, `RedundantLabel` en el manifiesto, `OldTargetApi`).
- Fase 1 hecha **en el árbol de trabajo, pero no en Git**: se puede crear una receta (título, categoría, porciones), listarla y borrarla; los datos persisten.
  - El repositorio solo tiene `First commit`. Tras el renombrado, el índice contiene **stubs de 2 líneas de los archivos en español ya borrados** (`RecetasDatabase.kt`, `RecetaDao.kt`, `Etiqueta.kt`, … estado `AD`) y los stubs de `NewRecipeScreen.kt` y `RecipeDetailScreen.kt` (estado `AM`). Los archivos en inglés (`Recipe.kt`, `RecipeDao.kt`, `RecipesDatabase.kt`, `RecipesViewModel.kt`, …) están **sin seguimiento**. Si se confirmara solo el índice, el commit tendría stubs en español y nada del código real. Ver Fase 0.
- Capas existentes: entidades Room (`Recipe`, `RecipeVersion`, `Ingredient`, `Step`, `Tag`, `RecipeTagCrossRef`, enum `MeasurementUnit`), `RecipeDao` (clase abstracta), `RecipesDatabase` (singleton `getInstance(context)`, archivo `recipes.db`), `RecipeRepository`, `RecipesViewModel` (con `Factory(context)`, una sola instancia compartida por todas las pantallas en `AppNavigation.kt:21-23`), `MainScreen`, `NewRecipeScreen`, navegación tipada con `AppsScreens`. Textos de UI en `res/values/strings.xml` (con `plurals`), usados con `stringResource`/`pluralStringResource`.
- Tablas: `recipes`, `recipe_versions`, `ingredients`, `steps`, `tags`, `recipe_tag`.
- Ya existen en el esquema (no hay que crearlos): `Ingredient.position` (`Ingredient.kt:25`), `Ingredient.note` (`Ingredient.kt:24`), `Step.position` y `Step.minTime` (`Step.kt:21,23`), `RecipeVersion.photoPath`, `notes`, `rate` (`RecipeVersion.kt:25-27`), `Recipe.favorite` (`Recipe.kt:12`).
- En curso: **pantalla de detalle** (paso 2.1). Estado real (pendiente esperado, no son errores):
  - La ruta es `AppsScreens.RecipeDetailScreen(val recipeId: Long)` (`AppsScreens.kt:14`). Errata corregida. Comparte nombre con la función `RecipeDetailScreen`; compila porque la ruta va calificada con `AppsScreens.`.
  - `RecipeDetailScreen` es un **stub vacío y no lleva `@Composable`** (`RecipeDetailScreen.kt:5-9`).
  - La ruta registrada no lee el argumento (`AppNavigation.kt:43-47`); no hay `toRoute()`.
  - **Nada navega al detalle**: la tarjeta de la lista no tiene `onClick` (`MainScreen.kt:66`) y `MainScreen` no recibe un callback para abrir el detalle (`MainScreen.kt:38-41`).
  - `observeRecipeById` existe en el DAO (`RecipeDao.kt:31-32`) pero **no** está expuesta en `RecipeRepository` ni en `RecipesViewModel`.

## 3. Suposiciones técnicas verificadas contra el código

| # | Suposición | Resultado | Valor real (archivo:línea) |
|---|---|---|---|
| 1 | Kotlin 2.2.10, KSP `2.2.10-2.0.2`, Room 2.8.5 | Coincide, con matices | Kotlin `2.2.10` (`gradle/libs.versions.toml:9`). KSP `2.2.10-2.0.2` y plugin de serialización `2.2.10` declarados **a mano**, fuera del catálogo (`build.gradle.kts:5-6`). Room `2.8.5` en una variable local con comentario en español (`app/build.gradle.kts:44`). AGP `9.2.1` (`libs.versions.toml:2`; lint informa 9.5.3 disponible). No se aplica `kotlin-android`: Kotlin integrado de AGP 9 con `android.disallowKotlinSourceSets=false` (`gradle.properties:20`), que AGP marca como **experimental**. Estabilidad futura con KSP **por verificar**. |
| 2 | compileSdk 37, targetSdk 36, minSdk 24 | Casi | compileSdk **37.1** (`app/build.gradle.kts:10-14`); AGP 9.2.1 recomienda un AGP más nuevo. minSdk 24 (`:18`), targetSdk 36 (`:19`, lint `OldTargetApi`). |
| 3 | Navigation Compose 2.8.4 con rutas `@Serializable` | Coincide | `navigation-compose:2.8.4` (`app/build.gradle.kts:51`; lint informa 2.10.2). Rutas en `AppsScreens.kt:7-14`. |
| 4 | Sin Hilt; el ViewModel se crea con `Factory(context)` | Coincide | `RecipesViewModel.kt:31-37`. `lifecycle-viewmodel-compose:2.8.7` (`app/build.gradle.kts:52`) se resuelve a **2.11.0**. `lifecycle-runtime-compose` 2.11.0 llega transitivamente. |
| 5 | Convención de idioma | **Decidida: todo en inglés** | Clases, propiedades, funciones, tablas, rutas y textos de UI en inglés. Restos: comentario en español en `app/build.gradle.kts:44`; nombres en inglés poco idiomáticos en columnas (`createdIn`, `timePrepMin`, `minTime`, `rate`), ver pregunta 13. |
| 6 | `RecipeVersion` tiene valores por defecto en campos numéricos | Coincide, con matices | `timePrepMin = 0`, `cookingTimeMin = 0`, `rate = 0` (`RecipeVersion.kt:23-24,27`). `name` **sin** valor por defecto (`:22`). `rate = 0` choca con la escala 1–5 (pregunta 7). |
| 7 | Tabla cruzada con `recipeId` y `tagId`, índice en `tagId` | Coincide, con un defecto | `RecipeTagCrossRef.kt:9,24,27-28`. `Tag.id` es **`Int`** y sin valor por defecto (`Tag.kt:12`), mientras `tagId` es `Long`. |
| 8 | `fallbackToDestructiveMigration()` y `exportSchema = false` | Coincide | `RecipesDatabase.kt:42` y `:25`; `version = 1` (`:24`). Sobrecarga sin argumentos **deprecada** (verificado: aviso del compilador y fuentes de Room 2.8.5, `fallbackToDestructiveMigration(dropAllTables: Boolean)`). |
| 9 | Hay `.gitignore` y el proyecto está en Git | Coincide, con riesgos | Remoto `origin` en GitHub, sin PRs abiertos. Índice con stubs en español de archivos borrados y archivos en inglés sin seguimiento (sección 2). `.gitignore` no excluye `*.jks` / `*.keystore`. `.idea/deviceManager.xml`, `.idea/vcs.xml`, `docs/` sin seguimiento. |

### 3.1 Convención de idiomas — DECIDIDA por el autor

1. **Todo el código en inglés**: entidades, propiedades, tablas y columnas, funciones de DAO/repositorio/ViewModel, parámetros, rutas, comentarios.
2. **Textos de UI en inglés en `res/values/strings.xml`** (con `plurals`), nunca en Kotlin. Más adelante, selector de idioma: se añadirán `values-<idioma>/strings.xml` (p. ej. `values-es`); el mecanismo del selector (APIs de idioma por app de AndroidX/plataforma) queda **por verificar** cuando se aborde.
3. Nombres de tabla: plural en minúsculas con guion bajo (`recipes`, `recipe_versions`, `ingredients`, `steps`, `tags`, `recipe_tag`).
4. Consecuencia para datos: ningún texto visible debe guardarse en la base como literal de idioma. Hoy `createRecipeWithOriginal` guarda `name = "Original"` (`RecipeDao.kt:38`); ver pregunta 14.
5. Renombrados de columnas pendientes (pregunta 13) deben hacerse **antes de 2.2** y antes de activar `exportSchema`, mientras la migración es destructiva.

## 4. Decisiones ya tomadas (no reabrir sin motivo)

- Todo el código y la UI en inglés; textos en `strings.xml` (sección 3.1).
- Cantidad de ingrediente como número y unidad como enumeración. Room guarda enumeraciones por nombre; renombrar o quitar un valor rompe los datos guardados (añadir es seguro).
  - `MILIMETRO` ya corregido a `MILLILITER` (`MeasurementUnit.kt:4`). Valores actuales: `GRAM, KILOGRAM, MILLILITER, LITER, CUP, TABLESPOON, TEASPOON, PIECE, PINCH, TO_TASTE`. Falta `OUNCE` (y quizá `POUND`/`FLUID_OUNCE`) si la fase 5 convierte g/oz; cerrar la lista antes de tener datos reales. Las etiquetas visibles de cada unidad irán en `strings.xml`, no se mostrará el nombre de la constante.
- `Date` no se usa; fechas como `Long`. (El import sin usar de `java.util.Date` ya no está en `Recipe.kt`.)
- Imágenes en almacenamiento interno; en la base solo la ruta. **(propuesta)** Ruta **relativa** a `filesDir`.
- Versión 1 solo local, sin cuentas.
- Una nota general por versión. **Choca con el código:** `Ingredient.note` existe (`Ingredient.kt:24`). Ver pregunta 6.
- Al crear una receta se crea su versión original en una transacción (`createRecipeWithOriginal`, `RecipeDao.kt:34-41`). Solo inserta receta + versión con `name = "Original"`.

## 5. Fases pendientes

Cada fase termina en algo que se puede ejecutar y comprobar. Dentro de cada fase: **los cambios de datos y lógica van antes (y en su propio PR) que la UI que los usa.**

### Fase 0: Asegurar el trabajo actual en Git

- [ ] Sacar del índice los stubs en español ya borrados (`git rm --cached` de los 9 archivos `AD`) y añadir los archivos en inglés sin seguimiento y el contenido real de los modificados (`NewRecipeScreen.kt`, `RecipeDetailScreen.kt`, `MainScreen.kt`, `AppNavigation.kt`, `AppsScreens.kt`, `strings.xml`, `app/build.gradle.kts`). Lo hace el autor o el implementer **con permiso explícito del autor**.
- [ ] Decidir si `.idea/deviceManager.xml`, `.idea/vcs.xml`, `docs/` y `plans/` se versionan o se ignoran.
- [ ] Confirmar en una rama `phase-1` y PR contra `main` (o directo a `main` si el autor lo prefiere).
- **Listo cuando:** `git status` limpio (salvo lo ignorado a propósito), `git ls-files | grep -i receta` no devuelve nada, y un clon nuevo compila con `./gradlew :app:compileDebugKotlin`.

### Fase 1.5: Limpieza de esquema antes de crecer (propuesta)

Barato hoy (migración destructiva, sin datos reales), caro después. Un solo PR de datos.
- [x] `MILIMETRO` → `MILLILITER` (hecho).
- [x] Unificar idioma (hecho: todo en inglés).
- [ ] Cerrar la lista de unidades (añadir las que necesite la fase 5).
- [ ] `Tag.id`: `Int` → `Long = 0` (pregunta 15).
- [ ] Renombrados de columnas en inglés idiomático, si el autor los aprueba (pregunta 13).
- [ ] Decidir `rate` (pregunta 7) y `portions` por versión (pregunta 9).
- [ ] `fallbackToDestructiveMigration(dropAllTables = true)` en `RecipesDatabase.kt:42`.
- [ ] Activar `exportSchema = true` con directorio de esquemas versionado (configuración exacta para KSP o el plugin Gradle de Room: **por verificar** para Room 2.8.5).
- [ ] Regla: **cada cambio de esquema sube `version`** en `RecipesDatabase` o se desinstala la app. Nota: el archivo antiguo `recetas.db` (si existía en el dispositivo de pruebas) queda huérfano tras el cambio a `recipes.db`; desinstalar la app lo limpia.
- **Listo cuando:** compila, la app arranca tras desinstalar/reinstalar, y existe `schemas/.../1.json` (o la versión que toque) en Git.

### Fase 2: Receta original completa (en curso)

**2.1 Pantalla de detalle (falta casi todo; ver sección 2)**
- [ ] Datos/lógica: exponer `observeRecipeById` en `RecipeRepository` y en `RecipesViewModel`.
- [ ] Navegación: leer el argumento con `backStackEntry.toRoute<AppsScreens.RecipeDetailScreen>()` en `AppNavigation.kt:43`. **(propuesta)** renombrar la ruta a `AppsScreens.RecipeDetail` para no confundirla con la función composable.
- [ ] Lista: añadir `onOpen: (Long) -> Unit` a `MainScreen` y `onClick` en la tarjeta (`MainScreen.kt:66`).
- [ ] UI: `RecipeDetailScreen` con `@Composable`, recibe el id, botón "Back" (`R.string.action_back` ya existe).
- [ ] Muestra título, categoría y porciones; estado "loading" y estado "not found" (el `Flow` emite `null`). Textos nuevos en `strings.xml`.
- **Listo cuando:** tocar una receta abre su detalle con los tres campos; tras girar sigue en el mismo detalle; un id inexistente muestra "not found".

**2.2 Capa de lectura con relaciones**
- [ ] Clase de relación `VersionWithDetails`: `@Embedded` versión + `@Relation` de ingredientes + `@Relation` de pasos.
- [ ] Clase `RecipeWithVersions`: receta + lista de `VersionWithDetails` (relación anidada).
- [ ] Consulta en el DAO con `@Transaction` que devuelve `Flow<RecipeWithVersions?>`.
- [ ] Orden: la columna `position` **ya existe** en `Ingredient` y `Step`. `@Relation` no aplica `ORDER BY`; ordenar con `sortedBy { it.position }` en el repositorio.
- [ ] Dependencias de prueba que hoy **no** están: `androidx.room:room-testing` y `kotlinx-coroutines-test` (versiones **por verificar**; alinear Room con 2.8.5). `Room.inMemoryDatabaseBuilder`.
- **Listo cuando:** una prueba instrumentada (`./gradlew :app:connectedDebugAndroidTest`) inserta receta, versión, 2 ingredientes y 2 pasos **con `position` invertido respecto al orden de inserción**, y la consulta los devuelve ordenados.

**2.3 Escritura transaccional (datos, antes del formulario)**
- [ ] DAO: `@Insert` para listas de `Ingredient` y `Step`.
- [ ] Función `@Transaction` que guarda receta + versión original + ingredientes + pasos (extiende o sustituye `createRecipeWithOriginal`).
- [ ] Función `@Transaction` para **actualizar** una versión (actualizar versión, borrar sus ingredientes/pasos y reinsertarlos).
- [ ] Editar los datos de la receta: `updateRecipe` existe (`RecipeDao.kt:22-23`) pero no se usa.
- **Listo cuando:** una prueba instrumentada fuerza una excepción tras insertar la receta y comprueba que no queda ninguna fila.

**2.4 Formulario de ingredientes dinámicos**
- [ ] Estado del formulario en el ViewModel. Hoy `NewRecipeScreen` usa `remember` (`NewRecipeScreen.kt:37-39`) y pierde lo escrito al girar.
- [ ] Muerte del proceso: `SavedStateHandle` (con la `Factory` manual, `CreationExtras`; **por verificar**). Pregunta 8.
- [ ] Agregar, quitar y reordenar filas.
- [ ] Campo cantidad: punto **y coma** decimal y fracciones simples. Función pura `parseQuantity(text): Double?` con pruebas unitarias **antes** de la UI. (Con selector de idioma, el separador decimal depende del locale: **por verificar** el enfoque.)
- [ ] Unidades sin cantidad (`TO_TASTE`, `PINCH`): qué se guarda en `quantity` y cómo se escalan (propuesta: no se escalan).
- [ ] Selector de unidad (`MeasurementUnit`) con etiquetas de `strings.xml`.
- [ ] El mismo formulario sirve para **editar** la receta original.
- **Listo cuando:** 5 ingredientes (uno con "1/2" y otro con "0,5"), girar sin perderlos, guardar, y verlos en el detalle en el mismo orden.

**2.5 Pasos y tiempos**
- [ ] Lista dinámica de pasos con orden y tiempo opcional (`Step.minTime`, `Step.kt:23`).
- [ ] Tiempos de preparación y cocción (`timePrepMin`, `cookingTimeMin`).
- [ ] Usa la función transaccional de 2.3.
- **Listo cuando:** se guarda una receta con 3 pasos y tiempos, y el detalle los muestra en orden con el tiempo total.

**2.6 Validaciones — junto con 2.4 y 2.5**
- [ ] Título obligatorio y sin solo espacios; al menos un ingrediente no vacío.
- [ ] Porciones y tiempos: enteros positivos con topes **(propuesta: porciones 1–100, tiempos 0–1440 min)**.
- [ ] Errores visibles bajo cada campo (hoy `NewRecipeScreen.kt:79` marca el error sin texto).
- [ ] Evitar el doble guardado (`NewRecipeScreen.kt:84-89`): dos toques pueden crear dos recetas y llamar dos veces a `popBackStack()`, lo que saca también `MainScreen` y deja la pantalla en blanco. Se propone adelantar este arreglo (ver lotes de la revisión 2).
- [ ] Reglas de validación en una función pura con pruebas unitarias.
- **Listo cuando:** pruebas unitarias cubren título vacío, solo espacios, porciones 0 y 101, tiempo negativo; y en la app no se puede guardar en esos casos.

**2.7 Foto del producto (candidata a fase propia)**
- [ ] Photo Picker primero; cámara después. Comportamiento en API < 30 **por verificar**.
- [ ] Nueva dependencia: Coil (versión **por verificar**).
- [ ] Copiar a almacenamiento interno, reducida, y guardar ruta **relativa**.
- [ ] Mostrar con Coil; imagen de reemplazo si falta.
- [ ] Borrar el archivo al borrar la receta o reemplazar la foto.
- [ ] `android:allowBackup="true"`: revisar `backup_rules`/`data_extraction_rules` (hoy son las plantillas vacías).
- **Listo cuando:** la foto sigue tras forzar detención y el archivo desaparece de `files/` al borrar la receta.

**Fase 2 lista cuando:** se captura una receta completa, se edita, y se ve en detalle con ingredientes, pasos, tiempos y foto.

### Fase 3: Versiones y notas

- [ ] **Datos primero (PR propio):** `@Transaction` que copia la versión original con `isOriginal = false`, y borrado de versión que **rechace** borrar la original.
- [ ] Botón "Create my version".
- [ ] Editar ingredientes, pasos y tiempos de tu versión.
- [ ] Notas (`RecipeVersion.notes`).
- [ ] Foto de tu versión (reutiliza 2.7).
- [ ] Calificación 1 a 5 (pregunta 7).
- [ ] Varias versiones por receta; selector en el detalle.
- [ ] Nombre por defecto para versiones nuevas (`RecipeVersion.name` sin valor por defecto; pregunta 14).
- [ ] Confirmación antes de borrar (hoy la papelera borra al instante, `MainScreen.kt:78`).
- **Listo cuando:** una receta tiene original y dos versiones tuyas con foto y notas; borrar una versión no toca las demás; intentar borrar la original no hace nada (prueba instrumentada).

### Fase 4: Comparación

- [ ] Función pura `compareIngredients(original, mine)`: agregado / quitado / cantidad distinta / unidad distinta. Con pruebas unitarias, antes de la pantalla.
- [ ] Coincidencia por nombre normalizado. Documentar casos límite.
- [ ] Pantalla lado a lado (en pantallas angostas, pestañas o vista apilada).
- [ ] Comparación de tiempos y fotos.
- **Listo cuando:** las pruebas cubren agregado, quitado, cantidad distinta, unidad distinta, sin cambios, nombre duplicado y mayúsculas/acentos.

### Fase 5: Uso en la cocina

- [ ] Escalar porciones (función pura con pruebas). `portions` está en `Recipe` (`Recipe.kt:11`), no en `RecipeVersion` (pregunta 9).
- [ ] Conversión de unidades (g/oz, ml/tazas); no masa↔volumen. Requiere unidades en `MeasurementUnit`.
- [ ] Modo "cooking": un paso a la vez, pantalla encendida (API en Compose **por verificar**).
- [ ] Temporizadores (servicio en primer plano o `AlarmManager`; permisos con targetSdk 36 **por verificar**).
- [ ] Permiso de notificaciones (Android 13+) en contexto.
- **Listo cuando:** en un teléfono con Android 14+, un temporizador de 1 minuto suena con la pantalla apagada y con la app cerrada desde recientes.

### Fase 6: Organización

- [ ] Búsqueda por título e ingrediente (`LIKE`; FTS solo si hay lentitud).
- [ ] Etiquetas y filtros. `category` es texto libre (`Recipe.kt:10`; pregunta 10).
- [ ] Favoritas: `Recipe.favorite` ya existe; falta UI y consulta.
- [ ] Lista de compras sumando cantidades iguales con la misma unidad.
- **Listo cuando:** con 20 recetas, cualquiera se encuentra en tres toques o menos; prueba unitaria de la suma de la lista de compras.

### Fase 7: Pulido y respaldo

- [ ] Migraciones reales de Room; quitar el fallback destructivo; pruebas con `room-testing`.
- [ ] Exportar e importar (JSON; ZIP con imágenes). `kotlinx-serialization-json` 1.7.3 ya está (`app/build.gradle.kts:49`).
- [ ] Estados vacíos y manejo de errores.
- [ ] Accesibilidad: tamaños de texto, descripciones de contenido, áreas táctiles de 48 dp.
- [ ] Selector de idioma (sección 3.1) y traducciones `values-<idioma>/strings.xml`.
- [ ] Pruebas: DAOs, ViewModels y funciones puras.
- [ ] Release: `optimization { enable = false }` (`app/build.gradle.kts:27-31`); si se activa, comprobar rutas `@Serializable` y Room (**por verificar**).
- [ ] Ícono, nombre final, `applicationId` definitivo (hoy `com.example.misenotes`), APK/AAB firmado (`*.jks`/`*.keystore` en `.gitignore`).
- **Listo cuando:** instalas el build de release en otro teléfono y restauras tus recetas (con fotos) desde un archivo.

## 6. Transversal (aplica a todas las fases)

- **Idioma:** todo en inglés; textos solo en `strings.xml`; nada de literales de UI en Kotlin ni guardados en la base.
- **Estado en el ViewModel:** `UiState` por pantalla como `StateFlow`; eventos de una sola vez aparte. Hoy `create(..., onDone)` ejecuta un callback de UI desde el ViewModel (`RecipesViewModel.kt:20-25`).
- **Un ViewModel por pantalla (propuesta):** hoy hay uno compartido (`AppNavigation.kt:21-23`).
- **Recolección de flujos:** `collectAsStateWithLifecycle` en lugar de `collectAsState` (`MainScreen.kt:42`).
- **Hilt:** decidir antes de la fase 3 (o de 2.4 si se quiere `SavedStateHandle`).
- **Dependencias:** mover versiones escritas a mano (`build.gradle.kts:5-6`; `app/build.gradle.kts:44-53`) al catálogo, en un PR aparte y sin cambiar versiones; declarar `lifecycle-viewmodel-compose` 2.11.0 para que coincida con lo resuelto. Actualizaciones de versión en otro PR, con decisión del autor.
- **Esquema:** cada cambio de entidad sube `version` (o se desinstala la app). **No capturar recetas reales** hasta la fase 7.
- **Git:** una rama y un PR por sub-paso; datos/lógica antes que UI; todos contra `main`. No tener dos PR abiertos que cambien entidades o `RecipesDatabase` a la vez.
- **Pruebas mínimas por fase:** `./gradlew :app:testDebugUnitTest`; DAO con `./gradlew :app:connectedDebugAndroidTest`.
- **Secretos:** nada de claves ni keystore en el repositorio.

## 7. Riesgos principales

| Riesgo | Efecto | Mitigación |
|---|---|---|
| Índice con stubs en español de archivos borrados; código en inglés sin seguimiento | Perder el trabajo o confirmar un proyecto que no compila | Fase 0 antes de cualquier otra cosa |
| Migraciones de Room tardías | Pérdida de datos al actualizar | `exportSchema` desde la fase 1.5; migraciones en fase 7 |
| Cambiar el esquema sin subir `version` | La app se cierra al abrir la base | Subir versión o desinstalar |
| Renombrar enumeraciones o columnas tarde | Datos ilegibles o migraciones extra | Fase 1.5 mientras la migración es destructiva |
| Texto de idioma guardado en la base (`"Original"`) | Con el selector de idioma, el nombre no se traduce | Pregunta 14 |
| Doble toque en Guardar/Back | Recetas duplicadas o pila de navegación vacía (pantalla en blanco) | Lote de arreglo de la revisión 2 |
| Copia de versión sin transacción | Versiones a medias | `@Transaction` en el DAO |
| Imágenes huérfanas | Almacenamiento que crece | Borrar archivo al borrar o reemplazar |
| Rutas de imagen absolutas | Fotos rotas tras restaurar | Ruta relativa a `filesDir` |
| Borrado sin confirmación | Perder una receta de un toque | Diálogo de confirmación (fase 3) |
| Temporizador detenido por el sistema | Falla el uso principal | Opción técnica por verificar; teléfono real |
| Comparación por nombre | Falsos "agregado/quitado" | Normalizar nombres |
| Kotlin integrado de AGP 9 + KSP con opción experimental | Una actualización rompe la compilación | Actualizar AGP/KSP juntos en un PR aparte |
| compileSdk 37.1 con AGP 9.2.1 | Avisos o fallos sutiles | Bajar a 37 o subir AGP (por verificar compatibilidad) |
| Alcance | La app nunca se termina | Fases 1 a 4 son el producto mínimo |

## 8. Preguntas abiertas para el autor

1. ~~Idioma de identificadores~~ **Resuelta:** todo en inglés (autor, 2026-12-15).
2. ¿Hilt ahora o después de la fase 3? **Recomendación:** después. Confianza 75 %.
3. ¿Fotos solo desde galería al inicio? **Recomendación:** sí, Photo Picker. Confianza 85 %.
4. ¿Compartir recetas antes de la fase 7? **Recomendación:** no. Confianza 70 %.
5. ¿Dispositivo físico con Android 14+ para temporizadores? **Recomendación:** sí. Confianza 90 %.
6. `Ingredient.note`: ¿aclaración del ingrediente ("chopped") o se elimina? **Recomendación:** mantener y renombrar a `preparation` (o `remark`) para no confundir con `RecipeVersion.notes`. Confianza 70 %.
7. `rate = 0` vs `Int?`. **Recomendación:** `rating: Int?` (null = sin calificar). Confianza 75 %.
8. ¿El formulario debe sobrevivir a la muerte del proceso? **Recomendación:** no en la fase 2. Confianza 65 %.
9. ¿Porciones distintas por versión? **Recomendación:** si sí, mover `portions` a `RecipeVersion` en la fase 1.5. Confianza 55 %.
10. Categoría: ¿texto libre o lista fija? **Recomendación:** texto libre con sugerencias. Confianza 60 %.
11. ¿Se versionan `docs/`, `plans/`, `.idea/deviceManager.xml` y `.idea/vcs.xml`? **Recomendación:** `docs/` sí; `plans/` no (añadir a `.gitignore`); los dos de `.idea/` no. Confianza 80 %.
12. ¿Aceptas las fases 0 y 1.5 y el reordenamiento de la fase 2? **Recomendación:** sí. Confianza 85 %.
13. (Nueva) Nombres de columnas en inglés idiomático: `createdIn`→`createdAt`, `timePrepMin`→`prepTimeMin`, `minTime`→`durationMin`, `rate`→`rating`, `favorite`→`isFavorite`, `portions`→`servings`. **Recomendación:** sí, en el PR de la fase 1.5, antes de `exportSchema`. Confianza 70 % (preferencia del autor).
14. (Nueva) Nombre de la versión original guardado como literal `"Original"` (`RecipeDao.kt:38`). **Recomendación:** la UI muestra `stringResource(R.string.version_original)` cuando `isOriginal = true` e ignora `name`; `name` pasa a ser el nombre que pone el usuario (por defecto vacío). Confianza 80 %.
15. `Tag.id: Int` sin valor por defecto vs `tagId: Long`. **Recomendación:** `Long = 0`. Confianza 90 %.
16. (Nueva) Actualizar versiones (AGP 9.5.3, navigation 2.10.2, BOM 2026.12.00, serialization 1.13.0, Kotlin, targetSdk 37) y sustituir `material-icons-extended` por `material-icons-core`. **Recomendación:** primero mover al catálogo sin cambiar versiones; actualizar después en PR aparte, AGP+Kotlin+KSP juntos. Compatibilidades **por verificar**. Confianza 70 %.

**Confianza global para empezar a implementar:** ~80 %. Con respuestas a 6, 7, 9, 13, 14 y 15 (esquema) y a la Fase 0, ~95 % para las fases 0 a 2.

## Registro de cambios

- (Revisión 1, 2026-12-11) Sección 2: "2.1 casi lista" corregido a "falta casi todo"; stub sin `@Composable`, sin id y sin navegación.
- (Revisión 1) Sección 2: resultado real de compilación y aviso de compileSdk 37.1.
- (Revisión 1) Sección 2: fase 1 sin confirmar en Git.
- (Revisión 1) Sección 2: campos ya existentes en el esquema.
- (Revisión 1) Sección 3: tabla con "Resultado" y "Valor real" con archivo:línea.
- (Revisión 1) Sección 3 (#1, #2, #5–#9): versiones fuera del catálogo, compileSdk 37.1, mezcla de idiomas, `rate`, `Tag.id`, deprecación por verificar, `.gitignore` sin `*.jks`.
- (Revisión 1) Sección 4: `MILIMETRO`, import de `Date`, ruta relativa de imágenes, conflicto `note`.
- (Revisión 1) Fases 0 y 1.5 nuevas; 2.1–2.7 desglosadas y reordenadas; fases 3–7 con criterios comprobables.
- (Revisión 1) Secciones 6, 7 y 8 ampliadas.
- (Revisión 2, 2026-12-15) Todo el documento: nombres de clases, propiedades, funciones, tablas y rutas actualizados al inglés (`Recipe`, `RecipeVersion`, `Ingredient`, `Step`, `Tag`, `RecipeTagCrossRef`, `MeasurementUnit`, `RecipeDao`, `RecipesDatabase`, `RecipeRepository`, `RecipesViewModel`, `position`, `recipeId`, `tagId`, `observeRecipeById`, `createRecipeWithOriginal`, `getInstance`, `updateRecipe`).
- (Revisión 2) Sección 3.1: convención de idiomas pasa de propuesta a **decidida por el autor** (todo en inglés, textos en `strings.xml`, selector de idioma futuro).
- (Revisión 2) Sección 2: estado de Git actualizado (stubs en español borrados en el índice, archivos en inglés sin seguimiento); errata `RecipeDetailScren` y parámetro `recetaId` ya corregidos; números de línea actualizados.
- (Revisión 2) Sección 2/3 (#8): deprecación de `fallbackToDestructiveMigration()` verificada con el compilador y las fuentes de Room 2.8.5; resultado de `lintDebug` (0 errores, 24 avisos) y `testDebugUnitTest`.
- (Revisión 2) Sección 4: `MILLILITER` hecho; import de `Date` ya no existe; falta `OUNCE` para la fase 5.
- (Revisión 2) Fase 0: pasos concretos para limpiar el índice; criterio `git ls-files | grep -i receta` vacío.
- (Revisión 2) Fase 1.5: marcados como hechos `MILLILITER` e idioma; añadidos `dropAllTables = true` y el `recetas.db` huérfano.
- (Revisión 2) 2.6: el doble toque en Guardar también hace doble `popBackStack()` y puede dejar la pila vacía; se propone adelantar el arreglo.
- (Revisión 2) Fase 7: añadido selector de idioma.
- (Revisión 2) Sección 7: riesgos nuevos (texto de idioma en la base, doble toque en navegación).
- (Revisión 2) Sección 8: pregunta 1 resuelta; nuevas preguntas 13 (nombres de columna), 14 (`"Original"` en la base), 16 (actualizaciones y `material-icons-core`); 11 incluye `plans/`; confianza global a ~80 %.
