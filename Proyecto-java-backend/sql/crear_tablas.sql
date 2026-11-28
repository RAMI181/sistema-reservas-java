-- Script para crear las 4 tablas del sistema de reservas en PostgreSQL
-- Se ejecuta en el editor SQL para inicializar la estructura de datos

-- Tabla de usuarios registrados en la plataforma (clientes o duenos de negocio)
CREATE TABLE usuarios (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    rol VARCHAR(20) NOT NULL -- Valores esperados: CLIENTE o NEGOCIO
);

-- Tabla de negocios vinculados a un usuario propietario
CREATE TABLE negocios (
    id SERIAL PRIMARY KEY,
    usuario_id INT NOT NULL REFERENCES usuarios(id),
    nombre VARCHAR(100) NOT NULL,
    categoria VARCHAR(50),
    direccion VARCHAR(150),
    descripcion VARCHAR(300)
);

-- Tabla de servicios ofrecidos por cada negocio
CREATE TABLE servicios (
    id SERIAL PRIMARY KEY,
    negocio_id INT NOT NULL REFERENCES negocios(id),
    nombre VARCHAR(100) NOT NULL,
    duracion_min INT NOT NULL,
    precio NUMERIC(10,2) NOT NULL
);

-- Tabla de citas o reservas solicitadas por un cliente sobre un servicio
CREATE TABLE reservas (
    id SERIAL PRIMARY KEY,
    cliente_id INT NOT NULL REFERENCES usuarios(id),
    servicio_id INT NOT NULL REFERENCES servicios(id),
    fecha DATE NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE' -- Valores esperados: PENDIENTE, CONFIRMADA o CANCELADA
);