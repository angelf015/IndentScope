# Publicar ZenCode

Guía para publicar ZenCode (anteriormente IndentScope) en GitHub y en JetBrains Marketplace. Todos los comandos se
ejecutan desde la raíz del repositorio.

> La release candidate **2.1.0** está preparada localmente (2026-12-11) y pendiente de publicación. La versión pública
> vigente sigue siendo **2.0.0**, en revisión de Marketplace desde 2026-12-10. La última versión aprobada es **1.5.0**.
> Para publicar 2.1.0, sustituye `<version>` por `2.1.0` y revisa que `gradle.properties` coincide antes de crear el tag.

> El plugin está publicado en JetBrains Marketplace como **IndentScope** (ID `35438`, XML ID
> `com.access.IndentScope`) con licencia Apache 2.0. La versión 2.1.0 se publicará como **actualización de la misma
> ficha**, no como plugin nuevo; el nombre visible sigue siendo **ZenCode**. El ID XML, el almacenamiento y los IDs de
> acciones se conservan. El vendor y la organización se muestran como **NeoPlus**.

> Release pública actual: `v2.0.0` (2026-12-10). ZIP firmado: `ZenCode-2.0.0-signed.zip`; SHA-256: consultar la GitHub
> Release. La release anterior es `v1.5.0` (`IndentScope-1.5.0-signed.zip`, SHA-256
> `205d6e906c4268df734751e9d1384e446e1ed9368b9c06a236b01185165c1f5f`).
> Release candidate local: `2.1.0` (2026-12-11), sin tag ni publicación todavía.

> Antes de una nueva release, revisa `git diff`, el changelog y la validación manual; no reutilices tags ni versiones.

## 1. Ficha de Marketplace

Estos son los valores que debe mostrar la ficha pública. Los campos se editan a mano en el panel de administración del
plugin; el repositorio no contiene credenciales para cambiarlos.

| Campo | Valor |
| --- | --- |
| Nombre | ZenCode (anteriormente IndentScope) |
| Plugin ID | `35438` |
| XML ID | `com.access.IndentScope` |
| Vendor / organización | NeoPlus |
| Licencia | Apache 2.0 |
| Precio | Free |
| Plugin homepage | `https://github.com/angelf015/IndentScope` |
| Source code | `https://github.com/angelf015/IndentScope` |
| Issue tracker | `https://github.com/angelf015/IndentScope/issues` |
| Documentation | `https://github.com/angelf015/IndentScope#readme` |
| Forum | Pendiente: habilitar GitHub Discussions (ver más abajo) |
| Tags | `Editor`, `Code Editing`, `User Interface`, `Productivity` |
| Compatibilidad | IntelliJ Platform 2025.2+ (build 252+) |
| Canal | Stable |

Los tags son los campos de categoría que Marketplace muestra encima del nombre. No existe un tag `Appearance`; los tags
válidos se eligen de la lista de Marketplace. Retira `Miscellaneous`, que es el único que tiene la ficha actual.

`plugin.xml` no acepta `<category>` para plugins de terceros. La categoría y los tags se configuran en el panel de
Marketplace, no en el XML. El elemento `<idea-plugin url="...">` sí se usa para la homepage del plugin y ya apunta al
repositorio.

En GitHub, actualiza también **About**:

- **Description:** `Rounded indent guides for the current scope in IntelliJ-based IDEs.`
- **Website:** `https://plugins.jetbrains.com/plugin/35438-indentscope`
- **Topics:** `intellij-plugin`, `intellij-platform`, `indent-guides`, `productivity`, `kotlin`, `ide`.

### Foro

GitHub Discussions no está habilitado en `angelf015/IndentScope`. Para completar el campo **Forum URL**:

1. Abre **Settings → General → Features** en GitHub y activa **Discussions**.
2. Usa `https://github.com/angelf015/IndentScope/discussions` como **Forum URL** en Marketplace.
3. Actualiza la sección **Support and links** de `README.md` y `README.es.md`.

