# ZenCode

[English](README.md) · **Español**

[![Build](https://github.com/angelf015/IndentScope/actions/workflows/build.yml/badge.svg)](https://github.com/angelf015/IndentScope/actions/workflows/build.yml)
[![JetBrains Marketplace](https://img.shields.io/jetbrains/plugin/v/35438.svg)](https://plugins.jetbrains.com/plugin/35438)
[![Descargas](https://img.shields.io/jetbrains/plugin/d/35438.svg)](https://plugins.jetbrains.com/plugin/35438)
[![Licencia: Apache 2.0](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](LICENSE)

Plugin de la plataforma IntelliJ que resalta la guía de indentación del **ámbito actual** con un corchete redondeado y
oculta las guías de indentación nativas mientras está activo.

ZenCode 2.0 es el nuevo nombre de IndentScope. El ID del plugin, los archivos de configuración y los IDs de las acciones
conservan sus nombres originales, así que las instalaciones existentes se actualizan en el sitio y los atajos de IdeaVim
siguen funcionando.

La guía empieza en la línea que abre el ámbito y termina en su cierre, por lo que funciona con bloques, paréntesis de
varias líneas y corchetes de varias líneas:

```kotlin
fun main() {
    someFunction(          // la guía empieza aquí
        firstArgument,
        secondArgument,
    )                      // la guía termina aquí
}
```

## Demostración

![Demostración de ZenCode: la guía redondeada sigue al cursor por ámbitos anidados](docs/images/demo.gif)

La demostración mueve el cursor por los ámbitos de un método `TicketResponse create(...)`. La guía redondeada sigue el
ámbito habilitado más interno que contiene el cursor, y las guías nativas permanecen ocultas mientras la guía
personalizada está activa.

## Capturas

<p align="center">
  <img src="docs/images/method-scope.png" alt="Guía redondeada alrededor del cuerpo de un método" width="700">
  <br>
  <em>Ámbito de método: la guía va desde la declaración hasta la llave de cierre.</em>
</p>

<p align="center">
  <img src="docs/images/nested-scopes.png" alt="Guía redondeada alrededor de un método con bloques while, if y else anidados" width="700">
  <br>
  <em>Bloques anidados: el ámbito seleccionado conserva su guía mientras los bloques internos mantienen su indentación.</em>
</p>

<p align="center">
  <img src="docs/images/lambda-scope.png" alt="Guía redondeada alrededor de una lambda multilínea dentro de una llamada a buildList" width="666">
  <br>
  <em>Lambda multilínea: la guía sigue un argumento lambda dentro de una llamada a <code>buildList</code>.</em>
</p>

<p align="center">
  <img src="docs/images/scope-highlight.png" alt="Scope Highlight activo: un fondo tenue de línea completa marca el bloque if actual" width="700">
  <br>
  <em>Scope Highlight (opcional): un fondo tenue marca el ámbito actual sin tapar la guía, la selección ni los diagnósticos.</em>
</p>

## Características

- Guía de indentación redondeada para el ámbito que contiene el cursor.
- Guías opcionales para todos los ámbitos contenedores, con límite configurable y atenuación progresiva.
- Fundido breve opcional al cambiar de ámbito.
- Ámbitos cerrados por `}`, `)` y `]`.
- Muestra la guía de clase en los DTO y en otras clases sin métodos. Las guías para ámbitos que empiezan en la columna
  0 son opcionales.
- Funciona con bloques anidados y llamadas o condiciones de varias líneas.
- Muestra ámbitos sin llaves de nivel superior, como los bloques `def` y `class` de Python.
- Muestra bloques vacíos de varias líneas; los bloques de una sola línea no dibujan guía vertical de forma intencionada.
- Ignora los corchetes que aparecen dentro de cadenas, comentarios, plantillas de cadena y cadenas sin procesar.
- Ancla las declaraciones de estilo Allman y las firmas de varias líneas a la línea de declaración en lugar de a la
  línea del `{` o de continuación.
- Mantiene el aspecto aprobado: color de acento, esquinas redondeadas y sin brazos horizontales en las líneas del cuerpo.
- Oculta las guías de indentación nativas solo mientras la guía personalizada está activa.
- Restaura la configuración de guías nativas de cada editor al desactivar la guía, incluso si se cambió desde el IDE
  mientras el plugin estaba activo.
- Los ámbitos opcionales sin llaves terminan en su última línea de cuerpo; nunca toman prestado el cierre de un bloque
  exterior.
- Gestiona de forma coherente pliegues contraídos, líneas ajustadas, varios cursores y pantallas HiDPI.
- Reutiliza el análisis del ámbito y el resaltador mientras el documento y el ámbito no cambian, lo que mantiene ágil la
  edición de archivos grandes.
- Los editores de consola, de diferencias y de vista previa son superficies opcionales.
- Panel de ajustes en **Ajustes → Editor → ZenCode** para el comportamiento y la apariencia.
- **Resaltado del ámbito** opcional: un fondo tenue sobre el ámbito que contiene el cursor, con el color de la guía y
  una opacidad configurable.
- Preajustes de apariencia (Predeterminado, Compacto, Alto contraste) y opacidad ajustable de la guía.
- Configuración opcional por proyecto con herencia de la configuración global.
- Color de la guía adaptado al tema y personalizable por esquema de colores.
- Widget en la barra de estado para activar o desactivar la guía rápidamente.
- Acciones de navegación del ámbito en **Buscar acción** y Keymap, con IDs `ZenCode.*` estables y sin atajos
  predeterminados: inicio, final, padre, hermano anterior/siguiente e hijo. En archivos Java con el plugin Java, la
  navegación PSI opcional también alcanza el método/clase contenedor, el método anterior/siguiente y el hermano
  semántico anterior/siguiente.
- Diagnóstico integrado en **Herramientas → ¿Por qué no se muestra la guía de ZenCode?** que enumera las
  comprobaciones de ajustes, tipo de editor, ámbito, pliegues y herencia del proyecto, con un informe copiable para
  las incidencias.
- Interfaz en inglés y español.

## Instalación

Desde el IDE:

1. Abre **Ajustes → Plugins → Marketplace**.
2. Busca **ZenCode** y pulsa **Instalar**.
3. Reinicia el IDE cuando se solicite. El reinicio es necesario para que el plugin se active.

También puedes abrir directamente la [página de Marketplace](https://plugins.jetbrains.com/plugin/35438).

Desde un ZIP descargado:

1. Descarga `ZenCode-<version>-signed.zip` desde la
   [página de versiones de Marketplace](https://plugins.jetbrains.com/plugin/35438/versions) o desde la
   [última release de GitHub](https://github.com/angelf015/IndentScope/releases/latest), y comprueba su SHA-256 cuando la
   release publique uno.
2. Abre **Ajustes → Plugins**, pulsa el icono de engranaje → **Instalar plugin desde el disco...** y selecciona el ZIP.
3. Reinicia el IDE cuando se solicite. El reinicio es necesario para que el plugin se active.

## Activar o desactivar la guía

La función se puede desactivar globalmente, por ejemplo durante una presentación:

| Acción | macOS | Windows / Linux |
| --- | --- | --- |
| Activar o desactivar la guía de ZenCode | `Cmd+Option+G` | `Ctrl+Alt+G` |

También está disponible en **Ver → Apariencia → Guía de ZenCode** y en **Buscar acción** (`Cmd+Shift+A` /
`Ctrl+Shift+A`).

- El estado global se conserva entre reinicios del IDE.
- El cambio se aplica inmediatamente a todos los editores abiertos. En un proyecto que hereda la configuración global
  cambia el estado global; en un proyecto con configuración propia cambia solo ese proyecto.
- Los editores nuevos respetan el estado efectivo de su proyecto.
- Mientras está desactivada no se analiza ningún ámbito.
- Los atajos se pueden reasignar en **Ajustes → Keymap**.

La barra de estado también muestra un widget **ZenCode**: haz clic para activar o desactivar la guía, o escóndelo
desde la configuración de la barra de estado como cualquier otro widget.

## Ajustes

Abre **Ajustes → Editor → ZenCode** para personalizar el plugin:

| Ajuste | Valor predeterminado | Descripción |
| --- | --- | --- |
| Activar la guía de ZenCode | Activado | Interruptor global, equivalente a la acción y al widget de la barra de estado. |
| Mantener visibles las guías de indentación nativas | Desactivado | Dibuja la guía personalizada sin ocultar las guías de indentación del IDE. |
| Mostrar la guía solo en el editor activo | Desactivado | Útil con editores divididos: solo el panel con el foco muestra la guía personalizada. |
| Mostrar la guía para ámbitos que empiezan en la columna 0 | Desactivado | Dibuja guías para ámbitos cuyo inicio está en la columna 0, como DTO de nivel superior. |
| Mostrar ámbitos contenedores | Desactivado | Dibuja las guías de los ámbitos padres alrededor del actual. |
| Número máximo de guías | 3 | Cantidad de guías anidadas, de 1 a 10, cuando los ámbitos contenedores están activados. |
| Resaltar el ámbito actual | Desactivado | Añade un fondo tenue al ámbito que contiene el cursor. Usa el color de la guía y nunca tapa la selección ni los diagnósticos. |
| Opacidad del resaltado | 12 % | Opacidad del fondo del 5 % al 40 %. |
| Bloques `{ }` | Activado | Habilita guías para ámbitos delimitados por llaves, incluidos los bloques de Python basados solo en indentación. |
| Paréntesis `( )` | Activado | Habilita guías para paréntesis de varias líneas. |
| Corchetes `[ ]` | Activado | Habilita guías para corchetes de varias líneas. |
| Preajustes | Predeterminado / Compacto / Alto contraste | Combinaciones rápidas de grosor, radio y opacidad. **Predeterminado** restaura además el color del tema. |
| Grosor del trazo | 1,5 px | Grosor de la guía, de 1,0 a 4,0 px en pasos de 0,5 px. |
| Radio de las esquinas | 4 px | Redondeo de las esquinas superior e inferior, de 0 a 12 px. |
| Opacidad | 100 % | Opacidad de la guía del 20 % al 100 %. Los ámbitos contenedores siguen atenuándose respecto a la guía actual. |
| Usar un color personalizado para la guía | Desactivado | Sustituye el color del tema por un color elegido en el panel de ajustes. |
| Animar los cambios de ámbito | Desactivado | Añade un fundido breve de 150 ms cuando cambia el ámbito actual. |
| Editores de consola | Desactivado | Dibuja la guía en los editores de salida de consola. |
| Editores de diferencias | Desactivado | Dibuja la guía en los visores de diferencias. |
| Editores de vista previa | Desactivado | Dibuja la guía en editores de vista previa, como resultados de búsqueda o vistas previas de estilo de código. |

Si se desactiva un tipo de ámbito, la guía se repliega hacia fuera hasta el ámbito habilitado más cercano en lugar de
desaparecer. Al menos un tipo de ámbito debe permanecer activo. Los editores principales se incluyen siempre; los tipos
de editor auxiliares son independientes y están desactivados por defecto.

Los **preajustes** cambian solo el grosor, el radio y la opacidad, así que alternar entre ellos nunca sustituye un color
personalizado. **Predeterminado** también vuelve al color del tema y es la forma más rápida de recuperar el aspecto
aprobado. **Alto contraste** es el preajuste de accesibilidad: la guía usa un solo tono y distingue los niveles por
posición y opacidad, por lo que el grosor y el contraste importan más que el tono.

### Configuración del proyecto

Abre **Ajustes → Editor → ZenCode (proyecto)** para configurar un proyecto concreto:

- **Usar la configuración global de ZenCode** está activado por defecto, así que el proyecto sigue el panel global.
- Mientras el proyecto hereda, los controles muestran los valores globales actuales. Esa instantánea todavía no se guarda
  como configuración propia.
- Desactiva la herencia para habilitar una configuración propia completa. La configuración empieza por los valores que
  estabas viendo, así que una configuración antigua y oculta nunca sustituye en silencio a los ajustes globales actuales.
- **Copiar configuración global** actualiza la configuración propia con los valores globales actuales. **Restablecer a
  la global** vuelve a la herencia y descarta los valores propios visibles.
- La configuración propia se guarda en `.idea/indentScopeProject.xml` y se puede incluir en el control de versiones para
  compartirla con el equipo. Los archivos fuera de un proyecto siguen usando la configuración global.
- En un proyecto con configuración propia, la acción y el widget de la barra de estado cambian solo ese proyecto. Un
  proyecto que hereda modifica el estado global.

### Ámbitos contenedores y animación

Activa **Mostrar ámbitos contenedores** para dibujar la cadena de ámbitos padres además del actual. Cada nivel padre es
más tenue que el anterior (100 %, 75 %, 50 % y después 25 %), de modo que la guía más interna sigue siendo el foco.
**Número máximo de guías** limita la cadena de 1 a 10; el valor predeterminado es 3. La **opacidad** configurada
multiplica esta atenuación, así que un 50 % mantiene el mismo fundido relativo y aclara toda la guía.

**Animar los cambios de ámbito** añade un fundido de 150 ms entre la guía anterior y la nueva. Está desactivado por
defecto y se asienta de inmediato cuando cambian el documento o los ajustes.

### Robustez visual

- **Pliegues contraídos:** cuando la línea que abre el ámbito o su línea de cierre queda oculta por un pliegue
  contraído, la guía se oculta. Un pliegue dentro del cuerpo mantiene la guía exterior, y al desplegarlo se restaura de
  inmediato.
- **Ajuste de línea:** el trazo vertical omite las filas de continuación cuyo texto empieza en la guía o a su izquierda,
  por lo que nunca pinta sobre el contenido ajustado. La primera y la última fila conservan los brazos redondeados.
- **Firmas de varias líneas:** cuando el último parámetro y la llave de apertura comparten una fila de continuación, la
  guía empieza en la línea de declaración, por lo que el trazo nunca cruza el parámetro ni el texto del cuerpo.
- **Varios cursores:** el cursor primario define el ámbito actual. Añadir o quitar cursores actualiza la guía.
- **HiDPI:** el grosor del trazo y el radio de las esquinas se expresan en píxeles lógicos. El editor ya escala su
  `Graphics2D`, así que aplicar de nuevo la escala de la pantalla duplicaría el tamaño.
- **Columna 0:** los ámbitos cuyo inicio no tiene espacios delante son opcionales mediante **Mostrar la guía para ámbitos
  que empiezan en la columna 0**. Cuando se activa, la guía es una línea vertical sin brazos que va desde justo debajo de
  la línea de apertura hasta justo encima de la línea de cierre, por lo que nunca cruza la declaración ni su llave. Para
  ámbitos sin corchete de cierre, como un `def` de Python de nivel superior, cubre la última línea del cuerpo.
- **Cambios externos:** si **Mostrar guías de indentación** cambia en el IDE mientras el plugin está activo, se vuelve a
  aplicar la política de guías nativas y se conserva la última preferencia para cuando el plugin se desactive.

### Color de la guía

Sin un color personalizado, la guía sigue el esquema de colores activo. Puedes cambiarla en
**Ajustes → Editor → Esquema de colores → ZenCode**, donde respeta el tema actual y sus variantes clara y oscura.
El orden de resolución es:

1. Color personalizado de **Ajustes → Editor → ZenCode**.
2. Color **Guía de ZenCode** del esquema de colores activo.
3. Color de guía de indentación seleccionada del esquema.
4. Color de guía de indentación normal del esquema.

## Idiomas

El plugin incluye un paquete base en inglés y una traducción al español. Todos los textos visibles siguen
automáticamente el idioma del IDE. La documentación completa en inglés está en [README.md](README.md).

## Navegación del ámbito

El plugin expone doce acciones de navegación. Están disponibles en **Buscar acción** y en **Ajustes → Keymap**; no se
asigna ningún atajo predeterminado para evitar conflictos con los keymaps existentes.

### Navegación textual

Estas acciones usan el mismo detector que la guía, respetan los tipos de ámbito activados y funcionan en cualquier editor
admitido:

| Acción | ID de acción | Qué hace |
| --- | --- | --- |
| Ir al inicio del ámbito | `ZenCode.MoveToScopeStart` | Mueve el cursor al primer carácter del ámbito actual. |
| Ir al final del ámbito | `ZenCode.MoveToScopeEnd` | Mueve el cursor tras el cierre, o al final de la última línea de cuerpo en ámbitos solo por indentación. |
| Ir al ámbito padre | `ZenCode.MoveToParentScope` | Mueve el cursor al inicio del ámbito contenedor. |
| Ir al ámbito hermano anterior | `ZenCode.MoveToPreviousSiblingScope` | Mueve el cursor al ámbito anterior con la misma indentación. |
| Ir al ámbito hermano siguiente | `ZenCode.MoveToNextSiblingScope` | Mueve el cursor al siguiente ámbito con la misma indentación. |
| Ir al ámbito hijo | `ZenCode.MoveToChildScope` | Mueve el cursor al primer ámbito hijo directo. |

### Navegación semántica (Java PSI)

Cuando el plugin Java está disponible, seis acciones adicionales usan Java PSI para obtener rangos y jerarquía exactos:

| Acción | ID de acción | Qué hace |
| --- | --- | --- |
| Ir al método contenedor | `ZenCode.MoveToEnclosingMethod` | Mueve el cursor a la declaración del método o constructor que lo contiene. |
| Ir al método anterior | `ZenCode.MoveToPreviousMethod` | Mueve el cursor al método o constructor anterior de la clase contenedora. |
| Ir al método siguiente | `ZenCode.MoveToNextMethod` | Mueve el cursor al método o constructor siguiente de la clase contenedora. |
| Ir a la clase contenedora | `ZenCode.MoveToEnclosingClass` | Mueve el cursor a la declaración de la clase contenedora más cercana. |
| Ir al hermano semántico anterior | `ZenCode.MoveToPreviousSemanticSibling` | Mueve el cursor al ámbito hermano semántico anterior bajo el mismo padre. |
| Ir al hermano semántico siguiente | `ZenCode.MoveToNextSemanticSibling` | Mueve el cursor al ámbito hermano semántico siguiente bajo el mismo padre. |

Sin Java PSI (incluidos los archivos Kotlin y los IDE sin el plugin Java), estas seis acciones se deshabilitan; las
acciones textuales siguen disponibles. Kotlin PSI se ha verificado en runtime, pero Kotlin sigue usando navegación
textual hasta que exista un proveedor Kotlin. Toda la navegación mueve solo el cursor primario.

## IdeaVim

Los IDs de acción son estables, por lo que se pueden asignar directamente desde `.ideavimrc`. IdeaVim requiere
`map`/`nmap` para los mappings `<Action>`; `noremap` no funciona con acciones del IDE:

```vim
" Activar o desactivar con <leader>ig (el líder predeterminado es \)
nmap <leader>ig <Action>(IndentScope.ToggleGuide)

" Navegación del ámbito
nmap <leader>zs <Action>(ZenCode.MoveToScopeStart)
nmap <leader>ze <Action>(ZenCode.MoveToScopeEnd)
nmap <leader>zp <Action>(ZenCode.MoveToParentScope)
nmap <leader>zc <Action>(ZenCode.MoveToChildScope)
```

El ID de la acción de diagnóstico también es estable: `IndentScope.DiagnoseGuide`.

Para conservar el mismo atajo de macOS dentro de Vim:

```vim
nmap <D-A-g> <Action>(IndentScope.ToggleGuide)
```

Comandos útiles durante la configuración:

```vim
:actionlist ZenCode
:actionlist IndentScope
:action IndentScope.ToggleGuide
:source ~/.ideavimrc
```

## Requisitos

- IntelliJ Platform 2025.2+ (build 252+), incluidas 2025.3 y 2026.x.
- El plugin no depende de ningún plugin de lenguaje concreto. Solo usa API de IntelliJ Platform, por lo que no está atado
  a IntelliJ IDEA.
- Java PSI es opcional. La navegación semántica de Java solo está disponible con el plugin Java; la guía, el resaltado
  del ámbito y la navegación textual funcionan sin él. Kotlin usa actualmente navegación textual.

| IDE | Estado |
| --- | --- |
| IntelliJ IDEA 2025.2.6.3 (IC-252) | Verificado con `verifyPlugin` y la suite de plataforma. |
| IntelliJ IDEA 2025.3.6.1 (IU-253) | Verificado con `verifyPlugin`. |
| IntelliJ IDEA 2026.1.5 (IU-261) | Verificado con `verifyPlugin`. |
| IntelliJ IDEA 2026.2.3 (IU-262) | Verificado con `verifyPlugin`. |
| Android Studio 2026.2.1.8 | Verificado de forma opcional con `verifyPlugin -PverifyAndroidStudio`. |
| PyCharm Community 2025.2.6.3 (PC-252) | Verificado manualmente sin el plugin Java: el plugin carga y cae a navegación textual. |
| WebStorm, Rider, GoLand, PhpStorm | No probados individualmente. Comparten las mismas API de plataforma, así que se espera que funcionen; cualquier incompatibilidad se puede reportar en el issue tracker. |

El verificador incluye siempre la compilación más antigua admitida (2025.2) y el objetivo más reciente. Ejecuta la misma
matriz antes de cada release.

## Limitaciones conocidas

- Por defecto, ZenCode dibuja una guía cada vez: el ámbito habilitado más interno que contiene el cursor primario.
  Activa **Mostrar ámbitos contenedores** para dibujar también los ámbitos padres; los cursores adicionales siguen
  generando una sola cadena.
- Los ámbitos que empiezan en la columna 0 son opcionales. Activa **Mostrar la guía para ámbitos que empiezan en la
  columna 0** si quieres que las declaraciones de nivel superior muestren guía.
- Un ámbito que abre y cierra en la misma línea no dibuja guía vertical de forma intencionada.
- La configuración propia de un proyecto se aplica solo dentro de ese proyecto. Los archivos abiertos fuera de un
  proyecto y los proyectos que heredan usan la configuración global.
- La detección de ámbitos usa el emparejador de llaves del lenguaje cuando está disponible. Para texto plano y lenguajes
  sin emparejador, un analizador léxico de respaldo cubre las sintaxis habituales de cadenas y comentarios, pero puede no
  reconocer sintaxis exóticas.
- La navegación semántica de Java requiere el plugin Java. Kotlin sigue usando navegación textual hasta que exista un
  proveedor Kotlin.
- Los editores de consola, de diferencias y de vista previa son opcionales y están desactivados por defecto.
- El plugin declara `require-restart="true"`, por lo que instalarlo, actualizarlo o desinstalarlo requiere reiniciar el
  IDE.
- Los archivos generados muy grandes pueden superar los límites de seguridad del análisis y quedarse sin guía.

## Solución de problemas

Si la guía no aparece:

1. Abre **Herramientas → ¿Por qué no se muestra la guía de ZenCode?**. El diagnóstico enumera todas las
   comprobaciones que pueden ocultar la guía y señala el ajuste o estado del editor que hay que cambiar. Usa **Copiar**
   para poner en el portapapeles el informe con las versiones del IDE y del plugin y los ajustes relevantes del editor.
2. Comprueba el widget de la barra de estado o **Ver → Apariencia → Guía de ZenCode**; puede estar desactivada para el
   proyecto actual.
3. Los ámbitos de columna 0 son opcionales. Activa **Mostrar la guía para ámbitos que empiezan en la columna 0**.
4. Asegúrate de que el tipo de ámbito actual está activado en **Ajustes → Editor → ZenCode → Tipos de ámbito**.
   Al menos un tipo debe permanecer activo.
5. En un proyecto con configuración propia, abre **Ajustes → Editor → ZenCode (proyecto)** y confirma que **Usar
   la configuración global de ZenCode** no está ocultando otra configuración del proyecto.
6. Un pliegue contraído que contiene la línea de apertura o la de cierre oculta la guía por diseño; despliega el pliegue.
7. Los archivos generados muy grandes pueden superar el límite de seguridad del análisis y no mostrar guía de forma
   intencionada.

Al reportar un problema, incluye las versiones del IDE y del plugin, el sistema operativo, un ejemplo de código mínimo,
los pasos para reproducirlo y el log del IDE. El formulario de incidencias está en
[github.com/angelf015/IndentScope/issues](https://github.com/angelf015/IndentScope/issues).

## Compilación

Requisitos: JDK 21. El wrapper de Gradle descarga el resto y la compilación declara explícitamente un toolchain de JDK 21.

```bash
./gradlew build buildPlugin verifyPluginStructure
```

La tarea `build` también ejecuta ktlint a través del ciclo de vida `check`. El ZIP instalable se genera como
`build/distributions/ZenCode-<version>.zip`; la firma añade el sufijo `-signed`, y ese archivo firmado es el artefacto
de release:

```
build/distributions/ZenCode-<version>-signed.zip
```

Instálalo desde **Ajustes → Plugins → Instalar plugin desde el disco**.

ZenCode declara `require-restart="true"`, así que el IDE siempre pide un reinicio después de instalarlo,
actualizarlo o desinstalarlo. Reinicia cuando se solicite: la guía estará activa inmediatamente después.

Para ejecutar un IDE sandbox con el plugin instalado:

```bash
./gradlew runIde
```

Para comprobar la compatibilidad binaria con los IDE admitidos:

```bash
./gradlew verifyPlugin
```

Android Studio usa un instalador grande, por lo que su verificación local es opcional:

```bash
./gradlew verifyPlugin -PverifyAndroidStudio
```

Para generar el informe de cobertura:

```bash
./gradlew koverHtmlReport
./gradlew koverVerify
```

El informe HTML se escribe en `build/reports/kover/html/index.html`. `koverVerify` hace fallar la compilación si la
cobertura de líneas baja del 80 % o la de ramas del 50 %. La cobertura actual es del **92,1 % de líneas** y el
**68,7 % de ramas**.

## Pruebas

```bash
./gradlew test
```

Las pruebas de plataforma están divididas por responsabilidad: renderer y geometría de columna 0, detección de ámbitos,
ajustes y persistencia por proyecto, barra de estado/acción, y ciclo de vida del controlador/servicio. Cubren el
interruptor global, la restauración de las guías nativas, la persistencia, los paréntesis y corchetes de varias líneas,
los ámbitos sin llaves que no deben tomar prestado el cierre de un bloque exterior, los ámbitos de Python de nivel
superior, los bloques vacíos y de una sola línea, la indentación mixta, las cadenas y comentarios con contenido similar a
corchetes, las comillas invertidas, las comillas triples, los comentarios anidados, las declaraciones de estilo Allman,
la persistencia y migración de ajustes, el filtrado por tipo de ámbito con repliegue hacia fuera, el panel de ajustes, la
página de colores, el widget de la barra de estado, los ámbitos plegados, los pliegues dentro del cuerpo, los cursores
múltiples, el filtrado de editores auxiliares, los cambios externos de guías nativas, los editores reales con ajuste de
línea, el ciclo de vida de controladores y servicios, el registro de editores en segundo plano, el registro concurrente,
la guía opcional de columna 0 con su geometría vertical y una comprobación a nivel de píxel de que evita ambas líneas de
borde, la herencia, el sembrado y el restablecimiento de la configuración por proyecto, las cadenas de ámbitos
contenedores con su atenuación, la transición animada, los preajustes de apariencia con la composición de opacidad y el
entorno y el informe del diagnóstico.

Las pruebas puras cubren el detector de ámbitos, la visibilidad de pliegues, el filtrado por tipo de editor, la
segmentación de rutas con ajuste de línea y la geometría de la guía sin arrancar el IDE. Una prueba de recursos comprueba
la paridad de claves, los marcadores y la ausencia de valores vacíos en inglés y español. El conjunto semántico cubre la selección y clasificación de Java PSI, la invalidación de caché, la navegación a
método/clase/hermano semántico, la cancelación cooperativa y un fixture de estrés de 300 métodos. El conjunto tiene
actualmente **261 pruebas** (160 de plataforma/integración, 93 puras y 8 de recursos). Los benchmarks de archivos
grandes viven en un source set separado, `performanceTest`, con **4 pruebas**:

```bash
./gradlew performanceTest
```

Resuelven fixtures de 100 000 líneas en Kotlin y Python y una cadena de cinco ámbitos contenedores bajo un límite de
3 s; la ejecución del release candidate tardó **123–364 ms en los archivos grandes, 102 ms en la cadena anidada y 237 ms
en la reutilización del índice** en un Mac de desarrollo. Mantenerlos fuera de `./gradlew test` deja la suite normal
rápida y determinista.

## CI y calidad

Cada push a `main`, pull request, ejecución programada y ejecución manual compila, prueba, analiza y empaqueta el plugin
en Ubuntu, macOS y Windows. El flujo de trabajo también valida el wrapper de Gradle y publica el ZIP del plugin y el
informe de cobertura como artefactos. La verificación de compatibilidad se ejecuta en cada push a `main`, semanalmente y
bajo demanda; las etiquetas de versión las cubre el workflow de release, que repite la verificación (incluida Android
Studio) antes de firmar y publicar.

```bash
./gradlew ktlintCheck
./gradlew koverHtmlReport
./gradlew verifyPlugin -PverifyAndroidStudio
```

Las reglas de formato compartidas por IntelliJ IDEA y ktlint están en `.editorconfig`, y la configuración de CI está en
`.github/workflows/build.yml`.

## Estructura del proyecto

```
src/main/kotlin/
├── CurrentScopeIndentGuideFactoryListener.kt  Listener de fábrica de editores
├── EditorFeature.kt                           Contrato mínimo y contexto de una feature de editor
├── FeatureRegistry.kt                         Creación, aislamiento y ciclo de vida de features
├── ActiveScopeFeature.kt                      La guía actual como primera feature
├── ScopeHighlightFeature.kt                   Fondo opcional sobre el ámbito actual
├── ScopeNavigation.kt                         Resolución de destinos de navegación textual
├── ScopeNavigationActions.kt                  Acciones inicio/final/padre/hermanos/hijo
├── SemanticScopeNavigation.kt                 Resolución de método, clase y hermanos semánticos
├── SemanticScopeNavigationActions.kt          Acciones de navegación semántica
├── CurrentScopeIndentGuideController.kt       Estado por editor, ciclo de vida y actualizaciones
├── ActiveIndentGuideRenderer.kt               Renderer del resaltador y geometría redondeada
├── ScopeAnalysis.kt                           Detector e índice de corchetes de una instantánea
├── ScopeAnalysisCache.kt                      Caché por editor compartida entre features
├── ScopeProviderRegistry.kt                   Selección de proveedor y fallback textual
├── JavaScopeProvider.kt                       Proveedor Java PSI opcional y jerarquía semántica
├── SemanticScope.kt                           Modelo semántico y contrato de proveedor
├── TextualScopeProvider.kt                    Adaptador textual sobre el detector existente
├── BracketScanner.kt                          Escáner de corchetes y fallback de texto plano
├── TextBracketIndex.kt                        Índice léxico y de corchetes en una pasada
├── Cancellation.kt                            Cancelación cooperativa para escaneos largos
├── ScopeDetector.kt                           Resolución pura de ámbitos, mapa de líneas y modelo de guía
├── GuideRobustness.kt                         Ayudas de visibilidad para pliegues, editores y ajuste de línea
├── GuideDiagnostics.kt                         Comprobaciones puras del diálogo «por qué no se ve la guía»
├── ExplainIndentScopeGuideAction.kt            Acción de Herramientas y diálogo de diagnóstico
├── IndentScopeService.kt                      Servicio de aplicación: feature sets y refresco
├── IndentScopeSettings.kt                     Ajustes persistidos, normalización y migración heredada
├── IndentScopeConfigurable.kt                 Panel Ajustes → Editor → ZenCode
├── IndentScopeColors.kt                       Clave de color y resolución según el tema
├── IndentScopeColorSettingsPage.kt            Página Ajustes → Editor → Esquema de colores
├── IndentScopeStatusBarWidgetFactory.kt       Fábrica del widget de la barra de estado
├── IndentScopeBundle.kt                       Acceso a los mensajes localizados
└── ToggleIndentScopeGuideAction.kt            Acción global Mostrar/Ocultar

src/main/resources/
├── META-INF/
│   ├── plugin.xml                             Registro del plugin
│   ├── zencode-java.xml                       Descriptor opcional del proveedor Java
│   ├── pluginIcon.svg                         Icono del plugin (tema claro)
│   └── pluginIcon_dark.svg                    Icono del plugin (tema oscuro)
└── messages/
    ├── IndentScopeBundle.properties           Textos en inglés
    └── IndentScopeBundle_es.properties        Textos en español

docs/images/
├── demo.gif                                   Demostración animada usada por ambos README
├── method-scope.png                           Guía de ámbito de método
├── nested-scopes.png                          Bloques anidados
└── lambda-scope.png                           Lambda multilínea

src/test/kotlin/com/access/
├── IndentScopePlatformTestBase.kt             Fixture y aserciones compartidas de plataforma
├── IndentScopeRendererTest.kt                 Renderer, columna 0 y ajuste de línea
├── IndentScopeDetectionTest.kt                Detección de ámbitos en varios lenguajes
├── IndentScopeSettingsTest.kt                 Ajustes, herencia por proyecto y persistencia
├── IndentScopeStatusBarTest.kt                Widget de barra de estado y acción
├── IndentScopeControllerTest.kt               Ciclo de vida y robustez del controlador/servicio
├── IndentScopeDiagnosticsTest.kt              Acción, contexto de editor y formato del diagnóstico
├── IndentScopeGuideGeometryTest.kt            Geometría pura de la guía
├── IndentScopeColorsTest.kt                   Pruebas puras de resolución de color
├── GuideDiagnosticsTest.kt                    Pruebas puras de las comprobaciones del diagnóstico
├── ScopeDetectorTest.kt                       Pruebas puras del detector y la visibilidad
├── PluginIconTest.kt                          Dimensiones y glifo de los iconos
├── ScopeHighlightTest.kt                      Rango, opacidad, cursor y overrides del resaltado
├── ScopeNavigationTest.kt                     Destinos, hermanos, pliegues y cursores
├── ScopeAnalysisCacheTest.kt                  Reutilización e invalidación del análisis compartido
├── SemanticScopeTest.kt                       Modelo semántico, contrato y adaptador textual
├── JavaScopeProviderTest.kt                   Selección, clasificación y caché de Java PSI
├── SemanticScopeNavigationTest.kt             Navegación semántica, habilitación y hermanos
├── SemanticScopeStressTest.kt                 Estrés de 300 métodos y caché
├── KotlinPsiSpikeTest.kt                      Spike runtime de Kotlin PSI
├── CancellationTest.kt                        Cancelación del índice y del detector
├── TextualScopeProviderCharacterizationTest.kt Caracterización proveedor vs. detector
└── IndentScopeBundleTest.kt                   Pruebas de recursos en inglés y español

src/performanceTest/kotlin/com/access/
└── ScopePerformanceTest.kt                    Benchmarks de índice, cadena anidada y archivos grandes
```

## Soporte y enlaces

- **Marketplace:** [ZenCode](https://plugins.jetbrains.com/plugin/35438)
- **Documentación:** este README y [README.md](README.md)
- **Incidencias y solicitudes de funciones:** [GitHub Issues](https://github.com/angelf015/IndentScope/issues)
- **Versiones:** [GitHub Releases](https://github.com/angelf015/IndentScope/releases)
- **Registro de cambios:** [CHANGELOG.md](CHANGELOG.md)

Las preguntas son bienvenidas en el seguimiento de incidencias, igual que los informes de errores. Enlazaremos aquí un
foro dedicado cuando se active GitHub Discussions.

## Contribuir

Las incidencias y los pull requests son bienvenidos en
[github.com/angelf015/IndentScope](https://github.com/angelf015/IndentScope).

## Licencia

Publicado bajo la [Apache License 2.0](LICENSE).
