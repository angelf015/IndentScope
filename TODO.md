# TODO — IndentScope

Seguimiento de la revisión de la versión **1.4.0**.

- **Fecha de revisión:** 2026-10-27
- **Última actualización:** 2026-12-04
- **Commit base:** `6e4e6fa`
- **Estado de Marketplace:** 1.4.0 aprobada (`approve=true`, `hasUnapprovedUpdate=false`).
- **Artefacto principal:** `IndentScope-1.4.1-signed.zip` (generar con `signPlugin`).
- **SHA-256:** pendiente del ZIP 1.4.1; `9d3d1b3800ddbcd9be65cf212b5c923afd252832be444330578c81812f911588` corresponde al ZIP firmado 1.4.0.
- **Firma:** `signPlugin` + `verifyPluginSignature`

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
| P3 — Producto y proceso | 6 | Archivos locales y diagnóstico completados; acciones externas pendientes |
| Checklist de release 1.4.1 | 15 | Pendiente de autorización y firma |

## Restricciones

- No hacer commit, tag, push ni publicación adicional sin autorización explícita.
- Mantener el vendor/organización `NeoPlus`.
- Mantener `sinceBuild=252` y `require-restart="true"`.
- No añadir dependencias específicas de un sistema operativo.
- La guía de columna 0 sigue siendo opt-in, desactivada por defecto y dibujada entre líneas.
- Este TODO es de seguimiento interno; los cambios de código de 1.4.1/1.5.0 están implementados y verificados, pero no
  se han publicado.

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
- [x] Revisar el informe `build/reports/kover/html/index.html` antes de cada release (92,4 % líneas, 68,6 % ramas).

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

**Estado:** corregido; pendiente de confirmar en GitHub Actions · **Versión:** 1.4.1 (toolchain)

