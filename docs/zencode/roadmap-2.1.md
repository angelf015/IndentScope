# Roadmap 2.1+ — Semantic Scope Engine

**Estado:** aprobada por el mantenedor el 2026-12-10<br>
**Fecha:** 2026-12-10<br>
**Base:** ZenCode 2.0.0 publicada y en revisión de Marketplace<br>
**Sustituye:** la sección «Después de 2.0.0» de [plan.md](plan.md) desde el 2026-12-10<br>
**Referencias:** [Visión](vision.md) · [Auditoría](audit.md) · [Plan 2.0](plan.md) ·
[ADR 0001](../adr/0001-zencode-identity.md) · [ADR 0002](../adr/0002-editor-feature-architecture.md) ·
[ADR 0003](../adr/0003-psi-language-strategy.md) · [Rendimiento](../performance.md) ·
[Compatibilidad](../compatibility.md) · [Release 2.0.0](release-2.0.0.md) · [Release 2.1.0 RC](release-2.1.0.md)

> Documento interno de planificación. No es documentación pública, no promete fechas y no autoriza a implementar las
> funcionalidades descritas. El README y el CHANGELOG describen la release candidate 2.1.0 preparada localmente; la
> ficha pública sigue mostrando 2.0.0 hasta que el mantenedor publique la nueva versión.

## 1. Decisión propuesta

1. **2.0.x** se limita a correcciones de documentación, mappings y revalidación. Sin features nuevas.
2. **2.1.0** introduce el contrato común de scopes, adapta el proveedor textual y añade la navegación al primer hijo.
   Sin PSI de producción.
3. **2.1.x** aborda el spike Java PSI, el proveedor opcional y la navegación a método/clase y hermanos estructurales.
4. **2.2** añade Method Focus, Cursor Focus y Context Highlight. Scope Tree queda en 2.2.x, fuera del núcleo de 2.2.
5. **2.3** añade la integración opcional con IdeaVim y Mode-Aware Focus.
6. **2.4** solo se compromete si el spike de motions/text objects demuestra viabilidad.
7. **2.5** mantiene Noise Reduction como spikes, no como features comprometidas.
8. **3.0** pospone Zen Profiles hasta que el resto de la experiencia esté estabilizado.
9. El catálogo de 25 IDs es una lista de candidatos; el éxito de ZenCode no depende de implementarlos todos.

**Convención de versiones:** `2.1.0` es la primera entrega de la serie; `2.1.x` son parches y extensiones compatibles.
Las tablas usan `2.1` para referirse a la serie completa.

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

- La cobertura 91,5/67,7 era la línea base anterior; la última medición de la RC es 92,1/68,7.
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
4. **2.0.1:** solo si aparece una corrección funcional real. Los cambios de README no modifican el artefacto y no
   justifican una versión nueva.
5. **Roadmap público:** no anunciar 2.1 hasta que esta propuesta se apruebe. Después, actualizar `ROADMAP.md` sin
   prometer fechas ni features rojas.

## 4. Catálogo reconciliado

| ID | Feature | Estado real | Propuesta |
| --- | --- | --- | --- |
| ZC-01 | Active Scope | Disponible | Mantener. |
| ZC-02 | Scope Highlight | Disponible, opt-in | Mantener y validar accesibilidad. |
| ZC-03 | Method Focus | Pendiente | 2.2, después del motor semántico. |
| ZC-04 | Method Separator | Rojo/nativo en la auditoría | Reabrir solo como spike; probable descarte. |
| ZC-05 | Scope Navigation | Disponible (textual) | Extensiones semánticas en 2.1.x; conservar IDs. |
| ZC-06 | Smart Folding | Amarillo/spike | 2.5, sin compromiso. |
| ZC-07 | Smart Gutter | Rojo/spike | 2.5, solo con APIs públicas. |
| ZC-08 | Smart Hints | Rojo/spike | 2.5, probable descarte. |
| ZC-09 | Focus Tabs | Rojo/spike | 2.5, probable descarte. |
| ZC-10 | Cursor Focus | Pendiente | 2.2. |
| ZC-11 | Context Highlight | Amarillo + PSI | 2.2, opcional y solo con proveedor. |
| ZC-12 | Zen Profiles | Pendiente | 3.0. |
| ZC-13 | IdeaVim Integration Core | Propuesta externa | 2.3, opcional. |
| ZC-14 | Zen Commands | Parcial: acciones existentes | 2.0.x solo documentación/IDs; comandos nuevos en 2.3. |
| ZC-15 | Mode-Aware Focus | Propuesta externa | 2.3, tras el adaptador. |
| ZC-16 | Semantic Motions | Propuesta externa | 2.4, solo si es viable. |
| ZC-17 | Semantic Text Objects | Propuesta externa | 2.4, selección antes que edición. |
| ZC-18 | Zen Mode Indicator | Propuesta externa | 2.3, si hay API segura. |
| ZC-19 | Zen Scope Tree | Propuesta externa | 2.2.x opcional; no bloquear 2.2. |
| ZC-20 | Smart Relative Numbers | Propuesta externa | 3.0 opcional. |
| ZC-21 | Zen Marks | Propuesta externa | 2.4+, spike. |
| ZC-22 | Which-Key Integration | Propuesta externa | 3.0, solo documentación. |
| ZC-23 | Vim-Aware Profiles | Propuesta externa | 3.0. |
| ZC-24 | Semantic Scope Engine | Nuevo | 2.1.0: contrato; 2.1.x: PSI. |
| ZC-25 | Child / Method Navigation | Nuevo | 2.1.0: hijo; 2.1.x: método/clase/hermanos. |

