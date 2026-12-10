# ZenCode 2.0 — documentación de trabajo

Esta carpeta contiene la documentación interna de la evolución de IndentScope a ZenCode. No sustituye al `README.md`
público hasta que el producto esté implementado y verificado.

| Documento | Contenido |
| --- | --- |
| [vision.md](vision.md) | Visión de producto y catálogo de funcionalidades. |
| [audit.md](audit.md) | Auditoría real del plugin 1.5.0 y go/no-go por feature. |
| [plan.md](plan.md) | Plan por fases, alcance de 2.0.0, pruebas y release. |
| [validation.md](validation.md) | Checklist de validación manual de las fases 1–3. |
| [release-2.0.0.md](release-2.0.0.md) | Preparación, comandos y checklist del release 2.0.0. |
| [../adr/0001-zencode-identity.md](../adr/0001-zencode-identity.md) | Nombre, ID, versiones e icono. |
| [../adr/0002-editor-feature-architecture.md](../adr/0002-editor-feature-architecture.md) | Contrato de features y settings. |
| [../adr/0003-psi-language-strategy.md](../adr/0003-psi-language-strategy.md) | PSI, lenguajes y compatibilidad. |
| [../performance.md](../performance.md) | Línea base de rendimiento y presupuesto. |
| [../compatibility.md](../compatibility.md) | Matriz de compatibilidad y límites. |

## Estado

- **Fase 0:** completada (auditoría, ADR, plan).
- **Fases 1–3:** implementadas y verificadas técnicamente; validación manual pendiente.
- **Fase 4:** release candidate 2.0.0 preparado; commit de release, tag y publicación pendientes de autorización.
- **Versión objetivo:** 2.0.0.
- **Publicación:** ninguna hasta pasar la puerta de release de 2.0.0.

## Reglas

- No cambiar el ID `com.access.IndentScope`, el almacenamiento, los IDs de acciones ni `sinceBuild=252`.
- No añadir dependencias duras de lenguaje.
- Las funciones nuevas son opt-in y desactivadas por defecto.
- No hacer push, tag ni publicación sin autorización explícita.
