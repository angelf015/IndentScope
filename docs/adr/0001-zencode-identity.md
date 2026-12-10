# ADR 0001 — Identidad y rebranding de ZenCode

- **Estado:** aceptado
- **Fecha:** 2026-12-10
- **Decisores:** producto + mantenimiento del plugin
- **Relacionado:** [Auditoría](../zencode/audit.md), [Plan](../zencode/plan.md)

## Contexto

IndentScope 1.5.0 está publicado en JetBrains Marketplace (ficha `35438`), tiene usuarios instalados y conserva
configuración global y por proyecto. El producto decide evolucionar el plugin a **ZenCode 2.0**, con un nombre y un
icono nuevos, sin perder la continuidad de actualizaciones ni la configuración existente.

JetBrains trata el `<id>` del plugin como el identificador persistente: no se puede cambiar entre versiones. El nombre
visible, en cambio, se puede actualizar publicando una versión nueva con otro `<name>`. La URL de Marketplace conserva
el ID numérico; la parte descriptiva puede cambiar.

## Decisión

1. **Nombre visible:** `ZenCode`.
2. **ID técnico:** se conserva `com.access.IndentScope`.
3. **Paquete Kotlin:** se conserva `com.access`; no se renombra el paquete solo por marketing.
4. **Ficha de Marketplace:** se conserva la ficha `35438`; no se crea un plugin nuevo.
5. **Vendor:** se conserva `NeoPlus`.
6. **Versión:** `2.0.0` para el rebranding y la base de features.
7. **Compatibilidad:** se conservan `sinceBuild=252` y `require-restart="true"`; no se añaden dependencias específicas de
   sistema operativo.
8. **IDs estables:** se conservan `IndentScope.ToggleGuide`, `IndentScope.DiagnoseGuide`,
   `com.access.IndentScope.settings`, `com.access.IndentScope.projectSettings`, `IndentScope.status` e
   `INDENT_SCOPE_GUIDE`.
9. **Almacenamiento:** se conservan `indentScope.xml`, `.idea/indentScopeProject.xml` y la migración legacy
   `IndentScope.enabled`.
10. **Cambio de nombre:** se implementa cambiando `<name>` en `plugin.xml` y publicando 2.0.0; no se cambia `<id>`.
11. **Icono:** se sustituyen `pluginIcon.svg` y `pluginIcon_dark.svg` por un icono original de ZenCode basado en
    **`{Z}`** (llaves de scope + Z), SVG 40 × 40, con padding y legible en claro/oscuro. Sin texto adicional.
12. **Comunicación:** la primera release con el nombre nuevo se presenta como «ZenCode — formerly IndentScope» en
    changelog, README y ficha, para que los usuarios reconozcan la actualización.
13. **Documentación:** `README.md` y `README.es.md` se actualizan en la Fase 1; el documento de visión no sustituye al
    README público.

## Consecuencias

### Positivas

- Los usuarios existentes reciben ZenCode como actualización, sin reinstalar ni migrar ajustes.
- IdeaVim y los proyectos con overrides siguen funcionando.
- El cambio es reversible a nivel de producto: el ID y el almacenamiento no dependen del nombre.
- La ficha conserva historial, descargas y reseñas.

### Negativas y riesgos

- El nombre cambia en la UI y en la documentación; hay que actualizar capturas, enlaces y textos.
- La URL descriptiva de Marketplace puede cambiar; hay que verificar enlaces antiguos después de publicar.
- «ZenCode» debe pasar la revisión de Marketplace y una comprobación legal de marca; no hay una colisión exacta
  conocida, pero «Zen» es un término muy usado.
- Los tests que hoy afirman el nombre, la ubicación `Tools` o el texto de la ficha tendrán que actualizarse.

## Alternativas consideradas

| Alternativa | Motivo de rechazo |
| --- | --- |
| Crear un plugin nuevo con otro ID | Pierde actualizaciones, historial, descargas y configuración de los usuarios. |
| Mantener el nombre IndentScope | No cumple el objetivo de producto. |
| Cambiar también el paquete `com.access` | No aporta valor y aumenta el riesgo de ruptura. |
| Renombrar el ID técnico | JetBrains no lo permite sin perder la continuidad; además rompe IdeaVim y el estado. |
| Cambiar solo el icono | No cumple el rebranding. |

## Criterios de aceptación

- [ ] `plugin.xml` declara `<name>ZenCode</name>` y conserva `<id>com.access.IndentScope</id>`.
- [ ] La versión es `2.0.0` y el ZIP firmado se genera con el nombre nuevo.
- [ ] Un proyecto con `indentScope.xml` y `.idea/indentScopeProject.xml` de 1.5.0 conserva todos sus valores.
- [ ] `IndentScope.ToggleGuide` sigue funcionando desde IdeaVim.
- [ ] La ficha de Marketplace sigue siendo la `35438` y muestra el nombre nuevo tras la publicación.
- [ ] El icono claro/oscuro cumple los requisitos de 40 × 40 y se ve bien en ambos temas.
- [ ] README, README.es, CHANGELOG y ficha explican la continuidad «formerly IndentScope».

## Referencias

- [JetBrains: cambio de nombre de plugin](https://intellij-support.jetbrains.com/hc/en-us/community/posts/360009304339-How-Do-I-Rename-My-Plugin)
- [JetBrains: el ID no se puede cambiar](https://intellij-support.jetbrains.com/hc/en-us/community/posts/6373603871122-Change-plugin-id)
- [Plugin Logo](https://plugins.jetbrains.com/docs/intellij/plugin-icon-file.html)
- [Marketplace approval guidelines](https://plugins.jetbrains.com/docs/marketplace/jetbrains-marketplace-approval-guidelines.html)
