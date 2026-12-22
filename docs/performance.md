# Rendimiento — línea base 1.5.0

**Fecha:** 2026-12-10
**Versión:** IndentScope 1.5.0
**Fuente:** `src/performanceTest/kotlin/com/access/ScopePerformanceTest.kt` y XML de `build/test-results/performanceTest`.

## Objetivo

Fijar una referencia reproducible antes de refactorizar la guía y añadir features. El objetivo no es competir por
milisegundos, sino detectar regresiones de orden de magnitud y evitar que cada feature nueva duplique el escaneo del
documento.

## Línea base

| Benchmark | Qué mide | Tiempo registrado | Límite |
| --- | --- | ---: | ---: |
| `textBracketIndexIsReusedForRepeatedQueries` | Construcción del índice y 100 consultas repetidas sin reescaneo | 185 ms | Las lecturas no aumentan tras la primera consulta |
| `largeTextFileGuideIsResolvedCorrectly` | Guía en un bloque Kotlin de 100 000 líneas | 217 ms | 3 000 ms |
| `largeIndentationOnlyScopeIsBoundedAndCorrect` | Guía en un `def` Python de 100 000 líneas | 102 ms | 3 000 ms |

Los tiempos incluyen el arranque y el overhead del test; son una referencia de orden de magnitud, no un benchmark
microscópico. La máquina de la ejecución registrada es un Mac mini de desarrollo. El README redondea la misma familia de
fixtures a ~150 ms y ~70 ms; para comparar fases, usa el XML porque es la fuente reproducible.

## Fase 1 de ZenCode (2026-12-10)

La extracción de `EditorFeature` / `FeatureRegistry` movió la caché de análisis a un objeto compartido por editor. La
primera ejecución en frío dio 146 ms, 302 ms y 101 ms; una segunda ejecución con la JVM caliente dio **96 ms, 128 ms y
65 ms** para los mismos tres benchmarks. No hay regresión de orden de magnitud y la ruta de caret sigue reutilizando el
índice. El primer valor de Kotlin es más alto por el arranque del fixture, no por un escaneo adicional.

## Cómo reproducir

```bash
./gradlew performanceTest
```

El XML queda en `build/test-results/performanceTest/TEST-com.access.ScopePerformanceTest.xml`. Para ver los tiempos:

```bash
python3 - <<'PY'
import xml.etree.ElementTree as ET
r = ET.parse('build/test-results/performanceTest/TEST-com.access.ScopePerformanceTest.xml').getroot()
for case in r.findall('testcase'):
    print(case.get('name'), case.get('time'), 's')
PY
```

## Scope Highlight (Fase 2)

Scope Highlight no añade un escaneo: pide el `ScopeAnalysis` a la misma caché por editor que usa la guía y solo crea
`TextAttributes` e intervalos de resaltado. Un movimiento de caret dentro de la misma línea no actualiza nada, y los
cambios de ámbito se agrupan con un alarm de 30 ms. La caché se prueba explícitamente en
`ScopeAnalysisCacheTest`: dos peticiones con el mismo snapshot y configuración producen **un solo** análisis.

## Cierre de 2.0.0 (Fase 4)

La ejecución en frío sobre el código congelado dio **142 ms, 298 ms y 88 ms**. La de Kotlin es superior a los 217 ms
originales pero entra dentro del rango de primera ejecución ya registrado (146–302 ms) y sigue muy por debajo del límite
de 3 s. No hay un escaneo nuevo por caret: Scope Highlight reutiliza la caché y las acciones de navegación solo analizan
cuando se invocan. No se aprecia regresión de orden de magnitud.

## ZC-2109 — caché, cancelación y estrés (2026-12-11)

Se añadió `largeNestedGuideChainIsResolved`, que resuelve cinco ámbitos contenedores en un archivo de 100 000 líneas.
La ejecución completa dio:

| Benchmark | Tiempo | Límite |
| --- | ---: | ---: |
| `textBracketIndexIsReusedForRepeatedQueries` | 237 ms | Sin reescaneo tras la primera consulta |
| `largeTextFileGuideIsResolvedCorrectly` | 364 ms | 3 000 ms |
| `largeIndentationOnlyScopeIsBoundedAndCorrect` | 123 ms | 3 000 ms |
| `largeNestedGuideChainIsResolved` | 102 ms | 3 000 ms |

Son los valores de la ejecución de release candidate del 2026-12-11; una ejecución caliente previa dio 97/121/69/69 ms.
No hay regresión de orden de magnitud. El benchmark nuevo cubre la cadena de ancestros que usan la guía de ámbitos
contenedores y el diagnóstico.

La cancelación es cooperativa: `TextBracketIndex` comprueba cada 4096 caracteres, el detector cada 1024 líneas y la
plataforma usa `ProgressManager`. `ProcessCanceledException` se propaga sin convertirse en fallback textual ni restaurar
guías nativas. `ScopeAnalysisCache` no publica un análisis cancelado.

`SemanticScopeStressTest` abre una clase Java con 300 métodos, recorre la cadena de hermanos, ejecuta 299 saltos
`Move to Next Method` y verifica que la edición invalida la caché sin perder los 300 métodos. `CancellationTest` y la
prueba de caché cubren la cancelación y la recuperación.

## Scope Navigation (Fase 3)

Las acciones de navegación construyen un `ScopeAnalysis` una vez por invocación y lo descartan al terminar. No hay
trabajo en segundo plano ni escaneos por movimiento de caret: el coste solo aparece cuando el usuario ejecuta la acción.
La búsqueda de hermanos se limita a líneas con la misma indentación y con un posible token de apertura antes de
consultar al detector.

## 2.1.1 — archivos grandes (2026-12-21)

