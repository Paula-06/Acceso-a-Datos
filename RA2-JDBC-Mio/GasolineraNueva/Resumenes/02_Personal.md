# 02 — Personal

Tablas: `EMPLEADO`, `FUNCION`, `ASIGNACION_FUNCION`, `FUNCION_CAJERO`,
`FUNCION_EXPENDEDOR`, `FUNCION_RESPONSABLE_TIENDA`, `FUNCION_JEFE_ESTACION`
(`sql/01_esquema.sql`, líneas 64-137; datos en `sql/03_datos.sql`, líneas 29-72).

**Idea clave:** `EMPLEADO` dice quién trabaja y en qué estación. `FUNCION` es el
catálogo de puestos que existen. `ASIGNACION_FUNCION` guarda el historial de
quién tuvo cada puesto y cuándo. Las cuatro tablas `FUNCION_*` guardan solo el
dato extra de cada puesto. Ni supervisor, ni jefe, ni responsable de incidencia
son la misma cosa. No hay clientes ni ventas en este bloque.

## EMPLEADO

**Para qué sirve:** identificar al trabajador, su antigüedad, su estación actual
y quién lo supervisa ahora. No guarda sus funciones.

Columnas clave:
- `id`: PK técnica autoincremental.
- `numero_interno` VARCHAR(20) `NOT NULL UNIQUE`: código de negocio (p. ej.
  `EMP-001`).
- `documento_identidad` VARCHAR(30) `NOT NULL UNIQUE`: DNI/NIF.
- `nombre` VARCHAR(100) `NOT NULL`.
- `telefono` VARCHAR(20) `NULL` y `email` VARCHAR(150) `NULL`, con
  `chk_empleado_contacto CHECK (telefono IS NOT NULL OR email IS NOT NULL)`:
  puede faltar uno, pero no los dos.
- `fecha_incorporacion` DATE `NOT NULL`: antigüedad; no cambia al mudarse de
  estación.
- `estacion_id` INT `NOT NULL` + `fk_empleado_estacion` a `ESTACION(id)` con
  `ON DELETE RESTRICT ON UPDATE CASCADE`: una sola estación, existente.
- `supervisor_id` INT `NULL` + `fk_empleado_supervisor` a la propia tabla
  `EMPLEADO(id)` con `ON DELETE SET NULL ON UPDATE CASCADE`: 0 o 1 supervisor.
  Si se borra el supervisor, a sus empleados se les queda `NULL`, no se borran.

**Matiz importante:** supervisor no es lo mismo que jefe de estación. El
supervisor es la relación actual de mando; “jefe” es una función con nivel de
autorización que veremos más abajo. Tampoco se guarda historial de supervisión.

**Por qué `VENTA` llevaremos después su propio `estacion_id`:** el empleado tiene
la estación **actual**. Si se cambiara de gasolinera, las ventas antiguas no
deben cambiar de estación; se conserva lo que ocurrió.

## FUNCION

**Para qué sirve:** catálogo de los puestos que existen. No dice quién los tiene.

Columnas clave:
- `id`: PK técnica autoincremental.
- `codigo` VARCHAR(30) `NOT NULL UNIQUE`.
- `descripcion` VARCHAR(100) `NOT NULL`.

Filas de ejemplo: `CAJERO`, `EXPENDEDOR`, `RESPONSABLE_TIENDA`,
`JEFE_ESTACION`. Las asignaciones apuntan a este `id`; por eso no se pueden
inventar funciones nuevas desde una asignación.

## ASIGNACION_FUNCION

**Para qué sirve:** historial de funciones de cada empleado: qué puesto tuvo,
desde cuándo, hasta cuándo y con qué condiciones. Para retirar una función se
rellena `fecha_fin`; **la fila no se borra**, para conservar el historial.

Columnas clave:
- `id`: PK técnica autoincremental.
- `empleado_id` INT `NOT NULL` + FK a `EMPLEADO(id)` con `ON DELETE RESTRICT
  ON UPDATE CASCADE`.
- `funcion_id` INT `NOT NULL` + FK a `FUNCION(id)` con `ON DELETE RESTRICT
  ON UPDATE CASCADE`.
