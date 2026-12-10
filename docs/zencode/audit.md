# Auditoría técnica — ZenCode 2.0

**Fase:** 0 — auditoría y decisiones
**Fecha de corte:** 2026-12-10
**Rama:** `feat/zencode-2.0`
**Commit base:** `1bb1750` (`CI: evitar el build duplicado en tags`)
**Versión auditada:** IndentScope 1.5.0
**Alcance:** inventario real del plugin, viabilidad del rebranding y go/no-go inicial por funcionalidad. Esta fase no
modifica código, versión, nombre, iconos ni publicación.

---

## 1. Resumen ejecutivo

La base es sólida y el rebranding es viable sin romper la continuidad técnica:

- El plugin publicado es **IndentScope 1.5.0**, con ID técnico `com.access.IndentScope`, ficha de Marketplace `35438` y
  vendor **NeoPlus**.
- La suite tiene **177 tests** y **3 benchmarks**, todos en verde en la última ejecución registrada. La cobertura
  documentada es **91,5 % de líneas** y **67,7 % de ramas**.
- La matriz de compatibilidad está verificada en **5/5 IDE**: IntelliJ IDEA 2025.2.6.3, 2025.3.6.1, 2026.1.5,
  2026.2.3 y Android Studio 2026.2.1.8.
- El detector actual es **textual + brace matcher de la plataforma**. No hay dependencia dura de Java, Kotlin ni de un
  lenguaje concreto. Eso permite conservar las funciones visuales en todos los IDE compatibles.
- El cambio de nombre visible **no exige cambiar el ID, el paquete, los archivos de estado ni los IDs de acciones**.
  Marketplace permite cambiar `<name>` y publicar una versión nueva manteniendo `<id>`.
- Las funciones verdes (Active Scope, Scope Highlight, Scope Navigation y, más adelante, Zen Profiles) no necesitan PSI
  específico. Las funciones semánticas (Method Focus, Context Highlight) sí, y deben diseñarse como proveedores
  opcionales para no degradar la compatibilidad actual.
- Varias funciones del documento de visión no son viables con APIs públicas o no aportan frente a funciones nativas:
  Method Separator, Smart Gutter, Smart Hints y Focus Tabs quedan en **rojo/spike** y no entran en 2.0.

**Conclusión:** se puede iniciar la Fase 1 (rebranding + base de features) después de cerrar las decisiones de la
sección 9. La Fase 0 no requiere tocar código.

---

## 2. Identidad y estado de publicación

