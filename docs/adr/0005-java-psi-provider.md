# ADR 0005 — Proveedor Java PSI opcional, selección y caché

- **Estado:** aceptado
- **Fecha:** 2026-12-10
- **Relacionado:** [Roadmap 2.1+](../zencode/roadmap-2.1.md) ·
  [Spike ZC-2106](../zencode/zc-2106-psi-spike.md) · [ADR 0003](0003-psi-language-strategy.md) ·
  [ADR 0004](0004-semantic-scope-contract.md)

## Contexto

El contrato de [ADR 0004](0004-semantic-scope-contract.md) dejó el proveedor textual como fallback y aplazó un
proveedor PSI opcional. El spike [ZC-2106](../zencode/zc-2106-psi-spike.md) confirmó que Java PSI es viable en
IntelliJ Platform 2025.2/2025.3, que el plugin Java expone `com.intellij.modules.java` y que el acceso debe hacerse
bajo read action, sin retener `PsiElement`/`PsiFile` y con invalidación por PSI.

ZC-2107 implementa el primer proveedor de producción. El objetivo no es todavía la navegación semántica completa, sino
seleccionar Java PSI cuando esté disponible, clasificar scopes con precisión y mantener el textual como fallback
obligatorio. La guía y Scope Highlight no deben cambiar.

## Decisión

### 1. Proveedor Java opcional

Se añade `JavaScopeProvider`, que clasifica el elemento semántico más cercano:

| Elemento PSI | `ScopeKind` |
| --- | --- |
| `PsiClass` | `CLASS` |
| `PsiMethod` | `METHOD` o `CONSTRUCTOR` |
| `PsiLambdaExpression` | `LAMBDA` |
| `PsiIfStatement` | `IF` |
| `PsiLoopStatement` | `LOOP` |
| `PsiTryStatement` | `TRY` |
| `PsiCatchSection` | `CATCH` |
| `PsiSwitchStatement` | `SWITCH` |
| `PsiCodeBlock` de `finally` | `FINALLY` |
| Otros `PsiCodeBlock` que no son cuerpo de control | `BLOCK` |
| `PsiExpressionList` / `PsiParameterList` | `ARGUMENT_LIST` |

Los scopes PSI declaran `source=PSI`, `quality=EXACT` y `editableBody=false`. `bodyRange` se rellena para métodos,
lambdas y clases; los rangos editables siguen deshabilitados hasta ZC-2108.

### 2. Selección por disponibilidad y lenguaje

`ScopeProviderRegistry` selecciona el proveedor en este orden:

1. Si el plugin Java está cargado y habilitado, `JavaScopeProviderFactory` comprueba que el documento esté commiteado y
   que `PsiDocumentManager` lo resuelva como `PsiJavaFile`.
2. Si la comprobación anterior falla, se usa `TextualScopeProvider`.
3. Cualquier excepción no cancelatoria se registra y se resuelve con el textual.

La comprobación se hace por archivo, no por extensión: un `.java` sin PSI válido o con el documento sin commitear usa el
textual. Así nunca se muestran rangos PSI obsoletos.

### 3. Carga opcional sin dependencia dura

`plugin.xml` declara:

```xml
<depends optional="true" config-file="zencode-java.xml">com.intellij.modules.java</depends>
```

`zencode-java.xml` es un descriptor marcador vacío. La fábrica Java se referencia desde el registro solo dentro de la
guarda de disponibilidad; la clase no se carga si el plugin Java no está presente. `build.gradle.kts` añade
`bundledPlugin("com.intellij.java")` únicamente como dependencia de compilación y de tests.

Se descarta un extension point propio: el harness de tests de la plataforma no registra EPs de plugin y su declaración
impedía cargar el descriptor completo. También se descarta la reflexión, prohibida por el roadmap. La fábrica guardada
cumple el mismo aislamiento sin APIs internas ni `Class.forName`.

### 4. Sin retención de PSI

