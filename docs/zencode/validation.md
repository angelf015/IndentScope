# Validación manual de ZenCode 2.0 — Fase 1

**Fecha:** 2026-12-10
**Candidato:** `build/distributions/ZenCode-2.0.0.1.zip`
**Versión interna:** `2.0.0.1` (solo para validación; la release será `2.0.0`)
**Objetivo:** comprobar la actualización real desde IndentScope 1.5.0 y el aspecto visual antes de iniciar la Fase 2.

> Este documento es interno. No se publica en Marketplace ni sustituye al README.
>
> **Nota (2026-12-21):** para la validación de 2.1.1, usar el ZIP `ZenCode-2.1.1.zip`. Las secciones 2–6 conservan la
> referencia histórica a 2.0.0; §7, §8 y §9 se actualizan para la serie 2.1.
>
> **Resultado:** validación manual de 2.1.1 en instancia limpia completada por el mantenedor el 2026-12-21;
> navegación §8 y Scope Highlight/fluidez §7 correctos, incluido el retardo de hasta 200 ms en 100 000 líneas.

## 1. Preparar un entorno aislado

No uses tu perfil diario de IntelliJ IDEA. Crea un perfil limpio con rutas separadas:

```bash
mkdir -p ~/.zencode-test/{config,plugins,system,log}
open -a "IntelliJ IDEA" --args \
  -Didea.config.path=$HOME/.zencode-test/config \
  -Didea.plugins.path=$HOME/.zencode-test/plugins \
  -Didea.system.path=$HOME/.zencode-test/system \
  -Didea.log.path=$HOME/.zencode-test/log
```

Si el IDE abre con otro nombre, usa la app instalada en `/Applications`. Para una prueba aún más limpia, usa una máquina
virtual o una instalación secundaria de IntelliJ IDEA 2025.2.6.3.

## 2. Prueba de actualización desde 1.5.0

1. En el perfil limpio, instala **IndentScope 1.5.0** desde Marketplace y reinicia.
2. Abre un proyecto de prueba y configura valores reconocibles:
   - Desactiva un tipo de ámbito, por ejemplo bloques.
   - Activa **Show enclosing scopes** con un máximo de 5.
   - Activa **Show the guide for scopes that start at column 0**.
   - Cambia el grosor, el radio o el color personalizado.
   - Crea un override de proyecto y desactiva la herencia.
3. Comprueba que existen:
   - `~/.zencode-test/config/options/indentScope.xml`
   - `<proyecto>/.idea/indentScopeProject.xml`
4. Cierra el IDE.
5. Instala `ZenCode-2.0.0.zip` con **Settings → Plugins → ⚙ → Install Plugin from Disk...**.
6. Reinicia y revisa la lista de plugins.

### Resultado esperado

- [ ] Aparece **ZenCode**, versión `2.0.0`, vendor **NeoPlus**.
- [ ] No aparece una segunda entrada llamada IndentScope.
- [ ] El ID sigue siendo `com.access.IndentScope` (visible en los detalles del plugin).
- [ ] Los ajustes están en **Settings → Editor → ZenCode** y **ZenCode (Project)**.
- [ ] Se conservan todos los valores configurados en 1.5.0.
- [ ] El override del proyecto sigue activo y se guarda en `.idea/indentScopeProject.xml`.
- [ ] No hay diálogo de migración ni ajustes reseteados.
- [ ] El IDE pide reiniciar tras instalar o actualizar (`require-restart="true"`).

## 3. Prueba visual

