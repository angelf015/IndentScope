# Plan de implementación — ZenCode 2.0

**Fecha:** 2026-12-10
**Estado:** 2.0.0 publicada y en revisión de Marketplace; propuesta 2.1+ en revisión
**Versión objetivo:** `2.0.0`
**Rama de release:** `main`
**Referencias:** [Visión](vision.md) · [Auditoría](audit.md) · [ADR 0001](../adr/0001-zencode-identity.md) ·
[ADR 0002](../adr/0002-editor-feature-architecture.md) · [ADR 0003](../adr/0003-psi-language-strategy.md)

---

## 1. Objetivo y principios

Convertir IndentScope en **ZenCode 2.0** sin perder la continuidad técnica ni la confianza de los usuarios actuales.

Principios:

1. **No reescribir lo que funciona.** La guía actual se conserva y se encapsula; no se cambia su comportamiento en el
   rebranding.
2. **Primero lo verde.** 2.0.0 incluye solo funciones viables con APIs públicas y sin dependencias duras de lenguaje:
   Active Scope, Scope Highlight y Scope Navigation.
3. **PSI solo donde exista.** Method Focus y Context Highlight se diseñan como proveedores opcionales; no bloquean 2.0.0.
4. **Opt-in por defecto.** Toda función nueva empieza desactivada y se explica en la UI.
5. **Sin publicar hasta que esté estable.** No se crea tag, release ni entrada en Marketplace hasta pasar la puerta de
   release de 2.0.0.
6. **Compatibilidad primero.** Se conservan ID, almacenamiento, acciones, `sinceBuild=252`, `require-restart="true"` y la
   matriz 5/5.
7. **Medir antes de optimizar.** Cada fase pasa tests, cobertura y benchmarks.

---

## 2. Estado de partida

| Hecho | Valor |
| --- | --- |
| Versión publicada | IndentScope 1.5.0 |
| ID / ficha | `com.access.IndentScope` / Marketplace `35438` |
| Tests | 177, 0 fallos |
| Benchmarks | 3, todos bajo el límite |
| Cobertura | 91,5 % líneas / 67,7 % ramas |
| Compatibilidad | 5/5 IDE, sin APIs internas/deprecated |
| Dependencia base | `com.intellij.modules.platform` |
| Settings | 18 campos; global + proyecto |
| CI | `Build` en main/PR/schedule/manual; `Release` en tags |

La auditoría completa está en [audit.md](audit.md).

---

## 3. Alcance de 2.0.0

### Incluido

- Rebranding visible a **ZenCode** (nombre, icono, textos, README, ficha).
- Ajustes movidos a **Settings → Editor → ZenCode** y **Settings → Editor → ZenCode (Project)**.
- Extracción mínima de `EditorFeature` / `FeatureRegistry`.
- Active Scope como primera feature, con comportamiento equivalente a 1.5.0.
- **Scope Highlight** (ZC-02).
- **Scope Navigation** (ZC-05).
- Migración transparente desde 1.5.0.
- Documentación y changelog de 2.0.0.

### Fuera de 2.0.0

- Method Focus y Context Highlight (requieren PSI; van a 2.1.0+).
- Smart Folding (amarillo; 2.1.0+ tras spike).
- Cursor Focus y Zen Profiles (2.2.0+).
- Method Separator, Smart Gutter, Smart Hints y Focus Tabs (rojo/spike; probablemente no se implementan).
- Per-language profiles.
- Cambios de ID, paquete, almacenamiento o IDs de acciones.

---

## 4. Fases

### Fase 0 — Auditoría y decisiones (completada)

**Objetivo:** separar hechos de hipótesis y decidir el alcance.

Entregables:

- [x] `docs/zencode/audit.md`
- [x] `docs/adr/0001-zencode-identity.md`
- [x] `docs/adr/0002-editor-feature-architecture.md`
- [x] `docs/adr/0003-psi-language-strategy.md`
- [x] `docs/performance.md`
- [x] `docs/compatibility.md`
- [x] `docs/zencode/vision.md`
- [x] `docs/zencode/plan.md`

**Puerta de salida:** decisiones de la sección 10 resueltas y Fase 1 autorizada.

