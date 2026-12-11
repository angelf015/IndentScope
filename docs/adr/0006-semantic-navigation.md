# ADR 0006 — Navegación semántica a método, clase y hermanos

- **Estado:** aceptado
- **Fecha:** 2026-12-11
- **Relacionado:** [Roadmap 2.1+](../zencode/roadmap-2.1.md) ·
  [ADR 0004](0004-semantic-scope-contract.md) · [ADR 0005](0005-java-psi-provider.md) ·
  [Spike PSI](../zencode/zc-2106-psi-spike.md)

## Contexto

ADR 0005 añadió un proveedor Java PSI opcional con clasificación y ancestros, pero
`children`/`siblings` seguían delegando en el proveedor textual y no existían acciones
para método, clase o hermanos estructurales. El roadmap 2.1.x reserva ZC-2108 para
completar esa navegación sin romper las acciones textuales de 2.0.0.

La navegación semántica no puede ser obligatoria: el plugin debe seguir funcionando en
productos sin Java, en archivos sin PSI y con documentos sin commitear. Tampoco debe
depender de resolución de tipos ni de índices.

## Decisión

### 1. Acciones nuevas

Se añaden seis acciones sin atajos predeterminados:

| Acción | ID | Destino |
| --- | --- | --- |
| Move to Enclosing Method | `ZenCode.MoveToEnclosingMethod` | Inicio del método o constructor que contiene el caret. |
| Move to Previous Method | `ZenCode.MoveToPreviousMethod` | Método/constructor anterior en la clase contenedora. |
| Move to Next Method | `ZenCode.MoveToNextMethod` | Método/constructor siguiente en la clase contenedora. |
| Move to Enclosing Class | `ZenCode.MoveToEnclosingClass` | Inicio de la clase más cercana. |
| Move to Previous Semantic Sibling | `ZenCode.MoveToPreviousSemanticSibling` | Scope hermano anterior bajo el mismo padre semántico. |
| Move to Next Semantic Sibling | `ZenCode.MoveToNextSemanticSibling` | Scope hermano siguiente bajo el mismo padre semántico. |

Las acciones textuales existentes (`ZenCode.MoveToScope*`,
`ZenCode.MoveToPreviousSiblingScope`, `ZenCode.MoveToNextSiblingScope` y
`ZenCode.MoveToChildScope`) no cambian.

### 2. Disponibilidad

Las acciones semánticas se habilitan solo si el proveedor efectivo es PSI y declara
clasificación y ancestros. En archivos textuales, sin Java o con el documento sin
commitear, se deshabilitan; no se inventa un destino textual. El usuario conserva las
acciones textuales para esos casos.

`update` y `actionPerformed` comparten el mismo análisis cacheado por editor. El
movimiento afecta solo al caret primario.

### 3. Hijos estructurales

El proveedor Java expone hijos semánticos directos, no todos los descendientes:

- métodos, constructores, clases anidadas y bloques inicializadores de una clase;
- `if`, bucles, `try`, `catch`, `finally`, `switch`, bloques, lambdas y listas de
  argumentos/parámetros cuando son scopes;
- los cuerpos de control (`if`, bucle, `try`, `catch`, `finally`, `switch`,
  `synchronized`, método y lambda) no se devuelven como hijos propios: se atraviesan
  para encontrar los scopes internos;
- las listas de argumentos y parámetros se atraviesan, pero no se devuelven como hijos
  estructurales de un método o sentencia; así una lambda dentro de una llamada sigue
  siendo navegable sin que cada `work()` añada un hijo artificial.

La traversal se detiene en cada scope semántico, de modo que un método no mezcla sus
hijos con los hijos de un `if` interno.

### 4. Hermanos

`previousSibling`/`nextSibling` usan el padre semántico inmediato y la misma lista de
hijos estructurales. Esto permite:

- navegar entre métodos, constructores y clases anidadas de una clase;
- navegar entre `if`, bucles, bloques y lambdas del mismo cuerpo;
- navegar entre clases de nivel superior de un archivo Java.

