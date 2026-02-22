CREATE DATABASE IF NOT EXISTS sistemapetshop;
USE sistemapetshop;

-- ========================================
-- TABLA: categorias
-- ========================================
CREATE TABLE categorias (
    id INT(11) NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255) DEFAULT NULL,
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- ========================================
-- TABLA: clientes
-- ========================================
CREATE TABLE clientes (
    id INT(11) NOT NULL AUTO_INCREMENT,
    dni VARCHAR(20) DEFAULT NULL,
    nombre VARCHAR(150) NOT NULL,
    telefono VARCHAR(50) DEFAULT NULL,
    correo VARCHAR(150) DEFAULT NULL,
    direccion VARCHAR(255) DEFAULT NULL,
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY dni_unique (dni)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- ========================================
-- TABLA: productos
-- ========================================
CREATE TABLE productos (
    id INT(11) NOT NULL AUTO_INCREMENT,
    categoria_id INT(11) NOT NULL,
    codigo VARCHAR(50) NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    descripcion VARCHAR(255) DEFAULT NULL,
    precio DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    stock INT(11) NOT NULL DEFAULT 0,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY codigo_unique (codigo),
    KEY fk_categoria (categoria_id),
    CONSTRAINT fk_categoria FOREIGN KEY (categoria_id) REFERENCES categorias(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- ========================================
-- TABLA: usuarios
-- ========================================
CREATE TABLE usuarios (
    id INT(11) NOT NULL AUTO_INCREMENT,
    usuario VARCHAR(100) NOT NULL,
    nombre_mostrar VARCHAR(150) DEFAULT NULL,
    password_hash VARCHAR(255) DEFAULT NULL,
    rol VARCHAR(50) DEFAULT 'cajero',
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY usuario_unique (usuario)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- ========================================
-- TABLA: ventas
-- ========================================
CREATE TABLE ventas (
    id INT(11) NOT NULL AUTO_INCREMENT,
    cliente_id INT(11) DEFAULT NULL,
    usuario VARCHAR(100) NOT NULL,
    fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    subtotal DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    impuesto DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    total DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    metodo_pago VARCHAR(50) NOT NULL,
    numero_factura VARCHAR(100) DEFAULT NULL,
    PRIMARY KEY (id),
    KEY fk_cliente (cliente_id),
    CONSTRAINT fk_cliente FOREIGN KEY (cliente_id) REFERENCES clientes(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- ========================================
-- TABLA: detalle_venta
-- ========================================
CREATE TABLE detalle_venta (
    id INT(11) NOT NULL AUTO_INCREMENT,
    venta_id INT(11) NOT NULL,
    producto_id INT(11) NOT NULL,
    cantidad INT(11) NOT NULL DEFAULT 1,
    precio_unitario DECIMAL(10,2) NOT NULL,
    total_linea DECIMAL(12,2) NOT NULL,
    PRIMARY KEY (id),
    KEY fk_venta (venta_id),
    KEY fk_producto (producto_id),
    CONSTRAINT fk_venta FOREIGN KEY (venta_id) REFERENCES ventas(id) ON DELETE CASCADE,
    CONSTRAINT fk_producto FOREIGN KEY (producto_id) REFERENCES productos(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- ========================================
-- DATOS DE PRUEBA
-- ========================================

-- Insertar categorías
INSERT INTO categorias (nombre, descripcion) VALUES
('Alimentos', 'Alimentos para perros y gatos'),
('Accesorios', 'Correas, collares, platos'),
('Medicinas', 'Vitaminas y medicamentos'),
('Juguetes', 'Juguetes para mascotas');

-- Insertar usuario por defecto
INSERT INTO usuarios (usuario, nombre_mostrar, password_hash, rol) VALUES
('admin', 'Administrador', 'admin123', 'admin'),
('cajero', 'Cajero General', 'cajero123', 'cajero');

-- Insertar cliente de ejemplo
INSERT INTO clientes (dni, nombre, telefono, correo, direccion) VALUES
('12345678', 'Cliente General', '987654321', 'cliente@mail.com', 'Av. Principal 123');

-- Insertar productos de ejemplo
INSERT INTO productos (categoria_id, codigo, nombre, descripcion, precio, stock) VALUES
(1, 'ALM001', 'Dog Chow 15kg', 'Alimento para perros adultos', 89.90, 50),
(1, 'ALM002', 'Whiskas 3kg', 'Alimento para gatos', 35.50, 40),
(2, 'ACC001', 'Correa Premium', 'Correa retráctil 5m', 25.00, 30),
(2, 'ACC002', 'Collar Anti-Pulgas', 'Collar antipulgas 8 meses', 18.00, 60),
(3, 'MED001', 'Vitaminas Cachorro', 'Suplemento vitamínico', 45.00, 20),
(4, 'JUG001', 'Pelota Interactiva', 'Pelota con sonido', 12.50, 100);