- [x] Actualizar IntelliJ Platform Gradle Plugin de 2.19.0 a 2.20.1.
- [x] Verificar que el fix cubre el `ClosedFileSystemException` al indexar `plugins\java`
  (JetBrains/intellij-platform-gradle-plugin#2192).
- [x] Repetir `clean build buildPlugin verifyPluginStructure ktlintCheck`: 171 tests, 0 fallos.
- [ ] Confirmar los tres sistemas en GitHub Actions después del push.

---

## P3 — Producto, comunidad y proceso

### P3.1 — Tag y release de GitHub para 1.4.0

**Estado:** bloqueado; requiere autorización explícita · **Requiere autorización**

- [ ] Crear el tag `v1.4.0` sobre `6e4e6fa`.
- [ ] Crear la release `IndentScope 1.4.0` con las notas del changelog.
- [ ] Adjuntar `IndentScope-1.4.0-signed.zip`.
- [ ] Incluir el SHA-256 en las notas.
- [ ] Enlazar la ficha de Marketplace.
- [ ] No volver a subir la misma versión a Marketplace.

> El ZIP firmado y su hash provienen de la auditoría inicial; `build/distributions/` está vacío en el árbol de trabajo.
> Regenerarlo con `./gradlew signPlugin` antes de adjuntarlo.

### P3.2 — Automatización del release

**Estado:** implementado; los secretos y el environment se configuran en GitHub · **Versión:** 1.4.1 / 1.5.0

- [x] Añadir un workflow disparado por tags `v*` (`.github/workflows/release.yml`).
- [x] Ejecutar `buildPlugin`, `signPlugin`, `verifyPluginSignature` y `verifyPlugin`.
- [x] Publicar el ZIP firmado y su hash en la release de GitHub.
- [x] Publicar automáticamente en Marketplace con `publishPlugin` y el secreto `PUBLISH_TOKEN`.
- [ ] Guardar `CERTIFICATE_CHAIN`, `PRIVATE_KEY`, `PRIVATE_KEY_PASSWORD` y `PUBLISH_TOKEN` como secretos (requiere acceso al repositorio).
- [x] Usar un GitHub Environment (`release`) con revisores para el job de release.
- [x] Limitar `contents: write` al job de release.
- [x] Fijar las acciones por SHA en lugar de por etiqueta móvil.

### P3.3 — Ficha de Marketplace

**Estado:** parcial; requiere el panel de Marketplace · **Versión:** 1.4.1 / 1.5.0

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
- [x] Añadir `.github/dependabot.yml`.
- [x] Añadir plantillas de issue y pull request.
- [x] Crear `ROADMAP.md` con 1.4.1, 1.5.0 y siguientes.
- [x] Decidir si se mantiene `TODO.md` como seguimiento público o interno (interno; ver `ROADMAP.md`).

### P3.5 — Producto para 1.5.0

**Estado:** diagnóstico implementado; medición de demanda pendiente de datos externos · **Versión:** 1.5.0

- [x] Evaluar un modo de alto contraste y presets seguros para daltonismo (decisión en `ROADMAP.md`).
- [x] Evaluar perfiles por lenguaje (decisión en `ROADMAP.md`).
- [x] Evaluar presets de grosor, radio y opacidad (decisión en `ROADMAP.md`).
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

## Checklist de release 1.4.1

- [x] Autorizar los cambios de código de 1.4.1 (instrucción de implementar el TODO, 2026-12-04).
- [x] Cerrar todos los P1.
- [x] Actualizar `gradle.properties` a `1.4.1` (2026-12-04) y añadir `zipSigner()` a `build.gradle.kts`.
- [x] Añadir la sección `[1.4.1]` a `CHANGELOG.md` (2026-12-04; el contenido anterior de `[Unreleased]` pasa a 1.4.1).
- [x] Ejecutar `./gradlew clean build buildPlugin verifyPluginStructure ktlintCheck` (2026-12-04).
- [x] Ejecutar `./gradlew koverHtmlReport koverVerify` (2026-12-04).
- [x] Ejecutar `./gradlew verifyPlugin -PverifyAndroidStudio` (5/5 compatibles, 2026-12-04).
- [ ] Ejecutar `./gradlew signPlugin` (certificado generado en `certificate/`; falta exportar `PRIVATE_KEY_PASSWORD`).
- [ ] Ejecutar `./gradlew verifyPluginSignature`.
- [x] Comprobar que el ZIP incluye los iconos y no incluye `docs/images/` (2026-12-04; `build/distributions/IndentScope-1.4.1.zip`).
- [ ] Probar en una instancia limpia de IntelliJ IDEA 2025.2.6.3 y 2026.2.3.
- [x] Actualizar README/README.es/PUBLISHING con el ZIP firmado.
- [ ] Registrar el SHA-256 del ZIP firmado.
- [ ] Configurar `PUBLISH_TOKEN` y autorizar el tag; el workflow sube a Marketplace y crea la release de GitHub.
- [ ] Crear el tag `v1.4.1` (dispara firma, verificación, Marketplace y GitHub Release).

---

## Orden recomendado

1. P1.1 y P1.2: detector y geometría. **Hecho.**
2. P1.3 y P1.4: color/API y settings de proyecto. **Hecho.**
3. P2.6 y P2.7: documentación y secretos. **Hecho; el escaneo de GitHub requiere permisos.**
4. Tests de regresión y verificación completa. **Hecho: 171 tests, 3 benchmarks, ktlint y verifyPlugin.**
5. Tag/release de 1.4.0 para trazabilidad. **Bloqueado por autorización.**
6. Release 1.4.1 después de la aprobación. **1.4.0 ya está aprobada; versión y sección `[1.4.1]` listas; falta autorización y firma.**
7. P2/P3 restantes para 1.5.0. **Archivos locales creados; metadatos externos pendientes.**

## Decisiones pendientes de autorización

- [ ] Autorizar la creación del tag/release `v1.4.0`.
- [x] Confirmar si se espera la aprobación de 1.4.0 antes de subir 1.4.1 (1.4.0 ya aprobada).
- [x] Autorizar los cambios de código para 1.4.1 (2026-12-04).
- [ ] Autorizar el tag `v1.4.1` y la publicación automática en Marketplace.
- [x] Confirmar si `TODO.md` será público o solo de seguimiento interno (interno).

## Notas

- `TODO.md` ya existía como referencia en `PUBLISHING.md`; este archivo la resuelve.
- El hash `9d3d1b...` corresponde al ZIP firmado 1.4.0; el SHA-256 de 1.4.1 se registra después de firmar.
- `build/` no se versiona: regenera el ZIP con `./gradlew signPlugin` antes de adjuntarlo a una release.
- Release 1.4.1 preparada hasta la firma: 171 tests, 3 benchmarks, cobertura 92,4 % / 68,6 %, ktlint, `buildPlugin` y
  `verifyPlugin` 5/5. Falta firmar y verificar la firma; el ZIP sin firmar está en
  `build/distributions/IndentScope-1.4.1.zip` con SHA-256
  `fb4847ddc6c7daa123e42afb12591320c88749c792c2d808b203ad6bd2f65fc0`.
- El certificado nuevo está en `certificate/chain.crt` y `certificate/private_encrypted.pem` (ignorados por Git). La
  contraseña de la clave no es `KEYJET`; hay que exportar `PRIVATE_KEY_PASSWORD` con la contraseña elegida al generarla.
- No se crearon commits, tags, pushes ni publicaciones durante esta revisión.
- La suite quedó dividida en `IndentScopePlatformTestBase` y cinco clases de plataforma, más las suites puras y
  `performanceTest`.
- `verifyPlugin` verificó IC-252.28539.97, IU-253.33813.55, IU-261.27258.48, IU-262.10968.63 y Android Studio
  AI-262.9437.185.2621.16467767: 5/5 compatibles. Solo quedan los 2 avisos del puente generado por Kotlin.
- El diagnóstico visible se añadió en `GuideDiagnostics.kt` y `ExplainIndentScopeGuideAction.kt`, con 17 pruebas puras y
  7 de plataforma. La suite queda en 171 tests y la cobertura en 92,4 % de líneas / 68,6 % de ramas.
- `buildPlugin` genera un ZIP con ambos iconos y sin `docs/images/`; el artefacto firmado sigue pendiente de autorización
  y de las variables de firma.
