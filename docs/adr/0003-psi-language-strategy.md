# ADR 0003 — PSI, lenguajes y compatibilidad de features

- **Estado:** aceptado
- **Fecha:** 2026-12-10
- **Relacionado:** [Auditoría](../zencode/audit.md), [ADR 0002](0002-editor-feature-architecture.md)

## Contexto

IndentScope declara una única dependencia: `com.intellij.modules.platform`. El detector actual funciona en cualquier IDE
compatible porque combina:

- un **brace matcher** de la plataforma cuando el archivo tiene un `FileType` y un `Language` con matcher;
- un **fallback textual** para texto plano, scratch files, editores sin PSI y lenguajes sin matcher.

El uso de PSI actual es limitado: `PsiDocumentManager` para obtener el `PsiFile`, su `FileType` y el nombre del lenguaje.
No hay imports de Java PSI, Kotlin PSI ni APIs de un lenguaje concreto. Esto explica que el plugin sea compatible con
IntelliJ IDEA, Android Studio y, en teoría, con otros IDE de la plataforma sin dependencias adicionales.

Las features semánticas del documento de visión (Method Focus, Context Highlight) necesitan identificar métodos,
declaraciones y usos. Eso requiere PSI específico de lenguaje, no solo brackets. Si se añade una dependencia dura de
Java o Kotlin, el plugin deja de cargar en IDE que no la tengan, rompiendo la compatibilidad actual.

## Decisión

### 1. Dos categorías de features

| Categoría | Base técnica | Disponibilidad |
| --- | --- | --- |
| **Visual / estructural** | Detector textual + brace matcher + editor API | Todos los IDE compatibles, con fallback |
| **Semántica** | PSI específico del lenguaje | Solo donde exista un proveedor para ese lenguaje |

Features visuales/estructurales:

- Active Scope (ZC-01)
- Scope Highlight (ZC-02)
- Scope Navigation (ZC-05)
- Smart Folding (ZC-06), con validación por lenguaje
- Cursor Focus (ZC-10)
- Zen Profiles (ZC-12), que son settings, no PSI

Features semánticas:

- Method Focus (ZC-03)
- Context Highlight (ZC-11)

### 2. Proveedores opcionales por lenguaje

Las features semánticas se implementan como **proveedores opcionales**, no como código condicionado por `if (esJava)`:

```text
MethodFocusFeature
  → MethodProvider (interfaz interna)
    → JavaMethodProvider (opcional, Java PSI)
    → KotlinMethodProvider (opcional, Kotlin PSI)
    → futuros proveedores por lenguaje
```

Reglas:

- Si no hay proveedor para el lenguaje del archivo, la feature se considera **no disponible**.
- La UI debe ocultarla o deshabilitarla con una explicación, no fallar ni lanzar excepciones.
- El proveedor se registra mediante extensión interna o selección en el registry; no se carga PSI de un lenguaje que no
  está presente.
- Las dependencias de lenguaje se declaran como **opcionales** (`<depends optional="true" config-file="...">`) y en un
  archivo de configuración separado, para que el plugin siga cargando sin ellas.
- No se añade ninguna dependencia opcional hasta que la feature correspondiente esté aprobada e implementada.

### 3. Uso seguro de PSI

- Toda lectura de PSI se hace dentro de `ReadAction` o en el EDT según corresponda; nunca en un hilo de fondo sin
  read action.
- No se consulta PSI en cada movimiento de caret. Se cachea por `modificationStamp` del documento y se invalida con
  cambios de documento, lenguaje o settings.
- Si `PsiDocumentManager.getPsiFile()` devuelve `null` (por ejemplo, un editor sin proyecto), la feature semántica se
  desactiva y la visual sigue funcionando.
- Los tests de plataforma cubren Java y Kotlin; los tests puros cubren el fallback sin PSI.
- La ausencia del plugin de lenguaje no puede romper la carga del plugin ni la guía actual.

### 4. Matriz de disponibilidad

| Feature | Java | Kotlin | Python | Texto plano | Otros |
| --- | --- | --- | --- | --- | --- |
| Active Scope | Sí | Sí | Sí | Sí | Sí (fallback) |
| Scope Highlight | Sí | Sí | Sí | Sí | Sí (fallback) |
| Scope Navigation | Sí | Sí | Sí | Sí | Sí (fallback) |
| Method Focus | Sí, con proveedor | Sí, con proveedor | No inicialmente | No | No hasta proveedor |
| Context Highlight | Sí, con proveedor | Sí, con proveedor | No inicialmente | No | No hasta proveedor |
| Smart Folding | Sí | Sí | Sí | Limitado | Según folding del lenguaje |

La matriz es una intención, no una promesa de paridad inmediata. La disponibilidad real se valida con la matriz de
compatibilidad y con tests por lenguaje.

### 5. Estrategia de compatibilidad

- Mantener `com.intellij.modules.platform` como dependencia base.
- Añadir dependencias opcionales solo cuando una feature semántica esté lista y haya tests que demuestren que el plugin
  sigue cargando sin ellas.
- Verificar la matriz completa (`verifyPlugin -PverifyAndroidStudio`) antes de cada release.
- Documentar en README y en la ficha qué features requieren Java/Kotlin y cuáles son universales.
- No prometer Method Focus o Context Highlight en IDE sin PSI del lenguaje.

## Consecuencias

### Positivas

- Se conserva la compatibilidad amplia que ya tiene el plugin.
- Las features visuales siguen siendo universales y diferenciales.
- Las features semánticas se añaden sin convertir Java/Kotlin en requisito global.
- El fallback textual sigue siendo una red de seguridad.

### Negativas y riesgos

- La experiencia no es idéntica en todos los IDE; hay que explicarlo bien.
- Los proveedores por lenguaje añaden código y tests específicos.
- Las dependencias opcionales mal declaradas pueden complicar el empaquetado; hay que validarlas con el verifier.
- El PSI de Kotlin puede cambiar entre versiones; hay que fijar la estrategia de compatibilidad.

## Alternativas consideradas

| Alternativa | Motivo de rechazo |
| --- | --- |
| Dependencia dura de Java/Kotlin | Rompe la compatibilidad con IDE sin esos plugins. |
| Solo heurísticas textuales para métodos | Poco fiables con lambdas, expresiones, métodos anidados y lenguajes distintos. |
| Implementar solo PSI genérico | No identifica métodos ni declaraciones con precisión. |
| Un plugin separado para features semánticas | Duplica instalación, settings y soporte; peor experiencia. |

## Criterios de aceptación

- [ ] El plugin sigue cargando y funcionando con solo `com.intellij.modules.platform`.
- [ ] Method Focus y Context Highlight se declaran no disponibles sin proveedor, sin errores.
- [ ] Las dependencias opcionales, si existen, están en un `config-file` separado y verificadas.
- [ ] La matriz de compatibilidad sigue en 5/5.
- [ ] README y ficha distinguen features universales y semánticas.
- [ ] Los tests cubren Java/Kotlin y el fallback sin PSI.