---

### Fase 1 — Rebranding y base de features (2.0.0)

**Objetivo:** que el plugin se llame ZenCode, viva en Editor y tenga la arquitectura mínima para añadir features sin
romper la guía actual.

#### 1.1. Caracterización y red de seguridad

- [x] Congelar el comportamiento de 1.5.0 con los 177 tests existentes como red de caracterización.
- [x] Ejecutar `./gradlew test performanceTest koverVerify ktlintCheck` y guardar la línea base.
- [x] Documentar los IDs y el almacenamiento que no se pueden cambiar (ver ADR 0001).

#### 1.2. Contrato de features

- [x] Crear `EditorFeature`, `EditorFeatureContext` y `FeatureRegistry` con el contrato mínimo del ADR 0002.
- [x] Añadir tests unitarios del registry (alta, baja, disponibilidad, aislamiento de fallos).
- [x] Convertir Active Scope en la primera feature.
- [x] Verificar que los 177 tests actuales siguen pasando sin cambios funcionales.
- [x] Añadir un test que demuestre que un fallo de una feature no rompe la guía.

#### 1.3. Settings en Editor

- [x] Cambiar `applicationConfigurable parentId="tools"` a `parentId="editor"`.
- [x] Cambiar `projectConfigurable parentId="tools"` a `parentId="editor"`.
- [x] Cambiar `SettingsCategory.TOOLS` a `SettingsCategory.CODE` en los servicios de settings. `SettingsCategory`
      clasifica las opciones para Backup & Sync, no la ubicación en el diálogo; no existe `EDITOR`, y `CODE` es la
      categoría que usa el IDE para opciones del editor.
- [x] Conservar los IDs `com.access.IndentScope.settings` y `com.access.IndentScope.projectSettings`.
- [x] Actualizar los textos de ayuda que mencionan `Settings → Tools`.
- [x] Actualizar los tests que afirman la ubicación en Tools.
- [x] Verificar que los ajustes existentes se cargan sin migración (`indentScope.xml` e `indentScopeProject.xml`).

#### 1.4. Rebranding visible

- [x] Cambiar `<name>` a `ZenCode` en `plugin.xml`.
- [x] Conservar `<id>com.access.IndentScope</id>`.
- [x] Actualizar la descripción bilingüe de `plugin.xml`.
- [x] Actualizar los textos de UI del bundle: nombre, acciones, barra de estado, diagnóstico y ajustes.
- [x] Mantener los IDs de acciones (`IndentScope.ToggleGuide`, `IndentScope.DiagnoseGuide`) y el widget
      (`IndentScope.status`).
- [x] Decidir si los nombres internos de clases (`IndentScope*`) se conservan en 2.0.0: **sí**, para reducir riesgo.
      Se pueden renombrar en una limpieza posterior.
- [x] Actualizar `README.md`, `README.es.md`, `CHANGELOG.md`, `PUBLISHING.md`, `ROADMAP.md` y `TODO.md`.
- [x] Añadir «ZenCode — formerly IndentScope» en la primera release y en la descripción del plugin.

#### 1.5. Icono

- [x] Diseñar un icono original de ZenCode con el concepto **`{Z}`** (llaves de scope + Z), geométrico y sin texto
      adicional.
- [x] Crear `pluginIcon.svg` y `pluginIcon_dark.svg` a 40 × 40, con padding y contraste en ambos temas.
- [x] Validar a 40 px y en tamaño ampliado, en tema claro y oscuro.
- [x] Verificar que no se parece a un logo de JetBrains ni al icono por defecto de la plantilla.
- [x] Sustituir los archivos en `src/main/resources/META-INF/`.

#### 1.6. Migración y compatibilidad

- [ ] Probar la actualización desde 1.5.0 en una instancia real. La compatibilidad del esquema y de los archivos
      `indentScope.xml` / `indentScopeProject.xml` ya está cubierta por tests automatizados. Usa la checklist de
      [validación](validation.md) y el candidato `ZenCode-2.0.0.1.zip`.
