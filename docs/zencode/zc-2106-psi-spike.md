# ZC-2106 — Spike Java/Kotlin PSI

**Estado:** completado (2026-12-10); Java implementado en ZC-2107 ([ADR 0005](../adr/0005-java-psi-provider.md)) y navegación semántica en ZC-2108 ([ADR 0006](../adr/0006-semantic-navigation.md)).<br>
**Decisión:** **GO para Java PSI**; Kotlin PSI tiene **GO técnico** tras la prueba runtime del 2026-12-11, con proveedor de producción pendiente.<br>
**Siguiente:** ZC-2109 — caché, cancelación, benchmarks y pruebas de estrés.
**Referencias:** [Roadmap 2.1+](roadmap-2.1.md) · [Inventario ZC-2101](zc-2101-inventory.md) ·
[ADR 0003](../adr/0003-psi-language-strategy.md) · [ADR 0004](../adr/0004-semantic-scope-contract.md)

## 1. Objetivo

Comprobar si las APIs públicas de Java y Kotlin PSI permiten construir un proveedor opcional de scopes sin añadir una
dependencia dura, sin bloquear el EDT y sin retener PSI de forma insegura.

## 2. Evidencia de APIs

### Java

- Plugin ID: `com.intellij.java`.
- Módulo declarado: `com.intellij.modules.java`.
- Clases verificadas en `plugins/java/lib/java-impl.jar`:
  - `com.intellij.psi.PsiMethod`
  - `com.intellij.psi.PsiClass`
  - `com.intellij.psi.JavaPsiFacade`
- Utilidades de plataforma:
  - `com.intellij.psi.util.PsiTreeUtil`
  - `com.intellij.psi.PsiDocumentManager`
  - `com.intellij.psi.util.PsiModificationTracker`

### Kotlin

- Plugin ID: `org.jetbrains.kotlin`.
- Clases verificadas en `plugins/Kotlin/lib/kotlinc.kotlin-compiler-common.jar`:
  - `org.jetbrains.kotlin.psi.KtFile`
  - `org.jetbrains.kotlin.psi.KtNamedFunction`
  - `org.jetbrains.kotlin.psi.KtClass`

### Prueba de compilación

Se compiló un probe Java contra los jars del IDE 2025.3, incluyendo Java PSI, Kotlin PSI, `ReadAction`,
`PsiDocumentManager` y `PsiModificationTracker`:

```bash
IC=.../ideaIC-2025.3
javac -proc:none -d /tmp/psi-probe \
  -cp "$IC/lib/*:$IC/plugins/java/lib/*:$IC/plugins/Kotlin/lib/*" \
  /tmp/PsiSpikeProbe.java
```

Resultado: compilación correcta. El probe encontró `PsiMethod`, `PsiClass`, `JavaPsiFacade`, `KtFile`,
`KtNamedFunction`, `KtClass`, `ReadAction` y `PsiModificationTracker`.

## 3. Prueba runtime de Java PSI

Se añadió temporalmente `bundledPlugin("com.intellij.java")` y un test de plataforma que:

1. Abrió un `Example.java`.
2. Obtuvo el `PsiFile` con `PsiDocumentManager`.
3. Encontró `PsiClass` y `PsiMethod` con `PsiTreeUtil` dentro de `ReadAction`.
4. Comprobó `JavaPsiFacade`.
5. Editó el documento y verificó que `PsiModificationTracker.modificationCount` cambia.

Resultado: **test correcto**. El test y la dependencia temporal se eliminaron; no forman parte del commit.

Limitación observada: en un fixture de plataforma sin JDK configurado, `JavaPsiFacade.findClass("java.lang.String")`
no resuelve; no es un fallo de la API, sino del classpath del fixture. En producción se usará el scope real del
proyecto.

## 4. Dependencias opcionales

El proveedor debe cargarse solo cuando el plugin de lenguaje esté presente. Ejemplo de descriptor:

```xml
<depends optional="true" config-file="zencode-java.xml">com.intellij.modules.java</depends>
<depends optional="true" config-file="zencode-kotlin.xml">org.jetbrains.kotlin</depends>
```

- `zencode-java.xml` y `zencode-kotlin.xml` registrarán el proveedor correspondiente.
- El `plugin.xml` principal no importa clases de Java/Kotlin PSI.
- El artefacto debe seguir cargando sin esos plugins y caer al proveedor textual.
- Para compilar el proveedor hace falta una dependencia de compilación (`bundledPlugin` o módulo separado), pero no
  una dependencia dura en `plugin.xml`.

