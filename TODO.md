# TODO — ZenCode

Seguimiento de **ZenCode 2.0.0**, **2.1.0** (publicada) y **2.1.1** (preparada).

- **Fecha de revisión:** 2026-12-21
- **Última actualización:** 2026-12-21
- **Commit de release 2.0.0:** `628d821`
- **Estado de Marketplace:** 2.1.0 subida por el workflow `release` (2026-12-11); la revisión no está verificada aquí.
- **Artefacto principal de 2.0.0:** `ZenCode-2.0.0-signed.zip` (GitHub Release, generado por el workflow).
- **SHA-256 firmado:** consultar la GitHub Release; no se registra aquí hasta verificarlo.
- **Firma:** `signPlugin` + `verifyPluginSignature` en el workflow de release.
- **Histórico 1.5.0:** commit `eac564d`, `IndentScope-1.5.0-signed.zip`, SHA-256 `205d6e906c4268df734751e9d1384e446e1ed9368b9c06a236b01185165c1f5f`.
- **Release 2.1.0:** publicada el 2026-12-11 (tag `v2.1.0`, run `48917548338`). RC local sin firmar: `ZenCode-2.1.0.zip`,
  SHA-256 `dc9cd937b8447d5abe55003e5091194fad2564e6873717440165ffd280879446`.
- **Documento de release:** [release-2.1.0.md](docs/zencode/release-2.1.0.md).

## ZenCode 2.1.1 (preparada, 2026-12-21)

- [x] Retardo adaptativo de la actualización con reconstrucción pendiente; la guía pintada sigue sus líneas mientras espera.
- [x] Índice de brackets con arrays primitivos y búsqueda binaria; bucle de `build()` optimizado.
- [x] Memo del escaneo hacia delante por snapshot y tres benchmarks nuevos (7 en total).
- [x] Sección `[2.1.1]` en `CHANGELOG.md` y `version=2.1.1` en `gradle.properties`.
- [x] `./gradlew test performanceTest koverVerify ktlintCheck buildPlugin verifyPluginStructure` en verde: 278 tests, 7 benchmarks (19–599 ms), cobertura 92,5 % líneas / 69,7 % ramas.
- [x] `BracketScanner` ya no retiene `PsiFile`: resuelve el archivo solo al calcular `codeConstructStart`, con prueba de regresión.
- [x] Umbrales de benchmark: se mantiene el techo de 3 s para los archivos grandes y los conteos de búsquedas de línea detectan trabajo repetido (decisión documentada en `docs/performance.md`).
- [x] Verificación manual en IDE con 100 000 líneas (`docs/zencode/validation.md`, §7 y §8): confirmada por el mantenedor el 2026-12-21; fluidez y retardo de hasta 200 ms aceptables.
- [x] `./gradlew verifyPlugin -PverifyAndroidStudio` para `2.1.1`: 5/5 compatible (IC-252, IU-253, IU-261, IU-262 y AI-262), sin APIs obsoletas ni defectos (2026-12-21).
- [ ] Commit de release (cuando se pida), tag `v2.1.1` y publicación (mantenedor).

## ZenCode 2.1.0 (publicada el 2026-12-11)

- [x] ZC-2101–ZC-2109: motor semántico, Java PSI, navegación, caché/cancelación y estrés.
- [x] ZC-2110: documentación, changelog, README, matriz de compatibilidad y release candidate 2.1.
- [x] Versión `2.1.0` en `gradle.properties` y ZIP local generado.
- [x] 261 tests, 4 benchmarks, cobertura 92,1 % líneas / 68,7 % ramas y verifier 5/5.
- [x] Instancia limpia con Java PSI exacto y PyCharm Community sin Java con fallback textual.
- [x] Publicar 2.1.0: push de `main`, tag `v2.1.0` y workflow `release` en éxito (2026-12-11).
- [ ] Verificar en Marketplace la revisión, la instalación limpia y el SHA del ZIP firmado (no comprobado).
- [ ] Probar la actualización real desde 2.0.0 en una instancia limpia.

## ZenCode 2.0.0 (publicada; en revisión)

