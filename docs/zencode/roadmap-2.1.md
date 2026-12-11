# Propuesta de roadmap 2.1+ — Semantic Scope Engine

**Estado:** propuesta para revisión; no aprobada<br>
**Fecha:** 2026-12-10<br>
**Base:** ZenCode 2.0.0 publicada y en revisión de Marketplace<br>
**Sustituye:** la sección «Después de 2.0.0» de [plan.md](plan.md) solo después de su aprobación<br>
**Referencias:** [Visión](vision.md) · [Auditoría](audit.md) · [Plan 2.0](plan.md) ·
[ADR 0001](../adr/0001-zencode-identity.md) · [ADR 0002](../adr/0002-editor-feature-architecture.md) ·
[ADR 0003](../adr/0003-psi-language-strategy.md) · [Rendimiento](../performance.md) ·
[Compatibilidad](../compatibility.md) · [Release 2.0.0](release-2.0.0.md)

> Documento interno de planificación. No es documentación pública, no promete fechas y no autoriza a implementar las
> funcionalidades descritas. El README y el CHANGELOG siguen describiendo solo lo publicado.

## 1. Decisión propuesta

1. **2.0.x** se limita a correcciones de documentación, mappings y revalidación. Sin features nuevas.
2. **2.1** antepone el **Semantic Scope Engine** (ZC-24) a Method Focus. Sin un modelo de scopes fiable, Method Focus,
   la navegación semántica y los text objects serían frágiles.
3. **Method Focus y Cursor Focus pasan a 2.2**, después del motor semántico.
4. **La integración IdeaVim sigue siendo opcional** y se aborda en 2.3, sin bloquear Visual Focus.
5. **Semantic Editing (motions/text objects) solo se compromete si el spike demuestra viabilidad** (2.4).
6. **Noise Reduction se mantiene como spikes** (2.5), no como una lista de features comprometidas.
7. **Zen Profiles se pospone a 3.0**, cuando el resto de la experiencia esté estabilizado.
8. El catálogo de 25 IDs es una lista de candidatos; el éxito de ZenCode no depende de implementarlos todos.

## 2. Estado real de 2.0.0

| Dato | Valor comprobado |
| --- | --- |
| Versión | `2.0.0`, publicada y en revisión de Marketplace (2026-12-10) |
| ID / ficha | `com.access.IndentScope` / Marketplace `35438` |
| Tests | **221**: 137 de plataforma, 79 puros y 5 de recursos |
| Benchmarks | 3, separados de la suite; techo de 3 s |
| Cobertura | **91,7 % líneas / 67,8 % ramas**; gates 80 % / 50 % |
| Acciones estables | 7: `IndentScope.ToggleGuide`, `IndentScope.DiagnoseGuide` y cinco `ZenCode.MoveToScope*` |
| Settings | IDs históricos, `indentScope.xml` e `indentScopeProject.xml`; UI en Editor |
| Plataforma | `sinceBuild=252`; matriz 5/5 verificada |

Correcciones respecto al documento de planificación externo:

- La cobertura 91,5/67,7 era la línea base anterior; la última medición es 91,7/67,8.
- Hay **siete** IDs estables, no seis; el diagnóstico también es una acción pública.
- ZC-05 no es «parcial»: la navegación textual está disponible desde 2.0.0; lo pendiente es su extensión semántica.
- ZC-13 a ZC-23 no existen en [vision.md](vision.md); solo están definidos ZC-01 a ZC-12. Se incorporan aquí como
  propuesta, no como catálogo acordado.
- La actualización que hay que probar antes de publicar 2.0.0 es desde **1.5.0**, no desde 2.0.0.

## 3. Correcciones inmediatas de 2.0.x

1. **Mappings IdeaVim:** la documentación oficial de IdeaVim indica que los mappings a `<Action>` **no funcionan con
   `noremap`**. Los README ya se corrigen a `map`/`nmap` en esta rama. Verificar los siete IDs con `:actionlist` y un
   sandbox con IdeaVim.
2. **Revalidación:** reejecutar tests, benchmarks y matriz tras la publicación; registrar el baseline en
   [performance.md](../performance.md) y [compatibility.md](../compatibility.md).