**Catálogo:** ZC-13 a ZC-25 se incorporaron a [vision.md](vision.md) el 2026-12-10, tras la aprobación del roadmap.

## 5. 2.1 — Semantic Scope Engine

### 5.1 Alcance por entrega

| Entrega | Contenido | Sin PSI |
| --- | --- | --- |
| **2.1.0** | Contrato común, adaptador textual, diagnóstico del proveedor y `Move to Child Scope`. | Funciona con el detector textual. |
| **2.1.x** | Spike Java PSI, proveedor opcional, método/clase y hermanos estructurales. | Las acciones semánticas se deshabilitan; la guía sigue textual. |

### 5.2 Objetivo y fuera de alcance

Introducir un contrato común para resolver scopes sin eliminar el detector textual ni hacer obligatorios los plugins de
lenguaje. El motor existente sigue siendo el proveedor por defecto.

Fuera de 2.1:

- Method Focus, Cursor Focus y Context Highlight.
- Integración IdeaVim de nivel 2/3 y motions/text objects.
- Operaciones destructivas sobre rangos semánticos.
- Zen Profiles y Scope Tree como dependencia dura.

### 5.3 Modelo conceptual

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

### 5.4 Contrato del proveedor

- Resolver el scope que contiene un offset, la cadena de ancestros, padre, hijos y hermanos reales.
- Distinguir disponibilidad, calidad y ausencia de resultado.
- Describir capacidades: clasificación, jerarquía y rangos editables.
- Mantener el proveedor textual para lenguajes sin PSI y como fallback.

### 5.5 Proveedores, selección y caché

| Proveedor | Estrategia |
| --- | --- |
| Textual | Adaptar el motor actual; conservar pruebas y comportamiento por defecto. |
| Java PSI | Implementado en ZC-2107: proveedor opcional, clasificación y ancestros; hijos/hermanos en ZC-2108. |
| Kotlin PSI | Runtime verificado el 2026-12-11; proveedor de producción pendiente. |
| Otros | Solo con evidencia de utilidad y mantenimiento viable. |

- El proveedor se selecciona **por lenguaje del archivo** y disponibilidad real del PSI; Kotlin PSI gana en `.kt` si está
  presente, Java PSI en `.java`, y el textual cubre el resto.
- Java queda implementado en ZC-2107; Kotlin se decide tras su prueba runtime.
- Dependencias opcionales y descriptores separados; el plugin debe arrancar sin Java/Kotlin.
- Reutilizar `ScopeAnalysisCache`; separar índices textuales, resultado PSI y selección por caret si hace falta.
- Invalidar por documento, archivo, settings y disponibilidad del proveedor.
- Respetar read actions, indexación y cancelación; no analizar PSI por cada tecla en el EDT.
- Descartar resultados obsoletos; no retener `PsiElement` indefinidamente.
- Sin PSI válido, mantener la guía textual y fallar de forma segura en acciones que exijan semántica.

### 5.6 Navegación semántica (ZC-25)