`JavaScopeProvider` conserva solo `Project` y `Document`. En cada consulta vuelve a resolver el `PsiJavaFile` con
`PsiDocumentManager`; no guarda `PsiFile` ni `PsiElement` en la caché de análisis. Si el proyecto está dispuesto, el
documento no está commiteado o la resolución falla, devuelve el resultado textual.

### 5. Read actions y cancelación

Todo acceso a PSI se ejecuta con `Application.runReadAction`. `ProcessCanceledException` se propaga; el resto de
excepciones se registra en debug y se traduce en fallback textual. Las consultas son puntuales y bajo demanda
(diagnóstico y futuras acciones), no se ejecutan por cada tecla ni desde el renderer de la guía.

El proveedor solo usa el árbol de sintaxis: no resuelve tipos, no consulta índices y no depende de que el proyecto esté
en smart mode. Por eso es seguro en dumb mode; si en el futuro se añade resolución, deberá pasar por `DumbService`.

### 6. Caché e invalidación

`ScopeAnalysisCache` mantiene la clave existente y añade la modificación PSI:

- `Document.modificationStamp`;
- tamaño de tabulación y openers habilitados;
- identidad del archivo (`fileType:name`);
- `PsiModificationTracker.modificationCount` solo para análisis PSI.

La primera petición lee el contador PSI para sembrar la caché. Los análisis textuales no se invalidan por cambios PSI
de otros archivos. Un documento sin commitear no crea proveedor PSI, así que no se reutilizan rangos de una versión
anterior.

### 7. Hijos y hermanos

`children` y `firstChild` siguen delegando en el proveedor textual. El proveedor PSI declara
`children=true` porque esa consulta funciona, pero `siblings=false` y `editableRanges=false`. La navegación semántica a
método, clase y hermanos queda para ZC-2108.

## Consecuencias

### Positivas

- Los archivos Java obtienen clasificación exacta y jerarquía de ancestros sin cambiar la guía.
- El plugin sigue arrancando sin Java: la dependencia es opcional y el textual es el fallback.
- No se retiene PSI y la caché se invalida por documento y por modificación PSI.
- El diagnóstico existente ya muestra proveedor, calidad y capacidades sin cambios adicionales.
- La selección es testeable sin deshabilitar el plugin Java.

### Negativas y riesgos

- Los hijos y hermanos siguen siendo textuales; la clasificación PSI no se propaga a esas consultas.
- El proveedor no se usa con documentos sin commitear; en ese intervalo el diagnóstico muestra el textual.
- La ausencia real de Java ya se probó en PyCharm Community 2025.2.6.3; el proveedor textual y las acciones
  semánticas deshabilitadas son el comportamiento esperado.
- Cada consulta PSI resuelve el archivo de nuevo; es barato para un `findElementAt`, pero no debe convertirse en un
  escaneo por keystroke.
- Kotlin PSI ya tiene prueba runtime (2026-12-11); su proveedor de producción sigue pendiente. La navegación
  semántica de ZC-2108 se documenta en [ADR 0006](0006-semantic-navigation.md).

## Alternativas consideradas

| Alternativa | Motivo de rechazo |
| --- | --- |
| Extension point propio | El harness de tests no lo registra y su declaración rompía la carga del descriptor. |
| Reflexión (`Class.forName`) | Prohibida por el roadmap; la fábrica guardada evita APIs internas. |
| Dependencia dura de Java | Impide usar el plugin en productos sin Java. |
| Retener `PsiFile` en la caché | Riesgo de rangos obsoletos y retención de PSI. |
| Resolver PSI por cada tecla | Coste innecesario; la guía y el highlight siguen siendo textuales. |
| Implementar ya la navegación a método/clase | Mezcla ZC-2107 con ZC-2108 y amplía el riesgo. |

## Fuera de alcance

- Kotlin PSI de producción.
- Hermanos semánticos y rangos editables.
- Navegación a método, clase o hermanos (ZC-2108).
- Resolución de tipos, índices o refactorizaciones.
- Cambios visibles en la guía, Scope Highlight, settings o IDs de acciones.

