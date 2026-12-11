# ZenCode

> **Less noise. More code.**<br>
> Una experiencia de desarrollo minimalista para IntelliJ IDEA y, progresivamente, otros IDE compatibles de JetBrains.

**Estado:** visión de producto aceptada; plan detallado en [`plan.md`](plan.md) · **Nombre:** ZenCode (aprobado 2026-12-10) · **Última revisión:** 2026-12-10

> **Documento de visión, no documentación pública.** Contiene hipótesis y propuestas que la
> [auditoría](audit.md) contrasta con el código real. La auditoría y los ADR prevalecen cuando hay discrepancia. No
> sustituye al `README.md` público hasta que el producto esté implementado y verificado.

Este documento es la referencia de producto para transformar el plugin de scope activo ya publicado en ZenCode. Sirve para analizar el producto, tomar decisiones técnicas, organizar el backlog y ejecutar cambios incrementales, tanto manualmente como con agentes de desarrollo (por ejemplo, OpenCode). No constituye un inventario de funcionalidades ya implementadas.

## Índice

- [1. Visión y objetivos](#1-visión-y-objetivos)
- [2. Principios y alcance](#2-principios-y-alcance)
- [3. Estrategia de evolución del plugin](#3-estrategia-de-evolución-del-plugin)
- [4. Catálogo de funcionalidades](#4-catálogo-de-funcionalidades)
- [5. Experiencia de usuario y configuración](#5-experiencia-de-usuario-y-configuración)
- [6. Arquitectura técnica](#6-arquitectura-técnica)
- [7. Rendimiento, seguridad y compatibilidad](#7-rendimiento-seguridad-y-compatibilidad)
- [8. Roadmap y backlog ejecutable](#8-roadmap-y-backlog-ejecutable)
- [9. Pruebas y criterios de calidad](#9-pruebas-y-criterios-de-calidad)
- [10. Git, revisión y publicación](#10-git-revisión-y-publicación)
- [11. Instrucciones de trabajo para OpenCode](#11-instrucciones-de-trabajo-para-opencode)
- [12. Riesgos y decisiones pendientes](#12-riesgos-y-decisiones-pendientes)
- [13. Identidad y lanzamiento](#13-identidad-y-lanzamiento)
- [14. Referencias oficiales](#14-referencias-oficiales)

## 1. Visión y objetivos

ZenCode busca disminuir la carga cognitiva mientras se lee, escribe, navega y revisa código. El editor debe mostrar lo relevante en el momento adecuado, sin sacrificar información esencial ni imponer un estilo de trabajo.

El punto de partida es el plugin de guías del scope activo que ya está publicado. ZenCode será una evolución del mismo producto, no un tema visual ni una reimplementación innecesaria del editor.

### Propuesta de valor

- Identificar rápidamente el bloque o método en el que se trabaja.
- Reducir indicadores y elementos visuales secundarios cuando el usuario lo decida.
- Navegar entre estructuras del código sin abandonar el teclado.
- Adaptar el editor a tareas como lectura, implementación, revisión y depuración.
- Mantener una experiencia coherente con cualquier esquema de colores, incluyendo Nord y sus variantes.

### Usuarios objetivo

Desarrolladores que pasan muchas horas en el IDE, trabajan con clases grandes, prefieren interfaces minimalistas, usan IdeaVim o buscan concentrarse en una sección de código sin perder el contexto general.

### Indicadores de éxito

| Indicador | Cómo evaluarlo |
| --- | --- |
| Continuidad del producto | Una actualización desde la versión publicada mantiene preferencias y comportamiento previo. |
| Utilidad | Feedback sobre claridad de lectura, navegación y reducción de distracciones. |
| Rendimiento | Comparación de latencia, memoria y CPU con la versión anterior, en proyectos representativos. |
| Calidad | Regresiones, incompatibilidades y fallos detectados por pruebas y revisiones. |
| Adopción | Descargas, reseñas y comentarios disponibles en Marketplace; no confundir descargas con usuarios activos. |

No introducir telemetría para medir estos indicadores por defecto.

## 2. Principios y alcance

1. **Minimalismo funcional:** cada elemento añadido debe justificar su utilidad.
2. **Opt-in:** las funcionalidades nuevas se desactivan por defecto en la actualización inicial; Active Scope conserva sus valores históricos.
3. **Independencia:** cada feature se activa y desactiva sin exigir otras features, salvo dependencias explícitas y justificadas.
4. **Reversibilidad:** desactivar ZenCode elimina sus decoraciones y revierte únicamente cambios que le pertenecen.
5. **Rendimiento:** nada de análisis pesado por cada movimiento del cursor ni tareas periódicas innecesarias.
6. **Compatibilidad:** respetar esquemas de colores, accesibilidad, configuraciones nativas, plugins y flujos de teclado.
7. **Privacidad:** procesamiento local; sin enviar código, archivos, credenciales ni información de proyectos a servicios externos.
8. **Simplicidad:** preferir APIs públicas de IntelliJ y reutilizar el comportamiento nativo antes de desarrollar sustitutos.
9. **Gratuidad y código abierto:** dirección propuesta; confirmar la licencia existente y las decisiones del mantenedor antes de cambiar términos.

### Fuera de alcance

ZenCode no será un tema, asistente de IA, cliente HTTP, gestor de bases de datos, generador de código, herramienta Git completa ni analizador de arquitectura. Las ideas que no contribuyan directamente a concentración, claridad o navegación deben ir a otros productos.

### Relación con el tema Nord existente

| Producto | Responsabilidad |
| --- | --- |
| Variante Nord | Paleta, estética y comodidad visual. |
| ZenCode | Comportamiento del editor, concentración y claridad contextual. |

Ambos pueden compartir una identidad de marca, pero deben funcionar por separado. ZenCode no requiere instalar el tema.

## 3. Estrategia de evolución del plugin

### Decisión propuesta

Evolucionar el plugin existente y actualizar su nombre visible a ZenCode, siempre que el nombre sea viable y que la actualización mantenga la identidad técnica del plugin. Evitar publicar un segundo plugin con las mismas funciones.

### Auditoría previa obligatoria

- [ ] Identificar repositorio, rama principal, licencia, lenguaje, build tool, versión de Gradle/JDK y dependencias reales.
- [ ] Identificar el ID efectivo del plugin en el artefacto publicado, no solamente en el XML fuente.
- [ ] Confirmar nombre, versión, ficha del Marketplace, IDEs y rangos de builds actualmente soportados.
- [ ] Inventariar las funciones, preferencias, archivos de estado, claves, acciones, atajos, listeners y decoraciones actuales.
- [ ] Reproducir el comportamiento vigente con una versión instalada en un IDE de pruebas.
- [ ] Medir línea base de rendimiento y registrar las regresiones conocidas.
- [ ] Revisar disponibilidad del nombre ZenCode en Marketplace, repositorios y posibles conflictos de marca.
- [ ] Verificar el procedimiento de cambio de nombre y los permisos necesarios en Marketplace.
- [ ] Documentar el resultado en `docs/audit.md` y la decisión en un ADR.

### Reglas de migración

- Mantener exactamente el ID efectivo anterior, incluido el caso en que se derivara del nombre. Si Gradle genera el descriptor, corregir la fuente de verdad correspondiente.
- No cambiar de manera innecesaria las claves de estado, archivos de almacenamiento, IDs de acciones ni atajos existentes.
- Si se modifica el esquema de preferencias, crear una migración idempotente, versionada y probada; respetar valores configurados por el usuario.
- Mantener las funcionalidades nuevas apagadas por defecto; si una capacidad ya existía, preservar su configuración.
- Conservar historial Git y ficha existente del Marketplace. Validar en la ficha la continuidad de descargas y reseñas; no crear una ficha nueva sin decisión expresa.
- No cambiar simultáneamente lenguaje, build system y arquitectura si no es imprescindible.
- Actualizar nombre, descripción, iconos y change notes en una release separada de cambios de comportamiento importantes.

Ejemplo ilustrativo del descriptor (usar los valores reales del repositorio):

```xml
<idea-plugin>
    <id>IDENTIFICADOR_REAL_EXISTENTE</id>
    <name>ZenCode</name>
    <!-- La versión se configura según el build existente. -->
</idea-plugin>
```

**Criterio de salida:** instalar la versión publicada, configurar sus opciones, actualizar a la candidata y comprobar que conserva la identidad, configuración y comportamiento. El renombrado no debe ser visible como una instalación de otro plugin.

## 4. Catálogo de funcionalidades

**Prioridades:** P0 = imprescindible para continuidad; P1 = núcleo diferenciador; P2 = extensión útil; P3 = experimental o de viabilidad incierta.

**Estado:** existente = confirmado en el código o en la auditoría; parcial = base disponible pero falta la extensión; propuesta = aún no verificado en código; spike = investigación previa. Los identificadores ZC son estables para seguimiento. El [roadmap 2.1+](roadmap-2.1.md), aprobado el 2026-12-10, fija el orden y las versiones.

> **Nota (2026-12-10):** ZC-13 a ZC-25 se incorporaron al catálogo tras aprobar el [roadmap 2.1+](roadmap-2.1.md). Las fichas detalladas de ZC-01 a ZC-12 que siguen a esta tabla son la visión original; el estado real y el alcance están en la tabla y en el roadmap.

| ID | Módulo | Prioridad | Estado | Release |
| --- | --- | --- | --- | --- |
| ZC-01 | Active Scope | P0 | Existente | 2.0+ |
| ZC-02 | Scope Highlight | P1 | Existente | 2.0+ |
| ZC-03 | Method Focus | P1 | Propuesta | 2.2 |
| ZC-04 | Method Separator | P2 | Spike | 2.5 (probable descarte) |
| ZC-05 | Scope Navigation | P1 | Existente (textual) | 2.0+; extensión 2.1.x |
| ZC-06 | Smart Folding | P2 | Spike | 2.5 |
| ZC-07 | Smart Gutter | P3 | Spike | 2.5 |
| ZC-08 | Smart Hints | P3 | Spike | 2.5 |
| ZC-09 | Focus Tabs | P3 | Spike | 2.5 |
| ZC-10 | Cursor Focus | P2 | Propuesta | 2.2 |
| ZC-11 | Context Highlight | P3 | Spike | 2.2 (opcional) |
| ZC-12 | Zen Profiles | P2 | Propuesta | 3.0 |
| ZC-13 | IdeaVim Integration Core | P1 | Parcial | 2.3 |
| ZC-14 | Zen Commands | P1 | Parcial | 2.0.x–2.3 |
| ZC-15 | Mode-Aware Focus | P1 | Propuesta | 2.3 |
| ZC-16 | Semantic Motions | P1 | Spike | 2.4 |
| ZC-17 | Semantic Text Objects | P1 | Spike | 2.4 |
| ZC-18 | Zen Mode Indicator | P2 | Propuesta | 2.3 |
| ZC-19 | Zen Scope Tree | P2 | Propuesta | 2.2.x |
| ZC-20 | Smart Relative Numbers | P3 | Spike | 3.0 opcional |
| ZC-21 | Zen Marks | P3 | Spike | 2.4+ |
| ZC-22 | Which-Key Integration | P3 | Propuesta | 3.0 |
| ZC-23 | Vim-Aware Profiles | P2 | Propuesta | 3.0 |
| ZC-24 | Semantic Scope Engine | P0 | Propuesta | 2.1.0 / 2.1.x |
| ZC-25 | Child / Method Navigation | P1 | Propuesta | 2.1.0 / 2.1.x |

### ZC-01 · Active Scope — guías de indentación activas

**Problema:** muchas guías simultáneas dificultan identificar el bloque actual.

**MVP:** conservar la funcionalidad publicada, encapsularla como feature y mantener su configuración. Evaluar opciones de mostrar solo el bloque interno o la cadena de bloques padres, color heredado del tema y grosor, únicamente después de auditar qué existe ya.

**Aceptación:** el cambio de cursor actualiza la guía; los límites del bloque son correctos; desactivar la feature deja el editor en su estado original; actualizar desde la versión publicada no modifica las preferencias. Probar anidamientos, indentación con tabs/espacios, archivos vacíos y estructuras incompletas.

### ZC-02 · Scope Highlight — resaltar el bloque actual

**Problema:** cuesta identificar visualmente dónde comienza y termina un bloque.

**MVP:** decoración de fondo suave o borde lateral del scope activo, con modo de scope interno o padres opcional. Derivar los límites del proveedor común de scopes y el color del esquema vigente.

**Configuración:** habilitado, estilo, intensidad y color opcional. No aplicar atenuación al resto del archivo en esta feature.

```java
public void process(User user) {
    validate(user);
    if (user.isActive()) {       // Inicio del scope resaltado
        repository.save(user); // Cursor dentro del scope
        notifyUser(user);
    }                           // Fin del scope resaltado
    audit(user);
}
```

**Aceptación:** resalta el rango correcto, responde al cursor y al cambio de documento, funciona con temas claros y oscuros, no cubre selección/errores y elimina únicamente sus marcadores al desactivarse.

### ZC-03 · Method Focus — enfoque en el método actual

**Problema:** en clases grandes, otros métodos compiten por la atención.

**MVP:** identificar el método o función actual y ofrecer una atenuación suave y configurable de métodos ajenos, sin ocultar texto. Iniciar con Java y definir extensiones de lenguaje conforme se compruebe su viabilidad.

**Opciones:** intensidad, conservar firma del método, excluir comentarios/diagnósticos si la API lo permite y suspender en depuración.

**Aceptación:** al pasar de `createUser()` a `updateUser()` se actualiza el énfasis; fuera de un método se restaura la vista normal; selección, breakpoints, búsquedas y errores permanecen legibles; no se modifica el documento. Si el SDK no permite atenuar sin degradar otras marcas, ofrecer únicamente énfasis positivo en el método activo.

### ZC-04 · Method Separator — separación visual de métodos

**Problema:** los límites entre métodos son difíciles de distinguir.

**MVP:** investigar primero la opción de separadores de métodos que ya incorpora el IDE. Solo implementar si aporta algo adicional: separadores discretos en métodos públicos, grupos o método activo.

**Aceptación:** no duplica separadores nativos, no añade líneas al archivo, funciona al editar/refactorizar y restaura la vista al apagarlo. Si no hay valor diferencial, descartar o integrar como opción nativa reversible.

### ZC-05 · Scope Navigation — navegación semántica

**Problema:** navegar con el teclado por bloques grandes exige demasiados movimientos.

**MVP:** acciones para ir al inicio/fin del scope, subir al padre, recorrer scopes hermanos y saltar al método anterior/siguiente.

**Configuración:** acciones visibles en Find Action y Keymap. No asignar combinaciones globales conflictivas por defecto. Documentar mappings opcionales de IdeaVim cuando se hayan validado los IDs reales de las acciones.

**Aceptación:** acciones correctas con bloques anidados y métodos consecutivos; en ausencia de destino no producen cambios; no alteran el archivo; comportamiento con multicursor definido y probado; no interfieren con el modo normal/inserción/visual de IdeaVim.

### ZC-06 · Smart Folding — plegado contextual

**Problema:** imports, anotaciones, documentación y código repetitivo ocupan espacio de lectura.

**MVP:** acciones explícitas de plegado de categorías de regiones reconocidas: imports, comentarios de documentación, getters/setters, anotaciones o logs. Empezar por regiones nativas; añadir categorías nuevas únicamente si son viables mediante APIs soportadas.

**Opciones:** categorías permitidas, modo manual y reglas automáticas futuras, exclusión del scope activo.

**Aceptación:** no oculta diagnósticos críticos ni pliega la línea actual automáticamente; respeta decisiones manuales; al restaurar, recupera el estado de los folds que ZenCode modificó sin sobreescribir cambios posteriores del usuario. No modifica código. Evitar plegado automático en el MVP.

### ZC-07 · Smart Gutter — margen izquierdo inteligente

**Problema:** muchos iconos e indicadores simultáneos dificultan escanear el editor.

**Spike:** inventariar controles públicos para cada categoría: números de línea, marcas Git, run markers, line markers propios y de terceros. Verificar si el control es por editor, proyecto o global.

**MVP condicionado:** reducir únicamente categorías controlables mediante APIs públicas, por ejemplo decoraciones propias o preferencias nativas gestionadas con consentimiento. Agrupación/atenuación contextual solo cuando sea segura.

**Aceptación:** conservar breakpoints, errores, advertencias relevantes y marcas necesarias para depurar; no ocultar indiscriminadamente iconos de otros plugins; no sobreescribir preferencias externas. Si la API no lo permite, reducir alcance o descartar.

### ZC-08 · Smart Hints — pistas contextuales

**Problema:** los inlay hints son útiles, pero pueden saturar algunas líneas.

**Spike:** estudiar providers, configuración nativa y posibilidades reales de controlar hints existentes sin interferir con otros plugins. Crear un provider propio no garantiza control sobre los ajenos.

**MVP condicionado:** ofrecer un modo manual de reducción de categorías soportadas o gestionar exclusivamente hints propios; evaluar activación contextual más adelante.

**Aceptación:** conserva diagnósticos, parámetros e información esencial según las preferencias del usuario; restaura configuración previa; no genera parpadeos al mover el cursor; no usa APIs internas para ocultar hints ajenos.

### ZC-09 · Focus Tabs — pestañas relevantes

**Problema:** demasiados archivos abiertos compiten por atención.

**MVP condicionado:** enfatizar la pestaña actual o facilitar una vista de archivos relacionados con la sesión, usando capacidades soportadas. Evaluar primero acciones nativas como cierre de pestañas no modificadas, sin ejecutarlas automáticamente.

**Aceptación:** nunca cierra archivos sin consentimiento, conserva pestañas fijadas y archivos modificados, no cambia la configuración global de tabs de manera irreversible y mantiene la navegación nativa.

### ZC-10 · Cursor Focus — foco alrededor del cursor

**Problema:** el contexto lejano dificulta concentrarse en un fragmento pequeño.

**MVP:** resaltar un rango configurable alrededor de la línea activa o atenuar moderadamente el contexto lejano si es técnicamente seguro.

**Aceptación:** rango correcto al hacer scroll, soft wraps y folding; selección, búsqueda y errores legibles; sin parpadeo. Definir precedencia frente a Method Focus para no acumular efectos de atenuación.

### ZC-11 · Context Highlight — relaciones semánticas

**Problema:** seguir una variable o símbolo dentro del bloque actual puede requerir búsquedas repetidas.

**Spike:** comparar con el resaltado de usos nativo del IDE y definir qué valor adicional ofrece (por ejemplo, limitarlo al scope actual o distinguir lecturas/escrituras con criterios configurables).

**MVP condicionado:** destacar usos del símbolo seleccionado en el scope actual, sin análisis global por cada movimiento. Usar PSI cuando esté disponible; degradar de forma segura durante indexación.

**Aceptación:** no confunde símbolos homónimos de distintos scopes; cancela resultados obsoletos; no duplica el resaltado nativo; no altera texto ni navegación.

### ZC-12 · Zen Profiles — perfiles de trabajo

**Problema:** la misma configuración no sirve para todas las tareas.

**MVP:** cambiar entre conjuntos de preferencias de features ya implementadas, con vista previa y restauración. No introducir modificaciones globales opacas.

| Perfil sugerido | Configuración conceptual |
| --- | --- |
| Original | Active Scope con la configuración histórica; otras features apagadas. |
| Coding | Active Scope + Scope Highlight. |
| Deep Focus | Active Scope + Method Focus; Cursor Focus alternativo. |
| Code Review | Scope Highlight + Method Separator; atenuación desactivada. |
| Debugging | Active Scope; gutter completo, hints y diagnósticos intactos. |
| Custom | Combinación definida por el usuario. |

**Aceptación:** aplicar perfil en una sola acción, editarlo y restaurarlo; recordar el último perfil elegido; no activar automáticamente features experimentales ni modificar preferencias nativas sin autorización. Si se añade detección de debugging en el futuro, será opt-in y reversible.

## 5. Experiencia de usuario y configuración

Ubicación propuesta: `Settings > Editor > ZenCode`.

```text
ZenCode Settings
  [x] Enable ZenCode
  Profile: Original                         [Manage profiles]

  Visual Focus
    [x] Active Scope                        [Configure]
    [ ] Scope Highlight                     [Configure]
    [ ] Method Focus                        [Configure]
    [ ] Method Separator
    [ ] Cursor Focus                        [Configure]
    [ ] Context Highlight                   [Configure]

  Navigation
    [ ] Scope Navigation                    [Configure keymap]

  Noise Reduction
    [ ] Smart Folding                       [Configure]
    [ ] Smart Gutter                        [Configure]
    [ ] Smart Hints                         [Configure]
    [ ] Focus Tabs                          [Configure]

  [Restore defaults]               [Apply] [OK] [Cancel]
```

Mostrar solo las funciones realmente implementadas en la versión instalada. Preferencias globales inicialmente; overrides por proyecto solo con necesidad demostrada. Conservar valores históricos de Active Scope y mantener novedades desactivadas. El interruptor general suspende efectos sin perder preferencias. Aplicar cambios sin reiniciar cuando sea posible; Cancel descarta cambios sin aplicar. Restore defaults no elimina perfiles personalizados sin confirmación. Usar UI nativa, recursos de traducción (inglés inicial, español opcional), colores del esquema actual y controles de intensidad cuando sean útiles. Acciones rápidas: `Toggle ZenCode` y posteriormente `Switch Zen Profile`.

| Combinación | Política propuesta |
| --- | --- |
| Active Scope + Scope Highlight | Complementarios; evitar marcas duplicadas. |
| Method Focus + Cursor Focus | Una sola estrategia de atenuación; elegir la predominante. |
| Context Highlight + resaltado nativo | Priorizar el IDE, evitar duplicación. |
| Smart Folding + scope activo | No plegar automáticamente el área editada. |
| Cualquier modo + depuración/selección/búsqueda | Preservar breakpoints, diagnósticos y contraste de marcas nativas. |

## 6. Arquitectura técnica

Mantener lenguaje, Gradle y dependencias vigentes hasta completar la auditoría. Un módulo Gradle inicialmente, con separación lógica por paquetes; no crear paquetes vacíos ni abstraer prematuramente. Reutilizar el detector de scope existente cuando sea correcto. Usar PSI para análisis semántico, con adaptadores específicos por lenguaje cuando sea necesario. Java es candidato inicial para funciones semánticas, sujeto a verificar el alcance vigente.

```text
zencode/
├── README.md
├── AGENTS.md                  # Instrucciones operativas derivadas del README
├── CHANGELOG.md
├── docs/
│   ├── audit.md
│   ├── architecture.md
│   ├── compatibility.md
│   ├── performance.md
│   └── adr/
├── src/
│   ├── main/
│   │   ├── <lenguaje>/<paquete-base>/
│   │   │   ├── core/
│   │   │   │   ├── lifecycle/
│   │   │   │   ├── editor/
│   │   │   │   ├── scope/
│   │   │   │   ├── events/
│   │   │   │   ├── settings/
│   │   │   │   └── rendering/
│   │   │   ├── features/
│   │   │   │   ├── activescope/
│   │   │   │   ├── scopehighlight/
│   │   │   │   ├── methodfocus/
│   │   │   │   └── ...             # Añadir conforme se implementen
│   │   │   ├── actions/
│   │   │   ├── ui/
│   │   │   └── services/
│   │   └── resources/
│   │       ├── META-INF/plugin.xml
│   │       ├── messages/
│   │       └── icons/
│   └── test/
├── build.gradle[.kts]
├── settings.gradle[.kts]
└── gradlew
```

| Componente conceptual | Responsabilidad |
| --- | --- |
| `ZenCodeSettingsService` | Estado persistente, defaults y migración. |
| `FeatureRegistry` | Features disponibles, habilitación y dependencias explícitas. |
| `EditorSession` | Recursos propios de una instancia de editor. |
| `EditorEventCoordinator` | Eventos de cursor, documento, tema, preferencias y ciclo de vida. |
| `ScopeResolver` | Resolver rango activo, padres y hermanos. |
| `LanguageScopeProvider` | Análisis semántico opcional por lenguaje. |
| `DecorationManager` | Gestionar marcas propias y precedencia visual. |
| `EditorFeature` | Contrato de activación, actualización y limpieza. |
| `ProfileService` | Aplicación de conjuntos de preferencias. |
| `SettingsConfigurable` | UI de ajustes, validación y aplicación. |

Son nombres conceptuales, no clases obligatorias desde la primera fase. Adaptar al repositorio real.

```mermaid
flowchart TD
    A[Evento del editor o ajuste] --> B[EditorEventCoordinator]
    B --> C{ZenCode y feature habilitados?}
    C -->|No| D[Limpiar efectos propios]
    C -->|Sí| E[Resolver contexto necesario]
    E --> F[Feature activa]
    F --> G[DecorationManager o acción nativa]
    G --> H[Editor]
    I[Cierre de editor o proyecto] --> D
```

```java
// Pseudocódigo: adaptar tipos, threading y ciclo de vida al SDK real.
interface EditorFeature {
    String id();
    void activate(EditorSession session);
    void update(EditorSession session, EditorContext context);
    void deactivate(EditorSession session);
}
```

Activación y desactivación idempotentes. Compartir listeners cuando proceda, separar cálculo de presentación, no retener PSI/editor más allá de su ciclo de vida y gestionar únicamente marcas propias. Las acciones de navegación pueden resolver contexto bajo demanda.

| Área | API o punto de partida a estudiar |
| --- | --- |
| Eventos | Editor listeners, editor factory, message bus, `Disposable`. |
| Contexto | Editor/Caret/Document, PSI, rangos de texto. |
| Decoración | Markup model, highlighters, esquema de colores. |
| Acciones | Action System, Keymap, integración opcional IdeaVim. |
| Configuración | Configurable, `PersistentStateComponent`. |
| Folding | Folding model y regiones existentes. |
| Gutter, tabs, hints | Investigar controles públicos disponibles y su alcance. |
| Compatibilidad | Plugin Verifier y pruebas de integración. |

Priorizar APIs públicas; no usar reflexión ni clases internas para manipular componentes de terceros. Esta tabla no garantiza que exista una API para cada efecto deseado.

## 7. Rendimiento, seguridad y compatibilidad

- Evitar escanear documentos completos por cada movimiento del cursor; reutilizar contexto cuando no cambia.
- Agrupar ráfagas de eventos, cancelar tareas obsoletas y verificar la vigencia de documento y editor antes de aplicar resultados.
- Mantener el EDT libre de análisis costoso; respetar read/write actions y el modelo de threading del SDK objetivo.
- Actualizar solo las decoraciones necesarias, sin parpadeos. Liberar recursos al cerrar editores/proyectos o deshabilitar features; soportar descarga dinámica cuando sea viable.
- Degradar de manera segura durante indexación o en archivos muy grandes. Evitar polling, timers permanentes, red o escritura en disco por evento de cursor.
- Mantener el rango de IDEs y builds publicados salvo decisión explícita; probar mínimo y máximo soportados. Otros IDEs JetBrains requieren validación propia.
- Probar temas claros, oscuros, alto contraste, zoom, HiDPI, tabs/espacios, soft wraps, folding, splits e IdeaVim. No depender obligatoriamente de IdeaVim.
- Definir política multicursor; para efectos visuales se propone caret primario, salvo que contradiga el comportamiento existente. Excluir editores especiales si no se puede asegurar compatibilidad.
- Procesamiento local, sin telemetría por defecto, sin secretos en el repositorio ni logs con código de usuarios. Credenciales de Marketplace en secretos del CI.

**Presupuesto de rendimiento propuesto:** comparar versión publicada, candidata con novedades apagadas y cada feature activa, usando mismo hardware, IDE, JVM y archivos. Medir mediana/p95 de actualización, CPU durante navegación y memoria después de abrir/cerrar editores. Meta inicial de investigación: p95 inferior a 16 ms de trabajo propio en EDT para actualizaciones visuales comunes, idealmente mucho menor. No es una medición ni garantía; ajustar después del baseline y bloquear releases con regresiones perceptibles.

## 8. Roadmap y backlog ejecutable

Las fases representan dependencias, no fechas prometidas ni versiones definitivas. Ajustar numeración a la versión real publicada.

| Fase | Objetivo | Puerta de salida |
| --- | --- | --- |
| 0 | Auditoría | Estado real conocido y ADR de identidad. |
| 1 | Rebranding y base | Actualización compatible, pruebas de regresión. |
| 2 | Visual Focus | Al menos una nueva feature estable, opt-in y accesible. |
| 3 | Code Navigation | Acciones verificadas, sin conflictos de teclado. |
| 4 | Noise Reduction | Solo funcionalidades viables con APIs soportadas. |
| 5 | Zen Experience | Perfiles reversibles y UX coherente. |

### Fase 0 — Auditoría

- [ ] ZC-000: inventariar repositorio y completar `docs/audit.md`.
- [ ] ZC-001: identificar ID efectivo, versión, almacenamiento, acciones y ficha existente.
- [ ] ZC-002: ejecutar build y pruebas actuales; registrar fallos previos.
- [ ] ZC-003: establecer baseline de rendimiento y matriz de compatibilidad.
- [ ] ZC-004: revisar nombre ZenCode y registrar ADR de estrategia de actualización.

### Fase 1 — Rebranding y base

- [ ] ZC-101: pruebas de caracterización de Active Scope (ZC-01).
- [ ] ZC-102: extraer infraestructura común mínima y ciclo de vida.
- [ ] ZC-103: settings y conservación de preferencias existentes.
- [ ] ZC-104: panel con interruptor general y opciones de Active Scope.
- [ ] ZC-105: migración y prueba de actualización desde versión publicada.
- [ ] ZC-106: nombre, iconos, descripción y changelog, tras aprobar marca.
- [ ] ZC-107: verificar compatibilidad y preparar release candidata.

### Fase 2 — Visual Focus

- [ ] ZC-201: prototipo de Scope Highlight con APIs públicas (ZC-02).
- [ ] ZC-202: opciones, limpieza y pruebas de ZC-02.
- [ ] ZC-203: validar resolución de método Java y renderizado de ZC-03.
- [ ] ZC-204: implementar Method Focus y probar convivencia con diagnósticos.
- [ ] ZC-205: evaluar separadores nativos y decidir alcance de ZC-04.
- [ ] ZC-206: medir rendimiento y preparar release candidata.

### Fase 3 — Code Navigation

- [ ] ZC-301: definir destinos y reglas de navegación ZC-05.
- [ ] ZC-302: registrar acciones, pruebas y documentación Keymap.
- [ ] ZC-303: probar IdeaVim y documentar mappings verificados.

### Fase 4 — Noise Reduction

- [ ] ZC-401: investigar regiones y acciones folding existentes (ZC-06).
- [ ] ZC-402: plegado manual y restauración segura.
- [ ] ZC-403: spike de gutter ZC-07; decisión go/no-go.
- [ ] ZC-404: spike de hints ZC-08; decisión go/no-go.
- [ ] ZC-405: implementar solo opciones viables aprobadas tras los spikes.

### Fase 5 — Zen Experience

- [ ] ZC-501: Cursor Focus (ZC-10) y precedencia de atenuación.
- [ ] ZC-502: spikes Focus Tabs (ZC-09) y Context Highlight (ZC-11).
- [ ] ZC-503: implementar opciones viables de ZC-09/ZC-11 con valor diferencial.
- [ ] ZC-504: Zen Profiles (ZC-12), restauración y acciones rápidas.
- [ ] ZC-505: revisión global de accesibilidad, rendimiento y documentación.

### Formato de issue

```markdown
## ZC-XXX — Título
- Feature relacionada:
- Problema y objetivo:
- Alcance / fuera de alcance:
- Dependencias y decisiones previas:
- APIs verificadas:
- Criterios de aceptación:
- Pruebas y mediciones:
- Riesgos y reversión:
- Documentación afectada:
```

Cada spike debe producir APIs públicas encontradas, evidencia reproducible, limitaciones, alternativas y decisión: implementar, reducir alcance, posponer o descartar. Una feature experimental no debe bloquear el núcleo.

## 9. Pruebas y criterios de calidad

| Nivel | Casos |
| --- | --- |
| Unitarias | Rangos, precedencia, preferencias, migraciones y perfiles. |
| Fixtures de plataforma | PSI, acciones, documento, cursor y decoraciones. |
| Integración/manual | Instalación, actualización, reinicio, cierre de editor, split, tema e IdeaVim. |
| Rendimiento | Escritura rápida, navegación, archivos extensos y liberación de recursos. |
| Compatibilidad | Plugin Verifier y arranque real del IDE sandbox. |

Matriz mínima: archivos vacíos e incompletos; bloques anidados, métodos, lambdas, comentarios y literales con llaves; tabs/espacios; cursor al inicio/fin y fuera de scope; edición, undo/redo; multicursor, selección, folding y soft wraps; cambio de tema; errores, warnings, búsqueda, Git, breakpoints; indexación; múltiples proyectos; activación/desactivación repetida; actualización con defaults y preferencias personalizadas.

### Definition of Ready

Alcance acotado, criterios verificables, dependencias conocidas y API comprobada o spike explícito.

### Definition of Done

- [ ] Criterios de aceptación cumplidos con evidencia.
- [ ] Pruebas agregadas o actualizadas y ejecutadas.
- [ ] Comportamiento previo preservado; novedades opt-in.
- [ ] Limpieza de recursos y restauración comprobadas.
- [ ] Sin regresiones perceptibles de rendimiento, estabilidad o accesibilidad.
- [ ] Sin nuevas APIs internas ni dependencias innecesarias.
- [ ] Backlog, changelog y documentación afectados actualizados.
- [ ] Revisión completada antes de fusionar/publicar.

## 10. Git, revisión y publicación

Conservar el flujo existente si funciona. En ausencia de reglas, usar `main` protegida, ramas cortas y PRs pequeños. No introducir `develop` si no es necesaria.

Ejemplos: `feat/zc-202-scope-highlight`, `fix/zc-105-settings-migration`, `spike/zc-403-gutter-api`, `refactor/zc-102-editor-lifecycle`, `docs/zc-000-audit`.

Conventional Commits:

```text
refactor(active-scope): isolate editor lifecycle
feat(scope-highlight): render active block decoration
fix(settings): preserve legacy scope preferences
test(settings): cover upgrade from published version
```

Cada PR tendrá un objetivo principal, issue, motivación, alcance, pruebas, riesgos y capturas antes/después para cambios visuales. Exigir CI verde y revisión humana si hay revisor; si el proyecto es personal, autorrevisión documentada. No simular aprobación externa. No hacer push directo a principal, force push compartido, merge o publicación sin autorización. Separar refactor de cambios funcionales cuando sea viable.

### Build y CI

Confirmar tareas reales según la versión de Gradle y SDK del repositorio. Ejemplos habituales (no se garantiza que existan todos):

```bash
./gradlew tasks --all
./gradlew test
./gradlew buildPlugin
./gradlew runIde
./gradlew verifyPlugin
```

En CI, compilar, ejecutar pruebas y verificación de compatibilidad; usar `runIde` para validación interactiva local. Registrar fallos reales, sin inventar resultados.

### Checklist de release

- [ ] Incrementar versión según esquema vigente; conservar ID efectivo.
- [ ] Change notes, capturas, descripción, licencia y documentación revisadas.
- [ ] Artefacto reproducible según entorno documentado; pruebas y verificación completadas.
- [ ] Crear tag/release conforme al flujo vigente.
- [ ] Publicar en canal de pruebas si es viable; estable solo con aprobación.
- [ ] Validar actualización y ficha tras aprobación de Marketplace.

**Recuperación:** conservar tags y artefactos previos. Ante regresiones, desactivar feature o corregir mediante una release superior; evaluar ocultar una versión problemática. Ocultarla no implica revertir instalaciones existentes. Preservar las preferencias del usuario.

## 11. Instrucciones de trabajo para OpenCode

Este documento define el producto deseado, no autoriza automáticamente todas las modificaciones. Mantener un `AGENTS.md` breve para reglas operativas, enlazando este README como fuente de objetivos y backlog. Si ya existen instrucciones, integrarlas sin borrarlas.

### Flujo de cada tarea

1. Leer README, AGENTS, issue y archivos relevantes; revisar `git status` y cambios existentes sin descartarlos.
2. Contrastar lo documentado con el código y SDK objetivo. Informar discrepancias; no considerar una propuesta como implementación real.
3. Presentar plan acotado, archivos afectados, pruebas, dependencias y riesgos. Resolver primero los spikes necesarios.
4. Implementar solo la tarea autorizada, reutilizando código y APIs públicas. No migrar lenguaje, cambiar versión o reestructurar todo el proyecto incidentalmente.
5. Ejecutar pruebas y validar criterios de aceptación; si algo no puede comprobarse, reportarlo como pendiente.
6. Actualizar documentación y checklist solo según evidencia real. Registrar decisiones importantes en ADR y cambios de usuario en changelog.
7. Informar resultado, archivos modificados, pruebas ejecutadas, limitaciones, riesgos y siguiente tarea sugerida. No hacer commit, push, PR, merge ni publicar salvo autorización explícita o política del proyecto que lo permita.

### Prompt inicial para copiar en OpenCode

```text
Lee README.md y las instrucciones existentes del repositorio.
Quiero evolucionar este plugin de scope activo ya publicado a ZenCode.
El README define la visión, pero no demuestra el estado del código.

Ejecuta únicamente la Fase 0 (auditoría). No cambies comportamiento,
ID del plugin, configuración, versión, dependencias ni nombre todavía.
No hagas commits, pushes, merges ni publiques artefactos.

Inspecciona estructura, lenguaje, build, descriptor efectivo del plugin,
funcionalidades, persistencia, acciones, listeners y decoraciones.
Identifica pruebas y compatibilidad actuales, y ejecuta comprobaciones
no destructivas que estén disponibles. No inventes resultados.

Crea o actualiza docs/audit.md con evidencia y referencias a archivos.
Distingue hechos verificados, riesgos, supuestos y pendientes.
Propón un AGENTS.md coherente con las reglas actuales del repositorio,
un ADR de migración y el plan de Fase 1 dividido en PRs pequeños.
No implementes Fase 1 hasta que revise la auditoría y autorice el alcance.
Al finalizar, resume los resultados y qué decisión debo tomar.
```

### Seguimiento del proyecto

Mantener este README como visión y especificación; los detalles técnicos verificados viven en `docs/`. Usar los IDs ZC para issues y PRs. No marcar una tarea como terminada hasta cumplir la Definition of Done. Si el backlog crece, mover el seguimiento a issues o `docs/roadmap.md` con un enlace desde aquí para evitar dos fuentes de verdad. Revisar la documentación en cada PR, no esperar al final del proyecto.

## 12. Riesgos y decisiones pendientes

| Riesgo / decisión | Tratamiento |
| --- | --- |
| Nombre ZenCode disponible | Verificar Marketplace y posibles conflictos de marca antes de renombrar. |
| Identidad y continuidad | Preservar ID efectivo; comprobar actualización y ficha existente. |
| Preferencias históricas | Auditar almacenamiento y probar migración. |
| APIs de gutter/hints/tabs | Spikes; reducir alcance o descartar si dependen de internals. |
| Solapamiento con funciones del IDE | Comparar primero con capacidades nativas y plugins conocidos; justificar diferenciación. |
| Atenuación oculta información | Priorizar legibilidad; ofrecer énfasis positivo como alternativa. |
| Latencia y fugas de memoria | Baseline, pruebas, cancelación y limpieza por editor. |
| Compatibilidad multilenguaje | Definir soporte por feature y publicar solo lo verificado. |
| Conflictos con IdeaVim u otros plugins | Sin atajos invasivos; pruebas y degradación segura. |
| Crecimiento excesivo de alcance | Releases pequeñas; validar utilidad antes de ampliar. |
| Licencia y modelo de distribución | Confirmar con mantenedor; gratuidad y código abierto son propuestas. |

La auditoría del 2026-12-10 sí inspeccionó el repositorio: el plugin es IndentScope 1.5.0, ID `com.access.IndentScope`, Kotlin/JDK 21, `sinceBuild=252`, con 177 tests y compatibilidad 5/5. Las prioridades, objetivos de rendimiento, fases y nombres de componentes siguen siendo decisiones propuestas. El nombre ZenCode no tiene una colisión exacta conocida en Marketplace, pero falta la comprobación legal de marca.

## 13. Identidad y lanzamiento

- **Nombre:** ZenCode (aprobado 2026-12-10).
- **Slogan:** Less noise. More code.
- **Concepto de marca:** minimalismo aplicado al desarrollo; logo `{Z}`, sencillo, legible a tamaño pequeño y neutral respecto a los temas. El tema Nord y ZenCode pueden compartir una filosofía visual sin dependencias mutuas.

Texto propuesto en inglés para la ficha, adaptar al alcance realmente publicado:

> ZenCode is a minimalist editor companion for IntelliJ IDEA. It helps you focus on the code that matters, starting with active scope indentation guides. Features are configurable, theme-independent, and designed to complement the IDE rather than replace it.

Durante la transición: `ZenCode — formerly <nombre real del plugin>` en descripción/change notes, no necesariamente como nombre permanente. Preparar capturas con tema claro y oscuro, comparación antes/después, instrucciones de configuración y enlace a issues. No anunciar features futuras como disponibles ni garantizar compatibilidad no probada. Solicitar feedback sobre claridad, rendimiento y nuevas funcionalidades.

## 14. Referencias oficiales

Documentación consultada como punto de partida; contrastar con la versión del SDK realmente soportada.

- [Plugin Configuration File (ID y nombre)](https://plugins.jetbrains.com/docs/intellij/plugin-configuration-file.html)
- [Marketplace: best practices for listing](https://plugins.jetbrains.com/docs/marketplace/best-practices-for-listing.html)
- [Marketplace: plugin updates](https://plugins.jetbrains.com/docs/marketplace/plugin-updates.html)
- [Persisting State of Components](https://plugins.jetbrains.com/docs/intellij/persisting-state-of-components.html)
- [Handling Editor Events](https://plugins.jetbrains.com/docs/intellij/editor-events.html)
- [Threading Model](https://plugins.jetbrains.com/docs/intellij/threading-model.html)
- [Settings Guide](https://plugins.jetbrains.com/docs/intellij/settings-guide.html)
- [Inlay Hints](https://plugins.jetbrains.com/docs/intellij/inlay-hints.html)
- [Extension Point and Listener List](https://plugins.jetbrains.com/docs/intellij/extension-point-list.html)
- [Multiple Carets](https://plugins.jetbrains.com/docs/intellij/multiple-carets.html)
- [Plugin Dependencies](https://plugins.jetbrains.com/docs/intellij/plugin-dependencies.html)

---

**Siguiente acción:** ejecutar ZC-000 (auditoría). La primera entrega de ZenCode debe ser una evolución segura del plugin publicado, no una reescritura completa ni una colección de funcionalidades inconexas.
