# ZenCode 2.0 — documentación de trabajo

Esta carpeta contiene la documentación interna de la evolución de IndentScope a ZenCode. No sustituye al `README.md`
público hasta que el producto esté implementado y verificado.

| Documento | Contenido |
| --- | --- |
| [vision.md](vision.md) | Visión de producto y catálogo de funcionalidades. |
| [audit.md](audit.md) | Auditoría real del plugin 1.5.0 y go/no-go por feature. |
| [plan.md](plan.md) | Plan por fases, alcance de 2.0.0, pruebas y release. |
| [roadmap-2.1.md](roadmap-2.1.md) | Roadmap 2.1+ aprobado el 2026-12-10. |
| [zc-2101-inventory.md](zc-2101-inventory.md) | Inventario del detector, la caché y sus consumidores. |
| [zc-2106-psi-spike.md](zc-2106-psi-spike.md) | Spike de Java/Kotlin PSI y decisión go/no-go. |
| [validation.md](validation.md) | Checklist de validación manual de las fases 1–3. |
| [release-2.0.0.md](release-2.0.0.md) | Preparación, comandos y checklist del release 2.0.0. |
| [release-2.1.0.md](release-2.1.0.md) | Release 2.1.0 (publicada el 2026-12-11): verificación, artefacto y comandos. |
| [../adr/0001-zencode-identity.md](../adr/0001-zencode-identity.md) | Nombre, ID, versiones e icono. |
| [../adr/0002-editor-feature-architecture.md](../adr/0002-editor-feature-architecture.md) | Contrato de features y settings. |
| [../adr/0003-psi-language-strategy.md](../adr/0003-psi-language-strategy.md) | PSI, lenguajes y compatibilidad. |
| [../adr/0004-semantic-scope-contract.md](../adr/0004-semantic-scope-contract.md) | Modelo semántico y proveedor textual. |
| [../adr/0005-java-psi-provider.md](../adr/0005-java-psi-provider.md) | Proveedor Java PSI opcional, selección y caché. |
| [../adr/0006-semantic-navigation.md](../adr/0006-semantic-navigation.md) | Navegación a método, clase y hermanos semánticos. |
| [zc-2109-cache-cancellation.md](zc-2109-cache-cancellation.md) | Caché, cancelación, benchmarks y estrés. |
| [../performance.md](../performance.md) | Línea base de rendimiento y presupuesto. |
| [../compatibility.md](../compatibility.md) | Matriz de compatibilidad y límites. |

## Estado

- **Fase 0:** completada (auditoría, ADR, plan).
- **Fases 1–3:** implementadas y verificadas técnicamente; validación manual pendiente.
- **Fase 4:** 2.0.0 publicada y en revisión de Marketplace; quedan validación manual y aceptación.
- **Release 2.1.0:** publicada el 2026-12-11 (tag `v2.1.0`; workflow `release` en éxito).
- **2.1.1:** preparada localmente (2026-12-21): rendimiento en archivos grandes; pendiente de commit y tag.
- **Siguiente:** [roadmap 2.1+](roadmap-2.1.md) aprobado; ZC-2101–2110 completados; después, 2.2.

## Reglas

- No cambiar el ID `com.access.IndentScope`, el almacenamiento, los IDs de acciones ni `sinceBuild=252`.
- No añadir dependencias duras de lenguaje.
- Las funciones nuevas son opt-in y desactivadas por defecto.
- No hacer push, tag ni publicación sin autorización explícita.