- [x] Verificar que `indentScope.xml` y `.idea/indentScopeProject.xml` se conservan (tests de almacenamiento).
- [x] Verificar que el toggle y el diagnóstico siguen funcionando (suite de plataforma).
- [x] Ejecutar la matriz 5/5 con `verifyPlugin -PverifyAndroidStudio` (5/5 compatible).
- [x] Ejecutar `performanceTest` y comparar con la línea base (sin regresión).

#### 1.7. Documentación

- [x] Documentar la nueva ubicación de ajustes.
- [x] Documentar la continuidad del ID y de la configuración.
- [x] Actualizar capturas y GIF en una instancia limpia, con el codo inferior corregido y el tema original.
- [x] Revisar que el README público no prometa funciones que aún no existen.

**Puerta de salida de Fase 1:**

- [x] El plugin se llama ZenCode y conserva ID, settings, acciones y compatibilidad.
- [x] La guía se comporta igual que en 1.5.0 (suite de caracterización en verde).
- [x] No hay features nuevas activadas por defecto.
- [x] Tests, cobertura, benchmarks y verifier en verde.

---

### Fase 2 — Scope Highlight (2.0.0)

**Objetivo:** resaltar visualmente el rango del scope actual con el color del esquema, sin sustituir la guía.

- [x] Definir el comportamiento exacto: bandas de línea completa desde la línea de apertura hasta la de cierre. Las
      bandas evitan los bordes verticales que deja un rango de texto multilínea en cada línea.
- [x] Implementar el highlighter opt-in, desactivado por defecto (`ScopeHighlightFeature`).
- [x] Respetar el color del esquema y la opacidad; capa 2999, por debajo de diagnósticos y selección.
- [x] Integrarlo con `ScopeAnalysisCache` sin duplicar el escaneo.
- [x] Añadir ajuste en **Settings → Editor → ZenCode** (global y por proyecto).
- [x] Añadir tests de rango, color, solapamiento, caret primario, override de proyecto y caché compartida.
- [x] Actualizar diagnóstico y documentación.
- [x] Revisar accesibilidad y contraste (opacidad 5–40 %, capa bajo diagnósticos y selección).

**Puerta de salida:** Scope Highlight es útil, opt-in, no interfiere con la guía y no añade un escaneo por caret.

---

### Fase 3 — Scope Navigation (2.0.0)

**Objetivo:** navegar por el ámbito actual sin depender de PSI.

Acciones propuestas:

- Ir al inicio del scope.
- Ir al final del scope.
- Ir al scope padre.
- Ir al scope anterior/siguiente entre hermanos.
- Ir al método anterior/siguiente (si el detector puede identificarlo; si no, dejar para PSI).

Tareas:

- [x] Diseñar las acciones y sus IDs estables (`ZenCode.MoveToScopeStart`, `MoveToScopeEnd`, `MoveToParentScope`,
      `MoveToPreviousSiblingScope`, `MoveToNextSiblingScope`).
- [x] Implementarlas sobre el detector actual y el caret primario.
- [x] Añadirlas a Find Action y Keymap; sin atajos predeterminados.
- [x] Documentar IdeaVim y ejemplos de keymap.
- [x] Añadir tests de navegación en bloques, paréntesis, corchetes y scopes por indentación.
- [x] Añadir tests de casos límite: caret en blanco, scope de una línea, pliegues, varios cursores.

**Puerta de salida:** las acciones son predecibles, no rompen el caret ni la selección y funcionan en los lenguajes
soportados por el detector.

---

### Fase 4 — Estabilización y release 2.0.0

**Objetivo:** congelar, verificar y preparar el primer release público.

- [x] Congelar features; solo correcciones.
- [x] Ejecutar la suite completa y la matriz 5/5.
- [x] Medir benchmarks y comparar con 1.5.0.
- [x] Revisar accesibilidad y textos; capturas y GIF regenerados en una instancia limpia.
- [ ] Probar en una instancia limpia de IntelliJ IDEA 2025.2.6.3 y 2026.2.3.
- [ ] Probar la actualización desde 1.5.0 con settings reales.
- [x] Actualizar `CHANGELOG.md` con `[2.0.0]`.
- [x] Actualizar `gradle.properties` a `2.0.0` en el commit de release.
- [x] Crear el commit de release local.
- [x] Crear el tag `v2.0.0`, hacer push y publicar.
- [x] Publicar en Marketplace y GitHub Release.
- [ ] Aceptación de la revisión de Marketplace.

