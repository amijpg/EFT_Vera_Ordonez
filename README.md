# Proyecto ArteMuro - EFT DSY1102

Documento vivo: cada avance del proyecto se anota aquí para pasarlo al README.md del repositorio al final.

## Descripción

Aplicación de escritorio JavaFX para gestionar órdenes de decoración de ArteMuro (pintura y vinilo), con patrón MVC, DAO/Repository y persistencia en MySQL. Variantes: R2 (máximo 5 solicitudes por cliente) e I4 (contador y suma total siempre visibles).

## Equipo

- Eymi Ordoñez R. (GitHub: amijpg)
- Gerardo Vera (GitHub: geverar-collab)
## Tecnologías
Java 21 (Temurin), JavaFX, Maven, MySQL, JDBC, IntelliJ IDEA, Git/GitHub.

## Repositorio
https://github.com/amijpg/EFT_Vera_Ordonez (público)

## Flujo de trabajo con ramas

- `main`: versión estable, solo recibe cambios que compilan, mediante Pull Request.
- Cada integrante trabaja en su rama personal (`gerardo`, `eymi`) y la integra a `main` con Pull Request.
- Antes de empezar cada día: Pull de `main` y traer sus cambios a la rama personal.
- Commits pequeños y descriptivos, al menos 10 entre ambos, repartidos en el tiempo.
- `.gitignore`: target/, .idea/, *.iml, .DS_Store.

## Bitácora de avances

- 2026-11-28: repositorio creado y hecho público; compañero agregado como colaborador; clonado en IntelliJ; `.gitignore` configurado para Maven e IntelliJ (commit y push desde IntelliJ).
- 2026-12-01 (aprox.): Gerardo sube estructura Maven (pom.xml, src/main) y clase padre vacía mediante Pull Request #2 desde su rama `gerardo`, integrada a `main`.
- 2026-12-02: Fase 0 completa (repo, colaborador, inscripción AVA, Git configurado, .gitignore, prueba de commit/push/pull entre ambos). Eymi comienza su rama personal `eymi`.

## Cómo ejecutar (completar al final)

- Crear la base de datos con el script SQL.
- Configurar usuario y clave en la clase de conexión.
- Ejecutar la clase principal desde IntelliJ.
 