## Criterios de aceptación

- [x] Un `.java` con Java disponible usa `ScopeSource.PSI`; un archivo no Java usa el textual.
- [x] El proveedor clasifica clase, método, constructor, lambda, `if`, bucle, `try`, `catch`, `finally` y `switch`.
- [x] `ancestors` devuelve método y clase para un `if` anidado.
- [x] El documento sin commitear cae al textual.
- [x] La caché reutiliza el análisis sin cambios y lo invalida al editar el documento.
- [x] La selección cae al textual cuando la disponibilidad de Java es falsa.
- [x] No se retienen `PsiFile` ni `PsiElement` en la caché.
- [x] `test performanceTest koverVerify ktlintCheck buildPlugin verifyPluginStructure` pasan.
- [x] `verifyPlugin -PverifyAndroidStudio` da 5/5 compatible sin avisos de API obsoleta ni defectos de configuración.
- [x] Una instancia limpia de IC-2025.2.6.3 carga ZenCode y el diagnóstico muestra `Scope provider: PSI (exact)` en Java.
- [x] PyCharm Community 2025.2.6.3, sin el plugin Java, carga ZenCode y cae al proveedor textual.
- [x] Las acciones muestran su texto localizado, no claves `%action.*`.

## Evidencia

- **Tests:** 261 (160 de plataforma, 93 puros, 8 de recursos); 4 benchmarks.
- **Cobertura:** gates `koverVerify` superados.
- **Formato y estructura:** `ktlintCheck`, `buildPlugin` y `verifyPluginStructure` correctos.
- **Verifier:** IC-252.28539.97, AI-262.9437.185.2621.16467767, IU-253.33813.55, IU-261.27258.48 e
  IU-262.10968.63 compatibles; sin usos de API obsoleta ni defectos de configuración.
- **Tests específicos:** `JavaScopeProviderTest` cubre selección PSI, clasificación de clase, constructor, lambda,
  `try`, `switch`, bloque, `catch` y `finally`, ancestros, caché, documento sin commitear, hijos textuales, ausencia
  simulada de Java y archivos no Java. `IndentScopeBundleTest` comprueba que cada acción tiene texto y descripción
  localizados con la clave `action.<id>.text` / `.description` y que no quedan claves `%` en el descriptor.

## Validación en instancia limpia

El 2026-12-11 se arrancó un sandbox limpio de IntelliJ IDEA Community 2025.2.6.3 con el plugin construido desde el
árbol de trabajo:

- El log registró `Loaded custom plugins: ZenCode (2.0.0)`.
- Se abrió `Example.java` y la guía se dibujó sobre el `if` de la línea 3.
- El diagnóstico mostró:

  ```text
  Scope provider: PSI (exact).
  Capabilities: ancestors yes; children yes; classification yes; siblings no; editable ranges no.
  File: Example.java (Java)
  IDE: IntelliJ IDEA 2025.2.6.3 (IC-252.28539.97)
  Plugin: 2.0.0
  ```

La prueba detectó que las acciones mostraban `%action.*` en el buscador. Se corrigió el descriptor para usar las
claves de localización por ID (`action.<action-id>.text` y `.description`) y se añadió una prueba de regresión.

### PyCharm Community sin Java

El 2026-12-11 se instaló el ZIP local en un sandbox limpio de **PyCharm Community 2025.2.6.3**
(PC-252.28539.145), que no incluye el plugin Java. El plugin cargó como `ZenCode (2.0.0)` y el
diagnóstico de `Example.java` mostró:

```text
Scope provider: textual (heuristic).
Capabilities: ancestors yes; children yes; classification no; siblings no; editable ranges no.
Method/class navigation and editable semantic ranges need a PSI provider; the textual fallback remains active.
IDE: PyCharm 2025.2.6.3 (PC-252.28539.145)
Plugin: 2.0.0
File: Example.java (textmate)
```

La guía siguió funcionando con el detector textual y no hubo excepciones de `com.access`.