- [x] Fase 0: auditoría, ADR, rendimiento y compatibilidad (commit `627df26`).
- [x] Fase 1.2: contrato `EditorFeature` / `FeatureRegistry` y guía actual como primera feature (commit `226f10c`).
- [x] Fase 1.3: ajustes movidos a **Settings → Editor**, conservando IDs y almacenamiento (commit `226f10c`).
- [x] Fase 1.4: rebranding visible a ZenCode, textos, README e icono `{Z}` (commit `d88149a`).
- [x] Fase 1.5: matriz 5/5 compatible; la actualización real desde 1.5.0 está pendiente de validación manual.
- [x] Corregir el pie vertical que sobresalía en el codo inferior de la guía (commit `df132bc`).
- [x] Regenerar las capturas y el GIF en una instancia limpia con el tema original (2026-12-10).
- [x] Fase 2: Scope Highlight opt-in con opacidad, caché compartida, ajustes y diagnóstico; validación visual pendiente.
- [x] Fase 3: acciones de navegación (inicio, final, padre y hermanos) con IDs `ZenCode.*`; validación manual pendiente.
- [x] Fase 4 (técnica): features congeladas, suite completa, matriz 5/5, benchmarks, cobertura y changelog 2.0.0.
- [ ] Fase 4 (manual): instancia limpia, actualización desde 1.5.0 y comprobación legal.
- [x] Commit de release con `gradle.properties` en `2.0.0`.
- [x] Tag `v2.0.0`, push y publicación (2026-12-10).
- [ ] Aceptación de la revisión de Marketplace.
- [ ] Comprobación legal de la marca ZenCode (externa; confirmar antes de la aceptación).
- [ ] Renombrar la ficha de Marketplace, actualizar capturas, tags y metadatos de GitHub.

## 2.1 (propuesta revisada)

- [x] Roadmap `roadmap-2.1.md` revisado: split 2.1.0/2.1.x, acciones semánticas, catálogo y gates de rendimiento.
- [x] Aprobar el orden y el alcance de 2.1 (2026-12-10).
- [x] ZC-2101: inventario del detector y la caché ([informe](docs/zencode/zc-2101-inventory.md), 2026-12-10).
- [x] ZC-2102: `SemanticScope`, `ScopeProvider`, `TextualScopeProvider` y ADR 0004 (2026-12-10).
- [x] ZC-2103: caracterización del proveedor textual y diagnóstico con caché compartida (2026-12-10).
- [x] ZC-2104: `Move to Child Scope` y `children`/`firstChild` textuales (2026-12-10).
- [x] ZC-2105: diagnóstico con proveedor, calidad, capacidades y fallback (2026-12-10).
- [x] ZC-2106: spike PSI; Java GO condicional y Kotlin condicional ([informe](docs/zencode/zc-2106-psi-spike.md)).
- [x] ZC-2107: proveedor Java opcional, caché PSI y ADR 0005 (2026-12-10).
- [x] Corregir la localización de las acciones (`action.<id>.text`) detectada en la instancia limpia (2026-12-11).
- [x] Spike runtime de Kotlin PSI: `KtFile`, `KtClass`, `KtNamedFunction`, `KtIfExpression` y `PsiModificationTracker` (2026-12-11).
- [x] ZC-2108: navegación a método, clase y hermanos semánticos con Java PSI y fallback textual (2026-12-11).
- [x] Probar el artefacto en un IDE real sin el plugin Java: PyCharm Community 2025.2.6.3, fallback textual (2026-12-11).
- [x] ZC-2109: caché, cancelación, 4 benchmarks y prueba de estrés de 300 métodos (2026-12-11).
- [x] ZC-2110: documentación, compatibilidad y release candidate 2.1 (2026-12-11).
- [ ] Corregir y probar los mappings IdeaVim en `main`.

## Convenciones

- `[ ]` pendiente · `[x]` hecho · `[!]` bloqueado
- Al completar una tarea, marcarla `[x]` y anotar la fecha o el commit si aplica.
- **P1:** corregir en 1.4.1 antes de presentar la versión como estable.
- **P2:** calidad, rendimiento, compatibilidad y mantenimiento.
- **P3:** producto, comunidad y proceso de release.