| Dato | Valor actual |
| --- | --- |
| Nombre visible | IndentScope |
| ID técnico | `com.access.IndentScope` |
| Paquete Kotlin | `com.access` |
| Vendor | NeoPlus (organización Marketplace `19807`; no verificada) |
| Marketplace | [plugin 35438](https://plugins.jetbrains.com/plugin/35438-indentscope) |
| Versión publicada | 1.5.0 (aprobada; `since=252.0`, `until` vacío) |
| Descargas acumuladas | 356 según API de Marketplace (2026-12-10) |
| Licencia | Apache 2.0 |
| Repositorio | [angelf015/IndentScope](https://github.com/angelf015/IndentScope) |
| Requisito de reinicio | `require-restart="true"` |
| Dependencia declarada | Solo `com.intellij.modules.platform` |

La ficha de Marketplace tiene **una etiqueta (`Miscellaneous`)** y una captura; el repositorio no tiene descripción,
homepage ni topics, y Discussions está desactivado. Son carencias de marketing/comunidad, no bloqueos técnicos.

### 2.1. Cambio de nombre: procedimiento confirmado

La documentación y el soporte de JetBrains confirman el procedimiento:

1. Cambiar `<name>` en `src/main/resources/META-INF/plugin.xml`.
2. **No cambiar `<id>`**: el ID es el identificador persistente y no se puede alterar entre versiones.
3. Publicar una versión nueva; los usuarios existentes reciben la actualización como el mismo plugin.
4. La URL de Marketplace conserva el ID numérico; la parte descriptiva de la URL se genera a partir del nombre y puede
   cambiar. Los enlaces antiguos deben comprobarse después de la primera publicación con el nombre nuevo.

Referencias: [cambio de nombre](https://intellij-support.jetbrains.com/hc/en-us/community/posts/360009304339-How-Do-I-Rename-My-Plugin),
[ID persistente](https://intellij-support.jetbrains.com/hc/en-us/community/posts/6373603871122-Change-plugin-id) y
[buenas prácticas de la ficha](https://plugins.jetbrains.com/docs/marketplace/best-practices-for-listing.html#plugin-name).

### 2.2. Disponibilidad del nombre «ZenCode»

Búsqueda realizada el 2026-12-10 en la API de Marketplace:

- No aparece un plugin con el nombre exacto **ZenCode**.
- El resultado más cercano es **Zencoder** (`ai.zencoder.plugin`), un agente de código con IA.
- En la búsqueda «Zen Code» aparecen **ZenUML Support**, **Code Zenify**, **ZenWavePlatform**, **ZenStack Language
  Tools**, **Zen Theme**, **Zenbones Dark** y otros nombres de la familia «Zen».

Esto indica que no hay una colisión exacta conocida, pero **no sustituye una comprobación legal de marca**. «Zen» es un
término muy usado y JetBrains puede rechazar un nombre si considera que induce confusión o infringe una marca de
terceros. Antes de publicar 2.0.0 hay que confirmar la disponibilidad comercial y el criterio de revisión de Marketplace.

### 2.3. Icono

Requisitos aplicables al nuevo icono:

- SVG de **40 × 40 px**, con al menos **2 px de padding transparente** (la parte visible cabe en 36 × 36).
- `pluginIcon.svg` para tema claro y `pluginIcon_dark.svg` para tema oscuro; ambos en `src/main/resources/META-INF/`.
- Debe ser original, legible a 40 px y 80 px, y no puede parecerse a un logo de JetBrains ni al logo por defecto de la
  plantilla.
- El icono actual es específico de IndentScope (guía y niveles de scope). El rebranding exige un icono nuevo, no una
  simple recolocación del texto.

Referencia: [Plugin Logo](https://plugins.jetbrains.com/docs/intellij/plugin-icon-file.html) y
[criterios de aprobación](https://plugins.jetbrains.com/docs/marketplace/jetbrains-marketplace-approval-guidelines.html).

---

## 3. Inventario funcional actual

### 3.1. Funciones de usuario

| Área | Estado actual |
| --- | --- |
| Guía del scope actual | Detecta el scope que contiene el caret y dibuja un corchete redondeado desde la apertura hasta el cierre. |
| Ámbitos contenedores | Opt-in; hasta 10 guías, 3 por defecto, con atenuación progresiva. |
| Animación | Opt-in; fundido de 150 ms al cambiar de scope. |
| Tipos de scope | Bloques `{}`, paréntesis `()` y corchetes `[]`, activables por separado. |
| Scopes sin llave | Soporta ámbitos por indentación (por ejemplo, `def`/`class` de Python) y finaliza en la última línea del cuerpo. |
| Columna 0 | Opt-in y desactivado por defecto; dibuja una línea vertical sin brazos para no invadir la declaración. |
| Guías nativas | Se ocultan solo mientras la guía propia está activa; se restaura el valor por editor al desactivar. |
| Editores auxiliares | Consola, diff y preview son opt-in; los editores principales siempre están incluidos. |
| Pliegues, soft wrap, HiDPI y varios cursores | Cubiertos por tests de plataforma y geometría. |
| Diagnóstico | **Tools → Why Is the IndentScope Guide Not Shown?** con checks de ajustes, editor, scope, pliegue y herencia; informe copiable. |
| Barra de estado | Widget con toggle y tooltip; ID `IndentScope.status`. |
| Ajustes globales | **Settings → Tools → IndentScope**, con borrador y Apply/Cancel. |
| Ajustes por proyecto | **Settings → Tools → IndentScope (Project)**, con herencia global por defecto y almacenamiento en `.idea/indentScopeProject.xml`. |
| Apariencia | Presets Default/Compact/High contrast, opacidad, grosor, radio y color personalizado. |
| Color | `INDENT_SCOPE_GUIDE` en **Settings → Editor → Color Scheme → IndentScope**; resolución tema → color del esquema → fallback. |
| Idiomas de UI | Inglés y español. |

### 3.2. Acciones, IDs y puntos de extensión

| Elemento | ID / valor | Nota |
| --- | --- | --- |
| Acción de toggle | `IndentScope.ToggleGuide` | Estable; usado por IdeaVim. |
| Acción de diagnóstico | `IndentScope.DiagnoseGuide` | Menú Tools. |
| Configurable global | `com.access.IndentScope.settings` | `parentId="tools"` actualmente. |
| Configurable de proyecto | `com.access.IndentScope.projectSettings` | `parentId="tools"` actualmente. |
| Widget de estado | `IndentScope.status` | `StatusBarWidgetFactory`. |
| Clave de color | `INDENT_SCOPE_GUIDE` | `TextAttributesKey`. |
| Almacenamiento global | `indentScope.xml` | `IndentScopeSettings`. |
| Almacenamiento de proyecto | `.idea/indentScopeProject.xml` | `IndentScopeProjectSettings`. |
| Bundle | `messages.IndentScopeBundle` | Inglés base + `_es`. |

**Decisión de compatibilidad:** estos IDs se conservan en 2.0.0. Cambiarlos rompería IdeaVim, configuraciones
existentes y proyectos que ya tengan `.idea/indentScopeProject.xml`.

---

## 4. Inventario técnico

### 4.1. Stack y estructura

| Aspecto | Valor |
| --- | --- |
| Lenguaje | Kotlin |
| JDK | 21 (`jvmToolchain(21)`) |
| Build | Gradle Kotlin DSL + IntelliJ Platform Gradle Plugin 2.20.1 |
| `sinceBuild` | `252` (IntelliJ Platform 2025.2) |
| `untilBuild` | Sin límite |
| Artefacto | `build/distributions/IndentScope-<version>.zip`; la release usa `-signed.zip` |
| Tamaño de referencia | ZIP firmado 1.5.0: 177 KB |
| Código principal | 23 archivos Kotlin, 3 702 líneas |
| Tests | 12 archivos, 177 tests |
| Benchmarks | 3 tests en `src/performanceTest` |

### 4.2. Componentes principales

| Componente | Responsabilidad |
| --- | --- |
| `CurrentScopeIndentGuideFactoryListener` | Recibe editores creados/liberados y registra editores ya abiertos al instalar en caliente. |
| `IndentScopeService` | Servicio de aplicación; mantiene un controller por editor, coordina settings y guías nativas, confina operaciones al EDT. |
| `CurrentScopeIndentGuideController` | Ciclo de vida por editor: caret, documento, foco, folding, caché, animación, highlighter y política de guías nativas. |
| `ScopeDetector` | Resuelve el scope actual y la cadena de ámbitos contenedores a partir de líneas, indentación y brackets. |
| `BracketScanner` / `TextBracketScanner` | Usa el brace matcher de la plataforma cuando existe; fallback lexical para texto plano y lenguajes sin matcher. |
| `TextBracketIndex` | Indexa strings, comentarios y pares de brackets una vez por snapshot del documento. |
| `ScopeAnalysis` | Agrupa detector, líneas y scanner para reutilizar el índice mientras no cambie el documento. |
| `ActiveIndentGuideRenderer` | Pinta el corchete redondeado, soft wrap, column 0, HiDPI y atenuación. |
| `IndentScopeSettings` | Estado global persistente; 18 campos; normalización y notificación por message bus. |
| `IndentScopeProjectSettings` | Override por proyecto con herencia; estado en `.idea/indentScopeProject.xml`. |
| `IndentScopeConfigurable` / `IndentScopeProjectConfigurable` | Paneles de ajustes con borrador y validación. |
| `GuideDiagnostics` | Checks puros + recopilación de entorno para el informe copiable. |
| `IndentScopeStatusBarWidgetFactory` | Widget de estado y toggle. |
| `IndentScopeColors` / `IndentScopeColorSettingsPage` | Color por esquema y página de color. |

### 4.3. Flujo de datos

```text
EditorFactoryListener
  → IndentScopeService (registro por editor, EDT)
    → CurrentScopeIndentGuideController
      → ScopeAnalysis (caché por modificationStamp, tabSize, openers y archivo)
        → ScopeDetector
          → BracketResolver (BracketScanner o TextBracketScanner)
      → ActiveIndentGuideRenderer
        → RangeHighlighter en el editor
```

Los cambios de settings se publican por `IndentScopeSettingsListener.TOPIC`; el servicio recrea o actualiza los
controllers y cada controller reaplica la política de guías nativas.

### 4.4. Uso actual de PSI

El plugin usa PSI de forma limitada y **no depende de Java ni de Kotlin**:

- `BracketScanner` obtiene el `PsiFile` con `PsiDocumentManager` para conocer `FileType` y `Language`, y delega en
  `BraceMatchingUtil` cuando hay matcher.
- `GuideDiagnostics` usa `PsiDocumentManager` para mostrar el nombre del lenguaje en el informe.
- No hay imports de `JavaPsiFacade`, `KtFile`, `KotlinPsi` ni APIs específicas de un lenguaje.
- El fallback textual cubre los lenguajes sin matcher y los editores sin PSI.

Esto es importante para el diseño de features semánticas: **PSI genérico** está disponible en la plataforma, pero
**PSI de Java/Kotlin** requiere el plugin de lenguaje correspondiente. La solución no puede ser una dependencia dura.

### 4.5. Modelo de settings

`IndentScopeSettings.State` tiene 18 campos:

```text
enabled, keepNativeGuides, showOnlyInActiveEditor, showColumnZeroGuide,
showEnclosingScopes, maxEnclosingScopes, animateScopeChanges,
showBraceScopes, showParenScopes, showBracketScopes,
showInConsoleEditors, showInDiffEditors, showInPreviewEditors,
strokeWidth, cornerRadius, opacityPercent, customColorEnabled, customColorRgb
```

Propiedades del modelo:

- El estado global vive en `indentScope.xml`; el de proyecto en `.idea/indentScopeProject.xml`.
- Los proyectos heredan por defecto (`useGlobalSettings = true`).
- `loadState` normaliza rangos; los campos nuevos reciben valores por defecto sin migración explícita.
- `noStateLoaded` migra el toggle legacy `IndentScope.enabled` desde `PropertiesComponent`.
- Los configurable editan un borrador y solo aplican al confirmar.

**Implicación para 2.0:** el esquema es aditivo y seguro para añadir flags de nuevas features. No se debe renombrar ni
borrar ningún campo existente. Si una feature necesita un modelo por lenguaje, debe ser un estado nuevo y opcional, no
una modificación destructiva del estado actual.

---

## 5. Calidad, rendimiento y compatibilidad

### 5.1. Tests

| Suite | Tests | Tipo |
| --- | ---: | --- |
| `ScopeDetectorTest` | 44 | Puro |
| `IndentScopeDetectionTest` | 30 | Plataforma |
| `IndentScopeSettingsTest` | 27 | Plataforma |
| `IndentScopeControllerTest` | 24 | Plataforma |
| `GuideDiagnosticsTest` | 17 | Puro |
| `IndentScopeRendererTest` | 8 | Plataforma |
| `IndentScopeDiagnosticsTest` | 7 | Plataforma |
| `IndentScopeGuideGeometryTest` | 6 | Puro |
| `IndentScopeColorsTest` | 5 | Puro |
| `IndentScopeBundleTest` | 5 | Recursos |
| `IndentScopeStatusBarTest` | 4 | Plataforma |
| **Total** | **177** | 100 plataforma + 72 puros + 5 recursos |

Resultado de la última ejecución registrada: **0 fallos, 0 errores, 0 omitidos**.

### 5.2. Benchmarks

| Benchmark | Baseline 1.5.0 | Límite |
| --- | ---: | ---: |
| Reutilización del índice en consultas repetidas | 185 ms (incluye construcción) | Sin reescaneo; lecturas constantes |
| Archivo Kotlin de 100 000 líneas | 217 ms | 3 000 ms |
| Archivo Python de 100 000 líneas | 102 ms | 3 000 ms |

Los benchmarks viven en `performanceTest` y no forman parte de `test`. El límite de 3 s es deliberadamente amplio; lo
importante es detectar regresiones de orden de magnitud, no competir por milisegundos.

### 5.3. Cobertura y estilo

- `koverVerify`: mínimo **80 % de líneas** y **50 % de ramas**.
- Cobertura documentada de 1.5.0: **91,5 % de líneas** y **67,7 % de ramas**.
- `ktlintCheck` se ejecuta en el ciclo `check`; las reglas viven en `.editorconfig`.
- `instrumentCode = false`; no hay fuentes Java ni formularios GUI.

### 5.4. Compatibilidad verificada

| IDE | Build | Resultado |
| --- | --- | --- |
| IntelliJ IDEA Community 2025.2.6.3 | IC-252 | Compatible |
| IntelliJ IDEA 2025.3.6.1 | IU-253 | Compatible |
| IntelliJ IDEA 2026.1.5 | IU-261 | Compatible |
| IntelliJ IDEA 2026.2.3 | IU-262 | Compatible |
| Android Studio 2026.2.1.8 | AI-262 | Compatible |

No se reportaron usos de API interna ni deprecated en los informes del verifier. Android Studio es opt-in local por el
tamaño del instalador; el workflow de release lo incluye.

### 5.5. CI

- `Build`: `main`, pull requests, schedule semanal y ejecución manual. Compila, testea, ktlint, cobertura, wrapper y
  publica artefactos en Ubuntu/macOS/Windows.
- `Release`: tags `v*`. Repite build, tests, cobertura, `verifyPlugin` (incluida Android Studio), firma, verificación de
  firma, publicación en Marketplace y GitHub Release.
- Los tags ya no ejecutan `Build`; el workflow de release cubre la verificación completa.

---

## 6. Riesgos y limitaciones

| Riesgo | Impacto | Mitigación |
| --- | --- | --- |
| Cambio de nombre y marca | Medio | Mantener ID; publicar una versión de transición con «formerly IndentScope»; revisar la URL y la ficha; comprobación legal antes de 2.0.0. |
| Mover ajustes de Tools a Editor | Medio | Cambiar `parentId` y `SettingsCategory` (a `CODE`, que es la categoría de Backup & Sync para el editor); conservar IDs y almacenamiento; actualizar tests que hoy afirman `Tools`; documentar la nueva ruta. |
| Features semánticas y PSI | Alto | Proveedores opcionales por lenguaje; dependencias opcionales; ocultar/deshabilitar la feature si no hay proveedor; no añadir dependencia dura de Java/Kotlin. |
| Regresión de la guía actual | Alto | La Fase 1 no cambia comportamiento visible salvo nombre/icono/ubicación; tests de caracterización antes de refactorizar. |
| Duplicar escaneos | Medio | Compartir `ScopeAnalysis` por editor y snapshot; una sola actualización por evento; medir con `performanceTest`. |
| Funciones no viables | Medio | Go/no-go explícito; no prometer en README/Marketplace hasta tener spike. |
| Ficha de Marketplace incompleta | Bajo/medio | Añadir tags, capturas, homepage, bug tracker y descripción del repo en la fase de marketing. |
| Prueba en instancia limpia | Bajo | Pendiente externa; hacerla antes de declarar 2.0.0 estable. |

---

## 7. Go/no-go por funcionalidad

La numeración ZC procede del documento de visión. El estado es una recomendación de la auditoría, no una implementación.

| ID | Funcionalidad | Estado | Release previsto | Razón |
| --- | --- | --- | --- | --- |
| ZC-01 | Active Scope | **Verde** | 2.0.0 | Ya existe; se conserva y se encapsula como primera feature. |
| ZC-02 | Scope Highlight | **Verde** | 2.0.0 | Highlighter de rango y color del esquema; APIs públicas; no requiere PSI específico. |
| ZC-03 | Method Focus | **Amarillo** | 2.1.0 | Requiere PSI y atenuación; posibles conflictos con diagnósticos y resaltado de usos. Empezar por énfasis positivo, no por atenuar todo. |
| ZC-04 | Method Separator | **Rojo/nativo** | — | El IDE ya ofrece separadores de métodos; no compensa y puede duplicar UI. Documentar la opción nativa. |
| ZC-05 | Scope Navigation | **Verde** | 2.0.0 | Acciones sobre el detector actual; sin PSI; buena relación valor/riesgo. |
| ZC-06 | Smart Folding | **Amarillo** | 2.1.0 | El plegado manual es viable; la restauración automática es delicada y puede sorprender al usuario. |
| ZC-07 | Smart Gutter | **Rojo/spike** | — | Controlar marcas de terceros con APIs públicas es dudoso; no entrar en 2.0. |
| ZC-08 | Smart Hints | **Rojo/spike** | — | No se pueden controlar hints de otros plugins con APIs públicas; probablemente inviable. |
| ZC-09 | Focus Tabs | **Rojo/spike** | — | Requiere APIs internas o ajustes globales; riesgo alto y valor incierto. |
| ZC-10 | Cursor Focus | **Amarillo** | 2.2.0 | Highlighter de rango; cuidar selección, búsqueda y rendimiento. |
| ZC-11 | Context Highlight | **Amarillo + PSI** | 2.2.0 | Requiere PSI; se solapa con el resaltado nativo de usos. Solo con proveedor y opt-in. |
| ZC-12 | Zen Profiles | **Verde más adelante** | 2.1.0/2.2.0 | Snapshots de settings; debe convivir con overrides de proyecto. No es bloqueante para 2.0. |

### 7.1. Qué significa «verde»

- No requiere una dependencia dura nueva.
- Se puede implementar con APIs públicas de la plataforma.
- Tiene un caso de uso claro y verificable con tests.
- No duplica una función nativa del IDE.

### 7.2. Qué significa «amarillo»

- Es viable, pero necesita un spike o un diseño cuidadoso.
- Puede requerir PSI opcional, dependencia de lenguaje o coordinación con otras features.
- Puede tener conflictos visuales con el IDE; debe ser opt-in.

### 7.3. Qué significa «rojo/spike»

- No se implementa en 2.0 sin una prueba de concepto que demuestre APIs públicas y valor real.
- Si el spike falla, se documenta como limitación o se descarta.

---

## 8. Estado de la Fase 0

| Entregable | Estado |
| --- | --- |
| Inventario de identidad, settings, acciones y almacenamiento | Hecho |
| Inventario de componentes y flujo de datos | Hecho |
| Baseline de tests y benchmarks | Hecho |
| Matriz de compatibilidad | Hecho |
| Go/no-go inicial por feature | Hecho |
| ADR de identidad | Hecho |
| ADR de arquitectura de features | Hecho |
| ADR de PSI y lenguajes | Hecho |
| Plan detallado por fases | Hecho |
| Verificación de disponibilidad del nombre | Hecho a nivel de Marketplace; falta comprobación legal |
| Icono de ZenCode | Pendiente de diseño; requisitos documentados |
| Spike de APIs para features amarillas/rojas | Pendiente; se hará antes de comprometer cada fase |
| Prueba de actualización desde 1.5.0 | Pendiente; se hará en Fase 1 |

---

## 9. Decisiones necesarias antes de la Fase 1

1. **Alcance de 2.0.0:** ¿se confirma que incluye rebranding, Scope Highlight y Scope Navigation, y deja Method
   Focus/Context Highlight para 2.1.0+? La recomendación es **sí**.
2. **Nombre definitivo:** ZenCode está aprobado por producto; falta la comprobación legal y la aceptación de Marketplace.
3. **Ajustes en Editor:** confirmar `Settings → Editor → ZenCode` y `Settings → Editor → ZenCode (Project)`. Los IDs y el
   almacenamiento se conservan.
4. **Primera feature nueva:** Scope Highlight (ZC-02) es la siguiente recomendada dentro de 2.0.0. Method Focus (ZC-03)
   queda para 2.1.0, después del spike de PSI.
5. **PSI:** aceptar que Method Focus y Context Highlight solo estarán disponibles donde exista un proveedor de lenguaje
   (Java/Kotlin al principio) y que en el resto se ocultarán o deshabilitarán con explicación.
6. **Funciones rojas:** confirmar que Method Separator, Smart Gutter, Smart Hints y Focus Tabs **no** entran en 2.0.
7. **Idioma de la documentación:** mantener README público en inglés + README.es; la documentación interna de ZenCode
   puede seguir en español.

---

## 10. Referencias internas

- [Visión de producto](vision.md)
- [Plan detallado](plan.md)
- [ADR 0001 — Identidad y rebranding](../adr/0001-zencode-identity.md)
- [ADR 0002 — Arquitectura de features](../adr/0002-editor-feature-architecture.md)
- [ADR 0003 — PSI y compatibilidad por lenguaje](../adr/0003-psi-language-strategy.md)
- [Rendimiento](../performance.md)
- [Compatibilidad](../compatibility.md)
