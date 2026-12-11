# ADR 0004 — Contrato semántico de scopes y proveedor textual

- **Estado:** aceptado
- **Fecha:** 2026-12-10
- **Relacionado:** [Roadmap 2.1+](../zencode/roadmap-2.1.md) ·
  [Inventario ZC-2101](../zencode/zc-2101-inventory.md) ·
  [ADR 0002](0002-editor-feature-architecture.md) · [ADR 0003](0003-psi-language-strategy.md) ·
  [ADR 0005](0005-java-psi-provider.md)

## Contexto

ZenCode 2.0.0 resuelve la guía con un detector textual puro (`ScopeDetector`) y un modelo de renderizado
(`ScopeGuide`) basado en líneas. Es una base estable, rápida y probada, pero no contiene información semántica: no
distingue métodos, clases o lambdas, no expone rangos de edición y no puede enumerar hijos o hermanos reales.

Las siguientes funcionalidades (Method Focus, navegación a método/clase, Scope Tree y text objects) necesitan un modelo
más rico. Introducirlo directamente en `ScopeGuide` acoplaría el renderizado con la semántica y pondría en riesgo la
guía publicada. Tampoco se quiere hacer obligatorio un plugin de lenguaje.

## Decisión

1. **Separar semántica y renderizado.** `ScopeGuide` sigue siendo el contrato visual de líneas para la guía. Se añade
   `SemanticScope` con rangos de documento, `ScopeKind`, origen, calidad y capacidades.
2. **Introducir `ScopeProvider`.** El contrato resuelve:
   - el scope que contiene un offset;
   - la cadena de ancestros;
   - el padre;
   - hijos y hermanos, con resultados vacíos si el proveedor no los soporta;
   - capacidades y calidad del resultado.
3. **Adaptador textual primero.** `TextualScopeProvider` envuelve el `ScopeDetector` existente. No reescribe el
   detector, no cambia la geometría y conserva el comportamiento por defecto.
4. **Capacidades explícitas.** El proveedor textual declara:
   - clasificación: no;
   - ancestros: sí;
   - hijos: sí, directos y por heurística de indentación/opener;
   - hermanos: no;
   - rangos editables: no.
   Los scopes textuales son `UNKNOWN` y `HEURISTIC`; nunca se usan para edición destructiva.
5. **Integración no invasiva.** `ScopeAnalysis` expone `textualProvider` y el proveedor seleccionado, pero las features
   actuales siguen consumiendo `detector` y `ScopeGuide`. La guía y Scope Highlight no cambian.
6. **PSI después.** Un proveedor Java/Kotlin PSI añadirá clasificación, hijos, hermanos y rangos editables cuando el
   spike de ZC-2106 demuestre viabilidad. ZC-2107 implementa el proveedor Java opcional, la selección por lenguaje y la
   invalidación PSI; el detalle está en [ADR 0005](0005-java-psi-provider.md).
7. **Calidad y fallback.** Un proveedor que no puede resolver un scope devuelve `null` o una lista vacía; no lanza
   excepciones ni inventa un `kind`. El textual sigue siendo el fallback obligatorio.

## Consecuencias

### Positivas

- La guía publicada conserva su comportamiento y su contrato visual.
- Las features semánticas tienen un punto de entrada común y testeable.
- El detector textual se reutiliza sin reescribirlo.
- Los consumidores pueden comprobar capacidades antes de asumir hijos, hermanos o edición.
- La incorporación de PSI queda aislada y es opcional.

### Negativas y riesgos

- El proveedor textual solo ofrece hijos directos; no enumera hermanos ni hijos anidados de forma semántica.
- Hay dos modelos (`ScopeGuide` y `SemanticScope`) que deben mantenerse coherentes.
- La caché ya incluye la modificación PSI para análisis PSI, pero los hijos y hermanos siguen siendo textuales hasta
  ZC-2108.
- El adaptador textual no debe convertirse en una segunda implementación del detector.

## Alternativas consideradas

| Alternativa | Motivo de rechazo |
| --- | --- |
| Añadir semántica a `ScopeGuide` | Acopla renderizado y semántica; riesgo para la guía publicada. |
| Reescribir `ScopeDetector` | Coste alto y regresión innecesaria; la base actual está probada. |
| Empezar por PSI | Hace obligatorio un plugin de lenguaje y bloquea el fallback textual. |
| Un proveedor sin capacidades | Los consumidores asumirían hijos/rangos que no existen. |
| Un framework de proveedores completo | Excesivo para 2.1.0; basta un contrato pequeño y un adaptador. |

## Fuera de alcance

- Implementar el proveedor Java/Kotlin PSI.
- Cambiar la geometría de la guía, los IDs o los settings.
- Navegación a método/clase (ZC-2107).
- Edición semántica o text objects.

## Criterios de aceptación

- [x] `SemanticScope`, `OffsetRange`, `ScopeKind`, `ScopeSource`, `ScopeQuality` y `ScopeCapabilities` existen.
- [x] `ScopeProvider` define `scopeAt`, `ancestors`, `parent`, `children` y hermanos con valores seguros por defecto.
- [x] `TextualScopeProvider` envuelve el detector sin cambiar la guía.
- [x] `ScopeAnalysis` expone el proveedor textual y el proveedor seleccionado.
- [x] Tests puros y de plataforma cubren scope, ancestros, padre, hijos, capacidades y fallback.
- [x] La suite y la guía siguen pasando sin cambios visibles.