## Resumen

| Bloque | Tareas | Estado |
| --- | --- | --- |
| P1 — Correcciones 1.4.1 | 4 | Implementado y verificado |
| P2 — Calidad y compatibilidad | 7 | Implementado; quedan acciones externas |
| P3 — Producto y proceso | 6 | Producto de 1.5.0 y diagnóstico copiable publicados; quedan metadatos externos |
| Checklist de release 1.5.0 | 15 | Publicada y aprobada; quedan prueba en instancia limpia y revisión de ficha |

## Restricciones

- No hacer commit, tag, push ni publicación adicional sin autorización explícita.
- Mantener el vendor/organización `NeoPlus`.
- Mantener `sinceBuild=252` y `require-restart="true"`.
- No añadir dependencias específicas de un sistema operativo.
- La guía de columna 0 sigue siendo opt-in, desactivada por defecto y dibujada entre líneas.
- Este TODO es de seguimiento interno; 1.5.0 está publicada y no se debe reutilizar su versión ni su tag.

---

## P1 — Correcciones para 1.4.1

### P1.1 — Comentarios en columna 0 rompen la detección del ámbito

**Estado:** completado (2026-12-02) · **Versión:** 1.4.1  
**Archivos:** `src/main/kotlin/ScopeDetector.kt`, `src/main/kotlin/TextBracketIndex.kt`, tests del detector

- [x] Añadir tests que reproduzcan el fallo en Kotlin/Java con llaves:
  - [x] Cursor sobre el comentario en columna 0.
  - [x] Cursor sobre el código posterior al comentario.
  - [x] Comentario de bloque en columna 0.
  - [x] Comentario en columna 0 al final del cuerpo.
- [x] Añadir tests equivalentes para Python sin llaves:
  - [x] Comentario entre dos sentencias del cuerpo.
  - [x] Comentario antes de la primera sentencia.
  - [x] Comentario después de la última sentencia.
- [x] Tratar las líneas que solo contienen comentario como líneas neutras, igual que las blancas.
- [x] Revisar `findNearestNonBlankLine()`, `findPreviousNonBlankLine()`, `findScopeOpenerLine()`, `opensBlock()` y el recorrido de cierre.
- [x] Usar `BracketResolver.hasCode()` y el bitset `significant` de `TextBracketIndex` para saber si una línea tiene código real.
- [x] Verificar con `showColumnZeroGuide=false` y `showColumnZeroGuide=true`.
- [x] Ejecutar `./gradlew test --tests com.access.ScopeDetectorTest`.

**Criterio de aceptación:** el ejemplo `fun main() {\n// comment\n    doWork()\n}` devuelve `0..3`, no `1..2`; el ejemplo Python equivalente devuelve `0..3`, no `2..3`.

### P1.2 — Soft wrap: texto que empieza exactamente en la guía

**Estado:** completado (2026-12-02) · **Versión:** 1.4.1  
**Archivos:** `src/main/kotlin/GuideRobustness.kt`, `src/main/kotlin/ActiveIndentGuideRenderer.kt`, tests de geometría

- [x] Añadir un test unitario de `softWrapBreakRanges()` con `indentPixels == guideX`.
- [x] Cambiar el filtro `indentPixels < guideX` por `indentPixels <= guideX`.
- [x] Añadir un test con editor real en soft wrap, incluyendo una continuación en columna 0.
- [x] Comprobar que el trazo no se superpone al primer carácter con `strokeWidth` de 1,5 px.
- [x] Mantener la prueba de geometría separada de la de píxeles para facilitar el diagnóstico.

**Criterio de aceptación:** ninguna fila visual cuyo texto empiece en `guideX` queda pintada debajo del trazo.

### P1.3 — Color de tema y APIs obsoletas

**Estado:** completado (2026-12-02) · **Versión:** 1.4.1  
**Archivos:** `src/main/kotlin/IndentScopeColors.kt`, `src/main/kotlin/IndentScopeStatusBarWidgetFactory.kt`, `README.md`, `README.es.md`