- `fecha_inicio` DATE `NOT NULL`.
- `fecha_fin` DATE `NULL`: `NULL` = sigue abierta.
- `condiciones` VARCHAR(200) `NULL`: texto libre, p. ej. `Nivel máximo` o
  `Caja de refuerzo`.
- `abierta` INT `GENERATED ALWAYS AS (CASE WHEN fecha_fin IS NULL THEN 1 ELSE
  NULL END) STORED`: columna calculada por MySQL.
- `chk_asignacion_fechas CHECK (fecha_fin IS NULL OR fecha_fin >= fecha_inicio)`:
  el fin no puede ser anterior al inicio.
- `uq_asignacion_abierta UNIQUE (empleado_id, funcion_id, abierta)`.

**El truco de `abierta`:** vale `1` si el periodo está abierto y `NULL` si está
cerrado. El `UNIQUE` permite solo **una asignación abierta** por empleado y
función. Se usa `NULL` y no `0` porque MySQL no considera iguales dos `NULL` en
un `UNIQUE`: así pueden existir muchos periodos cerrados de la misma función sin
conflicto. Funciones **distintas** sí pueden estar abiertas a la vez.

## FUNCION_CAJERO

**Para qué sirve:** detalle exclusivo de una asignación de cajero. No es sueldo
ni lo que paga el cliente: es el **tope que ese cajero puede devolver**.

Columnas clave:
- `asignacion_id` INT `NOT NULL UNIQUE` + FK a `ASIGNACION_FUNCION(id)` con
  `ON DELETE CASCADE ON UPDATE CASCADE`: una asignación tiene como mucho un
  detalle de cajero; si se borra la asignación, el detalle se borra con ella.
- `limite_devoluciones` DECIMAL(10,2) `NOT NULL` + `chk_cajero_limite CHECK
  (> 0)`.

Ejemplo: asignación `2` (Lucía, `CAJERO` desde `2020-05-01`) tiene
`limite_devoluciones = 500.00`.

## FUNCION_EXPENDEDOR

**Para qué sirve:** detalle exclusivo de una asignación de expendedor —quien
reposta/expende combustible—: su acreditación y su caducidad. **No guarda qué
surtidor atiende**: eso no está en el esquema.

Columnas clave:
- `asignacion_id` INT `NOT NULL UNIQUE` + FK a `ASIGNACION_FUNCION(id)` con
  `ON DELETE CASCADE ON UPDATE CASCADE`.
- `numero_acreditacion` VARCHAR(30) `NOT NULL UNIQUE`: único en toda la empresa.
- `caducidad` DATE `NOT NULL`: fecha en que deja de ser válida.

Ejemplos: `ACR-77`, caducidad `2027-12-31`, en periodo abierto; y `ACR-55`,
caducidad `2019-05-31`, en un periodo cerrado en esa misma fecha. Que la
caducidad ya haya pasado es correcto si el periodo también está cerrado: se
guarda lo que ocurrió.

## FUNCION_RESPONSABLE_TIENDA

**Para qué sirve:** detalle exclusivo de una asignación de responsable de
tienda: su **presupuesto de compras**. No es su sueldo, no es gasto personal y
no es el presupuesto de toda la gasolinera: es el dinero que puede destinar a
comprar mercancía para la tienda de su estación.

Columnas clave:
- `asignacion_id` INT `NOT NULL UNIQUE` + FK a `ASIGNACION_FUNCION(id)` con
  `ON DELETE CASCADE ON UPDATE CASCADE`.
- `presupuesto_compras` DECIMAL(10,2) `NOT NULL` +
  `chk_responsable_presupuesto CHECK (> 0)`.

Ejemplo: Sara tiene dos periodos como responsable de tienda; el cerrado guarda
`2000.00` y el abierto `3000.00`. Cada periodo conserva su propio presupuesto;
el antiguo no se sobrescribe.

## FUNCION_JEFE_ESTACION

**Para qué sirve:** detalle exclusivo de una asignación de jefe de estación: su
nivel de autorización.

Columnas clave:
- `asignacion_id` INT `NOT NULL UNIQUE` + FK a `ASIGNACION_FUNCION(id)` con
  `ON DELETE CASCADE ON UPDATE CASCADE`.
- `nivel_autorizacion` TINYINT `NOT NULL` + `chk_jefe_nivel CHECK (BETWEEN 1
  AND 3)`.