- [ ] El icono `{Z}` se ve nítido en la lista de plugins, en tema claro y oscuro.
- [ ] El panel de ajustes no tiene textos cortados ni controles desalineados.
- [ ] La guía se dibuja igual que en 1.5.0: bloques, paréntesis, corchetes y ámbitos por indentación.
- [ ] En el cierre, el trazo vertical termina en la curva y no sobresale por debajo del brazo.
- [ ] La esquina superior e inferior se ven simétricas, sin muescas ni píxeles sueltos.
- [ ] Funciona con pliegues contraídos, soft wrap, varios cursores y HiDPI.
- [ ] Los editores de consola, diff y preview siguen siendo opt-in.
- [ ] La barra de estado muestra **ZenCode** y alterna correctamente.
- [ ] **View → Appearance → ZenCode Guide** y **Find Action** muestran el nombre nuevo.
- [ ] **Settings → Editor → Color Scheme → ZenCode** permite cambiar el color.
- [ ] **Tools → Why Is the ZenCode Guide Not Shown?** abre el diagnóstico y el informe copiable.
- [ ] La interfaz en español usa «ZenCode» y «Ajustes → Editor».

## 4. Regresión funcional

- [ ] `Ctrl+Alt+G` / `Cmd+Option+G` activa y desactiva la guía.
- [ ] Al desactivar, se restauran las guías nativas del editor.
- [ ] Al reactivar, se vuelven a ocultar según la política configurada.
- [ ] El toggle global y el override de proyecto se comportan como en 1.5.0.
- [ ] **Reset to global** y **Copy global settings** siguen funcionando.
- [ ] Los atajos de IdeaVim siguen apuntando a `IndentScope.ToggleGuide` y `IndentScope.DiagnoseGuide`.
- [ ] Los ajustes sobreviven a un reinicio del IDE.
- [ ] Un archivo de 100 000 líneas sigue respondiendo con fluidez.
- [ ] El log no contiene excepciones de `com.access` ni avisos de features.

## 5. Temas y plataformas

Repite la comprobación visual en:

- [ ] Tema claro.
- [ ] Tema oscuro.
- [ ] IntelliJ IDEA 2025.2.6.3.
- [ ] IntelliJ IDEA 2026.2.3 (si está disponible).
- [ ] Android Studio 2026.2.1.8 (opcional; el verifier ya lo cubre).

## 6. Capturas

Las imágenes de `docs/images/` se regeneraron el 2026-12-10 en una instancia aislada de IntelliJ IDEA 2026.3 con el
plugin 2.0.0, el tema Nord Recharged y la fuente Lilex originales. Muestran el codo inferior corregido y el nuevo
aspecto de la guía.

## 7. Scope Highlight (Fase 2)

Con el candidato `2.1.1`:

- [ ] **Settings → Editor → ZenCode** muestra el grupo **Scope highlight**.
- [ ] **Highlight the current scope** está desactivado por defecto; al activarlo aparece un fondo tenue.
- [ ] El fondo cubre el ámbito del cursor, desde la línea de apertura hasta la de cierre, y se actualiza al mover el
      cursor entre ámbitos hermanos.
- [ ] El fondo es una banda continua por línea: no aparecen bordes verticales después de palabras ni bloques que
      terminen en mitad de la línea.
- [ ] Con varios cursores, el resaltado sigue al cursor primario.
- [ ] Al cambiar la opacidad (5 %, 12 %, 40 %) el fondo cambia de intensidad sin recolorear el texto.
- [ ] Con un color personalizado de guía, el fondo usa ese mismo tono.
- [ ] La selección de texto se sigue viendo por encima del resaltado.
- [ ] Los subrayados y colores de diagnósticos se siguen viendo por encima.
- [ ] Tema claro y oscuro: el contraste es suficiente sin resultar intrusivo.
- [ ] El override de proyecto puede activar el resaltado de forma independiente.
- [ ] El diagnóstico indica si el resaltado está desactivado, oculto o activo y con qué opacidad.
- [ ] En un archivo de 100 000 líneas, mover el cursor no produce tirones perceptibles.
- [ ] Al desactivar la opción, el fondo desaparece sin recrear el editor.

## 8. Scope Navigation (Fase 3 + ZC-2108)

Con el candidato `2.1.1`:

- [ ] **Find Action** muestra las doce acciones: Move to Scope Start/End/Parent, Previous/Next Sibling Scope, Move to
      Child Scope, Move to Enclosing Method/Class, Move to Previous/Next Method y Move to Previous/Next Semantic
      Sibling.
