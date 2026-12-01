# 01 — Estaciones

Tablas: `FICHA_FACTURACION`, `ESTACION`, `SURTIDOR`
(`sql/01_esquema.sql`, líneas 30-62).

**Idea clave:** una **estación es una gasolinera** de la empresa, que tiene varias.
La ficha es la configuración de emisión de tickets de esa gasolinera y el
surtidor es cada bomba donde se reposta. Ninguna de las tres guarda clientes ni
ventas.

## FICHA_FACTURACION

**Para qué sirve:** configurar cómo se emiten los tickets de una estación. No es
la ficha de un cliente ni los datos fiscales de la empresa (esos pueden ser
comunes a varias estaciones).

Columnas clave:
- `id`: PK técnica autoincremental.
- `codigo_configuracion` VARCHAR(20) `NOT NULL UNIQUE`: código que usa soporte
  para localizar la ficha.
- `serie_tickets` VARCHAR(10) `NOT NULL`: serie del ticket.
- `siguiente_numero` INT `NOT NULL DEFAULT 1`, con
  `chk_ficha_siguiente CHECK (siguiente_numero > 0)`.
- `texto_pie` VARCHAR(200) `NULL`: pie del justificante, opcional.

**Relación:** no tiene ninguna `FOREIGN KEY`. Al revés: `ESTACION.ficha_id`
apunta aquí. Por eso en el `DROP` se borra la última: mientras haya una
estación que la use, MySQL no permite borrar la ficha.

## ESTACION

**Para qué sirve:** identificar cada gasolinera y decir dónde está.

Columnas clave:
- `id`: PK técnica autoincremental.
- `codigo_interno` VARCHAR(20) `NOT NULL UNIQUE`: código de negocio, único en
  toda la empresa (p. ej. `EST-01`). No es la PK.
- `nombre` VARCHAR(100) `NOT NULL`: nombre comercial.
- `direccion` VARCHAR(200) `NULL` y `telefono` VARCHAR(20) `NULL`: el diseño
  los dejó opcionales.
- `fecha_apertura` DATE `NOT NULL`.
- `ficha_id` INT `NOT NULL UNIQUE` + `fk_estacion_ficha` a
  `FICHA_FACTURACION(id)` con `ON DELETE RESTRICT ON UPDATE CASCADE`.

**Por qué es una relación 1:1 exacta:** `NOT NULL` obliga a que toda estación
tenga ficha; `UNIQUE` impide que una ficha la compartan dos estaciones; la FK
exige que el `ficha_id` exista.

**Alta conjunta:** primero se inserta la ficha, después la estación con ese
`ficha_id`, y al final `COMMIT`. Si falla un paso, `ROLLBACK` y no queda ni
ficha suelta ni estación incompleta. `ENGINE=InnoDB` es lo que permite esa
transacción.

## SURTIDOR

**Para qué sirve:** registrar cada bomba o surtidor de una estación. No guarda
repostajes, depósitos ni mangueras sueltas: eso queda fuera del encargo.

Columnas clave:
- `id`: PK técnica autoincremental.
- `codigo_equipo` VARCHAR(20) `NOT NULL UNIQUE`: identifica el aparato en toda
  la empresa; nunca se repite entre gasolineras.
- `numero_visible` INT `NOT NULL` + `chk_surtidor_numero CHECK (> 0)`: el
  número que ve el cliente. Sí puede repetirse en estaciones distintas.
- `tipo_combustible` ENUM(`GASOLINA`, `DIESEL`) `NOT NULL`. **No hay eléctrico**
  en este diseño.
- `estado` ENUM(`OPERATIVO`, `AVERIADO`, `MANTENIMIENTO`) `NOT NULL DEFAULT
  'OPERATIVO'`: estar averiado no hace que deje de pertenecer a su estación.
- `estacion_id` INT `NOT NULL` + `fk_surtidor_estacion` a `ESTACION(id)` con
  `ON DELETE RESTRICT ON UPDATE CASCADE`.
- `uq_surtidor_numero_por_estacion UNIQUE (estacion_id, numero_visible)`: el
  número visible no se repite dentro de una estación, pero sí entre ellas.

## Cómo se encadenan

`FICHA_FACTURACION` ← `ESTACION` ← `SURTIDOR`

La FK está siempre en el que depende: `ESTACION.ficha_id` y
`SURTIDOR.estacion_id`. Una ficha tiene una estación; una estación tiene
varios surtidores.

## Reglas garantizadas por la BD

- Toda estación tiene ficha (`ficha_id NOT NULL`).
- Una ficha no se comparte (`ficha_id UNIQUE`).
- Todo surtidor pertenece a una estación existente (`NOT NULL` + FK).
- No se puede borrar una ficha en uso ni una estación con surtidores
  (`ON DELETE RESTRICT`).
- Código de equipo único en la empresa (`codigo_equipo UNIQUE`).
- Número visible único dentro de la estación (`UNIQUE (estacion_id,
  numero_visible)`) y mayor que cero (`CHECK`).
- Tipo de combustible limitado a dos valores (`ENUM`).

## Reglas pendientes (no las garantiza la BD)

- **"Toda estación tiene al menos un surtidor"**: la FK evita surtidores
  huérfanos, pero no obliga a que exista ninguno. Hoy lo controla Java
  (`Estacion.anyadirSurtidor` / `retirarSurtidor`); en la fase JDBC se prevé
  trigger o control transaccional.
- **Alta conjunta ficha + estación**: la hace la aplicación con una
  transacción; la BD sola no impide insertar la ficha y no llegar a insertar
  la estación.
- **Baja del último surtidor**: pendiente de reforzar en BD.

## Ejemplo mínimo

| `ESTACION` | `FICHA_FACTURACION` | `SURTIDOR` |
|---|---|---|
| EST-01 Norte | codigo `CFG-01`, serie `A`, siguiente `1`, pie opcional | EQUIP-001, visible `1`, GASOLINA, OPERATIVO |
| EST-02 Sur | codigo `CFG-02`, serie `B`, siguiente `1`, pie opcional | EQUIP-002, visible `1`, DIESEL, AVERIADO |

El visible `1` se repite en las dos estaciones y no es un error: lo que
distingue a cada bomba es `codigo_equipo` y `estacion_id`. Si 5 estaciones
tuvieran 4 surtidores cada una habría **20 filas** en `SURTIDOR`, no 25.