Mientras Discussions siga deshabilitado, deja el campo vacío y usa el issue tracker para preguntas. No enlaces a una URL
que devuelva 404.

## 2. Assets y orden de publicación

Los assets viven en `docs/images/` y se usan tanto en los README como en la ficha de Marketplace:

| Orden | Archivo | Tamaño | Contenido |
| --- | --- | --- | --- |
| 1 | `docs/images/demo.gif` | 700×516, 226 fotogramas, 15,8 s | Demostración animada del cursor recorriendo ámbitos anidados. |
| 2 | `docs/images/method-scope.png` | 868×390 | Guía de un método desde la declaración hasta el cierre. |
| 3 | `docs/images/nested-scopes.png` | 868×680 | Método con bloques `while`, `if` y `else` anidados. |
| 4 | `docs/images/lambda-scope.png` | 666×386 | Lambda multilínea dentro de una llamada a `buildList`. |

Marketplace acepta GIF y recomienda capturas de al menos **1200×760 px**. Los assets actuales están por debajo de esa
recomendación, pero se pueden subir tal cual: Marketplace los escala. Para una ficha óptima, vuelve a capturarlos a
1200×760 con el mismo contenido; no los amplíes artificialmente porque el texto perdería nitidez.

Al subir los medios, usa este orden y añade un título corto a cada uno:

1. `demo.gif` — **Follow the caret through nested scopes**
2. `method-scope.png` — **Method scope**
3. `nested-scopes.png` — **Nested blocks**
4. `lambda-scope.png` — **Multi-line lambda**

### Iconos

El plugin usa la convención de JetBrains:

- `src/main/resources/META-INF/pluginIcon.svg`: icono para temas claros.
- `src/main/resources/META-INF/pluginIcon_dark.svg`: icono para temas oscuros.

El IDE elige la variante oscura automáticamente. Ambos archivos deben viajar dentro del JAR; compruébalo después de
compilar:

```bash
unzip -l build/libs/ZenCode-<version>.jar | grep pluginIcon
```

Marketplace usa `pluginIcon.svg` como icono principal de la ficha.

## 3. Descripciones

Marketplace toma la descripción de `<description>` en `plugin.xml` salvo que se haya editado a mano en el panel. La
descripción actual es bilingüe (inglés y español) e incluye enlaces a la documentación y al issue tracker. Si la ficha
tiene una descripción personalizada, sustitúyela por la nueva o añade el bloque en español.

### Inglés (corta)

```
Highlights the indentation guide of the current scope with a rounded bracket and restores the native guides on demand.
```

### Inglés (larga)

```
ZenCode (formerly IndentScope) draws a rounded bracket on the indent guide of the scope that contains the caret, from
the line that opens the scope through its closing }, ) or ]. An optional Scope Highlight adds a subtle background over
the current scope. Textual navigation moves the caret to the scope start, end, parent, previous/next sibling or first
child; in Java files with the Java plugin, optional PSI navigation also reaches the enclosing method/class, the
previous/next method and the previous/next semantic sibling.

It supports nested blocks, multi-line parentheses and brackets. Native indent guides are hidden only while the custom
guide is active, and each editor's original setting is restored when the feature is disabled. The guide also copes with
collapsed folds, soft-wrapped lines, multiple carets and HiDPI displays, and it can optionally appear in console, diff
and preview editors. Enclosing-scope guides are optional and dim each parent level, and scope changes can fade over
150 ms.

Customize scope types, stroke width, corner radius, native-guide behavior, auxiliary editor types and the guide color in
Settings → Editor → ZenCode. Global settings can be overridden per project with inheritance enabled by default. The
color is theme-aware and can also be changed in
Settings → Editor → Color Scheme → ZenCode. If the guide is hidden, Tools → Why Is the ZenCode Guide Not
Shown? lists the setting or editor state that is preventing it. The status bar includes a quick toggle, and the UI is
available in English and Spanish.

Toggle it with Ctrl+Alt+G (Cmd+Option+G on macOS), from View → Appearance → ZenCode Guide, through the status-bar
widget, or with the stable IndentScope.ToggleGuide action ID in IdeaVim.

Requires IntelliJ Platform 2025.2 (build 252) or newer. Verified with IntelliJ IDEA 2025.2.6.3, 2025.3.6.1, 2026.1.5,
2026.2.3 and Android Studio 2026.2.1.8. PyCharm Community 2025.2.6.3 was manually verified without Java and uses the
textual fallback.

Documentation: https://github.com/angelf015/IndentScope#readme
Issues: https://github.com/angelf015/IndentScope/issues
```