No se navega entre listas de argumentos/parámetros ni se mezclan scopes de padres
distintos.

### 5. Método y clase

- El método contenedor es el ancestro `METHOD`/`CONSTRUCTOR` más cercano; si el caret
  ya está en el método, se usa el propio método.
- La clase contenedora es el ancestro `CLASS` más cercano.
- Los métodos anteriores/siguientes se obtienen de los hijos de la clase contenedora,
  filtrados a `METHOD`/`CONSTRUCTOR` y ordenados por rango. Las clases anidadas no
  participan en la secuencia de métodos.
- Si no hay método/clase o no hay hermano en esa dirección, la acción es un no-op.

### 6. Sin retención de PSI

Se mantiene el contrato de ADR 0005: el proveedor resuelve el archivo desde el
`Document` en cada consulta, dentro de una read action, y no retiene `PsiFile` ni
`PsiElement`. La caché se invalida por documento, archivo, configuración y
`PsiModificationTracker` para análisis PSI.

## Consecuencias

### Positivas

- La navegación semántica es predecible y no altera las acciones textuales.
- Los métodos, constructores, clases y scopes estructurales son navegables sin atajos
  nuevos ni dependencia de tipos.
- El plugin sigue funcionando sin Java y en documentos no commiteados.
- El mismo contrato sirve para un futuro proveedor Kotlin.

### Negativas y riesgos

- La navegación semántica está limitada a Java hasta que exista un proveedor Kotlin de
  producción.
- Los campos y sentencias simples no son scopes; no se navega a ellos.
- La traversal de un método grande puede recorrer sentencias no semánticas hasta el
  primer scope; es una operación bajo demanda y no se ejecuta por tecla.
- Las acciones semánticas se deshabilitan en archivos textuales; el usuario debe usar
  las acciones textuales existentes.

## Alternativas consideradas

| Alternativa | Motivo de rechazo |
| --- | --- |
| Reutilizar las acciones textuales | No distinguen métodos, clases ni hermanos estructurales. |
| Fallback textual silencioso | Mezcla dos semánticas y puede mover el caret a un destino engañoso. |
| Incluir todas las listas de argumentos como hijos | Añade ruido y hace que cada llamada sea un hijo del método. |
| Resolver métodos por nombre o índice | Depende de resolución y puede fallar sin JDK. |
| Implementar también Kotlin en ZC-2108 | El proveedor Kotlin de producción requiere su propio ciclo y pruebas. |

## Fuera de alcance

- Proveedor Kotlin de producción.
- Navegación a campos, sentencias o argumentos individuales.
- Rangos editables o refactorizaciones.
- Atajos predeterminados o cambios en las acciones textuales.
- Cambios en la guía, Scope Highlight, settings o IDs existentes.

## Criterios de aceptación

- [x] Las seis acciones están registradas con IDs `ZenCode.*` y sin atajos.
- [x] Las acciones se habilitan con Java PSI y se deshabilitan con el proveedor textual.
- [x] Los métodos, constructores, clases anidadas y clases de nivel superior son navegables.
- [x] Los `if`, bucles, bloques, lambdas, `try`/`catch`/`finally` y `switch` son hijos/hermanos semánticos.
- [x] Las listas de argumentos/parámetros no se devuelven como hijos estructurales.
- [x] No se retiene PSI y la caché sigue invalidándose por documento y PSI.
- [x] Las acciones textuales existentes siguen pasando sus pruebas.
- [x] La suite, benchmarks, ktlint, cobertura y verifier pasan.

## Evidencia

- `SemanticScopeNavigationTest` cubre hijos, hermanos, método/clase, acciones,
  habilitación/deshabilitación y clases de nivel superior.
- `JavaScopeProviderTest` cubre la selección PSI, la clasificación y la caché.
- `ScopeNavigationTest` conserva las acciones textuales y comprueba el registro de las
  nuevas.
- `IndentScopeBundleTest` exige texto y descripción localizados para cada acción.
- Suite completa: 257 tests y 3 benchmarks en verde.