3. **Documentación:** esta propuesta, el plan y el catálogo deben apuntar a una sola fuente de verdad. No crear un
   cuarto roadmap ni duplicar ADR.
4. **Sin versión 2.0.1 solo por documentación:** los cambios de README no modifican el artefacto. Si se necesita una
   2.0.1, debe incluir una corrección funcional real.

## 4. Catálogo reconciliado

| ID | Feature | Estado real | Propuesta |
| --- | --- | --- | --- |
| ZC-01 | Active Scope | Disponible | Mantener. |
| ZC-02 | Scope Highlight | Disponible, opt-in | Mantener y validar accesibilidad. |
| ZC-03 | Method Focus | Pendiente | 2.2, después del motor semántico. |
| ZC-04 | Method Separator | Rojo/nativo en la auditoría | Reabrir solo como spike; probable descarte. |
| ZC-05 | Scope Navigation | Disponible (textual) | Extensiones semánticas en 2.1/2.2; conservar IDs. |
| ZC-06 | Smart Folding | Amarillo/spike | 2.5, sin compromiso. |
| ZC-07 | Smart Gutter | Rojo/spike | 2.5, solo con APIs públicas. |
| ZC-08 | Smart Hints | Rojo/spike | 2.5, probable descarte. |
| ZC-09 | Focus Tabs | Rojo/spike | 2.5, probable descarte. |
| ZC-10 | Cursor Focus | Pendiente | 2.2. |
| ZC-11 | Context Highlight | Amarillo + PSI | 2.2+, solo con proveedor y opt-in. |
| ZC-12 | Zen Profiles | Pendiente | 3.0. |
| ZC-13 | IdeaVim Integration Core | Propuesta externa | 2.3, opcional. |
| ZC-14 | Zen Commands | Parcial: acciones existentes | 2.0.x–2.3. |
| ZC-15 | Mode-Aware Focus | Propuesta externa | 2.3, tras el adaptador. |
| ZC-16 | Semantic Motions | Propuesta externa | 2.4, solo si es viable. |
| ZC-17 | Semantic Text Objects | Propuesta externa | 2.4, selección antes que edición. |
| ZC-18 | Zen Mode Indicator | Propuesta externa | 2.3, si hay API segura. |
| ZC-19 | Zen Scope Tree | Propuesta externa | 2.2, no bloquear 2.1. |
| ZC-20 | Smart Relative Numbers | Propuesta externa | 3.0 opcional. |
| ZC-21 | Zen Marks | Propuesta externa | 2.4+, spike. |
| ZC-22 | Which-Key Integration | Propuesta externa | 3.0, solo documentación. |
| ZC-23 | Vim-Aware Profiles | Propuesta externa | 3.0. |
| ZC-24 | Semantic Scope Engine | Nuevo | 2.1, crítica. |
| ZC-25 | Child / Method Navigation | Nuevo | 2.1, tras el contrato. |

**Decisión pendiente:** si se aprueba el catálogo, incorporar ZC-13 a ZC-25 a [vision.md](vision.md) con su estado y
origen. Hasta entonces, este documento es la única referencia de los IDs nuevos.

## 5. 2.1 — Semantic Scope Engine

### Objetivo

Introducir un contrato común para resolver scopes sin eliminar el detector textual ni hacer obligatorios los plugins de
lenguaje. El motor existente sigue siendo el proveedor por defecto.

### Fuera de alcance de 2.1

- Method Focus, Cursor Focus y Context Highlight.
- Integración IdeaVim de nivel 2/3 y motions/text objects.
- Operaciones destructivas sobre rangos semánticos.
- Zen Profiles y Scope Tree como dependencia dura.

### Modelo conceptual

Ajustar los tipos a lo que ya existe; no duplicar `ScopeAnalysis`.

```kotlin
enum class ScopeKind {
    FILE, CLASS, METHOD, CONSTRUCTOR, LAMBDA,
    IF, ELSE, LOOP, TRY, CATCH, FINALLY,
    BLOCK, ARGUMENT_LIST, INDEX_OR_ARRAY, UNKNOWN
}

data class OffsetRange(val start: Int, val endExclusive: Int)

data class SemanticScope(
    val kind: ScopeKind,
    val fullRange: OffsetRange,
    val declarationRange: OffsetRange?,
    val bodyRange: OffsetRange?,
    val openingRange: OffsetRange?,
    val closingRange: OffsetRange?,
    val label: String?,
    val source: ScopeSource,
    val editableBody: Boolean,
)

enum class ScopeSource { TEXTUAL, PSI }
```

