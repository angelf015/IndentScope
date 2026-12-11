# Release 2.0.0 — ZenCode

**Estado:** publicada y en revisión de Marketplace (2026-12-10)<br>
**Fecha de publicación:** 2026-12-10<br>
**Versión:** `2.0.0`<br>
**Tag:** `v2.0.0` (creado)<br>
**Rama de release:** `main` (commit `628d821`)<br>
**Versión en `gradle.properties`:** `2.0.0`<br>
**Artefacto local:** `build/distributions/ZenCode-2.0.0.zip` (sin firmar)<br>
**Artefacto publicado:** `ZenCode-2.0.0-signed.zip` (GitHub Release)<br>
**SHA-256 local:** `6c8c406df1752f26327f5000729014ce04da562b671893abd36ad9d62a658616` (ZIP sin firmar; el SHA firmado lo genera el workflow).

> El agente no hace push, no crea tags y no publica. Esas acciones las ejecuta el mantenedor con los comandos de este
> documento.

## 1. Qué está verificado

- 221 tests, 0 fallos.
- 3 benchmarks en verde, todos por debajo del límite de 3 s.
- Cobertura: 91,7 % líneas / 67,8 % ramas.
- `./gradlew clean build buildPlugin verifyPluginStructure ktlintCheck koverVerify` en verde.
- `./gradlew verifyPlugin -PverifyAndroidStudio` con resultado **Compatible** en los 5 IDE:
  IC-252, IU-253, IU-261, IU-262 y AI-262.
- Descriptor del ZIP: `<name>ZenCode</name>`, `<id>com.access.IndentScope</id>`, `<version>2.0.0</version>`.
- Sin usos de API interna ni deprecated en los informes del verifier.

## 2. Verificación posterior a la publicación

- [ ] Validar el ZIP en una instancia limpia de IntelliJ IDEA 2025.2.6.3 y 2026.2.3.
- [ ] Validar la actualización real desde IndentScope 1.5.0 conservando ajustes globales y de proyecto.
- [ ] Revisar el codo inferior corregido, Scope Highlight y las cinco acciones de navegación.
- [x] Regenerar capturas y `demo.gif` en una instancia limpia con el codo corregido (2026-12-10).
- [ ] Comprobación legal/de marca de «ZenCode».
- [ ] Actualizar la ficha de Marketplace: nombre, descripción, capturas, tags, homepage y foro.
- [ ] Aceptación de la revisión de Marketplace.

La checklist detallada está en [validation.md](validation.md).

## 3. Publicación (completada)

Los siguientes comandos ya se ejecutaron; se conservan como registro del release.

El commit de release se publicó con `gradle.properties` en `2.0.0`, `CHANGELOG.md` con la sección `[2.0.0]` y la
puerta de release ejecutada. Las comprobaciones manuales de la sección 2 siguen siendo la referencia para la
estabilización posterior y la aceptación de Marketplace.

1. Confirmar el commit y el estado limpio:

   ```bash
   git log --oneline -3
   git status
   ```

2. Llevar el commit a `main` mediante fast-forward y subirlo:

   ```bash
   git switch main
   git merge --ff-only feat/zencode-2.0
   git push origin main
   ```

3. Crear el tag y subirlo:

   ```bash
   git tag -a v2.0.0 -m "ZenCode 2.0.0"
   git push origin v2.0.0
   ```

El tag dispara `.github/workflows/release.yml`, que comprueba que el tag coincide con `gradle.properties`, repite build,
tests, cobertura y verifier, firma el ZIP, lo publica en Marketplace y crea la GitHub Release con el ZIP firmado y su
`.sha256`. El SHA del ZIP firmado será distinto del SHA local sin firmar.

## 4. Ficha de Marketplace

- Mantener el **Plugin ID** `35438` y el **XML ID** `com.access.IndentScope`.
- Cambiar el nombre visible a **ZenCode** y añadir «formerly IndentScope» en la primera release.
- Mantener el vendor **NeoPlus**.
- Sustituir la descripción por la de `plugin.xml` (inglés y español).
- Actualizar capturas, GIF, tags y homepage.
- Habilitar GitHub Discussions si se quiere cubrir el campo **Forum URL**.
- Revisar que la ficha no prometa funciones que aún no existen.

## 5. Después del release

- [ ] Comprobar que la GitHub Release contiene `ZenCode-2.0.0-signed.zip` y su `.sha256`.
- [ ] Verificar el SHA-256 del ZIP firmado.
- [ ] Instalar ZenCode 2.0.0 desde Marketplace en una instancia limpia.
- [ ] Actualizar desde IndentScope 1.5.0 en otro perfil y confirmar que se conservan ID, ajustes y acciones.
- [ ] Anotar la fecha real y el SHA firmado en `PUBLISHING.md` y `TODO.md`.
- [ ] Vigilar las primeras reseñas e incidencias de la ficha renombrada.

## 6. Rollback

- Marketplace no permite reutilizar una versión. Si 2.0.0 tiene un fallo crítico, publicar 2.0.1 con la corrección.
- Para volver a 1.5.0 en local, desinstalar ZenCode e instalar la versión anterior desde Marketplace; el ID es el mismo
  y los archivos `indentScope.xml` / `indentScopeProject.xml` se conservan.