Cambios de rendimiento: retardo adaptativo de la actualización cuando hay una reconstrucción pendiente (`rebuildDelayMs`),
índice de brackets con arrays primitivos y búsqueda binaria, memo del escaneo hacia delante por snapshot en
`ScopeDetector` y tres benchmarks nuevos (siete en total).

**Sonda temporal, 100 000 líneas, mediana de 3 ejecuciones.** La sonda no forma parte del repositorio, así que estas cifras
no se reproducen con `./gradlew performanceTest`. Los benchmarks fijan un límite de 3 s y, en los movimientos de caret,
cuentan las búsquedas de línea en lugar de medir el reloj.

| Ruta | Antes | Después |
| --- | ---: | ---: |
| Caret en un bloque Python de 100 000 líneas, cerca del inicio | 3,26 ms | 0,012 ms |
| Caret en un bloque Python de 100 000 líneas, cerca del final | 6,42 ms | 2,90 ms |
| Índice de brackets en Kotlin, primera construcción | 134,5 ms | 84,5 ms |
| Índice de brackets en Kotlin, con la JVM caliente | 37,8 ms | 19,9 ms |
| 200 carets en Kotlin | 1,42 ms | 1,43 ms |

Kotlin no recorre hacia delante porque sus llaves dan el cierre exacto, así que su caso no cambia. El memo vive mientras dura
el snapshot: una edición crea un análisis nuevo y por eso no ayuda al escribir. El retroceso desde el caret hasta la línea
que abre el bloque no está memoizado y sigue siendo proporcional a la distancia.

**Ejecución de validación** (`./gradlew test performanceTest koverVerify koverXmlReport ktlintCheck --rerun-tasks`,
2026-12-21, Mac de desarrollo): 278 tests y 7 benchmarks sin fallos; cobertura de 92,5 % de líneas y 69,7 % de ramas.

| Benchmark | Qué mide | Tiempo | Límite |
| --- | --- | ---: | ---: |
| `textBracketIndexIsReusedForRepeatedQueries` | Construcción del índice y 100 consultas repetidas | 176 ms | Sin relectura tras la primera consulta |
| `largeTextFileGuideIsResolvedCorrectly` | Guía en un bloque Kotlin de 100 000 líneas | 135 ms | 3 000 ms |
| `largeNestedGuideChainIsResolved` | Cadena de cinco ámbitos contenedores | 51 ms | 3 000 ms |
| `largeIndentationOnlyScopeIsBoundedAndCorrect` | Guía en un bloque Python de 100 000 líneas | 19 ms | 3 000 ms |
| `caretMovesInsideOneIndentationBlockWalkItOnce` | 50 movimientos de caret dentro de un bloque | 58 ms | Menos de 10 000 búsquedas de línea |
| `caretSweepAcrossALargeIndentationBlockStaysBounded` | 200 carets repartidos por un bloque Python de 100 000 líneas | 599 ms | 3 000 ms |
| `documentEditsRebuildTheAnalysisAndGuidesFollowTheText` | Cuatro reconstrucciones con bloques de 100 000 líneas | 82 ms | 3 000 ms |

Los tiempos incluyen la construcción del fixture y varían entre ejecuciones. El barrido de 200 carets es el más lento porque
cada caret vuelve hasta la apertura del bloque.

Sin medir: `Document` real (la sonda usó `String`; el IDE pasa `document.charsSequence`), PSI y el coste de pintado
(`softWrapCrossovers`). La validación en IDE sigue siendo manual según [validation.md](zencode/validation.md), §4, §7 y §8.

## Qué se conserva de 1.5.0

- El índice de brackets se construye una vez por snapshot del documento y se reutiliza.
- `ScopeAnalysis` se cachea por `modificationStamp`, `tabSize`, abridores permitidos y archivo.
- El `RangeHighlighter` se reutiliza mientras el rango no cambia.
- El controller está confinado al EDT y poda editores liberados.
- Los benchmarks están fuera de `test` para mantener la suite rápida y determinista.

## Presupuesto para 2.0

| Área | Presupuesto |
| --- | --- |
| Movimiento de caret | Sin escaneo hacia delante repetido: el resultado se memoriza por snapshot y se reutiliza `ScopeAnalysis`. El retroceso hasta la apertura sigue siendo proporcional a la distancia (peor caso medido: 2,90 ms con 100 000 líneas). |
| Cambio de documento | Invalidar el análisis una vez; no una vez por feature. Con reconstrucción pendiente, el retardo crece con el tamaño: 1 ms por cada 500 líneas, desde la base (20 ms la guía, 30 ms Scope Highlight) hasta 200 ms. |
| Features nuevas | Solo se ejecutan si están activas y disponibles. |
| PSI | Nunca en cada caret; cachear por `modificationStamp` y leer dentro de `ReadAction`. |
| Benchmarks | Los 7 actuales deben seguir por debajo de 3 s; añadir uno si una feature introduce una ruta nueva. |
| Suite normal | `./gradlew test` no debe incorporar benchmarks pesados. |

## Reglas de revisión

1. Cada fase debe ejecutar `./gradlew test performanceTest koverVerify ktlintCheck`.
2. Un cambio que añada un escaneo completo por evento de caret se rechaza o se rediseña.
3. Si una feature necesita PSI, debe cachear y medir; no se acepta «ya lo optimizaremos».
4. Si un benchmark se acerca al límite de 3 s, se investiga antes de subir el límite.
5. Los tiempos se registran en la Pull Request o en el changelog interno de la fase.

## Referencias

- [Auditoría](zencode/audit.md)
- [ADR 0002 — Arquitectura de features](adr/0002-editor-feature-architecture.md)
- [README — Tests](../README.md#tests)