- [x] Migrar `TextAttributesKey.createTextAttributesKey(String, TextAttributes)` a la API no obsoleta.
- [x] Hacer explícita la cadena de color documentada:
  1. Color personalizado de la configuración del plugin.
  2. Color `IndentScope guide` del esquema activo.
  3. `SELECTED_INDENT_GUIDE_COLOR`.
  4. `INDENT_GUIDE_COLOR`.
- [x] Ajustar el README/README.es a la cadena real.
- [x] Añadir tests con un esquema que tenga color propio, solo color selected y solo color normal.
- [x] Revisar el puente de `StatusBarWidget.getPresentation(PlatformType)`: es generado por el compilador de Kotlin y la API
  todavía no permite eliminarlo sin introducir una clase Java; se documenta como inevitable.
- [x] Ejecutar `./gradlew verifyPlugin`: 4/4 IDE compatibles y solo quedan los 2 avisos del puente generado.
- [x] Actualizar `README.md` y `README.es.md`.

**Criterio de aceptación:** el color mostrado coincide con la cadena documentada y el verificador no reporta usos obsoletos evitables.

### P1.4 — Herencia de proyecto y overrides obsoletos

**Estado:** completado (2026-12-02) · **Versión:** 1.4.1  
**Archivos:** `src/main/kotlin/IndentScopeProjectConfigurable.kt`, `src/main/kotlin/IndentScopeProjectSettings.kt`, tests de settings

- [x] Al pasar de “heredar” a “override”, sembrar el estado desde `effectiveState()` o pedir confirmación.
- [x] Evitar que un proyecto que hereda guarde un override antiguo sin que el usuario lo sepa.
- [x] Añadir una acción **Reset to global**.
- [x] Mostrar claramente los valores efectivos mientras el proyecto hereda.
- [x] Probar el ciclo heredar → override → heredar → override.
- [x] Probar que un cambio global mientras el proyecto hereda se refleja al desmarcar la herencia.
- [x] Probar la persistencia en `.idea/indentScopeProject.xml` (metadatos `@State`, ruta y round-trip XML).
- [x] Documentar el comportamiento en README/README.es y en el texto de ayuda del panel.

**Criterio de aceptación:** al desactivar la herencia, el usuario ve y guarda los valores globales actuales, no un override antiguo.

---

## P2 — Calidad, rendimiento y compatibilidad

### P2.1 — Cobertura de ramas y tests de UI

**Estado:** completado (2026-12-02) · **Versión:** 1.4.1 / 1.5.0

- [x] Definir un objetivo de cobertura de ramas además del 80 % de líneas actual (mínimo 50 % de ramas).
- [x] Añadir tests para el widget de barra de estado (texto, tooltip, alineación, clic y acción).
- [x] Añadir tests para los configurables global y de proyecto (aplicar, resetear, validación).
- [x] Añadir tests para `ToggleIndentScopeGuideAction` (clic, ID estable y ciclo de estado).
- [x] Cubrir ramas del renderer: columna 0, soft wrap, folds, animación y colores.
- [x] Revisar el informe `build/reports/kover/html/index.html` antes de cada release (91,5 % líneas, 67,7 % ramas).

### P2.2 — Mantenibilidad de la suite de tests

**Estado:** completado (2026-12-02) · **Versión:** 1.5.0

- [x] Dividir `IndentScopeToggleTest.kt` (≈2.000 líneas) por responsabilidad:
  - [x] Renderer y geometría (`IndentScopeRendererTest`, `IndentScopeGuideGeometryTest`).
  - [x] Settings y persistencia (`IndentScopeSettingsTest`).
  - [x] Ciclo de vida del controller/servicio (`IndentScopeControllerTest`).
  - [x] Status bar y acción (`IndentScopeStatusBarTest`).
  - [x] Detección de ámbitos (`IndentScopeDetectionTest`).
- [x] Añadir un test de paridad de claves y placeholders entre `IndentScopeBundle.properties` y `IndentScopeBundle_es.properties`.
- [x] Añadir una matriz de sintaxis: Kotlin, Java, Python, JavaScript/TypeScript, Go, Rust, C# y SQL.
- [x] Incluir casos de CRLF, tabs, indentación mixta y comentarios en posiciones extremas.
- [x] Mantener los tests puros separados de los tests de plataforma (`IndentScopePlatformTestBase`).