**Puerta de release:**

- [x] `./gradlew clean build buildPlugin verifyPluginStructure ktlintCheck koverVerify`
- [x] `./gradlew verifyPlugin -PverifyAndroidStudio`
- [x] 221 tests y 3 benchmarks en verde.
- [x] Sin APIs internas/deprecated.
- [ ] Instancia limpia y actualización desde 1.5.0 verificadas.
- [x] README, README.es, CHANGELOG y ficha coherentes.
- [ ] ZIP firmado y SHA-256 verificados en la GitHub Release.

---

## 5. Después de 2.0.0

Estas fases no bloquean 2.0.0. Se confirman después de la primera release estable.

> **Propuesta 2.1+ en revisión:** [roadmap-2.1.md](roadmap-2.1.md). Antepone el Semantic Scope Engine, divide 2.1 en
> 2.1.0 (textual + hijo) y 2.1.x (PSI + método/clase), y mueve Method Focus a 2.2. No sustituye este plan hasta que el
> mantenedor la apruebe.

### 2.1.0 — Method Focus y Smart Folding

> Propuesta anterior. [roadmap-2.1.md](roadmap-2.1.md) propone anteponer el motor semántico, dividir 2.1 en 2.1.0 y
> 2.1.x, y mover Method Focus a 2.2; pendiente de aprobación.

- [ ] Spike de Method Focus con PSI de Java/Kotlin: proveedor, read action, caché y conflictos con diagnósticos.
- [ ] Implementar Method Focus solo donde haya proveedor; empezar por énfasis positivo, no por atenuar todo.
- [ ] Spike de Smart Folding: plegado manual del scope actual y restauración segura.
- [ ] Evaluar Zen Profiles (snapshots de settings) si no complica el modelo global/proyecto.
- [ ] Documentar limitaciones por lenguaje.
- [ ] Release 2.1.0 si las puertas pasan.

### 2.2.0 — Cursor Focus, Context Highlight y perfiles

- [ ] Cursor Focus opt-in, con cuidado en selección, búsqueda y rendimiento.
- [ ] Context Highlight con PSI, opt-in y sin competir con el resaltado nativo de usos.
- [ ] Zen Profiles si no entró en 2.1.0.
- [ ] Revisión de accesibilidad y rendimiento.
- [ ] Release 2.2.0 si las puertas pasan.

### Spikes de funciones rojas

- [ ] Smart Gutter: comprobar si las APIs públicas permiten controlar marcas de terceros sin efectos secundarios.
- [ ] Smart Hints: comprobar si se pueden ocultar hints de otros plugins con APIs públicas.
- [ ] Focus Tabs: comprobar si se puede hacer sin APIs internas ni cambios globales agresivos.
- [ ] Method Separator: documentar la función nativa del IDE y no implementar una duplicada.

Si un spike no demuestra viabilidad y valor, se documenta como descartado. No se promete en README ni Marketplace.

---

## 6. Backlog resumido

| ID | Feature | Estado | Release | Dependencia |
| --- | --- | --- | --- | --- |
| ZC-01 | Active Scope | Verde | 2.0.0 | Ninguna; ya existe |
| ZC-02 | Scope Highlight | Verde | 2.0.0 | Editor API |
| ZC-05 | Scope Navigation | Verde | 2.0.0 | Detector actual |
| ZC-03 | Method Focus | Amarillo | 2.1.0 | PSI Java/Kotlin |
| ZC-06 | Smart Folding | Amarillo | 2.1.0 | Spike de folding |
| ZC-12 | Zen Profiles | Verde más adelante | 2.1.0/2.2.0 | Settings |
| ZC-10 | Cursor Focus | Amarillo | 2.2.0 | Editor API |
| ZC-11 | Context Highlight | Amarillo + PSI | 2.2.0 | PSI Java/Kotlin |
| ZC-04 | Method Separator | Rojo/nativo | — | No implementar |
| ZC-07 | Smart Gutter | Rojo/spike | — | APIs públicas dudosas |
| ZC-08 | Smart Hints | Rojo/spike | — | APIs públicas dudosas |
| ZC-09 | Focus Tabs | Rojo/spike | — | APIs internas/globales |

