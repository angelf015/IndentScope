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

## Qué se conserva de 1.5.0

- El índice de brackets se construye una vez por snapshot del documento y se reutiliza.
- `ScopeAnalysis` se cachea por `modificationStamp`, `tabSize`, abridores permitidos y archivo.
- El `RangeHighlighter` se reutiliza mientras el rango no cambia.
- El controller está confinado al EDT y poda editores liberados.
- Los benchmarks están fuera de `test` para mantener la suite rápida y determinista.

## Presupuesto para 2.0

| Área | Presupuesto |
| --- | --- |
| Movimiento de caret | Sin escaneo completo del documento; reutilizar `ScopeAnalysis`. |
| Cambio de documento | Invalidar el análisis una vez; no una vez por feature. |
| Features nuevas | Solo se ejecutan si están activas y disponibles. |
| PSI | Nunca en cada caret; cachear por `modificationStamp` y leer dentro de `ReadAction`. |
| Benchmarks | Los 4 actuales deben seguir por debajo de 3 s; añadir uno si una feature introduce una ruta nueva. |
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