En los datos, Lucía tiene nivel `3` (`Nivel máximo`) y Javier nivel `2`. El
esquema solo guarda el número: no define qué operaciones permite cada nivel.

**No confundir:** supervisor (`EMPLEADO.supervisor_id`), jefe de estación (esta
función) y responsable de incidencia (`INCIDENCIA`, que veremos) son tres
figuras distintas.

## Cómo se encadenan

Las foreign key están siempre en el que depende:

```
FUNCION_CAJERO ──────────────┐
FUNCION_EXPENDEDOR ──────────┤
FUNCION_RESPONSABLE_TIENDA ──┼──> ASIGNACION_FUNCION ──> EMPLEADO
FUNCION_JEFE_ESTACION ───────┘                      └──> FUNCION
```

`EMPLEADO` ← `ASIGNACION_FUNCION` → `FUNCION`, y las cuatro tablas de detalle
apuntan a la asignación. Una asignación puede no tener detalle; si lo tiene, es
como máximo uno de cada tipo.

## Reglas garantizadas por la BD

- Al menos un medio de contacto del empleado (`chk_empleado_contacto`).
- Códigos de negocio únicos: `numero_interno`, `documento_identidad`,
  `FUNCION.codigo` y `numero_acreditacion`.
- Todo empleado pertenece a una estación existente; no se borra una estación
  con empleados (`RESTRICT`).
- Todo supervisor existe o es `NULL`; al borrarlo, sus empleados quedan sin
  supervisor (`SET NULL`).
- Toda asignación apunta a un empleado y a una función existentes; no se borran
  empleados ni funciones con asignaciones (`RESTRICT`).
- `fecha_fin` no puede ser anterior a `fecha_inicio`.
- Solo una asignación abierta por empleado y función (`uq_asignacion_abierta`).
- Funciones simultáneas distintas sí se permiten.
- Límite de cajero y presupuesto de responsable mayores que 0; nivel de jefe
  entre 1 y 3.
- Los detalles se borran con su asignación (`CASCADE`).

## Reglas pendientes (no las garantiza la BD)

- **Auto-supervisión y ciclos** (`A -> A`, `A -> B -> A`): no hay `CHECK` en BD;
  hoy los rechaza Java. Una sentencia SQL directa podría introducirlos.
- **Historial de supervisión**: solo se guarda la actual.
- **Solapes de periodos cerrados**: el `UNIQUE` parcial solo cubre el abierto;
  un periodo cerrado podría solaparse con uno nuevo de la misma función.
- **Correspondencia del detalle**: ningún `CHECK` impide que
  `FUNCION_CAJERO` apunte a una asignación de jefe, por ejemplo.
- **Fila de detalle obligatoria**: la BD no obliga a que toda asignación de
  cajero/expendedor/responsable/jefe tenga su fila `FUNCION_*`.
- **Gastos reales**: no se comprueba que las compras superen el presupuesto ni
  que una devolución supere el límite del cajero.
- **Niveles de autorización**: no se define qué permite el nivel 1, 2 o 3; eso
  se trasladará a la lógica Java / fase JDBC.

## Ejemplo mínimo

| `EMPLEADO` | `FUNCION` | `ASIGNACION_FUNCION` | Detalle |
|---|---|---|---|
| Lucía `EMP-001`, estación 1, sin supervisor | `CAJERO` | desde `2020-05-01`, abierta | `FUNCION_CAJERO`: límite `500.00` |
| Sara `EMP-003`, estación 1, supervisada por Lucía | `RESPONSABLE_TIENDA` | `2021-01-01` a `2022-01-01`, cerrada | presupuesto `2000.00` |
| Sara `EMP-003` | `RESPONSABLE_TIENDA` | desde `2025-02-01`, abierta | presupuesto `3000.00` |
| Javier `EMP-006`, estación 4, supervisado por Marcos | `JEFE_ESTACION` | desde `2021-01-01`, abierta | `FUNCION_JEFE_ESTACION`: nivel `2` |

Diego `EMP-002` no tiene filas en `ASIGNACION_FUNCION`: un empleado puede no
tener ninguna función. Para saber quién es un jefe hay que seguir el hilo
`detalle -> asignacion -> empleado`; esta tabla solo aporta el nivel.