### P2.3 — Rendimiento y benchmarks

**Estado:** completado (2026-12-02) · **Versión:** 1.5.0

- [x] Separar el benchmark del detector de los tests unitarios (`src/performanceTest`, tarea `performanceTest`).
- [x] Sustituir el presupuesto actual de 5 s por un umbral más significativo, con margen para CI (3 s).
- [x] Medir de nuevo con 100.000 líneas en Python y Kotlin.
- [x] Añadir una prueba de invalidación de caché tras editar el documento (`testDocumentEditInvalidatesCachedScope`).
- [x] Documentar el resultado base en el README y en README.es.

### P2.4 — Matriz de compatibilidad

**Estado:** completado (2026-12-04) · **Versión:** 1.5.0

- [x] Verificar contra PyCharm, WebStorm, Rider, GoLand y PhpStorm, o documentar explícitamente que no se han probado (tabla en README/README.es).
- [x] Mantener la verificación contra la versión más antigua soportada (2025.2) y la más nueva.
- [x] Revisar que `com.intellij.modules.platform` siga siendo suficiente.
- [x] Añadir una tabla de compatibilidad al README.
- [x] Repetir `./gradlew verifyPlugin -PverifyAndroidStudio` antes de cada release (5/5 compatibles, incluida Android Studio AI-262.9437.185.2621.16467767).

### P2.5 — Robustez ante excepciones

**Estado:** completado (2026-12-02) · **Versión:** 1.4.1 / 1.5.0

- [x] Envolver `updateHighlight()` en un `try/catch` que registre el error.
- [x] Restaurar las guías nativas si la actualización falla después de ocultarlas.
- [x] Evitar que una excepción deje al usuario sin guía personalizada y sin guías nativas.
- [x] Añadir una prueba con un renderer que falla (`testUpdateFailureRestoresNativeGuides`).

### P2.6 — Documentación de release

**Estado:** completado (2026-12-02) · **Versión:** 1.4.1

- [x] Crear `TODO.md` para el seguimiento (este archivo).
- [x] Cambiar las referencias de `README.md` y `README.es.md` a `IndentScope-<version>-signed.zip`.
- [x] Mantener `TODO.md` en la lista de `git add` de `PUBLISHING.md` como seguimiento interno.
- [x] Sustituir la ruta absoluta `/Users/arch/workspace/java/IndentScope` por comandos desde la raíz del repositorio.
- [x] Evitar la versión hardcodeada en README/PUBLISHING; usar `<version>` o enlazar a la release.
- [x] Unificar el artefacto recomendado: ZIP firmado + SHA-256.
- [x] Actualizar la tabla de compatibilidad y las limitaciones conocidas.

### P2.7 — Higiene de secretos

**Estado:** parcial; requiere acceso al repositorio · **Versión:** 1.4.1

- [x] Añadir a `.gitignore`: `*.pem`, `*.jks`, `*.p12`, `*.pfx`, `*.keystore`, `*.key`, `*.crt`.
- [x] Revisar que el certificado y la clave sigan fuera del repositorio (`git ls-files` no devuelve ninguno).
- [!] Activar/verificar el escaneo de secretos de GitHub (requiere permisos de administración del repositorio).
- [x] No incluir secretos en logs de CI ni en artefactos; el workflow de release solo los expone como variables de entorno.

### P2.8 — Estabilidad de CI en Windows

**Estado:** completado (2026-12-08) · **Versión:** 1.4.1 (toolchain)