Reglas:

- Offsets de documento y fin exclusivo.
- `UNKNOWN` antes que adivinar.
- Un rango inferido no es apto para edición destructiva.
- El rango visual de la guía puede diferir del rango semántico; conservar la geometría actual.

### Contrato del proveedor

- Resolver el scope que contiene un offset, la cadena de ancestros, padre, hijos y hermanos reales.
- Distinguir disponibilidad, calidad y ausencia de resultado.
- Describir capacidades: clasificación, jerarquía y rangos editables.
- Mantener el proveedor textual para lenguajes sin PSI y como fallback.

### Proveedores y caché

| Proveedor | Estrategia |
| --- | --- |
| Textual | Adaptar el motor actual; conservar pruebas y comportamiento por defecto. |
| Java PSI | Primer candidato; dependencia opcional y descriptor separado. |
| Kotlin PSI | Segundo candidato, solo tras verificar APIs y compatibilidad. |
| Otros | Solo con evidencia de utilidad y mantenimiento viable. |

- Reutilizar `ScopeAnalysisCache`; separar índices textuales, resultado PSI y selección por caret si hace falta.
- Invalidar por documento, archivo, settings y disponibilidad del proveedor.
- Respetar read actions, indexación y cancelación; no analizar PSI por cada tecla en el EDT.
- Descartar resultados obsoletos; no retener `PsiElement` indefinidamente.
- Sin PSI válido, mantener la guía textual y fallar de forma segura en acciones que exijan semántica.

### Navegación semántica (ZC-25)

Acciones nuevas, sin reasignar las cinco existentes:

- Move to Child Scope.
- Move to Current Method.
- Move to Previous / Next Method.
- Move to Current Class.
- Semantic Previous / Next Sibling.

Requisitos: IDs nuevos aprobados, sin atajos por defecto, Find Action/Keymap, destinos deterministas, sin mover carets
secundarios, respeto a folds y fallback textual explícito.

### Pruebas y puerta de 2.1

- [ ] Active Scope y Scope Highlight conservan el comportamiento por defecto.
- [ ] El proveedor textual supera la suite de caracterización existente.
- [ ] Un proveedor PSI opcional resuelve métodos y jerarquía con fixtures.
- [ ] El plugin arranca sin Java/Kotlin y cae al proveedor textual.
- [ ] No hay rangos obsoletos, excepciones visibles ni retención de PSI.
- [ ] Benchmarks y matriz 5/5 sin regresiones inaceptables.
- [ ] ADR nuevo (0004+) con contrato, proveedor, caché y límites.

### Tareas 2.1

| ID | Tarea |
| --- | --- |
| ZC-2101 | Inventariar `ScopeAnalysis`, `ScopeDetector`, `ScopeAnalysisCache` y consumidores. |
| ZC-2102 | Definir el modelo común y el contrato de proveedor. |
| ZC-2103 | Adaptar el proveedor textual con pruebas de caracterización. |
| ZC-2104 | Spike de Java PSI: APIs públicas, read actions, indexación, invalidación y verifier. |
| ZC-2105 | Primer proveedor PSI opcional, solo si el spike es favorable. |
| ZC-2106 | Selección de proveedor, caché, cancelación y fallback. |
| ZC-2107 | Navegación hija/método/clase con IDs nuevos. |
| ZC-2108 | Diagnóstico del proveedor efectivo y del fallback. |
| ZC-2109 | Documentación, compatibilidad y release candidate 2.1. |
| ZC-2110 | Spike Kotlin PSI para 2.1.x o posterior; no bloquear 2.1. |

## 6. Después de 2.1

| Versión | Alcance propuesto | Gate |
| --- | --- | --- |
| 2.2 | Method Focus, Cursor Focus y, si cabe, Zen Scope Tree. | Motor semántico estable y composición visual. |
| 2.3 | Adaptador IdeaVim opcional y Mode-Aware Focus. | Spike de API y ausencia de dependencia dura. |
| 2.4 | Motions y text objects semánticos, si son viables. | Rangos fiables, multicaret y contratos Vim. |
| 2.5 | Smart Folding, Gutter, Hints y Focus Tabs. | Spikes y go/no-go; varias pueden descartarse. |
| 3.0 | Zen Profiles y experiencia integrada. | Features estables y settings coherentes. |

