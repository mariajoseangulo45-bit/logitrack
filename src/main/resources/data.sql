USE logitrack;

INSERT INTO bodegas (nombre, ubicacion, capacidad, encargado) VALUES
('Bodega Norte', 'Bogotá - Zona Industrial', 1000, 'Carlos Pérez'),
('Bodega Sur', 'Medellín - Guayabal', 800, 'Ana Gómez'),
('Bodega Centro', 'Cali - Yumbo', 600, 'Luis Torres');

INSERT INTO productos (nombre, categoria, stock, precio) VALUES
('Caja Cartón Grande', 'Empaques', 150, 2500.00),
('Cinta Adhesiva', 'Empaques', 8, 1800.00),
('Guantes Industriales', 'Seguridad', 45, 12000.00),
('Casco Protector', 'Seguridad', 5, 45000.00),
('Estiba Plástica', 'Logística', 30, 85000.00);

INSERT INTO movimientos (fecha, tipo, usuario_responsable, bodega_origen_id, bodega_destino_id) VALUES
('2024-05-01 09:00:00', 'ENTRADA', 'admin', NULL, 1),
('2024-05-02 10:30:00', 'SALIDA', 'empleado1', 1, NULL),
('2024-05-03 14:15:00', 'TRANSFERENCIA', 'admin', 1, 2);

INSERT INTO detalle_movimiento (movimiento_id, producto_id, cantidad) VALUES
(1, 1, 100),
(2, 2, 20),
(3, 3, 10);
