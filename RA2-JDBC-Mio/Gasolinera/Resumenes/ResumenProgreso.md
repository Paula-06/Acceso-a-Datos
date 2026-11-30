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

## Avance del estudio del enunciado (tablas ya explicadas)

- Se han explicado **10 de las 23 tablas** de `sql/01_esquema.sql`, en este orden:
  1. Bloque estaciones (`Resumenes/01_Estaciones.md`): `FICHA_FACTURACION`, `ESTACION`, `SURTIDOR`.
  2. Bloque personal (`Resumenes/02_Personal.md`): `EMPLEADO`, `FUNCION`, `ASIGNACION_FUNCION`, `FUNCION_CAJERO`, `FUNCION_EXPENDEDOR`, `FUNCION_RESPONSABLE_TIENDA`, `FUNCION_JEFE_ESTACION`.
- Se crearon ocho archivos de resumen: los dos primeros ya están rellenados y los otros seis siguen vacíos: `03_Clientes.md`, `04_Catalogo.md`, `05_Campanas.md`, `06_Ventas.md`, `07_Incidencias.md`, `08_Reglas_y_Pendientes.md`. No se ha tocado `Enunciado.md`.
- Decisiones aclaradas: **estación = gasolinera**; **surtidor = bomba/aparato donde se reposta**; la ficha es la **configuración de tickets**, no la ficha de un cliente; el tipo de combustible solo es `GASOLINA` o `DIESEL`; `numero_visible` puede repetirse entre estaciones pero no dentro de una, mientras que `codigo_equipo` es único en toda la empresa (5 estaciones × 4 surtidores = 20 filas).
- Personal: **supervisor ≠ jefe de estación ≠ responsable de incidencia**. `FUNCION` es solo el catálogo; `ASIGNACION_FUNCION` guarda quién, qué puesto y desde cuándo hasta cuándo (`fecha_fin = NULL` = sigue, y la fila no se borra); las tablas `FUNCION_*` solo añaden el dato concreto del puesto. `abierta` es una columna calculada (`1` si está abierta, `NULL` si está cerrada) y su `UNIQUE` permite solo una asignación abierta por empleado y función; por eso se usa `NULL` y no `0`.
- Importes: `limite_devoluciones` es el tope que un cajero puede **devolver**, no su sueldo ni lo que paga el cliente; `presupuesto_compras` es el tope para **comprar mercancía de la tienda**, no gasto personal ni presupuesto de toda la gasolinera; `nivel_autorizacion` solo permite 1, 2 o 3 y el esquema no define qué permite cada nivel.
- Reglas marcadas como pendientes para la fase JDBC: al menos un surtidor por estación, alta conjunta ficha + estación con transacción, auto-supervisión y ciclos, historial de supervisión, solapes de periodos cerrados, que cada detalle corresponda a su función correcta, fila de detalle obligatoria, control de devoluciones y gastos reales, y qué operaciones permite cada nivel de jefe.

## Siguiente paso al volver

- Seguir con `CLIENTE` y `TARJETA_FIDELIZACION` en `Resumenes/03_Clientes.md`, y después catálogo, campañas, ventas, incidencias y reglas generales.
- Estado de git: hubo el commit `13200b1 Realizacion de camios en sql y resumeens`; hay archivos de resumen nuevos y/o modificados sin commitear (confirmar con `git status`). No se han hecho commits nuevos desde entonces.

## Pendiente (parte ya revisada)
- **Qué hace cada clase Java**: las 34 clases de `src/dominio/**` y las del propio proyecto no se han analizado una a una. Falta estudio de responsabilidades, constructores y métodos.
- **Scripts SQL**: 23 tablas; **10 ya explicadas** (ver apartado anterior), las 13 restantes pendientes. Por decisión de hoy, los nombres de tabla MySQL están en MAYÚSCULAS con `_` en los 4 scripts y en la documentación; las columnas siguen en `snake_case` minúsculo. No hay MySQL instalado aquí: los scripts solo se revisan por inspección.
- **Fase 2**: implementar los métodos JDBC MySQL en un paquete nuevo (no en `ConexionBBDD`), siguiendo `README.md` y `docs/DISENO.md`.

## Estado de git al crear este archivo
- Árbol de trabajo limpio. Últimos commits: `0b25186 docs: cierra la documentación de context y añade Style.md`, `2341739 Context terminado`, `80a1134 Creado el primer Context pero con el nombre de Readme`.
- `Resumenes/Agents, Context y Style.txt` existe vacío (0 bytes) y ya está commiteado en `0b25186`. No borrarlo sin permiso.
- Actualización posterior: hubo el commit `13200b1 Realizacion de camios en sql y resumeens`; hay archivos de resumen nuevos y/o modificados sin commitear (confirmar con `git status`). No se han hecho commits nuevos desde entonces.