---

## 7. Estrategia de release y ramas

- **Desarrollo:** `feat/zencode-2.0` como rama de integración local; ramas cortas por fase si hace falta.
- **Commits:** locales; el agente no hace push, tag ni publicación sin autorización explícita.
- **Versión:** `gradle.properties` sigue en `1.5.0` hasta el commit de release de 2.0.0.
- **Changelog:** los cambios se acumulan en `[Unreleased]`; la sección `[2.0.0]` se crea al cerrar.
- **Tags:** solo `v2.0.0` cuando el usuario lo autorice.
- **Marketplace:** solo después de la puerta de release y con autorización.
- **Post-2.0.0:** releases incrementales 2.1.0, 2.2.0, etc. con el mismo proceso.

---

## 8. Estrategia de pruebas

### Tests existentes

- 221 tests: 137 de plataforma, 79 puros y 5 de recursos.
- 3 benchmarks en `performanceTest`.
- Cobertura mínima: 80 % líneas / 50 % ramas.

### Tests nuevos por fase

| Fase | Tests |
| --- | --- |
| 1 | Contrato de features, registry, migración de settings, nombre/icono, ubicación Editor, actualización desde 1.5.0. |
| 2 | Rango de Scope Highlight, color, solapamiento, opt-in, rendimiento. |
| 3 | Navegación en bloques/paréntesis/corchetes, scopes por indentación, caret en blanco, folds, multcaret. |
| 2.1.0 | Method Focus con Java/Kotlin y ausencia de proveedor; folding seguro. |
| 2.2.0 | Cursor Focus, Context Highlight, perfiles. |

### Verificación manual

- Instancia limpia de IntelliJ IDEA 2025.2.6.3 y 2026.2.3.
- Actualización desde 1.5.0 con settings personalizados.
- Tema claro/oscuro, HiDPI, soft wrap, folds, consola/diff/preview.
- Android Studio si hay cambios en APIs de plataforma.

---

## 9. Documentación

- `README.md` / `README.es.md`: nombre, instalación, ajustes en Editor, features nuevas y limitaciones.
- `CHANGELOG.md`: sección 2.0.0 con rebranding y features verdes.
- `PUBLISHING.md`: proceso de release 2.0.0 y cambio de nombre.
- `ROADMAP.md`: 2.0.0 y fases posteriores.
- `TODO.md`: seguimiento interno; no se publica en Marketplace.
- `docs/zencode/`: visión, auditoría, plan y ADR.
- `docs/performance.md` y `docs/compatibility.md`: referencias técnicas.

---

## 10. Decisiones pendientes

1. ¿Se confirma que 2.0.0 incluye rebranding + Scope Highlight + Scope Navigation, y deja Method Focus/Context
   Highlight para 2.1.0+?
2. ¿Se acepta `Settings → Editor → ZenCode` como ubicación definitiva?
3. ¿Se acepta que el icono sea **`{Z}`**, sin texto adicional?
4. ¿Se acepta que Method Focus y Context Highlight solo estén disponibles donde exista proveedor PSI (Java/Kotlin al
   principio)?
5. ¿Se confirma que Method Separator, Smart Gutter, Smart Hints y Focus Tabs no entran en 2.0.0?
6. ¿Se autoriza empezar la Fase 1 en la rama `feat/zencode-2.0`?

---

## 11. Próximos pasos inmediatos

1. Revisar y aprobar este plan y la auditoría.
2. Resolver las decisiones de la sección 10.
3. Crear la base de `EditorFeature` / `FeatureRegistry` con tests.
4. Convertir Active Scope sin cambiar comportamiento.
5. Mover settings a Editor y actualizar tests.
6. Cambiar nombre, textos e icono.
7. Ejecutar la puerta de Fase 1.

No se toca `gradle.properties`, no se crea tag y no se publica nada hasta la puerta de release de 2.0.0.