### Español (corta)

```
Resalta con un corchete redondeado la guía de indentación del ámbito actual y restaura las guías nativas al desactivarla.
```

### Español (larga)

```
ZenCode (anteriormente IndentScope) dibuja un corchete redondeado sobre la guía de indentación del ámbito que contiene
el cursor, desde la línea que abre el ámbito hasta su cierre }, ) o ]. Un resaltado del ámbito opcional añade un fondo
tenue sobre el ámbito actual. La navegación textual mueve el cursor al inicio, final, padre, hermano anterior/siguiente
o primer hijo; en archivos Java con el plugin Java, la navegación PSI opcional también alcanza el método/clase
contenedor, el método anterior/siguiente y el hermano semántico anterior/siguiente.

Admite bloques anidados, paréntesis y corchetes de varias líneas. Las guías de indentación nativas se ocultan solo
mientras la guía personalizada está activa, y la configuración original de cada editor se restaura al desactivar la
función. La guía también responde a pliegues contraídos, líneas ajustadas, varios cursores y pantallas HiDPI, y puede
aparecer opcionalmente en editores de consola, de diferencias y de vista previa. Las guías de ámbitos contenedores son
opcionales y atenúan cada nivel padre, y los cambios de ámbito pueden fundirse en 150 ms.

Configura los tipos de ámbito, el grosor, el radio, el comportamiento de las guías nativas, los tipos de editor
auxiliares y el color de la guía en Ajustes → Editor → ZenCode. La configuración global se puede sustituir por
proyecto, con la herencia activada por defecto. El color se adapta al tema y también se puede cambiar en
Ajustes → Editor → Esquema de colores → ZenCode. Si la guía no aparece, Herramientas → ¿Por qué no se muestra la
guía de ZenCode? indica el ajuste o estado del editor que lo impide. La barra de estado incluye un interruptor
rápido y la interfaz está disponible en inglés y español.

Actívala o desactívala con Ctrl+Alt+G (Cmd+Option+G en macOS), desde Ver → Apariencia → Guía de ZenCode, mediante el
widget de la barra de estado o con el ID de acción estable IndentScope.ToggleGuide en IdeaVim.

Requiere IntelliJ Platform 2025.2 (build 252) o posterior. Verificado con IntelliJ IDEA 2025.2.6.3, 2025.3.6.1,
2026.1.5, 2026.2.3 y Android Studio 2026.2.1.8.

Documentación: https://github.com/angelf015/IndentScope/blob/main/README.es.md
Incidencias: https://github.com/angelf015/IndentScope/issues
```

## 4. Comprobar el build

Requiere JDK 21 (el build declara el toolchain explícitamente).

```bash
./gradlew clean build buildPlugin verifyPluginStructure ktlintCheck
./gradlew koverHtmlReport koverVerify
./gradlew verifyPlugin
```

El build ejecuta **261 tests** (160 de plataforma/integración, 93 puros y 8 de recursos) y ktlint. Los benchmarks de
archivos grandes y de la cadena de ámbitos contenedores viven en `performanceTest` (4 pruebas) y se ejecutan aparte con
`./gradlew performanceTest`. Resultado esperado de `verifyPlugin`:

