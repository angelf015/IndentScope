# ZC-2101 — Inventario del detector y la caché

**Estado:** completado (2026-12-10)
**Alcance:** lectura de código y tests; sin cambios de comportamiento
**Base:** ZenCode 2.0.0 (commit de release `628d821`)
**Siguiente:** ZC-2102 — contrato común de scopes (completado; ver [ADR 0004](../adr/0004-semantic-scope-contract.md))<br>
**Referencias:** [Roadmap 2.1+](roadmap-2.1.md) · [Plan 2.0](plan.md) · [ADR 0002](../adr/0002-editor-feature-architecture.md) ·
[ADR 0003](../adr/0003-psi-language-strategy.md)

## 1. Resumen

El detector actual es una base textual sólida, pura y bien probada. Resuelve el scope que contiene una línea y su cadena
de ancestros, pero no conoce tipos semánticos, hijos, hermanos reales ni rangos de edición. La caché compartida funciona
para las features visuales, aunque su clave no contempla proveedores PSI ni la disponibilidad del lenguaje.

La conclusión es conservar el motor textual como proveedor por defecto y añadir una capa de contrato encima, sin
reescribir `ScopeDetector` ni cambiar la geometría de `ScopeGuide`.

## 2. Flujo actual

```text
EditorEx
  └─ ScopeAnalysisCache.get(tabSize, allowedOpeners)
       └─ ScopeAnalysis.create(editor, tabSize, allowedOpeners)
            ├─ DocumentLineMap(document)
            ├─ BracketScanner(editor, chars, lines)
            │    ├─ PsiFile + BraceMatcher (si está disponible)
            │    └─ TextBracketScanner / TextBracketIndex (fallback)
            └─ ScopeDetector(chars, lines, brackets, tabSize, allowedOpeners)
                 └─ findGuide(line) / findGuides(line, limit): List<ScopeGuide>
```

Consumidores:

- `CurrentScopeIndentGuideController` → `findGuides(caretLine, limit)`.
- `ScopeHighlightFeature` → `findGuide(caretLine)`.
- `ScopeNavigation` y acciones → `findGuides(line, 2)`.
- `GuideDiagnostics` → crea un `ScopeAnalysis` nuevo y llama a `findGuides`.
- Tests puros, de plataforma y benchmarks.

## 3. Inventario de componentes

| Componente | Responsabilidad | Observaciones para 2.1 |
| --- | --- | --- |
| `ScopeAnalysis` | Construye detector, line map y bracket resolver para un snapshot. | Solo expone `detector`; no hay proveedor ni modelo semántico. |
| `ScopeAnalysisCache` | Reutiliza el análisis por editor mientras no cambien stamp, tabSize, openers y fileKey. | Clave sin proveedor, lenguaje, modificación PSI ni estado de commit. No es explícitamente thread-safe. |
| `ScopeDetector` | Resuelve el scope de una línea y sus ancestros con indentación y brackets. | Puro y testeable. No expone hijos/hermanos ni tipos. `findGuides` solo camina hacia arriba. |
| `ScopeGuide` | Modelo visual: `anchorLine`, `endLine`, `columnZero`, `endsAtClosingLine`. | No tiene offsets, `kind`, padre, hijos ni calidad. Es un contrato de renderizado, no semántico. |
| `LineMap` / `DocumentLineMap` / `TextLineMap` | Abstracción de líneas y offsets. | Buena base para tests puros; `TextLineMap` ya construye el índice de líneas. |
| `BracketResolver` | Contrato de brackets: opener, closer, código, block opener, construct start. | Separación correcta entre plataforma y texto. |
| `BracketScanner` | Usa `BraceMatcher` de la plataforma y cae al escáner textual. | Guarda un `PsiFile` durante la vida del análisis; posible retención. `hasCode` usa siempre el escáner textual. |
| `TextBracketScanner` / `TextBracketIndex` | Lexer de strings/comentarios y pares de brackets para el fallback. | Índice inmutable y reutilizable; bien encapsulado. |
| `CurrentScopeIndentGuideController` | Actualiza la guía y aplica la política de guías nativas. | Consume la caché compartida; no debe convertirse en el contenedor del motor semántico. |
| `ScopeHighlightFeature` | Pinta el fondo del scope con `findGuide`. | Reutiliza la caché; buen ejemplo de feature que solo consume. |
| `ScopeNavigation` | Resuelve inicio, fin, padre y hermanos con el detector textual. | Los hermanos usan indentación y un pre-filtro de tokens; no hay contrato de proveedor. |
| `GuideDiagnostics` | Explica por qué la guía se ve o no. | **Crea un `ScopeAnalysis` nuevo**, sin pasar por la caché; duplica escaneo. |
| `IndentScopeService` | Registra feature sets y expone `analysisCacheFor(editor)`. | Punto natural para un futuro registro de proveedores. |
| Tests | 221 tests; `ScopeAnalysisCacheTest` prueba la reutilización; benchmarks de 100 000 líneas. | No hay tests de contrato de proveedor ni de PSI semántico. |

## 4. Contratos y supuestos actuales

- El análisis se calcula para un `EditorEx`; la ruta pura existe solo a través de `TextLineMap` y `TextBracketScanner` en
  tests.
