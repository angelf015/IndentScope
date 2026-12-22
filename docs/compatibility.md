# Compatibilidad — matriz y límites

**Fecha:** 2026-12-11
**Versión de referencia:** ZenCode 2.1.0 (publicada el 2026-12-11). La 2.1.1 no cambia `sinceBuild`; el workflow de release ejecuta el verifier antes de publicarla.
**Plataforma mínima:** IntelliJ Platform 2025.2 (`sinceBuild=252`)
**Dependencia base:** `com.intellij.modules.platform`
**Dependencia opcional:** `com.intellij.modules.java` (solo para el proveedor Java PSI)

## Matriz verificada

| IDE | Build | Cómo se verifica | Resultado |
| --- | --- | --- | --- |
| IntelliJ IDEA Community 2025.2.6.3 | IC-252 | `verifyPlugin` + tests de plataforma | Compatible |
| IntelliJ IDEA 2025.3.6.1 | IU-253 | `verifyPlugin` | Compatible |
| IntelliJ IDEA 2026.1.5 | IU-261 | `verifyPlugin` | Compatible |
| IntelliJ IDEA 2026.2.3 | IU-262 | `verifyPlugin` | Compatible |
| Android Studio 2026.2.1.8 | AI-262 | `verifyPlugin -PverifyAndroidStudio` (opt-in local; release CI) | Compatible |
| PyCharm Community 2025.2.6.3 | PC-252.28539.145 | Prueba manual con el ZIP local, sin el plugin Java | Compatible; fallback textual |

No se reportaron usos de API interna ni deprecated en los informes del verifier. El verifier incluye siempre el build
más antiguo soportado y el más reciente.

## Cierre de 2.1.1 (preparada)

La versión `2.1.1` (2026-12-21) mantiene el ID, `sinceBuild=252`, las dependencias y la superficie de acciones de 2.1.0.
Solo cambia el rendimiento en archivos grandes, la caché/benchmarks y la documentación.

- **278 tests**, 0 fallos (164 de plataforma, 106 puros y 8 de recursos).
- **7 benchmarks** por debajo de 3 s (último rango: 19–599 ms).
- Cobertura: 92,5 % de líneas y 69,7 % de ramas.
- `verifyPlugin -PverifyAndroidStudio` para `com.access.IndentScope:2.1.1`: **5/5 compatible** (IC-252, IU-253, IU-261,
  IU-262 y AI-262), sin APIs obsoletas ni defectos de configuración.
- PyCharm Community 2025.2.6.3 sin Java se validó manualmente con `2.1.0`; `2.1.1` no cambia la carga opcional de Java ni la
  superficie de acciones.

## Cierre de 2.1.0 RC

La release candidate `2.1.0` pasó el 2026-12-11:

- **261 tests**, 0 fallos; 160 de plataforma, 93 puros y 8 de recursos.
- **4 benchmarks** por debajo de 3 s.
- Cobertura: 92,1 % de líneas y 68,7 % de ramas.
- `verifyPlugin -PverifyAndroidStudio`: **5/5 compatible** (IC-252, IU-253, IU-261, IU-262 y AI-262), sin APIs
  obsoletas ni defectos de configuración.
- PyCharm Community 2025.2.6.3 sin Java: el plugin carga, la guía funciona con el detector textual y el diagnóstico
  muestra `Scope provider: textual (heuristic)`.
- IntelliJ IDEA Community 2025.2.6.3 con Java: el diagnóstico muestra `Scope provider: PSI (exact)` y las acciones
  semánticas están disponibles.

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
| Scope Navigation (textual) | Todos los IDE compatibles | Inicio, final, padre, hermanos y primer hijo; sin PSI y sin atajos predeterminados. |
| Semantic Navigation (Java PSI) | Todos los IDE con el plugin Java | Método/clase/hermanos semánticos; deshabilitada sin Java PSI. |
| Smart Folding | Todos los IDE, con matices por lenguaje | El plegado manual es viable; la restauración automática depende del lenguaje. |
| Cursor Focus | Todos los IDE compatibles | Highlighter de rango; cuidado con selección y búsqueda. |
| Zen Profiles | Todos los IDE compatibles | Settings; no depende de PSI. |
| Method Focus | Solo con proveedor PSI (Java disponible; Kotlin pendiente) | No disponible en texto plano ni en lenguajes sin proveedor. |
| Context Highlight | Solo con proveedor PSI (Java disponible; Kotlin pendiente) | Se solapa con el resaltado nativo de usos; opt-in. |

La matriz por feature es una intención de producto. La disponibilidad real se valida con tests y con el verifier antes
de cada release.

## Dependencias y límites

- **No hay dependencia dura de Java, Kotlin, Python ni de un IDE concreto.**
- `com.intellij.modules.platform` incluye PSI genérico, pero no el PSI específico de Java/Kotlin. Las features
  semánticas necesitan proveedores opcionales y dependencias opcionales.
- El proveedor Java PSI usa `com.intellij.modules.java` como dependencia opcional. Sin Java, el plugin carga y usa el
  proveedor textual; las acciones semánticas se deshabilitan.
- Kotlin PSI se verificó en runtime, pero no se incluye un proveedor Kotlin de producción en 2.1.0; Kotlin usa el
  proveedor textual.
- El plugin declara `require-restart="true"`; instalar, actualizar o desinstalar requiere reiniciar el IDE.
- Los editores de consola, diff y preview son opt-in.
- Los scopes que empiezan en columna 0 son opt-in.
- Los scopes que abren y cierran en la misma línea no dibujan guía vertical.
- Los archivos generados enormes pueden superar los límites de seguridad del escaneo y no mostrar guía.
- Android Studio se verifica en el workflow de release y bajo demanda local por el tamaño del instalador.

## IDE no verificados individualmente

PyCharm Community 2025.2.6.3 se probó manualmente sin Java y funcionó con el proveedor textual. WebStorm, Rider, GoLand,
PhpStorm y otros IDE basados en la plataforma comparten las APIs de plataforma; se espera que funcionen, pero no se
prueban individualmente en cada release. Cualquier incompatibilidad debe reportarse en el issue tracker.

## Puerta de compatibilidad antes de cada release

- [x] `./gradlew build buildPlugin verifyPluginStructure ktlintCheck koverVerify`
- [x] `./gradlew verifyPlugin -PverifyAndroidStudio`
- [x] Informes `Compatible` en los 5 IDE de la matriz.
- [x] Sin usos nuevos de API interna o deprecated.
- [x] Sin dependencias específicas de sistema operativo.
- [x] `sinceBuild=252` y `require-restart="true"` intactos.
- [x] Si hay features semánticas: el plugin sigue cargando sin los plugins de lenguaje opcionales.
- [x] README y ficha actualizados con la disponibilidad real.

## Referencias

- [Auditoría](zencode/audit.md)
- [ADR 0003 — PSI y lenguajes](adr/0003-psi-language-strategy.md)
- [README — Requirements](../README.md#requirements)