```
IC-252.28539.97 (IntelliJ IDEA 2025.2.6.3): Compatible
IU-253.33813.55 (IntelliJ IDEA 2025.3.6.1): Compatible
IU-261.27258.48 (IntelliJ IDEA 2026.1.5): Compatible
IU-262.10968.63 (IntelliJ IDEA 2026.2.3): Compatible
AI-262.9437.185.2621.16467767 (Android Studio 2026.2.1.8): Compatible
Dynamic Plugin Eligibility: Plugin can probably be enabled or disabled without IDE restart
```

La línea de Android Studio solo aparece al ejecutar con `-PverifyAndroidStudio`.

Para incluir Android Studio (descarga un instalador de ~1,5 GB):

```bash
./gradlew verifyPlugin -PverifyAndroidStudio
```

El informe de cobertura queda en `build/reports/kover/html/index.html`. La cobertura actual es del **92,1 % de líneas** y
el **68,7 % de ramas**; `koverVerify` falla el build si baja del 80 % de líneas o del 50 % de ramas. El verificador no
reporta usos de API obsoleta ni interna en la matriz soportada.

> Esa última línea evalúa el código del plugin y no tiene en cuenta `require-restart="true"`. El IDE sí lee el atributo
> (`PluginDescriptor.isRequireRestart`) y fuerza el reinicio al instalar, actualizar o desinstalar.

El ZIP se genera en:

```
build/distributions/ZenCode-<version>.zip
```

Al firmarlo se añade el sufijo `-signed`. Ese es el artefacto principal de la release:

```
build/distributions/ZenCode-<version>-signed.zip
```

> `buildPlugin` sobrescribe esos archivos. Si conservas el ZIP de una versión ya publicada, copia el artefacto y su hash
> antes de volver a compilar. No subas dos artefactos con la misma versión. Publica siempre el ZIP firmado junto a un
> archivo `.sha256`; el ZIP sin firmar es solo un respaldo local.

Antes de subirlo, pruébalo con **Settings → Plugins → Install Plugin from Disk** en una instancia limpia de IntelliJ IDEA
2025.2.6.3 o 2026.2.3. Comprueba también que el JAR incluye los dos iconos y que `docs/images/` **no** se empaqueta.

## 5. Revisar versión y changelog

La versión se define en `gradle.properties` y debe coincidir con la sección superior de `CHANGELOG.md`:

```properties
version=<version>
```

El changelog se inserta automáticamente en `plugin.xml` como `<change-notes>` durante `patchPluginXml`. No publiques dos
artefactos con la misma versión: JetBrains Marketplace rechaza la segunda subida.

## 6. Firmar el plugin (recomendado)

La firma evita el aviso de plugin no firmado al instalar. Es opcional para plugins gratuitos, pero recomendable.

Genera el certificado fuera del repositorio o en `certificate/` (ignorado por Git) y no lo subas nunca a Git:

```bash
mkdir -p certificate
chmod 700 certificate

openssl genpkey -aes-256-cbc -algorithm RSA \
  -out certificate/private_encrypted.pem -pkeyopt rsa_keygen_bits:4096
chmod 600 certificate/private_encrypted.pem
openssl req -key certificate/private_encrypted.pem -new -x509 -sha256 -days 3650 \
  -out certificate/chain.crt -subj "/CN=IndentScope/O=NeoPlus"
```

La clave permanece cifrada; no hace falta descifrarla en disco. El plugin Gradle lee estas variables de entorno
automáticamente. El proyecto declara `zipSigner()` en `build.gradle.kts`, que aporta el CLI de firma que usan
`signPlugin` y `verifyPluginSignature`:

```bash
export CERTIFICATE_CHAIN="$(cat certificate/chain.crt)"
export PRIVATE_KEY="$(cat certificate/private_encrypted.pem)"
export PRIVATE_KEY_PASSWORD="$KEYJET"
```

