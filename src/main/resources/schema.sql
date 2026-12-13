-- Esquema de la base de datos del Tracker de Candidaturas (v3.0)
-- Base de datos: MySQL

CREATE TABLE IF NOT EXISTS empresa (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    sector VARCHAR(255),
    web VARCHAR(255),
    fechaRegistro DATE
);

CREATE TABLE IF NOT EXISTS oferta (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    id_empresa INT NOT NULL,
    titulo VARCHAR(255) NOT NULL,
    descripcion TEXT,
    estado VARCHAR(20) NOT NULL,
    fechaPostulacion DATE,
    enlace VARCHAR(500),
    salario DOUBLE,
    FOREIGN KEY (id_empresa) REFERENCES empresa(id)
);

CREATE TABLE IF NOT EXISTS entrevista (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    id_oferta INT NOT NULL,
    fecha DATE,
    tipo VARCHAR(255),
    notas TEXT,
    resultado VARCHAR(255) DEFAULT 'pendiente',
    FOREIGN KEY (id_oferta) REFERENCES oferta(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS nota (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    id_oferta INT NOT NULL,
    contenido TEXT NOT NULL,
    fecha DATE NOT NULL,
    FOREIGN KEY (id_oferta) REFERENCES oferta(id)
);
