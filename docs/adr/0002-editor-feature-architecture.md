# ADR 0002 — Arquitectura mínima de features por editor

- **Estado:** aceptado como dirección; implementación en Fase 1
- **Fecha:** 2026-12-10
- **Relacionado:** [Auditoría](../zencode/audit.md), [ADR 0003](0003-psi-language-strategy.md)

## Contexto

La guía actual funciona, pero su lógica vive en un controller grande (`CurrentScopeIndentGuideController`, ~500 líneas)
y en un detector que resuelve el scope y la cadena de ámbitos contenedores. Añadir Scope Highlight, Method Focus,
navegación, folding, cursor focus o context highlight directamente al controller convertiría una base estable en un
monolito difícil de testear y de desactivar por partes.

El objetivo de 2.0 no es reescribir el plugin. Es introducir una **capa mínima de features** que permita añadir
funciones nuevas sin cambiar el comportamiento de la guía actual y sin duplicar el análisis del documento.

## Decisión

### 1. Contrato mínimo

Introducir un contrato interno, deliberadamente pequeño, para features asociadas a un editor. Los nombres son
provisionales hasta la implementación:

```kotlin
internal interface EditorFeature {
    val id: String
    val isEnabledByDefault: Boolean get() = false

    fun isAvailable(context: EditorFeatureContext): Boolean = true
    fun onEditorCreated(context: EditorFeatureContext)
    fun onSettingsChanged(context: EditorFeatureContext)
    fun onCaretChanged(context: EditorFeatureContext)
    fun onDocumentChanged(context: EditorFeatureContext)
    fun dispose()
}
```

Reglas:

- `id` es estable y no se reutiliza.
- Una feature nueva está **desactivada por defecto** hasta que el usuario la active.
- `isAvailable` decide si la feature puede funcionar en ese editor/lenguaje; no lanza excepciones.
- Los hooks se ejecutan en el EDT y dentro de la disciplina de lectura que corresponda.
- `dispose` libera listeners, alarmas, highlighters y cualquier recurso.
- Una feature no llama directamente a otra; comparte estado a través del contexto o de eventos del servicio.

### 2. `FeatureRegistry` y contexto compartido

`FeatureRegistry` se encarga de:

- crear y destruir features cuando cambia la configuración;
- consultar `isAvailable` antes de activar;
- enrutar eventos de caret, documento y settings;
- aislar excepciones de una feature para que no rompan las demás;
- exponer el estado para diagnósticos y tests.

`EditorFeatureContext` debe proporcionar, como mínimo:

- el `EditorEx` y el `Project` (puede ser `null` en editores de aplicación);
- el estado efectivo de settings para ese proyecto;
- un `ScopeAnalysis` compartido y cacheado por snapshot del documento;
- acceso a utilidades de rango, líneas y color;
- un registro de diagnóstico de la feature.

### 3. Primera feature: Active Scope

La guía actual se convierte en la primera `EditorFeature` sin cambiar su comportamiento visible:

- mismos rangos, colores, geometría, política de guías nativas, animación y diagnóstico;
- mismas acciones, settings y almacenamiento;
- los tests actuales de detección, renderer, controller y settings deben pasar sin cambios funcionales.

La extracción se hace en pasos pequeños, con tests de caracterización antes de mover código. No se aprovecha el
refactor para «mejorar» la guía actual; eso se hará en una fase posterior si hace falta.

### 4. Settings aditivos

- Se conserva `IndentScopeSettings.State` y se añaden campos nuevos con valores por defecto.
- No se renombra, elimina ni reinterpreta ningún campo existente.
- Los flags de features nuevas viven en el mismo estado global y, si aplica, en el override de proyecto.
- Un flag nuevo debe ser seguro al cargar un `indentScope.xml` antiguo: el serializador debe aplicar el valor por
  defecto.
- La UI de settings se amplía por grupos; no se mezclan opciones de features no disponibles.

### 5. Rendimiento

- Una sola instancia de `ScopeAnalysis` por editor y snapshot; las features consumen esa instancia, no crean scanners
  propios.
- Los eventos de caret no deben provocar un escaneo completo del documento.
- Las features caras (PSI, búsqueda de usos, folding) se ejecutan solo cuando están activas y disponibles.
- Cada fase debe pasar `performanceTest` y añadir un benchmark si introduce una ruta nueva relevante.

### 6. Diagnóstico y fallos

- El diagnóstico actual se amplía para indicar qué features están activas, disponibles y por qué una está desactivada.
- Un fallo en una feature nueva no debe impedir que la guía actual siga funcionando.
- Las excepciones se registran con el logger del plugin y se reflejan en el informe copiable sin incluir el contenido
  del archivo.

## Consecuencias

### Positivas

- Añadir una feature deja de requerir cambios en el controller central.
- Las features se pueden activar, desactivar y testear por separado.
- El análisis del documento se comparte; menor riesgo de regresión de rendimiento.
- La guía actual se conserva como referencia de comportamiento.

### Negativas y riesgos

- Es un refactor con riesgo; hay que hacerlo con tests de caracterización y sin mezclar features nuevas.
- Un contrato demasiado genérico puede complicar más de lo que simplifica. La versión inicial debe tener solo los hooks
  que Active Scope y Scope Highlight necesitan.
- La disponibilidad por lenguaje añade estados de UI que hay que explicar bien.

## Fuera de alcance de la Fase 1

- Implementar Method Focus, Context Highlight o Smart Folding.
- Cambiar la geometría o el color de la guía actual.
- Introducir un sistema de plugins interno o carga dinámica de features.
- Crear un modelo de settings por lenguaje (Zen Profiles); eso es posterior.

## Alternativas consideradas

| Alternativa | Motivo de rechazo |
| --- | --- |
| Añadir todo al controller actual | Aumenta el acoplamiento y el riesgo de regresión; difícil de desactivar por partes. |
| Reescribir el plugin desde cero | Coste alto y riesgo innecesario; la base actual está probada. |
| Un sistema de extensiones público | Complejidad y superficie de API que no se necesita para 2.0. |
| Features independientes sin contexto compartido | Duplicaría scanners y análisis; peor rendimiento. |

## Criterios de aceptación de la Fase 1

- [x] `EditorFeature` y `FeatureRegistry` existen con el contrato mínimo acordado.
- [x] Active Scope es una feature y su comportamiento es equivalente al de 1.5.0.
- [x] Los 177 tests actuales pasan; la suite sube a 221 con los tests de las nuevas capas.
- [x] No hay regresión en `performanceTest`.
- [x] Las features nuevas están desactivadas por defecto; la única feature actual conserva el comportamiento de 1.5.0.
- [x] Un fallo de una feature no rompe la guía actual.
- [x] El diagnóstico sigue explicando el estado de la guía.
