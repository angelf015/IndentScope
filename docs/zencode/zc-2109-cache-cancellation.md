# ZC-2109 — Caché, cancelación, benchmarks y estrés

**Estado:** completado (2026-12-11)  
**Referencias:** [Roadmap 2.1+](roadmap-2.1.md) · [ADR 0005](../adr/0005-java-psi-provider.md) ·
[ADR 0006](../adr/0006-semantic-navigation.md) · [Rendimiento](../performance.md)

## 1. Objetivo

Cerrar la calidad del motor semántico 2.1 antes del release candidate:

- confirmar que la caché no conserva resultados obsoletos ni PSI;
- hacer cooperativa la cancelación de los escaneos largos;
- añadir un benchmark para la cadena de ámbitos contenedores;
- someter la navegación semántica a un archivo grande y a ciclos de invalidación.

## 2. Caché

`ScopeAnalysisCache` mantiene una entrada por editor y sigue usando esta clave:

- `Document.modificationStamp`;
- tamaño de tabulación;
- abridores habilitados;
- identidad del archivo (`fileType:name`);
- `PsiModificationTracker.modificationCount` solo para análisis PSI.

Decisiones adicionales:

- La primera petición lee el contador PSI para sembrar la caché. Los análisis textuales no se invalidan por cambios PSI de
  otros archivos.
- Un análisis cancelado no se publica en la caché. La fábrica se inyecta en el constructor para probar este caso sin
  depender del estado global de la plataforma.
- Ningún campo del análisis guarda `PsiElement` ni `PsiFile`: el proveedor Java y `BracketScanner` resuelven el archivo
  desde el `Document` solo cuando lo necesitan (`codeConstructStart`), y el matcher guardado es independiente del
  `PsiFile`. La prueba `testCachedAnalysisDoesNotRetainPsiElements` comprueba que no hay campos PSI en el análisis.
- La caché se libera con el `EditorFeatureSet` del editor; las acciones usan una caché de una sola invocación cuando el
  editor no está registrado.

## 3. Cancelación

Se añadió `CancellationChecker`, una interfaz funcional con implementación no-op para tests y benchmarks puros.

- `TextBracketIndex` comprueba cancelación cada 4096 caracteres durante la construcción del índice.
- `TextBracketScanner` propaga el checker al índice.
- `ScopeDetector` comprueba cancelación en los bucles de búsqueda y en los escaneos hacia delante.
- `TextualScopeProvider.children` comprueba cancelación mientras recorre un ámbito grande.
- `BracketScanner` usa `ProgressManager::checkCanceled` para el índice textual y para sus propios recorridos de plataforma.
- `ScopeAnalysis` y `ScopeAnalysisCache` comprueban cancelación antes y después de construir el análisis.
- `ProcessCanceledException` se propaga sin convertirse en fallback textual, sin restaurar guías nativas y sin mostrar un
  diálogo de diagnóstico. Los `catch` de features, controller, diagnóstico y `BracketScanner` lo rethrow.

La cancelación es cooperativa: no crea hilos ni trabajo en segundo plano. El trabajo pesado sigue ocurriendo solo cuando
la guía, el highlight, el diagnóstico o una acción lo solicitan.

## 4. Benchmarks

Se añadió `largeNestedGuideChainIsResolved`, que resuelve cinco ámbitos contenedores en un archivo de 100 000 líneas.
La ejecución del 2026-12-11 dejó:

| Benchmark | Tiempo | Límite |
| --- | ---: | ---: |
| `textBracketIndexIsReusedForRepeatedQueries` | 237 ms | Sin reescaneo tras la primera consulta |
| `largeTextFileGuideIsResolvedCorrectly` | 364 ms | 3 000 ms |
| `largeIndentationOnlyScopeIsBoundedAndCorrect` | 123 ms | 3 000 ms |
| `largeNestedGuideChainIsResolved` | 102 ms | 3 000 ms |

Son los valores de la ejecución de release candidate; una ejecución caliente previa dio 97/121/69/69 ms. No hay
regresión de orden de magnitud. El benchmark nuevo cubre la ruta de ancestros que usa el diagnóstico y la guía de ámbitos
contenedores.

## 5. Pruebas de estrés

`SemanticScopeStressTest` genera una clase Java con **300 métodos**, cada uno con un `if`:

- el proveedor PSI expone los 300 métodos;
- la cadena de hermanos recorre los 300;
- 299 saltos `Move to Next Method` se resuelven en menos de 5 s;
- una segunda petición reutiliza el mismo análisis;
- tras editar y commitear el documento, la caché se invalida, el proveedor sigue siendo PSI y los 300 métodos siguen
  visibles.

`CancellationTest` cubre la cancelación del índice textual y del escaneo hacia delante del detector.
`ScopeAnalysisCacheTest` comprueba que un análisis cancelado no se cuenta como build ni queda cacheado.

## 6. Evidencia

- **261 tests** (160 de plataforma, 93 puros, 8 de recursos), 0 fallos.
- **4 benchmarks**, 0 fallos; ninguno supera 3 s.
- `koverVerify`, `ktlintCheck`, `buildPlugin` y `verifyPluginStructure` correctos.
- `verifyPlugin -PverifyAndroidStudio`: **5/5 compatible**, sin APIs obsoletas ni defectos de configuración.

## 7. Límites

- No hay análisis en segundo plano ni cancelación asíncrona; la cancelación es cooperativa dentro de la llamada actual.
- El proveedor Kotlin de producción sigue pendiente; el textual cubre Kotlin.
- No se añaden rangos editables ni operaciones destructivas.
- La caché sigue siendo por editor y de una sola entrada; no se comparte entre editores.
