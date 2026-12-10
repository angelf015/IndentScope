# Compatibilidad — matriz y límites

**Fecha:** 2026-12-10
**Versión de referencia:** IndentScope 1.5.0
**Plataforma mínima:** IntelliJ Platform 2025.2 (`sinceBuild=252`)
**Dependencia base:** `com.intellij.modules.platform`

## Matriz verificada

| IDE | Build | Cómo se verifica | Resultado |
| --- | --- | --- | --- |
| IntelliJ IDEA Community 2025.2.6.3 | IC-252 | `verifyPlugin` + tests de plataforma | Compatible |
| IntelliJ IDEA 2025.3.6.1 | IU-253 | `verifyPlugin` | Compatible |
| IntelliJ IDEA 2026.1.5 | IU-261 | `verifyPlugin` | Compatible |
| IntelliJ IDEA 2026.2.3 | IU-262 | `verifyPlugin` | Compatible |
| Android Studio 2026.2.1.8 | AI-262 | `verifyPlugin -PverifyAndroidStudio` (opt-in local; release CI) | Compatible |

No se reportaron usos de API interna ni deprecated en los informes del verifier. El verifier incluye siempre el build
más antiguo soportado y el más reciente.

## Cierre de 2.0.0

El artefacto `ZenCode-2.0.0.zip` pasó la matriz completa el 2026-12-10: IC-252, IU-253, IU-261, IU-262 y AI-262, los
cinco con resultado **Compatible**. El ID XML, las dependencias y `sinceBuild=252` no cambiaron.

## Fase 1 de ZenCode

El artefacto de desarrollo `ZenCode-1.5.0.zip` pasó la matriz completa el 2026-12-10: IC-252, IU-253, IU-261, IU-262 y
AI-262, los cinco con resultado **Compatible**. El ID XML, las dependencias y `sinceBuild=252` no cambiaron.

## Cómo reproducir

```bash
# Matriz principal
./gradlew verifyPlugin

# Matriz completa, incluida Android Studio (descarga un instalador grande)
./gradlew verifyPlugin -PverifyAndroidStudio
```

Los informes quedan en `build/reports/pluginVerifier/`. Un `verification-verdict.txt` con `Compatible` es el resultado
esperado para cada IDE.

## Compatibilidad por feature

| Feature | Disponibilidad | Notas |
| --- | --- | --- |
| Active Scope | Todos los IDE compatibles | Detector textual + brace matcher; fallback sin PSI. |
| Scope Highlight | Todos los IDE compatibles | Implementado como feature opt-in; reutiliza la caché de `ScopeAnalysis` y no requiere PSI específico. |
| Scope Navigation | Todos los IDE compatibles | Implementado; acciones sobre el detector actual, sin PSI ni atajos predeterminados. |
| Smart Folding | Todos los IDE, con matices por lenguaje | El plegado manual es viable; la restauración automática depende del lenguaje. |
| Cursor Focus | Todos los IDE compatibles | Highlighter de rango; cuidado con selección y búsqueda. |
| Zen Profiles | Todos los IDE compatibles | Settings; no depende de PSI. |
| Method Focus | Solo con proveedor PSI (inicialmente Java/Kotlin) | No disponible en texto plano ni en lenguajes sin proveedor. |
| Context Highlight | Solo con proveedor PSI (inicialmente Java/Kotlin) | Se solapa con el resaltado nativo de usos; opt-in. |

La matriz por feature es una intención de producto. La disponibilidad real se valida con tests y con el verifier antes
de cada release.

## Dependencias y límites

- **No hay dependencia dura de Java, Kotlin, Python ni de un IDE concreto.**
- `com.intellij.modules.platform` incluye PSI genérico, pero no el PSI específico de Java/Kotlin. Las features
  semánticas necesitan proveedores opcionales y dependencias opcionales.
- El plugin declara `require-restart="true"`; instalar, actualizar o desinstalar requiere reiniciar el IDE.
- Los editores de consola, diff y preview son opt-in.
- Los scopes que empiezan en columna 0 son opt-in.
- Los scopes que abren y cierran en la misma línea no dibujan guía vertical.
- Los archivos generados enormes pueden superar los límites de seguridad del escaneo y no mostrar guía.
- Android Studio se verifica en el workflow de release y bajo demanda local por el tamaño del instalador.

## IDE no verificados individualmente

PyCharm, WebStorm, Rider, GoLand, PhpStorm y otros IDE basados en la plataforma comparten las APIs de plataforma. Se
espera que funcionen, pero no se prueban individualmente en cada release. Cualquier incompatibilidad debe reportarse en
el issue tracker.

## Puerta de compatibilidad antes de cada release

- [ ] `./gradlew build buildPlugin verifyPluginStructure ktlintCheck koverVerify`
- [ ] `./gradlew verifyPlugin -PverifyAndroidStudio`
- [ ] Informes `Compatible` en los 5 IDE de la matriz.
- [ ] Sin usos nuevos de API interna o deprecated.
- [ ] Sin dependencias específicas de sistema operativo.
- [ ] `sinceBuild=252` y `require-restart="true"` intactos.
- [ ] Si hay features semánticas: el plugin sigue cargando sin los plugins de lenguaje opcionales.
- [ ] README y ficha actualizados con la disponibilidad real.

## Referencias

- [Auditoría](zencode/audit.md)
- [ADR 0003 — PSI y lenguajes](adr/0003-psi-language-strategy.md)
- [README — Requirements](../README.md#requirements)
