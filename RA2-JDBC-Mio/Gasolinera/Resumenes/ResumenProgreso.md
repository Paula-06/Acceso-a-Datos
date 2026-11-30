# Resumen de progreso — Gasolinera (para otra IA)

## Estado general
- Práctica de Acceso a Datos (2.º DAM), proyecto `RA2-JDBC-Mio/Gasolinera`.
- Fase 1 **entregada**: diseño relacional (23 tablas), scripts SQL, modelo de dominio Java (34 clases) y demo en memoria.
- Fase 2 (métodos JDBC MySQL) **pendiente**: hoy no hay DAOs MySQL ni llamadas SQL desde Java.
- CSV/JSON de la práctica anterior siguen funcionando; sus datos no se tocan.

## Reglas de trabajo vigentes
- Solo lectura por defecto. Solo se pueden modificar archivos si el mensaje del usuario contiene exactamente `jefecito dice que`.
- No ejecutar `git commit`, `push`, `branch`, `merge` ni `reset`. Dar siempre los comandos para que el usuario los pegue.
- Responder en español, simple y breve. Preguntar si algo no está claro; no asumir.
- No inventar datos en resúmenes; marcar las interpretaciones como `(a confirmar)`.
- Compilar / demo solo cuando se toquen archivos `.java`; si no, no compilar.
- `Style.md` va con S mayúscula. `src/dominio/**` no es código del usuario: no se revisa con las reglas de estilo.

## Ya revisado y bien hecho (documentación .md)
- `README.md` (raíz del proyecto): contexto, tabla de 34 clases, ejemplo surtidor Java↔MySQL, las 2 clases de `ConexionBBDD` y referencias a los `CONTEXT.md`.
- `AGENTS.md`: leído y respetado (modo solo lectura, no ejecutar nada que altere el repo, etc.).
- `src/ConexionBBDD/CONTEXT.md`: creado y completado. Documenta `CreacionBD.java` y `PrimeraConexion.java` (JDBC SQLite `jdbc:sqlite:`). Reglas clave: no ejecutar `CreacionBD` (escribe `gasolinera.sqlite`); no mezclar las tablas SQLite `Cliente`/`Pago` con las MySQL `CLIENTE`/`PAGO`.
- `Style.md`: creado y formateado: nombres en español, primera letra mayúscula y resto minúscula para clases, tablas MySQL en MAYÚSCULAS con `_`, columnas `snake_case`, comentarios breves.
- Arreglo puntual: se quitó un `º` sobrante en `src/ConexionBBDD/CreacionBD.java:19`; compilación y demo correctas (6 rechazos esperados).

## Pendiente (todavía NO revisado)
- **Qué hace cada clase Java**: las 34 clases de `src/dominio/**` y las del propio proyecto no se han analizado una a una. Falta estudio de responsabilidades, constructores y métodos.
- **Scripts SQL**: 23 tablas. Por decisión de hoy, los nombres de tabla MySQL están en MAYÚSCULAS con `_` en los 4 scripts y en la documentación; las columnas siguen en `snake_case` minúsculo. No hay MySQL instalado aquí: los scripts solo se revisan por inspección.
- **Fase 2**: implementar los métodos JDBC MySQL en un paquete nuevo (no en `ConexionBBDD`), siguiendo `README.md` y `docs/DISENO.md`.

## Estado de git al crear este archivo
- Árbol de trabajo limpio. Últimos commits: `0b25186 docs: cierra la documentación de context y añade Style.md`, `2341739 Context terminado`, `80a1134 Creado el primer Context pero con el nombre de Readme`.
- `Resumenes/Agents, Context y Style.txt` existe vacío (0 bytes) y ya está commiteado en `0b25186`. No borrarlo sin permiso.
