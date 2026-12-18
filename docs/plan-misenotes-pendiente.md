# Misenotes: plan de lo que falta (para revisión)

Documento para revisar y para que un subagente lo audite y proponga cambios. Solo cubre lo pendiente; lo ya hecho está resumido en "Punto de partida".

> Revisión 1 (auditoría contra el código, 2026-12-11): las correcciones están aplicadas en el texto y listadas en "Registro de cambios" al final. Lo que es propuesta del revisor y no decisión del autor va marcado **(propuesta)**.
>
> Revisión 2 (2026-12-15): el autor renombró todo el código a inglés. Los nombres de clases, propiedades, tablas y rutas de este documento se actualizaron a los nombres nuevos.
>
> Revisión 3 (2026-12-15, tras el commit `aad2498` / PR #1): Fase 0 y casi toda la Fase 1.5 hechas; preguntas 6, 7, 9, 13, 14 y 15 resueltas. El plan detallado de lo siguiente está en `plans/phase-1.5-2.1/plan.md`.
>
> Revisión 4 (2026-12-17, `main` en `d9474b9`, PR #1–#6 fusionados): Fases 0, 1.5 y 2.1 hechas; tema y diseño de pantallas aplicados. Siguiente: 2.2, plan en `plans/phase-2.2/plan.md`. Regla nueva del autor: cada PR contra `main`, sin apilar.

## 1. Cómo usar este documento (instrucciones para el subagente)

Tu tarea es **revisar el plan, no construir la app todavía**.

1. Lee este documento completo y, después, el código real del proyecto (`app/src/main/java/com/example/misenotes/`).
2. Verifica que las suposiciones de la sección 3 coincidan con el código. Donde no coincidan, **el código manda**: corrige el plan.
3. Busca en el plan: huecos, fases mal ordenadas, riesgos no considerados, tareas demasiado grandes y criterios de "listo" que no se puedan comprobar.
4. Si propones cambios, hazlos directamente en este archivo y añade al final una sección "Registro de cambios" con qué cambiaste y por qué (una línea por cambio).
5. No inventes APIs ni versiones de librerías. Si dudas de una versión o de una API, márcalo como "por verificar" en lugar de afirmarlo.
6. No modifiques código del proyecto en esta pasada.

Formato de la respuesta final: lista corta de hallazgos ordenados por gravedad, y el plan ya corregido.

## 2. Punto de partida (ya hecho) — según el código (`main` en `d9474b9`, 2026-12-17)

- Git: PR #1–#6 fusionados. #2–#5 se apilaron y quedaron en `design-theme`; el PR #6 (`sync-main`) los llevó a `main` sin código nuevo. Desde ahora **cada PR va contra `main`, sin apilar** (regla del autor). `docs/` está versionado; `plans/` es local por decisión del autor (excluido en `.git/info/exclude`, no en `.gitignore`).
- Fase 1 hecha: crear receta (título, categoría, porciones), listarla y borrarla; los datos persisten.
  - Guardado protegido contra doble toque: `isSaving` + evento de una sola vez `saved` (`Channel` con buffer) en `RecipesViewModel`; la pantalla navega al recibirlo.
  - `NewRecipeScreen` usa `rememberSaveable` (sobrevive a la rotación).
  - Navegación protegida con `dropUnlessResumed`.
  - Recolección con `collectAsStateWithLifecycle`.
- Fase 1.5 hecha (PR #2): `exportSchema = true` con `app/schemas/com.example.misenotes.data.local.RecipesDatabase/2.json` en Git; `MeasurementUnit` cerrada en **22** constantes, fijadas por `MeasurementUnitTest`.
- Fase 2.1 hecha:
  - PR #3 (datos/lógica): `RecipeDao.observeRecipeDetail(id): Flow<RecipeDetail?>` (receta + `servings`, `prepTimeMin`, `cookingTimeMin` de la versión original; sustituyó a la propuesta `observeRecipeSummary`); `RecipeDetailViewModel(recipeId, repo)` con `Factory(context, recipeId)` y `RecipeDetailUiState` `Loading`/`NotFound`/`Content(title, category, servings, totalTimeMin)`; `kotlinx-coroutines-test` 1.9.0; `RecipeDetailViewModelTest` (JVM) y `RecipeDaoTest` (instrumentada).
  - PR #5 (pantallas): detalle con top bar, `RecipeHeroCard`, chips, `StatsRow` (minutos, porciones, ingredientes; lo que no existe aún se muestra "—" y se lee "not set"). Las rutas **conservan el sufijo `Screen`** (`AppsScreens.RecipeDetailScreen(recipeId)`, decisión del autor). En la lista, `Card` se sustituyó por `RecipeListItem` clicable; borrar con Undo (snackbar).
- Diseño (PR #4 tema, PR #5 pantallas): tema Material 3 terracota, variantes oscuras (`DarkVariant`), sin color dinámico, Google Sans Flex por Google Fonts descargables, `MaterialTheme.miseColors`. Pantallas inicio, detalle y nueva receta según el diseño. Spec en `plans/design-screens/spec.md`.
- Capas: entidades Room (`Recipe`, `RecipeVersion`, `Ingredient`, `Step`, `Tag`, `RecipeTagCrossRef`, enum `MeasurementUnit`), `RecipeDao` (clase abstracta), relaciones `RecipeSummary`, `RecipeWithVersions` y `VersionWithDetails` (2.2 sustituye a `RecipeDetail`), `RecipesDatabase` (singleton, `recipes.db`), `RecipeRepository`, `RecipesViewModel` (lista y alta), `RecipeDetailViewModel` (detalle), `RecipeVersion.displayName()`.
- Esquema actual (versión **2**, `exportSchema = true`, `fallbackToDestructiveMigration(dropAllTables = true)`):
  - `Recipe(id, title, category, isFavorite, createdAt)`.
  - `RecipeVersion(id, recipeId, isOriginal, name = "", servings = 1, prepTimeMin, cookingTimeMin, photoPath, notes, rating: Int? = null)`; FK a `recipes` con índice en `recipeId`.
  - `Ingredient(id, versionId, name, quantity, unit = GRAM, preparation, position)`; FK con índice en `versionId`.
  - `Step(id, versionId, position, text, durationMin: Int?)`; FK con índice en `versionId`.
  - `Tag(id: Long = 0, name)` con índice único en `name`.
- Sin uso: `RecipeDao.observeRecipeById` y `updateRecipe` (se decide en 2.3). `@Insert` de listas de `Ingredient` y `Step` llegan en 2.2.
- Pruebas: JVM 11, instrumentadas 8 (emulador API 37), según el PR #6.

## 3. Suposiciones técnicas verificadas contra el código

| # | Suposición | Resultado | Valor real (archivo:línea) |
|---|---|---|---|
| 1 | Kotlin 2.2.10, KSP `2.2.10-2.0.2`, Room 2.8.5 | Coincide | Todo en el catálogo (`gradle/libs.versions.toml`) y aplicado con `alias(...)`. AGP `9.2.1`, Gradle `9.4.1`. Kotlin integrado de AGP 9 con `android.disallowKotlinSourceSets=false` (experimental). Estabilidad futura con KSP **por verificar**. |
| 2 | compileSdk 37, targetSdk 36, minSdk 24 | Casi | compileSdk **37.1**; minSdk 24; targetSdk 36 (lint `OldTargetApi`). |
| 3 | Navigation Compose 2.8.4 con rutas `@Serializable` | Coincide | Resuelto 2.8.4. `NavBackStackEntry.toRoute()` y `SavedStateHandle.toRoute()` existen (verificado en el AAR). |
| 4 | Sin Hilt; el ViewModel se crea con `Factory(context)` | Coincide | `lifecycle-viewmodel-compose` declarado 2.11.0 en el catálogo. `viewModelFactory`/`initializer`, `createSavedStateHandle()` y `APPLICATION_KEY` existen en 2.11.0 (verificado). |
| 5 | Convención de idioma | **Decidida: todo en inglés** | Hecho en PR #1, incluidos los nombres de columna. |
| 6 | `RecipeVersion` con valores por defecto | Coincide | `name = ""`, `servings = 1`, tiempos `0`, `rating = null`. |
| 7 | Tabla cruzada `recipeId`/`tagId`, índice en `tagId` | Coincide | `Tag.id: Long = 0` (corregido). |
| 8 | Migración destructiva y `exportSchema` | Coincide | `fallbackToDestructiveMigration(dropAllTables = true)`, `version = 2`, `exportSchema = true` (PR #2, argumento KSP `room.schemaLocation`). |
| 9 | Git y GitHub | Coincide | Remoto `origin` en GitHub; PR #1–#6 fusionados, ninguno abierto (2026-12-17). `.gitignore` incluye `*.jks`/`*.keystore`, `.idea/deviceManager.xml`, `.idea/vcs.xml`. |

### 3.1 Convención de idiomas — DECIDIDA por el autor

1. **Todo el código en inglés**: entidades, propiedades, tablas y columnas, funciones de DAO/repositorio/ViewModel, parámetros, rutas, comentarios.
2. **Textos de UI en inglés en `res/values/strings.xml`** (con `plurals`), nunca en Kotlin. Más adelante, selector de idioma con `values-<idioma>/strings.xml`; el mecanismo queda **por verificar** cuando se aborde.
3. Nombres de tabla: plural en minúsculas con guion bajo.
4. Ningún texto visible se guarda en la base: la versión original tiene `name = ""` y la UI muestra `R.string.version_original` vía `RecipeVersion.displayName()` (hecho).

## 4. Decisiones ya tomadas (no reabrir sin motivo)

- Todo el código y la UI en inglés; textos en `strings.xml` (sección 3.1).
- Cantidad de ingrediente como número y unidad como enumeración. Room guarda enumeraciones por nombre; renombrar o quitar un valor rompe los datos guardados (añadir es seguro). Lista cerrada en 22 valores (PR #2, `MeasurementUnit.kt`). Etiquetas visibles en `strings.xml` (con el selector, 2.4).
- Rutas de navegación conservan el sufijo `Screen` (`AppsScreens.MainScreen`, `NewRecipeScreen`, `RecipeDetailScreen`).
- Tema terracota con variantes oscuras y sin color dinámico (PR #4); pantallas según el diseño (PR #5).
- Git: un PR por tema, **siempre contra `main`, sin apilar**; `plans/` es local (`.git/info/exclude`).
- Fechas como `Long` (`Recipe.createdAt`).
- Imágenes en almacenamiento interno; en la base solo la ruta. **(propuesta)** Ruta **relativa** a `filesDir`.
- Versión 1 solo local, sin cuentas.
- Una nota general por versión (`RecipeVersion.notes`); la aclaración por ingrediente es `Ingredient.preparation` ("chopped").
- Porciones por versión (`RecipeVersion.servings`); la lista muestra las de la versión original.
- Calificación `rating: Int?` (null = sin calificar, escala 1–5).
- Al crear una receta se crea su versión original en una transacción (`createRecipeWithOriginal(recipe, servings)`), con `name = ""`.

## 5. Fases pendientes

Cada fase termina en algo que se puede ejecutar y comprobar. Dentro de cada fase: **los cambios de datos y lógica van antes (y en su propio PR) que la UI que los usa.**

### Fase 0: Asegurar el trabajo actual en Git — hecha

- [x] Índice limpio, código en inglés confirmado (`aad2498`).
- [x] `.idea/deviceManager.xml` y `.idea/vcs.xml` ignorados; `docs/` versionado.
- [x] PR #1 (`phase-1`) fusionado en `main`.
- [x] `plans/` es local por decisión del autor: excluido en `.git/info/exclude` (no en `.gitignore`).

### Fase 1.5: Limpieza de esquema antes de crecer — hecha (PR #2)

- [x] `MILIMETRO` → `MILLILITER`; idioma unificado; `Tag.id: Long = 0`; renombrados de columnas; `rating: Int?`; `servings` en `RecipeVersion`.
- [x] `fallbackToDestructiveMigration(dropAllTables = true)`; `version = 2`.
- [x] `exportSchema = true` con `ksp { arg("room.schemaLocation", ...) }`; `2.json` en Git.
- [x] Lista de unidades cerrada: 22 constantes, fijadas por `MeasurementUnitTest`.
- Regla vigente: **cada cambio de esquema sube `version`** y añade su JSON en `app/schemas/`.

### Diseño: tema y pantallas — hecho (PR #4, PR #5)

- [x] Tema Material 3 terracota, variantes oscuras (`DarkVariant`), sin color dinámico, Google Sans Flex, `MaterialTheme.miseColors` (PR #4).
- [x] Inicio, detalle y nueva receta según el diseño; `RecipeListItem` en lugar de `Card`; borrar con Undo; descartar con confirmación (PR #5).
- [x] PR #6 (`sync-main`): llevó #2–#5 a `main` (estaban apilados y quedaron fuera de `main`). Desde aquí, nada de PR apilados.
- [ ] Selector de tema oscuro dentro de la app (pendiente; sin fase asignada).

### Fase 2: Receta original completa (en curso)

**2.1 Pantalla de detalle — hecha** (PR #3 datos/lógica, PR #5 UI; plan en `plans/phase-1.5-2.1/plan.md`)
- [x] Datos: `observeRecipeDetail(id): Flow<RecipeDetail?>` (servings y tiempos de la versión original), en lugar de la propuesta `observeRecipeSummary`.
- [x] Lógica: `RecipeDetailViewModel(recipeId, repo)` con `Loading`/`NotFound`/`Content`, `Factory(context, recipeId)`.
- [x] Navegación: `toRoute<AppsScreens.RecipeDetailScreen>()`; las rutas conservan el sufijo `Screen` (decisión del autor).
- [x] Lista: `RecipeListItem` clicable con guarda de doble toque.
- [x] UI: detalle con top bar, tarjeta, chips y `StatsRow`; ingredientes en "—" hasta 2.2.
- [x] Pruebas: VM en JVM, DAO instrumentada, Compose instrumentada; `kotlinx-coroutines-test` 1.9.0.

**2.2 Capa de lectura con relaciones** — plan detallado en `plans/phase-2.2/plan.md`
- [ ] `VersionWithDetails`: `@Embedded` versión + `@Relation` ingredientes + `@Relation` pasos.
- [ ] `RecipeWithVersions`: receta + `@Relation` anidada a `List<VersionWithDetails>`.
- [ ] Consulta `@Transaction` que devuelve `Flow<RecipeWithVersions?>`; **sustituye a `observeRecipeDetail`** en `RecipeDetailViewModel`; `RecipeDetail` se borra.
- [ ] Orden: `@Relation` no aplica `ORDER BY`; el repositorio ordena versiones (original primero) e ingredientes/pasos por `position`.
- [ ] Sin cambio de esquema: los índices en `recipeId`/`versionId` ya existen; `version` sigue en 2.
- [ ] El detalle muestra el número real de ingredientes en `StatsRow` (lista visible de ingredientes y pasos: 2.4/2.5).
- [ ] Pruebas con `Room.inMemoryDatabaseBuilder`. `room-testing` solo hace falta para migraciones (fase 7).
- **Listo cuando:** una prueba instrumentada inserta receta, versión, 2 ingredientes y 2 pasos **con `position` invertido respecto al orden de inserción**, y la lectura los devuelve ordenados; `2.json` sin cambios.

**2.3 Escritura transaccional (datos, antes del formulario)**
- [x] DAO: `@Insert` para listas de `Ingredient` y `Step` (decidido por el autor: se adelantan en 2.2, P1).
- [ ] `@Transaction` que guarda receta + versión original + ingredientes + pasos.
- [ ] `@Transaction` para **actualizar** una versión (actualizar, borrar ingredientes/pasos y reinsertarlos).
- [ ] Editar receta: `updateRecipe` existe sin uso. Decidir qué hacer con `observeRecipeById` (sin uso).
- **Listo cuando:** una prueba instrumentada fuerza una excepción tras insertar la receta y comprueba que no queda ninguna fila.

**2.4 Formulario de ingredientes dinámicos**
- [ ] Estado del formulario en el ViewModel (`NewRecipeScreen` ya usa `rememberSaveable` para los campos simples; las listas dinámicas necesitan otro mecanismo).
- [ ] Muerte del proceso: `SavedStateHandle` con `CreationExtras.createSavedStateHandle()` (existe en lifecycle 2.11.0). Pregunta 8.
- [ ] Agregar, quitar y reordenar filas.
- [ ] Cantidad: punto y coma decimal y fracciones simples. `parseQuantity(text): Double?` con pruebas unitarias antes de la UI. Separador según locale **por verificar**.
- [ ] Unidades sin cantidad (`TO_TASTE`, `PINCH`): qué se guarda en `quantity` (propuesta: no se escalan).
- [ ] Selector de unidad con etiquetas de `strings.xml` (propuesta de etiquetas en `plans/phase-1.5-2.1/plan.md`, sección 4.2).
- [ ] El mismo formulario sirve para **editar** la receta original.
- **Listo cuando:** 5 ingredientes (uno con "1/2" y otro con "0,5"), girar sin perderlos, guardar, y verlos en el detalle en el mismo orden.

**2.5 Pasos y tiempos**
- [ ] Lista dinámica de pasos con orden y tiempo opcional (`Step.durationMin`).
- [ ] Tiempos de preparación y cocción (`RecipeVersion.prepTimeMin`, `cookingTimeMin`).
- [ ] Usa la función transaccional de 2.3.
- **Listo cuando:** se guarda una receta con 3 pasos y tiempos, y el detalle los muestra en orden con el tiempo total.

**2.6 Validaciones — junto con 2.4 y 2.5**
- [ ] Título obligatorio y sin solo espacios; al menos un ingrediente no vacío.
- [ ] Porciones y tiempos: enteros positivos con topes **(propuesta: porciones 1–100, tiempos 0–1440 min)**.
- [ ] Errores visibles bajo cada campo (hoy el campo de porciones marca `isError` sin texto).
- [ ] Mostrar al usuario el error de guardado (hoy solo `Log.e`, TODO en `RecipesViewModel`).
- [ ] Reglas en una función pura con pruebas unitarias.
- **Listo cuando:** pruebas unitarias cubren título vacío, solo espacios, porciones 0 y 101, tiempo negativo; y en la app no se puede guardar en esos casos.

**2.7 Foto del producto (candidata a fase propia)**
- [ ] Photo Picker primero; cámara después. Comportamiento en API < 30 **por verificar**.
- [ ] Nueva dependencia: Coil (versión **por verificar**).
- [ ] Copiar a almacenamiento interno, reducida, y guardar ruta **relativa**.
- [ ] Mostrar con Coil; imagen de reemplazo si falta.
- [ ] Borrar el archivo al borrar la receta o reemplazar la foto.
- [ ] `android:allowBackup="true"`: revisar `backup_rules`/`data_extraction_rules` (plantillas vacías).
- **Listo cuando:** la foto sigue tras forzar detención y el archivo desaparece de `files/` al borrar la receta.

**Fase 2 lista cuando:** se captura una receta completa, se edita, y se ve en detalle con ingredientes, pasos, tiempos y foto.

### Fase 3: Versiones y notas

- [ ] **Datos primero (PR propio):** `@Transaction` que copia la versión original con `isOriginal = false`, y borrado de versión que **rechace** borrar la original.
- [ ] Botón "Create my version".
- [ ] Editar ingredientes, pasos y tiempos de tu versión.
- [ ] Notas (`RecipeVersion.notes`).
- [ ] Foto de tu versión (reutiliza 2.7).
- [ ] Calificación 1 a 5 (`rating: Int?`).
- [ ] Varias versiones por receta; selector en el detalle (nombre con `displayName()`).
- [ ] Nombre por defecto para versiones nuevas (`name` vacío: ¿qué muestra `displayName()` para una versión personal sin nombre? por decidir).
- [ ] Confirmación antes de borrar (hoy la papelera borra al instante en `MainScreen`).
- **Listo cuando:** una receta tiene original y dos versiones tuyas con foto y notas; borrar una versión no toca las demás; intentar borrar la original no hace nada (prueba instrumentada).

### Fase 4: Comparación

- [ ] Función pura `compareIngredients(original, mine)`: agregado / quitado / cantidad distinta / unidad distinta. Con pruebas unitarias, antes de la pantalla.
- [ ] Coincidencia por nombre normalizado. Documentar casos límite.
- [ ] Pantalla lado a lado (en pantallas angostas, pestañas o vista apilada).
- [ ] Comparación de tiempos y fotos.
- **Listo cuando:** las pruebas cubren agregado, quitado, cantidad distinta, unidad distinta, sin cambios, nombre duplicado y mayúsculas/acentos.

### Fase 5: Uso en la cocina

- [ ] Escalar porciones (función pura con pruebas) a partir de `RecipeVersion.servings`.
- [ ] Conversión de unidades (g/oz/lb, ml/l/fl oz/cup/tbsp/tsp); no masa↔volumen. Taza US vs métrica por decidir. `PINCH`/`TO_TASTE` no se convierten.
- [ ] Modo "cooking": un paso a la vez, pantalla encendida (API en Compose **por verificar**).
- [ ] Temporizadores (servicio en primer plano o `AlarmManager`; permisos con targetSdk 36 **por verificar**).
- [ ] Permiso de notificaciones (Android 13+) en contexto.
- **Listo cuando:** en un teléfono con Android 14+, un temporizador de 1 minuto suena con la pantalla apagada y con la app cerrada desde recientes.

### Fase 6: Organización

- [ ] Búsqueda por título e ingrediente (`LIKE`; FTS solo si hay lentitud).
- [ ] Etiquetas y filtros. `category` es texto libre (pregunta 10).
- [ ] Favoritas: `Recipe.isFavorite` ya existe; falta UI y consulta.
- [ ] Lista de compras sumando cantidades iguales con la misma unidad.
- **Listo cuando:** con 20 recetas, cualquiera se encuentra en tres toques o menos; prueba unitaria de la suma de la lista de compras.

### Fase 7: Pulido y respaldo

- [ ] Migraciones reales de Room; quitar el fallback destructivo; pruebas con `room-testing` (`version.ref = "room"`) y `MigrationTestHelper` (esquemas como assets de androidTest; valorar pasar al plugin `androidx.room`, **por verificar** con AGP 9).
- [ ] Exportar e importar (JSON; ZIP con imágenes). `kotlinx-serialization-json` 1.7.3 ya está.
- [ ] Estados vacíos y manejo de errores.
- [ ] Accesibilidad: tamaños de texto, descripciones de contenido, áreas táctiles de 48 dp.
- [ ] Selector de idioma y traducciones `values-<idioma>/strings.xml`.
- [ ] Pruebas: DAOs, ViewModels y funciones puras.
- [ ] Release: `optimization { enable = false }`; si se activa, comprobar rutas `@Serializable` y Room (**por verificar**).
- [ ] Ícono, nombre final, `applicationId` definitivo (hoy `com.example.misenotes`), APK/AAB firmado.
- **Listo cuando:** instalas el build de release en otro teléfono y restauras tus recetas (con fotos) desde un archivo.

## 6. Transversal (aplica a todas las fases)

- **Idioma:** todo en inglés; textos solo en `strings.xml`; nada de literales de UI en Kotlin ni guardados en la base.
- **Estado en el ViewModel:** `UiState` por pantalla como `StateFlow`; eventos de una sola vez aparte (patrón ya usado: `isSaving` + `saved`).
- **Un ViewModel por pantalla (propuesta):** se empieza con el detalle (2.1). `RecipesViewModel` sigue compartido por lista y alta hasta 2.4.
- **Recolección de flujos:** `collectAsStateWithLifecycle` (ya en uso).
- **Navegación:** guardar contra doble toque con `dropUnlessResumed` (sin parámetros) o comprobando `Lifecycle.State.RESUMED` a mano cuando el callback recibe parámetros.
- **Hilt:** decidir antes de la fase 3.
- **Dependencias:** todas en el catálogo (hecho). Actualizaciones de versión en PR aparte, con decisión del autor.
- **Esquema:** cada cambio de entidad sube `version` y deja el JSON nuevo en `app/schemas/` (desde la Fase 1.5). **No capturar recetas reales** hasta la fase 7.
- **Git:** una rama y un PR por tema; datos/lógica antes que UI; **todos contra `main`, sin apilar** (regla del autor, 2026-12-17): el PR de UI se abre cuando su PR de datos ya está fusionado. No tener dos PR abiertos que cambien entidades o `RecipesDatabase` a la vez.
- **Pruebas mínimas:** `./gradlew :app:testDebugUnitTest`; DAO y Compose con `./gradlew :app:connectedDebugAndroidTest`.
- **Secretos:** nada de claves ni keystore en el repositorio.

## 7. Riesgos principales

| Riesgo | Efecto | Mitigación |
|---|---|---|
| PR apilados (como #2–#5) | El trabajo queda fuera de `main` y hace falta un PR de sincronización (#6) | Cada PR contra `main`; el siguiente se crea desde `main` tras el merge |
| Migraciones de Room tardías | Pérdida de datos al actualizar | `exportSchema` en la fase 1.5; migraciones en fase 7 |
| Cambiar el esquema sin subir `version` | La app se cierra al abrir la base | Subir versión o desinstalar; revisar el JSON en cada PR |
| Esquema exportado con argumento KSP no declarado como salida de Gradle | JSON desactualizado con caché | Revisión del JSON en cada PR de esquema; plugin en fase 7 |
| Renombrar enumeraciones tarde | Datos ilegibles | Cerrar `MeasurementUnit` en la fase 1.5; prueba que fija los nombres |
| Copia de versión sin transacción | Versiones a medias | `@Transaction` en el DAO |
| Imágenes huérfanas | Almacenamiento que crece | Borrar archivo al borrar o reemplazar |
| Rutas de imagen absolutas | Fotos rotas tras restaurar | Ruta relativa a `filesDir` |
| Borrado sin confirmación | Perder una receta de un toque | Diálogo de confirmación (fase 3) |
| Temporizador detenido por el sistema | Falla el uso principal | Opción técnica por verificar; teléfono real |
| Comparación por nombre | Falsos "agregado/quitado" | Normalizar nombres |
| Kotlin integrado de AGP 9 + KSP con opción experimental | Una actualización rompe la compilación | Actualizar AGP/KSP juntos en un PR aparte |
| compileSdk 37.1 con AGP 9.2.1 | Avisos o fallos sutiles | Bajar a 37 o subir AGP (por verificar) |
| Alcance | La app nunca se termina | Fases 1 a 4 son el producto mínimo |

## 8. Preguntas abiertas para el autor

1. ~~Idioma de identificadores~~ **Resuelta:** todo en inglés.
2. ¿Hilt ahora o después de la fase 3? **Recomendación:** después. Confianza 75 %.
3. ¿Fotos solo desde galería al inicio? **Recomendación:** sí, Photo Picker. Confianza 85 %.
4. ¿Compartir recetas antes de la fase 7? **Recomendación:** no. Confianza 70 %.
5. ¿Dispositivo físico con Android 14+ para temporizadores? **Recomendación:** sí. Confianza 90 %.
6. ~~`Ingredient.note`~~ **Resuelta:** renombrado a `preparation`.
7. ~~`rate`~~ **Resuelta:** `rating: Int?`.
8. ¿El formulario debe sobrevivir a la muerte del proceso? **Recomendación:** no en la fase 2. Confianza 65 %.
9. ~~Porciones por versión~~ **Resuelta:** `RecipeVersion.servings`.
10. Categoría: ¿texto libre o lista fija? **Recomendación:** texto libre con sugerencias. Confianza 60 %.
11. ~~¿Se versiona `plans/`?~~ **Resuelta:** no; `plans/` es local, excluido en `.git/info/exclude`.
12. ~~Fases 0 y 1.5~~ **Resuelta:** hechas (PR #1, #2).
13. ~~Nombres de columnas~~ **Resuelta:** aplicados en PR #1.
14. ~~`"Original"` en la base~~ **Resuelta:** `name = ""` + `displayName()`.
15. ~~`Tag.id`~~ **Resuelta:** `Long = 0`.
16. Actualizar versiones (AGP, navigation, BOM, serialization, Kotlin, targetSdk 37) y `material-icons-core`. **Recomendación:** PR aparte, AGP+Kotlin+KSP juntos, después de 2.1. Compatibilidades **por verificar**. Confianza 70 %.
17. ~~Preguntas de la fase 1.5/2.1~~ **Resuelta:** respondidas e implementadas (PR #2–#5; rutas conservan `Screen`).
18. Preguntas de la fase 2.2 (`plans/phase-2.2/plan.md`, sección 9): resueltas; el autor aprobó todas las recomendaciones.

**Confianza global:** ~90 % para 2.2; ~95 % con las respuestas de la sección 9 de `plans/phase-2.2/plan.md`.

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
- (Revisión 2, 2026-12-15) Todo el documento: nombres actualizados al inglés.
- (Revisión 2) Sección 3.1: convención de idiomas decidida por el autor.
- (Revisión 2) Sección 2: estado de Git; errata de la ruta corregida; números de línea.
- (Revisión 2) Sección 2/3 (#8): deprecación de `fallbackToDestructiveMigration()` verificada; lint y pruebas.
- (Revisión 2) Sección 4: `MILLILITER` hecho; falta `OUNCE`.
- (Revisión 2) Fase 0: pasos para limpiar el índice.
- (Revisión 2) Fase 1.5: `MILLILITER`, idioma, `dropAllTables = true`, `recetas.db` huérfano.
- (Revisión 2) 2.6: doble toque en Guardar.
- (Revisión 2) Fase 7: selector de idioma.
- (Revisión 2) Sección 7: riesgos de texto en la base y doble toque.
- (Revisión 2) Sección 8: preguntas 1, 11, 13, 14, 16.
- (Revisión 3, 2026-12-15) Cabecera: nota de revisión 3 y enlace a `plans/phase-1.5-2.1/plan.md`.
- (Revisión 3) Sección 2: reescrita según `aad2498` (PR #1 abierto, esquema v2, `RecipeSummary`, `isSaving`/`saved`, `rememberSaveable`, `dropUnlessResumed`, `collectAsStateWithLifecycle`); quitado el estado de stubs en el índice.
- (Revisión 3) Sección 3: #1 plugins y Room ya en el catálogo; #3/#4 APIs `toRoute`, `viewModelFactory`, `createSavedStateHandle` verificadas; #6–#9 valores reales; #8 opciones de exportación verificadas.
- (Revisión 3) Sección 3.1: punto 4 resuelto; punto 5 (renombrados) eliminado por hecho.
- (Revisión 3) Sección 4: `preparation`, `servings` por versión, `rating: Int?`, `name = ""` como decisiones.
- (Revisión 3) Fase 0: marcada hecha salvo fusionar PR #1.
- (Revisión 3) Fase 1.5: marcados hechos `Tag.id`, renombrados, `rating`, `servings`, `dropAllTables`; pendientes `exportSchema` y unidades con propuesta concreta.
- (Revisión 3) 2.1: reescrita con `observeRecipeSummary`, `RecipeDetailViewModel`, renombrado de rutas y pruebas.
- (Revisión 3) 2.2: sustituye a `observeRecipeSummary`; `room-testing` no necesario hasta fase 7.
- (Revisión 3) 2.4: `NewRecipeScreen` ya usa `rememberSaveable`; `createSavedStateHandle` verificado.
- (Revisión 3) 2.5: `minTime`/`timePrepMin` sustituidos por `durationMin`/`prepTimeMin`.
- (Revisión 3) 2.6: quitado el doble guardado (arreglado); añadido mostrar el error de guardado.
- (Revisión 3) Fases 3, 5, 6: `rating`, `servings`, `isFavorite`, unidades nuevas; nombre por defecto de versiones personales por decidir.
- (Revisión 3) Sección 6: quitados `create(..., onDone)` y `collectAsState` (corregidos); dependencias ya en el catálogo; regla de guarda de navegación con parámetros.
- (Revisión 3) Sección 7: quitados riesgos resueltos (índice, `"Original"`, doble toque); añadidos PR #1 sin fusionar y esquema exportado por argumento KSP.
- (Revisión 3) Sección 8: resueltas 6, 7, 9, 12, 13, 14, 15; 11 actualizada; nueva 17.
- (Revisión 4, 2026-12-17) Cabecera: nota de revisión 4 (PR #1–#6 fusionados; siguiente 2.2).
- (Revisión 4) Sección 2: reescrita según `main` `d9474b9`: Fases 0, 1.5 y 2.1 hechas, diseño aplicado, PR #6 de sincronización, `plans/` local.
- (Revisión 4) Sección 3: #8 `exportSchema = true`; #9 sin PR abiertos.
- (Revisión 4) Sección 4: lista de unidades cerrada (22), rutas con sufijo `Screen`, tema y diseño, regla de PR contra `main` sin apilar.
- (Revisión 4) Fase 0 y Fase 1.5 marcadas hechas; nueva entrada "Diseño" (PR #4, #5, #6) con el selector de tema oscuro pendiente.
- (Revisión 4) 2.1 marcada hecha con lo implementado (`observeRecipeDetail` en vez de `observeRecipeSummary`, `RecipeListItem` en vez de `Card`).
- (Revisión 4) 2.2: sustituye a `observeRecipeDetail`, sin cambio de esquema, número de ingredientes en `StatsRow`; enlace a `plans/phase-2.2/plan.md`.
- (Revisión 4) 2.3: `@Insert` de ingredientes y pasos propuesto para adelantarse a 2.2.
- (Revisión 4) Sección 6: regla de PR sin apilar.
- (Revisión 4) Sección 7: "PR #1 sin fusionar" sustituido por "PR apilados".
- (Revisión 4) Sección 8: 11, 12 y 17 resueltas; nueva 18; confianza actualizada.
