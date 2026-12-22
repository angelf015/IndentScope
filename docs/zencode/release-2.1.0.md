# Release 2.1.0 — ZenCode

**Estado:** publicada el 2026-12-11. Tag `v2.1.0` en `origin`; workflow `release` en éxito (run `48917548338`, con
`publishPlugin` y GitHub Release).<br>
**Versión:** `2.1.0`<br>
**Versión pública vigente:** `2.1.0` en GitHub; la revisión de Marketplace no está verificada en este documento<br>
**Base de features:** `6674dba`<br>
**Commit de RC:** `f600f6e`<br>
**Rama:** `main`<br>
**Artefacto local de RC:** `build/distributions/ZenCode-2.1.0.zip` (sin firmar)<br>
**SHA-256 local de RC:** `dc9cd937b8447d5abe55003e5091194fad2564e6873717440165ffd280879446`<br>
**Tag:** `v2.1.0` (anotado, apunta a `f600f6e`)<br>
**Firma/publicación:** ejecutadas por el workflow `release`

> El agente no hace push, no crea tags y no publica. Esas acciones las ejecuta el mantenedor con los comandos de este
> documento.

## 1. Qué incluye

- **Motor semántico:** `SemanticScope`, `ScopeProvider`, adaptador textual y `Move to Child Scope`.
- **Proveedor Java PSI opcional:** clasificación exacta de clase, método, constructor, lambda, control de flujo y
  bloques; hijos y hermanos semánticos; selección solo cuando el plugin Java está disponible.
- **Navegación semántica Java:** método contenedor, método anterior/siguiente, clase contenedora y hermano semántico
  anterior/siguiente, con IDs `ZenCode.*` y sin atajos predeterminados.
- **Diagnóstico:** proveedor efectivo, calidad, capacidades y fallback textual.
- **Caché y cancelación:** invalidación por documento y `PsiModificationTracker`, cancelación cooperativa y análisis
  cancelados que no se publican en la caché.
- **Localización de acciones:** textos resueltos con `action.<action-id>.text` / `.description`.
- **Kotlin PSI:** runtime verificado; el proveedor Kotlin de producción no se incluye en 2.1.0.

El ID `com.access.IndentScope`, los archivos de settings, los IDs de acciones y `sinceBuild=252` no cambian. Java PSI es
una dependencia opcional; el plugin sigue funcionando sin Java y cae al proveedor textual.

## 2. Qué está verificado

- **261 tests**, 0 fallos: 160 de plataforma, 93 puros y 8 de recursos.
- **4 benchmarks**, 0 fallos, todos por debajo de 3 s. Ejecución de RC: 237 ms (índice), 364 ms (Kotlin 100 000 líneas),
  123 ms (Python 100 000 líneas) y 102 ms (cadena de cinco ámbitos).
- Cobertura: **92,1 % de líneas** y **68,7 % de ramas**.
- `./gradlew clean build buildPlugin verifyPluginStructure ktlintCheck koverVerify performanceTest` en verde.
- `./gradlew verifyPlugin -PverifyAndroidStudio` con resultado **Compatible** en los 5 IDE:
  IC-252, IU-253, IU-261, IU-262 y AI-262.
- Sin usos de API obsoleta ni defectos de configuración en el verifier.
- Descriptor del ZIP: `<name>ZenCode</name>`, `<id>com.access.IndentScope</id>`, `<version>2.1.0</version>`, Java
  opcional mediante `zencode-java.xml`.
- Instancia limpia de IC-2025.2.6.3 con Java: diagnóstico `Scope provider: PSI (exact)`.
- PyCharm Community 2025.2.6.3 sin Java: el plugin carga, la guía usa el detector textual y el diagnóstico muestra
  `Scope provider: textual (heuristic)`.

## 3. Limitaciones conocidas

- Kotlin usa navegación textual; el proveedor Kotlin de producción queda para una entrega posterior.
- Las seis acciones semánticas están deshabilitadas sin Java PSI.
- No se ha probado todavía la actualización real desde 2.0.0 en una instancia limpia; sí la instalación limpia y el
  fallback sin Java.
- La ficha de Marketplace, la comprobación legal de la marca y la aceptación de 2.0.0 siguen siendo tareas externas.
- El ZIP local no está firmado; el workflow de release genera el ZIP firmado y su SHA-256.

## 4. Publicación (ejecutada el 2026-12-11)

Comandos ejecutados por el mantenedor:

1. Confirmar que `gradle.properties` contiene `version=2.1.0`, que el árbol está limpio y que el commit de RC es el
   esperado:

   ```bash
   git status
   git log --oneline -5
   grep '^version=' gradle.properties
   ```

2. Subir `main`:

   ```bash
   git push origin main
   ```

3. Crear y subir el tag:

   ```bash
   git tag -a v2.1.0 -m "ZenCode 2.1.0"
   git push origin v2.1.0
   ```

El workflow de release comprueba que el tag coincide con `gradle.properties`, repite build, tests, cobertura y verifier,
firma el ZIP, lo publica en Marketplace y crea la GitHub Release con el ZIP firmado y su `.sha256`.

## 5. Ficha de Marketplace

- Mantener el **Plugin ID** `35438` y el **XML ID** `com.access.IndentScope`.
- Mantener el nombre visible **ZenCode** y el vendor **NeoPlus**.
- Sustituir la descripción por la de `plugin.xml`, que ya incluye la navegación textual y semántica Java opcional.
- Añadir las nuevas acciones y la limitación de Kotlin a la descripción de la versión.
- Revisar que la ficha no prometa el proveedor Kotlin ni Method Focus como disponibles.
- Mantener las capturas actuales; la guía y Scope Highlight no cambian visualmente en 2.1.0.

## 6. Después de publicar

- [ ] Verificar el ZIP firmado y su SHA-256 en la GitHub Release.
- [ ] Instalar 2.1.0 desde Marketplace en una instancia limpia.
- [ ] Probar la actualización desde 2.0.0 conservando settings, override y IDs de acciones.
- [ ] Confirmar el fallback textual en PyCharm Community sin Java.
- [ ] Revisar Find Action/Keymap: 12 acciones, sin atajos y con textos localizados.
- [ ] Anotar la fecha y el SHA firmado en `TODO.md` y `PUBLISHING.md`.
- [ ] Vigilar las primeras reseñas e incidencias de la ficha.

## 7. Rollback

- Marketplace no permite reutilizar una versión. Si 2.1.0 tiene un fallo crítico, publicar 2.1.1 con la corrección.
- Para volver a 2.0.0, desinstalar 2.1.0 e instalar la versión anterior desde Marketplace; el ID es el mismo y los
  archivos `indentScope.xml` / `indentScopeProject.xml` se conservan.