- [x] Actualizar IntelliJ Platform Gradle Plugin de 2.19.0 a 2.20.1.
- [x] Verificar que el fix cubre el `ClosedFileSystemException` al indexar `plugins\java`
  (JetBrains/intellij-platform-gradle-plugin#2192).
- [x] Repetir `clean build buildPlugin verifyPluginStructure ktlintCheck`: 177 tests, 0 fallos.
- [x] Confirmar los tres sistemas en GitHub Actions después del push (2026-12-07; `Build` de `main` en verde).
  - El `Build` del tag canceló el job de macOS; el mismo commit ya estaba cubierto por el `Build` de `main`.
  - Los tags ya no ejecutan `Build`; `release.yml` repite la verificación en Ubuntu antes de firmar y publicar.

### P2.9 — API obsoleta en Marketplace

**Estado:** completado (2026-12-08) · **Versión:** 1.5.0

- [x] Revisar el aviso de Marketplace de 1.4.0: 4 usos de API obsoleta
  (`StatusBarWidget.getPresentation(...)` ×2, `TextAttributesKey.createTextAttributesKey(...)` y
  `DynamicBundle.<init>(String)`).
- [x] Confirmar con `verifyPlugin` que 1.4.1 conservaba 2 usos: el bridge
  `StatusBarWidget.getPresentation(PlatformType)` que generaba Kotlin.
- [x] Compilar con `jvmDefault = NO_COMPATIBILITY` para no generar el bridge.
- [x] Sustituir `DynamicBundle(String)` por `DynamicBundle(Class, String)`.
- [x] Verificar 0 usos de API obsoleta en 2025.2.6.3, 2025.3.6.1, 2026.1.5 y 2026.2.3.
- [x] Verificar 0 usos de API interna; la versión se genera desde Gradle en lugar de consultar `PluginManager`.
- [x] Publicar una versión nueva para que Marketplace deje de mostrar el aviso de 1.4.0 (1.5.0 aprobada el
  2026-12-08).

---

## P3 — Producto, comunidad y proceso

### P3.1 — Tag y release de GitHub para 1.4.0

**Estado:** obsoleto; sustituido por las releases `v1.4.1` y `v1.5.0` · **Versión:** 1.4.0

- [x] No crear una release para 1.4.0: la primera release de GitHub trazable es `v1.4.1`.
- [x] Mantener `v1.4.1` y `v1.5.0` con ZIP firmado y SHA-256.
- [x] No volver a subir versiones ya publicadas a Marketplace.

> La release `v1.5.0` es la referencia actual; `v1.4.1` conserva su propio ZIP y hash.

### P3.2 — Automatización del release

**Estado:** implementado y usado en la release 1.5.0 · **Versión:** 1.4.1 / 1.5.0

- [x] Añadir un workflow disparado por tags `v*` (`.github/workflows/release.yml`).
- [x] Evitar el build duplicado en tags: `build.yml` cubre `main`, PR y schedule; los tags solo ejecutan `release.yml`
  (2026-12-10).
- [x] Ejecutar `buildPlugin`, `signPlugin`, `verifyPluginSignature` y `verifyPlugin`.
- [x] Publicar el ZIP firmado y su hash en la release de GitHub.
- [x] Publicar automáticamente en Marketplace con `publishPlugin` y el secreto `PUBLISH_TOKEN`.
- [x] Guardar `CERTIFICATE_CHAIN`, `PRIVATE_KEY`, `PRIVATE_KEY_PASSWORD` y `PUBLISH_TOKEN` como secretos
  (verificados el 2026-12-07 con `gh secret list`).
- [x] Usar un GitHub Environment (`release`); no tiene revisores configurados, así que el tag publica directamente.
- [x] Limitar `contents: write` al job de release.
- [x] Fijar las acciones por SHA en lugar de por etiqueta móvil.

### P3.3 — Ficha de Marketplace

**Estado:** parcial; 1.5.0 aprobada; faltan categorías y capturas · **Versión:** 1.4.1 / 1.5.0

- [ ] Añadir categorías más específicas además de `Miscellaneous` (Editor, Code Editing, Productivity).
- [ ] Añadir 3–5 capturas: columna 0, ámbitos contenedores, ajustes y barra de estado.
- [x] Verificar el vendor `NeoPlus` en `plugin.xml` y en PUBLISHING.
- [x] Completar las URLs de bug tracker y documentación en README y PUBLISHING.
- [x] Revisar la descripción y las palabras clave en PUBLISHING.
- [x] Añadir una sección de compatibilidad y requisitos al README.

> Las categorías, capturas y campos de la ficha se editan a mano en JetBrains Marketplace y requieren credenciales.

### P3.4 — Presentación y comunidad del repositorio

**Estado:** archivos locales completados; metadatos externos pendientes · **Versión:** 1.5.0

- [ ] Añadir descripción, topics y homepage al repositorio (requiere acceso a GitHub).
- [ ] Activar Discussions (requiere acceso a GitHub).
- [x] Añadir `SECURITY.md`.
- [x] Añadir `CONTRIBUTING.md`.
- [x] Añadir `CODE_OF_CONDUCT.md`.
- [x] Retirar `.github/dependabot.yml` (2026-12-07); las actualizaciones se revisan manualmente.
- [x] Añadir plantillas de issue y pull request.
- [x] Crear `ROADMAP.md` con 1.4.1, 1.5.0 y siguientes.
- [x] Decidir si se mantiene `TODO.md` como seguimiento público o interno (interno; ver `ROADMAP.md`).

### P3.5 — Producto para 1.5.0

**Estado:** presets, opacidad y diagnóstico copiable publicados en 1.5.0; medición de demanda pendiente de datos externos · **Versión:** 1.5.0

- [x] Añadir presets de apariencia (Predeterminado, Compacto, Alto contraste) y una opción de opacidad del 20 % al 100 %.
- [x] Añadir un botón **Copiar** al diagnóstico con IDE, plugin, archivo, lenguaje, tipo de editor, soft wrap y tabulación.
- [x] Evaluar un modo de alto contraste y presets seguros para daltonismo; **Alto contraste** es la respuesta de
  accesibilidad porque la guía usa un solo tono (decisión en `ROADMAP.md`).
- [x] Evaluar perfiles por lenguaje; aplazados hasta tener una señal de demanda (decisión en `ROADMAP.md`).
- [x] Evaluar presets de grosor, radio y opacidad; implementados los tres valores y el preset Predeterminado restaura el
  color del tema (decisión en `ROADMAP.md`).
- [x] Añadir un diagnóstico visible de “por qué no se muestra la guía” (**Herramientas → ¿Por qué no se muestra la guía de IndentScope?**, con comprobaciones de ajustes, tipo de editor, ámbito, pliegues y herencia).
- [!] Medir la demanda antes de ampliar la matriz de lenguajes. Criterio definido en `ROADMAP.md` (5 solicitudes
  independientes o un patrón recurrente); la medición requiere datos reales de incidencias o Marketplace.
- [x] Mantener la guía de columna 0 como opt-in.

### P3.6 — Feedback y soporte

**Estado:** completado (2026-12-02) · **Versión:** 1.5.0

- [x] Añadir una plantilla de bug con versión del IDE, versión del plugin, SO, código mínimo y log.
- [x] Añadir una sección de troubleshooting al README.
- [!] Enlazar el bug tracker desde Marketplace (requiere el panel de administración); el README ya lo enlaza.
- [x] Documentar las limitaciones conocidas de comentarios y soft wrap hasta que se corrijan (corregidas en 1.4.1; cubiertas por tests).

---

## Checklist de release 1.5.0

- [x] Autorizar los cambios de código de 1.5.0 (2026-12-07).
- [x] Cerrar P3.5 y P2.9.
- [x] Actualizar `gradle.properties` a `1.5.0` (2026-12-07).
- [x] Añadir la sección `[1.5.0]` a `CHANGELOG.md` (2026-12-07; el contenido de `[Unreleased]` pasa a 1.5.0).
- [x] Ejecutar `./gradlew clean build buildPlugin verifyPluginStructure ktlintCheck` (2026-12-07; 177 tests).
- [x] Ejecutar `./gradlew koverHtmlReport koverVerify` (2026-12-07; 91,5 % líneas y 67,7 % ramas).
- [x] Ejecutar `./gradlew verifyPlugin -PverifyAndroidStudio` (5/5 compatibles, 2026-12-07).
- [x] Firmar y verificar la firma en el workflow de release (2026-12-07; `signPlugin` + `verifyPluginSignature`).
- [x] Comprobar que el ZIP incluye los iconos y no incluye `docs/images/` (2026-12-07; `build/distributions/IndentScope-1.5.0.zip`).
- [ ] Probar en una instancia limpia de IntelliJ IDEA 2025.2.6.3 y 2026.2.3 (pendiente; no bloquea la publicación).
- [x] Actualizar README/README.es/PUBLISHING/TODO con la versión 1.5.0.
- [x] Registrar el SHA-256 del ZIP firmado:
  `205d6e906c4268df734751e9d1384e446e1ed9368b9c06a236b01185165c1f5f`.
- [x] Hacer push de `main` y crear el tag `v1.5.0` (2026-12-07; workflow Release en verde).
- [x] Revisar la release de GitHub publicada (2026-12-08; ZIP firmado y `.sha256` verificados).
- [ ] Revisar la ficha de Marketplace (categorías, capturas y enlaces) y la página publicada.

---

## Orden recomendado

1. Implementación de 1.5.0. **Hecho.**
2. Verificación completa. **Hecho: 177 tests, 3 benchmarks, cobertura 91,5 % / 67,7 %, ktlint, `buildPlugin` y `verifyPlugin` 5/5.**
3. Commit de release. **Hecho y publicado (`eac564d`).**
4. Push de `main` y tag `v1.5.0`. **Hecho (2026-12-07).**
5. Firma, Marketplace y GitHub Release. **Hecho; 1.5.0 aprobada en Marketplace (2026-12-08).**
6. Revisión de la ficha y metadatos externos. **Pendiente.**

## Decisiones pendientes de autorización

- [x] Tag `v1.4.1` y publicación automática en Marketplace (2026-12-04).
- [x] Autorizar el push de `main`, el tag `v1.5.0` y la publicación automática en Marketplace (2026-12-07).
- [x] Confirmar si `TODO.md` será público o solo de seguimiento interno (interno).

## Notas

- `TODO.md` ya existía como referencia en `PUBLISHING.md`; este archivo la resuelve.
- `build/` no se versiona: el ZIP firmado lo genera el workflow de release a partir del tag.
- Release 1.5.0 publicada: commit `eac564d`, tag `v1.5.0`, workflow Release `47913926212` en verde (2026-12-07).
- La GitHub Release `v1.5.0` incluye `IndentScope-1.5.0-signed.zip` y su `.sha256`; el hash del ZIP es
  `205d6e906c4268df734751e9d1384e446e1ed9368b9c06a236b01185165c1f5f` y se comprobó tras la descarga.
- Marketplace aprobó la 1.5.0 el 2026-12-08 (`approve=true`, `since=252.0`); la ficha pública ya sirve esa versión.
- El workflow `Build` de `main` pasó en Ubuntu, macOS y Windows. El `Build` del tag quedó en rojo porque GitHub canceló
  el job de macOS; el mismo commit ya estaba cubierto por el `Build` de `main` y el workflow `Release` pasó completo.
- El certificado está en `certificate/chain.crt` y `certificate/private_encrypted.pem` (ignorados por Git). Los secretos
  de firma y `PUBLISH_TOKEN` están configurados a nivel de repositorio; el environment `release` no tiene reglas de
  revisión, así que el workflow publica en cuanto se sube el tag.
- La suite quedó dividida en `IndentScopePlatformTestBase` y cinco clases de plataforma, más las suites puras y
  `performanceTest`.
- `verifyPlugin` verificó IC-252.28539.97, IU-253.33813.55, IU-261.27258.48, IU-262.10968.63 y Android Studio
  AI-262.9437.185.2621.16467767: 5/5 compatibles, sin usos de API obsoleta ni interna.
- El diagnóstico visible se añadió en `GuideDiagnostics.kt` y `ExplainIndentScopeGuideAction.kt`, con 17 pruebas puras y
  7 de plataforma. La suite queda en 177 tests y la cobertura en 91,5 % de líneas / 67,7 % de ramas.
- `buildPlugin` genera `IndentScope-1.5.0.zip` con ambos iconos y sin `docs/images/`; el ZIP firmado lo genera el
  workflow de release.
