# Instrucciones para agentes

## Preparación de versiones

Cuando el usuario pida preparar una versión (por ejemplo, «prepara la versión»):

1. Revisa el árbol de trabajo y añade los cambios previstos con `git add`.
   Comprueba antes que no se incluyan secretos, `build/`, `certificate/` ni archivos locales.
2. Crea el commit con el mensaje de release acordado.
3. No ejecutes `git push`, no crees tags y no publiques nada.
4. Entrega al usuario los comandos exactos que debe ejecutar:
   `git push origin main` y, cuando corresponda publicar, la creación del tag
   seguida de `git push origin v<version>`.

El agente puede crear el commit; todo lo que llegue al remoto o a Marketplace
lo ejecuta el usuario.