- El detector trabaja con líneas y offsets de documento; la guía visual usa líneas.
- `allowedOpeners` decide qué tipos de scope son visibles; no hay selección de lenguaje.
- `BracketScanner` intenta el `BraceMatcher` de la plataforma; si no hay `PsiFile` o matcher, usa el fallback textual.
- La caché se invalida por `modificationStamp`, `tabSize`, openers y un `fileKey` basado en tipo y nombre de archivo.
- `findGuides` devuelve ancestros caminando hacia atrás desde la línea del caret; no enumera hijos ni hermanos.
- La guía visual se dibuja a partir de líneas; `endsAtClosingLine` distingue scopes con cierre de los basados en
  indentación.
- El controller y las features aplican los cambios en EDT; la caché no tiene sincronización propia.

## 5. Hallazgos relevantes

1. **No existe un modelo semántico.** `ScopeGuide` no sirve para Method Focus, text objects ni navegación a métodos: no
   tiene `kind`, rangos de declaración/cuerpo, padre, hijos ni capacidades editables.
2. **No existe un contrato de proveedor.** `ScopeAnalysis` construye `ScopeDetector` directamente; no hay punto de
   selección entre textual, Java PSI y Kotlin PSI.
3. **La caché no contempla PSI.** Falta provider id, lenguaje, contador de modificación PSI y estado de commit. Un
   análisis textual podría quedarse cacheado aunque el PSI pase a estar disponible sin cambiar el documento.
4. **`BracketScanner` puede retener PSI.** El `PsiFile` se guarda en el análisis cacheado; para 2.1 conviene resolverlo
   dentro de una read action y no conservarlo indefinidamente, o usar un puntero seguro.
5. **`GuideDiagnostics` duplica el análisis.** Es una mejora de bajo riesgo hacer que use la caché del servicio o del
   contexto, manteniendo el mismo resultado.
6. **La navegación textual ya cubre parte del valor.** Las cinco acciones actuales no deben cambiar de IDs ni de
   semántica; las nuevas acciones semánticas deben ser adicionales.
7. **La base pura es reutilizable.** `ScopeDetector` no depende de `EditorEx`; se puede envolver en un proveedor textual
   sin reescribirlo.
8. **El rendimiento está protegido.** `TextBracketIndex` se construye una vez y los benchmarks cubren 100 000 líneas;
   cualquier proveedor PSI debe respetar esa disciplina.

## 6. Recomendaciones para ZC-2102

1. Mantener `ScopeGuide` como contrato visual y crear un `SemanticScope` separado con offsets, `kind`, `source`,
   capacidades y calidad.
2. Introducir un `ScopeProvider` que resuelva:
   - scope que contiene un offset;
   - cadena de ancestros;
   - padre, hijos y hermanos;
   - capacidades (clasificación, jerarquía, rangos editables);
   - calidad/ausencia de resultado.
3. Implementar primero un `TextualScopeProvider` que envuelva el `ScopeDetector` actual; no cambiar su comportamiento
   por defecto.
4. Seleccionar proveedor por lenguaje y disponibilidad; textual como fallback obligatorio.
5. Extender la clave de caché con proveedor, lenguaje, modificación PSI y estado de commit; validar el snapshot antes de
   aplicar resultados asíncronos.
6. Resolver PSI en read action, con cancelación; no retener `PsiElement`/`PsiFile` de forma indefinida.
7. Hacer que `GuideDiagnostics` consuma la misma caché y muestre el proveedor efectivo y el motivo del fallback.
8. Mantener las acciones actuales y añadir las semánticas con IDs nuevos, sin atajos por defecto.
9. Añadir tests de contrato del proveedor, fallback sin Java/Kotlin y benchmarks comparativos.

## 7. Preguntas para ZC-2102

- ¿`SemanticScope` vive en `com.access.scope` o se mantiene en el paquete plano actual?
- ¿`findGuides` se adapta para devolver `SemanticScope` o se conserva y el proveedor añade consultas nuevas?
- ¿Cómo se representa la calidad: enum, flags o resultado sellado?
- ¿La selección de proveedor es por archivo, por lenguaje o por editor?
- ¿El diagnóstico debe ejecutarse en EDT y reutilizar la caché, o puede ser asíncrono?
- ¿Se necesita un registro de proveedores en `IndentScopeService` o basta un selector puro por `Language`?
- ¿Cómo se invalida la caché cuando el PSI cambia sin cambiar el documento?
- ¿Se acepta mantener el `PsiFile` en el análisis o se sustituye por un puntero seguro?

## 8. Criterio de salida de ZC-2101

- Inventario revisado y aceptado.
- Sin cambios de comportamiento ni de IDs.
- Decisiones de ZC-2102 identificadas.
- La suite sigue en 221 tests verdes y los benchmarks no cambian.

## 9. Próximo paso

Abrir **ZC-2102**: definir el modelo `SemanticScope` y el contrato `ScopeProvider`, sin implementar todavía el proveedor
PSI. La primera entrega debe poder envolver el detector textual actual y conservar la guía y el Scope Highlight sin
cambios visibles.