| Acción | ID propuesto | Entrega | Sin PSI |
| --- | --- | --- | --- |
| Move to Child Scope | `ZenCode.MoveToChildScope` | 2.1.0 | Fallback textual al primer scope anidado. |
| Move to Enclosing Method | `ZenCode.MoveToEnclosingMethod` | 2.1.x | Deshabilitada. |
| Move to Previous Method | `ZenCode.MoveToPreviousMethod` | 2.1.x | Deshabilitada. |
| Move to Next Method | `ZenCode.MoveToNextMethod` | 2.1.x | Deshabilitada. |
| Move to Enclosing Class | `ZenCode.MoveToEnclosingClass` | 2.1.x | Deshabilitada. |
| Previous / Next Semantic Sibling | `ZenCode.MoveToPreviousSemanticSibling` / `NextSemanticSibling` | 2.1.x | Deshabilitadas; se mantienen las acciones textuales existentes. |

Requisitos: IDs nuevos, sin atajos por defecto, Find Action/Keymap, destinos deterministas, sin mover carets secundarios,
respeto a folds y fallback textual explícito. Las acciones deshabilitadas deben explicar el motivo en el diagnóstico o en
su descripción, no fallar en silencio.

### 5.7 Puertas y tareas

**2.1.0:**

- [ ] Active Scope y Scope Highlight conservan el comportamiento por defecto.
- [ ] El proveedor textual supera la caracterización existente.
- [ ] `Move to Child Scope` funciona en bloques, paréntesis, corchetes y Python.
- [x] El plugin arranca sin Java/Kotlin y cae al proveedor textual (PyCharm Community, 2026-12-11).
- [ ] No hay escaneos completos por caret ni regresiones de rendimiento.
- [ ] ADR 0004 con el contrato y el modelo de errores.

**2.1.x:**

- [x] Un proveedor PSI opcional resuelve métodos, clases y jerarquía con fixtures.
- [x] La selección por lenguaje elige el proveedor correcto (Java PSI o textual; Kotlin runtime verificado).
- [x] No hay rangos obsoletos, excepciones visibles ni retención de PSI.
- [x] Benchmark y matriz 5/5 sin regresiones inaceptables.
- [x] ADR 0005 con proveedor, caché, concurrencia y límites.
- [x] Navegación a método, clase y hermanos semánticos, con acciones deshabilitadas sin PSI.
- [x] ADR 0006 con la semántica de navegación y el fallback textual.
- [x] Caché invalidada por documento/PSI, cancelación cooperativa, 4 benchmarks y prueba de estrés de 300 métodos.
- [x] Documentación, changelog, README bilingüe, matriz de compatibilidad y release candidate 2.1.0.

| ID | Tarea | Entrega |
| --- | --- | --- |
| ZC-2101 | Inventariar `ScopeAnalysis`, `ScopeDetector`, `ScopeAnalysisCache` y consumidores. | 2.1.0 |
| ZC-2102 | Definir el modelo común y el contrato de proveedor. | 2.1.0 |
| ZC-2103 | Adaptar el proveedor textual con pruebas de caracterización. | 2.1.0 |
| ZC-2104 | Implementar y probar `Move to Child Scope`. | 2.1.0 |
| ZC-2105 | Diagnóstico del proveedor efectivo y del fallback. | 2.1.0 |
| ZC-2106 | Spike Java/Kotlin PSI: APIs públicas, read actions, indexación, invalidación y verifier. | 2.1.x |
| ZC-2107 | Primer proveedor PSI opcional y selección por lenguaje. | 2.1.x |
| ZC-2108 | Navegación a método, clase y hermanos semánticos. | 2.1.x (completado) |
| ZC-2109 | Caché, cancelación, benchmarks y pruebas de estrés. | 2.1.x (completado) |
| ZC-2110 | Documentación, compatibilidad y release candidate 2.1. | 2.1.x (completado) |

**Estado:** ZC-2101–ZC-2110 completados (2026-12-10/11); release candidate `2.1.0` preparada localmente.
Inventario en
[zc-2101-inventory.md](zc-2101-inventory.md); contrato en [ADR 0004](../adr/0004-semantic-scope-contract.md); spike en
[zc-2106-psi-spike.md](zc-2106-psi-spike.md); proveedor Java en [ADR 0005](../adr/0005-java-psi-provider.md);
navegación semántica en [ADR 0006](../adr/0006-semantic-navigation.md); caché/cancelación en
[zc-2109-cache-cancellation.md](zc-2109-cache-cancellation.md); release candidate en
[release-2.1.0.md](release-2.1.0.md). Decisión: Java PSI GO, Kotlin runtime verificado con proveedor pendiente.
Siguiente: publicación de 2.1.0 por el mantenedor y arranque de 2.2.

