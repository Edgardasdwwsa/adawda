# Hover Dropper (Fabric 1.21.11)

Con el inventario abierto, suelta el item en cuanto el cursor lo toca.

- K: activar/desactivar (empieza DESACTIVADO). Se puede cambiar en Controles > Inventario.
- L: cambia el modo. Item bajo el cursor (por defecto) o TODO el inventario al primer toque.

Compilar: `./gradlew build` (Windows: `gradlew.bat build`) (necesita Java 21).
El jar queda en build/libs/hover-dropper-1.0.0.jar (no uses el -sources).
Si alguna version no existe, actualiza gradle.properties con https://fabricmc.net/develop/

## Compilar en GitHub

1. Sube este proyecto a un repositorio de GitHub (rama `main`).
2. Ve a la pestaña **Actions**: cada push compila el mod automaticamente.
3. Entra a la ejecucion y descarga el jar en **Artifacts > hover-dropper**.
4. Para publicar un Release con el jar: `git tag v1.0.0 && git push origin v1.0.0`.