Pendiente de ZC-2107: confirmar el ID/módulo exacto con el verifier y con un IDE sin Java/Kotlin.

## 5. Read actions, indexación e invalidación

- Todo acceso a PSI debe ir dentro de `ReadAction` o `ReadAction.compute`.
- No ejecutar PSI por cada tecla ni en el EDT; usar el mismo patrón de alarm/caché que las features actuales.
- Respetar indexación y `DumbService`; si el índice no está listo, fallback textual o resultado vacío.
- Invalidar por `PsiModificationTracker` además de `Document.modificationStamp`, lenguaje y proveedor.
- No conservar `PsiElement`/`PsiFile` indefinidamente; usar `SmartPsiElementPointer` o re-resolver por archivo y offset.
- Descartar resultados si el documento/PSI cambió antes de aplicarlos.
- No retener PSI en una caché global sin límite.

## 6. Compatibilidad

- El plugin actual solo depende de `com.intellij.modules.platform` y pasa la matriz 5/5.
- Java y Kotlin PSI están presentes en IntelliJ IDEA, pero no en todos los IDE o configuraciones.
- El proveedor debe ser opcional; la ausencia de Java/Kotlin no puede impedir la guía, el highlight ni la navegación
  textual.
- ZC-2107 debe ejecutar el verifier con y sin los plugins de lenguaje, además de la matriz 5/5.

## 7. Decisión go/no-go

| Proveedor | Decisión | Condición |
| --- | --- | --- |
| Java PSI | **GO** | Verifier con/sin Java, sin retención de PSI, read actions y caché invalidada por PSI. |
| Kotlin PSI | **GO técnico** | Runtime verificado el 2026-12-11; el proveedor de producción queda pendiente. |
| Motor semántico | **GO** | Mantener textual como fallback y no bloquear 2.1.0. |

## 8. Recomendación para ZC-2107

1. Implementar el proveedor Java detrás de un descriptor opcional.
2. Añadir la dependencia de compilación y un test runtime con Java presente.
3. Probar el mismo artefacto sin Java (IDE o configuración sin el plugin) y confirmar el fallback textual.
4. Extender la caché con proveedor, lenguaje y `PsiModificationTracker`.
5. No retener `PsiElement`; resolver por archivo/offset en cada consulta.
6. Medir análisis y navegación; no añadir PSI por tecla.
7. Crear el ADR 0005 con proveedor, caché, concurrencia y límites.
8. Dejar Kotlin para 2.1.x, después de su prueba runtime.

## 9. Riesgos residuales

- Diferencias de API entre 2025.2 y versiones nuevas.
- IDs de plugin/módulo y carga opcional en IDE sin Java/Kotlin.
- Indexación, dumb mode y cancelación.
- Retención de PSI o fugas de memoria.
- Resolución de tipos en fixtures sin JDK.
- Coste de mantenimiento de dos proveedores.

## 10. Prueba runtime de Kotlin PSI (2026-12-11)

Se añadió una prueba de plataforma con `bundledPlugin("org.jetbrains.kotlin")` que abre
`Example.kt` y comprueba, bajo read action:

- `PsiDocumentManager` resuelve un `KtFile`;
- `KtFile.declarations` expone la `KtClass` `Example`;
- `KtNamedFunction` `run` y `KtIfExpression` son localizables con `PsiTreeUtil`;
- la función expone `bodyBlockExpression` y el `if` expone su condición;
- `PsiModificationTracker.modificationCount` cambia tras editar y commitear el documento.

Resultado: **test correcto**. Kotlin PSI es viable en runtime para sintaxis y jerarquía.
No se añadió un proveedor Kotlin de producción: ZC-2108 mantiene Java PSI y el textual
para Kotlin. La prueba queda como evidencia y regresión en `KotlinPsiSpikeTest`.

## 11. Evidencia reproducible

- Compilación del probe: correcta con los jars de IC 2025.3.
- Test runtime temporal de Java PSI: correcto; eliminado del árbol.
- `./gradlew verifyPlugin -PverifyAndroidStudio`: 5/5 compatible con el plugin actual.
- Suite normal: 257 tests verdes, incluido el spike runtime de Kotlin PSI.