`$KEYJET` es solo un ejemplo de variable: guarda la contraseña en tu gestor de secretos y nunca la escribas en el
repositorio ni en `gradle.properties`.

Firma y verifica:

```bash
./gradlew signPlugin
./gradlew verifyPluginSignature
```

Cuando `signPlugin` está configurado, el ZIP firmado se genera junto al original con el sufijo `-signed`:

```
build/distributions/ZenCode-<version>-signed.zip
```

Ese es el archivo que sube el workflow a Marketplace o el que debes subir a mano. Si no quieres firmar todavía, sube el
ZIP sin firmar; el Marketplace lo acepta y los usuarios verán un aviso al instalar.

## 7. Publicar en GitHub

Revisa los cambios y crea el commit:

```bash
git status
git diff

# Añade solo los archivos de la release; no incluyas capturas locales como newIssue.png.
git add CHANGELOG.md CONTRIBUTING.md CODE_OF_CONDUCT.md PUBLISHING.md README.md README.es.md ROADMAP.md SECURITY.md \
  TODO.md gradle.properties .github docs src build.gradle.kts settings.gradle.kts gradle
git commit -m "Release <version>: <resumen>"
git push origin main
```

Crea la etiqueta y súbela:

```bash
git tag -a v<version> -m "ZenCode <version>"
git push origin v<version>
```

La etiqueta dispara `.github/workflows/release.yml`. El workflow:

1. Comprueba que la etiqueta coincide con `gradle.properties`.
2. Ejecuta build, tests, ktlint, cobertura y `verifyPlugin`.
3. Firma, verifica la firma y sube el plugin a JetBrains Marketplace con `publishPlugin`.
4. Publica el ZIP firmado y su `.sha256` en la release de GitHub.

Necesita un **Environment** llamado `release` con revisores y los secretos `CERTIFICATE_CHAIN`, `PRIVATE_KEY`,
`PRIVATE_KEY_PASSWORD` y `PUBLISH_TOKEN`. Si prefieres publicar la release de GitHub a mano:

1. Abre **Releases → Draft a new release**.
2. Selecciona la etiqueta `v<version>`.
3. Título: `ZenCode <version>`.
4. Pega la sección `[<version>]` de `CHANGELOG.md` como notas.
5. Adjunta `ZenCode-<version>-signed.zip` y su `.sha256`.
6. Publica la release.

El workflow `.github/workflows/build.yml` compila, ejecuta los tests, ktlint y la cobertura en Ubuntu, macOS y Windows
en cada push a `main`, pull request y ejecución manual; valida el wrapper de Gradle y publica el ZIP y el informe de
cobertura como artefactos. La verificación de compatibilidad se ejecuta en cada push a `main`, semanalmente y bajo
demanda; el job programado incluye Android Studio. Los tags `v*` los cubre el workflow de release, que repite el build,
los tests, la cobertura y la verificación (incluida Android Studio) antes de firmar y publicar.

## 8. Publicar en JetBrains Marketplace

El workflow de release sube la versión automáticamente con `./gradlew publishPlugin`. Para ello necesita un token
permanente de Marketplace guardado como secreto `PUBLISH_TOKEN` en el environment `release`:

1. Inicia sesión en [JetBrains Marketplace](https://plugins.jetbrains.com/author/me) con tu JetBrains Account.
2. Abre **My Tokens** (`https://plugins.jetbrains.com/author/me/tokens`) y genera un token permanente.
3. Guárdalo como secreto `PUBLISH_TOKEN` del environment `release` en GitHub.
4. El workflow lo exporta automáticamente; `publishPlugin` lo lee de `PUBLISH_TOKEN` y sube el ZIP firmado al canal
   estable (`default`).

La versión queda pendiente de revisión en Marketplace. No reutilices una etiqueta ni un número de versión: Marketplace
rechaza una segunda subida de la misma versión.

Si prefieres subirla a mano:

1. Inicia sesión en [JetBrains Marketplace](https://plugins.jetbrains.com/author/me) con tu JetBrains Account.
2. Abre la ficha existente **IndentScope** (que pasará a mostrarse como **ZenCode**) y pulsa **Upload new version**.
3. Rellena el formulario de la versión:
   - **Version**: `<version>`
   - **Since build**: `252`
   - **Until build**: vacío (compatible con todas las versiones posteriores)
   - **Channel**: vacío (canal estable)
   - **Change notes**: copia la sección `[<version>]` de `CHANGELOG.md`
4. Sube el ZIP firmado (o el ZIP sin firmar si aún no firmas).
5. Envía la versión a revisión.

Aprovecha para revisar la ficha del plugin:

1. **General Information**: nombre, vendor **NeoPlus**, licencia Apache 2.0, precio Free.
2. **Links**:
   - Plugin homepage: `https://github.com/angelf015/IndentScope`
   - Source code: `https://github.com/angelf015/IndentScope`
   - Issue tracker: `https://github.com/angelf015/IndentScope/issues`
   - Documentation: `https://github.com/angelf015/IndentScope#readme`
   - Forum: pendiente de GitHub Discussions (ver sección 1).
3. **Tags**: `Editor`, `Code Editing`, `User Interface`, `Productivity`. Quita `Miscellaneous`.
4. **Media**: sube el GIF y las tres capturas en el orden de la sección 2.
5. **Description**: usa la descripción bilingüe de `plugin.xml` o pega los bloques de la sección 3.

La revisión de una versión nueva suele tardar menos que la publicación inicial, pero puede tardar uno o varios días.
Cuando la versión esté aprobada:

1. Comprueba `https://plugins.jetbrains.com/plugin/35438-indentscope`.
2. Verifica que esa URL aparece en `README.md`, `README.es.md` y en la sección **About** de GitHub.
3. Verifica los topics `intellij-plugin`, `intellij-platform`, `indent-guides`, `productivity`, `kotlin` e `ide`.

## 9. Checklist por versión

- [ ] Actualizar `version` en `gradle.properties` y la sección superior de `CHANGELOG.md`.
- [ ] Ejecutar `./gradlew clean build buildPlugin verifyPluginStructure ktlintCheck`.
- [ ] Ejecutar `./gradlew koverHtmlReport koverVerify` y comprobar líneas y ramas.
- [ ] Ejecutar `./gradlew performanceTest` y anotar el resultado base.
- [ ] Ejecutar `./gradlew verifyPlugin` y, en releases, `./gradlew verifyPlugin -PverifyAndroidStudio`.
- [ ] Inspeccionar el ZIP: versión, change notes, `pluginIcon.svg`, `pluginIcon_dark.svg` y ausencia de `docs/images/`.
- [ ] Comprobar que el repositorio no incluye un `.idea/indentScopeProject.xml` con ajustes locales del proyecto.
- [ ] Firmar con `./gradlew signPlugin` y verificar con `./gradlew verifyPluginSignature`.
- [ ] Publicar `ZenCode-<version>-signed.zip` junto a su `.sha256`.
- [ ] Actualizar capturas, GIF y README si cambió la interfaz.
- [ ] Crear commit y tag `v<version>`; el workflow crea la release de GitHub.
- [ ] Configurar `PUBLISH_TOKEN` en el environment `release`; el workflow sube el ZIP firmado a Marketplace.
- [ ] Revisar descripción, media, tags y enlaces de la ficha.
- [ ] Comprobar la página publicada y los topics del repositorio.

La primera subida ya está hecha. Las siguientes se automatizan con `publishPlugin` y un token de Marketplace: el
workflow de release firma, verifica, sube a Marketplace y publica el ZIP y su hash en GitHub.
