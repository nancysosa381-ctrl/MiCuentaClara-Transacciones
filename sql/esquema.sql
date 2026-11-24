-- Esquema de la base de datos del módulo de Transacciones (SQLite)
-- La aplicación ejecuta este mismo CREATE TABLE automáticamente al iniciar.
-- El monto se guarda en pesos colombianos enteros (COP no usa decimales en la práctica).

CREATE TABLE IF NOT EXISTS transacciones (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    tipo        TEXT    NOT NULL CHECK (tipo IN ('INGRESO', 'GASTO')),
    categoria   TEXT    NOT NULL,
    descripcion TEXT,
    monto       INTEGER NOT NULL CHECK (monto > 0),
    fecha       TEXT    NOT NULL  -- formato ISO: AAAA-MM-DD
);