Las versiones son objetivos tentativos. No se anuncia ninguna en el README público hasta que esté implementada y
verificada.

## 7. Política IdeaVim

1. **Nivel 1 (ya disponible):** acciones IntelliJ mapeables con `map`/`nmap`. No requiere dependencia de IdeaVim.
2. **Nivel 2:** adaptador opcional para leer modos y ajustar el comportamiento visual; descriptor opcional y
   verificación de ID/API/versiones.
3. **Nivel 3:** motions y text objects nativos solo si la API de extensión lo permite. No simular motions con acciones
   que solo mueven el caret.

Reglas: el core no importa tipos de IdeaVim; no usar reflexión ni APIs internas; todas las suscripciones se liberan; la
incompatibilidad del adaptador no puede inutilizar las features generales.

## 8. Funciones rojas y ruido

La auditoría de 2.0 marcó Method Separator, Smart Gutter, Smart Hints y Focus Tabs como rojo/nativo o rojo/spike. Esta
propuesta **no las convierte en compromisos**: solo autoriza spikes acotados en 2.5 y exige un go/no-go explícito. Si no
hay una ventaja clara frente al IDE o una API pública segura, se descartan y se documenta el motivo.

## 9. Riesgos y decisiones abiertas

| Tema | Riesgo | Mitigación |
| --- | --- | --- |
| PSI vs. textual | Cambios inesperados en guía/navegación. | Fallback y pruebas de caracterización. |
| Dependencias opcionales | Builds incompatibles o plugin obligatorio. | Descriptores separados y matriz sin Java/Kotlin. |
| Caché y EDT | Latencia, resultados obsoletos, memoria. | Snapshot, cancelación y medición. |
| IdeaVim API | Cambios o APIs internas. | Niveles, spike y adaptador opcional. |
| Multicaret | Edición ambigua o destructiva. | Selección primero; decisión explícita. |
| 2.1 sobrecargado | Motor + PSI + navegación + Scope Tree. | Mover Scope Tree a 2.2. |
| Catálogo | IDs nuevos sin origen en el repo. | Aprobarlos y añadirlos a `vision.md`. |
| ADR | Duplicar 0001–0003. | Usar 0004+ y actualizar los existentes. |

Decisiones que necesitan aprobación del mantenedor:

1. ¿Se adopta este orden (2.1 motor semántico; Method Focus 2.2; IdeaVim 2.3; perfiles 3.0)?
2. ¿Se limita 2.1 al motor, navegación y primer proveedor PSI, dejando Scope Tree para 2.2?
3. ¿Se incorporan ZC-13 a ZC-25 a `vision.md` como catálogo propuesto?
4. ¿Se acepta Java PSI como primer proveedor y Kotlin después?
5. ¿Se mantienen las funciones rojas solo como spikes de 2.5?

## 10. Próximos pasos

1. Revisar y aprobar esta propuesta; mientras tanto, `plan.md` sigue siendo la referencia vigente.
2. Corregir los mappings IdeaVim en los README (hecho en esta rama) y probarlos en un sandbox.
3. Reejecutar el baseline tras 2.0.0.
4. Ejecutar ZC-2101–ZC-2104 y decidir el go/no-go de PSI con evidencia.
5. No iniciar Method Focus, IdeaVim nivel 2/3 ni edición semántica antes de la puerta de 2.1.

## Apéndice — Diferencias con el plan anterior

- El plan de 2.0 situaba Method Focus y Smart Folding en 2.1. Esta propuesta los mueve a 2.2/2.5 porque el motor
  semántico es una dependencia real.
- Zen Profiles pasa de 2.1/2.2 a 3.0 para no mezclar perfiles con el motor y la integración Vim.
- Las funciones rojas no se reabren como features; solo como spikes.
- Los ZC-13 a ZC-23 se incorporan como propuesta externa, no como catálogo ya acordado.
- Los ADR nuevos empiezan en 0004; no se duplican 0001–0003.