- [ ] **Settings → Keymap** las lista sin atajos predeterminados.
- [ ] En un bloque con llaves, inicio lleva al primer carácter y final queda **después del `}`** (al final de la línea de
      cierre, sin contar espacios finales); la guía termina en la línea del cierre. El comportamiento no cambia respecto a
      2.0.0.
- [ ] En paréntesis y corchetes multilínea, inicio y final funcionan igual.
- [ ] En Python, inicio lleva a la línea de apertura y final al final de la última línea de cuerpo.
- [ ] **Parent Scope** sube al ámbito contenedor y no hace nada en el nivel superior.
- [ ] **Move to Child Scope** lleva al primer hijo directo y no hace nada si no hay hijos.
- [ ] **Previous/Next Sibling** salta entre bloques hermanos y se salta sentencias normales.
- [ ] Las seis acciones semánticas están habilitadas en Java con el plugin Java y deshabilitadas en Kotlin, texto plano o
      IDE sin el plugin Java.
- [ ] En Java, **Enclosing Method/Class**, **Previous/Next Method** y **Previous/Next Semantic Sibling** llevan al rango
      correcto y no cruzan scopes de otra clase.
- [ ] Las acciones textuales siguen funcionando sin Java PSI.
- [ ] Con varios cursores, solo se mueve el primario.
- [ ] Un cursor en una línea en blanco dentro del bloque sigue navegando al ámbito correcto.
- [ ] Un ámbito de una sola línea no navega ni lanza errores.
- [ ] Un pliegue contraído no impide resolver el final lógico del ámbito.
- [ ] Los ejemplos de IdeaVim con `ZenCode.MoveToScope*` y las nuevas mappings `<leader>z*` funcionan.
- [ ] En un archivo de 100 000 líneas, una acción responde sin bloqueo perceptible y el caret no se desfasa al editar.

## 9. Evidencia automatizada ya disponible

- 278 tests, 0 fallos (164 de plataforma, 106 puros y 8 de recursos).
- 7 benchmarks en verde; sin regresión de orden de magnitud (último rango: 19–599 ms).
- Cobertura: 92,5 % de líneas y 69,7 % de ramas; `koverVerify` y `ktlintCheck` en verde.
- Matriz del plugin verifier 5/5: IC-252, IU-253, IU-261, IU-262 y AI-262; `verifyPlugin -PverifyAndroidStudio`
  verificado para `2.1.1` el 2026-12-21.
- `buildPlugin` y `verifyPluginStructure` en verde.

Esto no sustituye la actualización real desde 1.5.0 ni la revisión visual.

## 10. Qué reportar

Para cada fallo, incluye:

1. IDE y build (`Help → About`).
2. Sistema operativo y tema.
3. Pasos para reproducirlo.
4. Resultado esperado y resultado real.
5. Captura o fragmento del log (`~/.zencode-test/log/idea.log`).

## 11. Rollback

1. Desinstala **ZenCode** desde **Settings → Plugins**.
2. Reinstala **IndentScope 1.5.0** desde Marketplace.
3. Conserva una copia de `indentScope.xml` e `indentScopeProject.xml` antes de la prueba.

Al conservar el mismo ID, el rollback no requiere convertir archivos ni renombrar el proyecto.

## 12. Criterio de salida

La Fase 1 se considera cerrada cuando:

- [ ] La actualización desde 1.5.0 conserva ajustes, override e IDs.
- [ ] El nombre y el icono nuevos se ven correctamente en claro y oscuro.
- [ ] No hay regresiones funcionales ni excepciones en el log.
- [ ] Scope Highlight es útil, opt-in y no interfiere con la selección ni los diagnósticos.
- [ ] Las acciones de navegación son predecibles y no pisan el caret ni la selección de otros cursores.
- [ ] Las capturas y el GIF se actualizan con el nombre, la ubicación y el codo inferior corregidos.

Solo entonces se inicia la Fase 2 (Scope Highlight).