## 6. Después de 2.1

| Versión | Alcance propuesto | Gate |
| --- | --- | --- |
| 2.2 | Method Focus, Cursor Focus y Context Highlight. | Motor semántico estable y composición visual. |
| 2.2.x | Zen Scope Tree opcional. | No retrasar 2.2 ni duplicar el árbol del IDE. |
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

## 9. Rendimiento y calidad

- Sin PSI en el EDT ni análisis por cada tecla; el motor textual sigue siendo la ruta barata.
- Caché por snapshot e invalidación por documento, configuración, archivo y proveedor.
- Benchmarks de análisis frío/caliente, movimiento de caret y memoria; cualquier regresión superior al 20 % se investiga
  antes de aceptar el release.
- Pruebas sin Java/Kotlin, con un proveedor, con ambos y con IdeaVim ausente/deshabilitado.
- Matriz 5/5 y `verifyPlugin -PverifyAndroidStudio` en cada release de la serie 2.1.
- Sin APIs internas, reflexión ni retención de `PsiElement`; el adaptador opcional no puede romper el arranque.

## 10. Riesgos y decisiones abiertas

| Tema | Riesgo | Mitigación |
| --- | --- | --- |
| PSI vs. textual | Cambios inesperados en guía/navegación. | Fallback y pruebas de caracterización. |
| Dependencias opcionales | Builds incompatibles o plugin obligatorio. | Descriptores separados y matriz sin Java/Kotlin. |
| Selección de proveedor | Elegir Java cuando el usuario escribe Kotlin. | Selección por lenguaje y spike de ambos. |
| Caché y EDT | Latencia, resultados obsoletos, memoria. | Snapshot, cancelación y medición. |
| IdeaVim API | Cambios o APIs internas. | Niveles, spike y adaptador opcional. |
| Multicaret | Edición ambigua o destructiva. | Selección primero; decisión explícita. |
| 2.1 sobrecargado | Motor + proveedor + navegación en una sola entrega. | Split 2.1.0 textual / 2.1.x PSI. |
| Catálogo | IDs nuevos sin origen en el repo. | Aprobarlos y añadirlos a `vision.md`. |
| ADR | Duplicar 0001–0003. | Usar 0004+ y actualizar los existentes. |
| Roadmap público | Anunciar propuestas antes de aprobarlas. | Actualizar `ROADMAP.md` solo después del visto bueno. |

## 11. Aprobación

- [x] Mantenedor aprueba el orden general.
- [x] Aprueba el split 2.1.0 / 2.1.x.
- [x] Aprueba el alcance de 2.1.0 (textual + hijo).
- [x] Aprueba el alcance de 2.1.x (PSI + método/clase).
- [x] Aprueba Java como primer proveedor de producción, revisable tras el spike.
- [x] Aprueba incorporar ZC-13 a ZC-25 a `vision.md`.
- [x] Aprueba las funciones rojas solo como spikes de 2.5.

**Fecha de aprobación:** 2026-12-10 · **Revisión aprobada:** `48942e4`

## 12. Próximos pasos

1. ~~Aprobar esta propuesta~~ (aprobada el 2026-12-10).
2. Corregir los mappings IdeaVim en los README (hecho) y probarlos en un sandbox.
3. Reejecutar el baseline tras 2.0.0.
4. ZC-2101–2110 completados; release candidate 2.1.0 preparada localmente, pendiente de publicación por el mantenedor.
5. Usar ADR 0005/0006 y los informes ZC-2109/2110 como base; Kotlin ya tiene runtime verificado, pero su proveedor de
   producción sigue pendiente.
6. No iniciar Method Focus, IdeaVim nivel 2/3 ni edición semántica antes de la puerta correspondiente.

## Apéndice — Diferencias con el plan anterior

- El plan de 2.0 situaba Method Focus y Smart Folding en 2.1. Esta propuesta los mueve a 2.2/2.5 porque el motor
  semántico es una dependencia real.
- 2.1 se divide en 2.1.0 (textual + hijo) y 2.1.x (PSI + método/clase) para reducir el riesgo.
- Zen Profiles pasa de 2.1/2.2 a 3.0 para no mezclar perfiles con el motor y la integración Vim.
- Las funciones rojas no se reabren como features; solo como spikes.
- Los ZC-13 a ZC-23 se incorporan como propuesta externa, no como catálogo ya acordado.
- Los ADR nuevos empiezan en 0004; no se duplican 0001–0003.
