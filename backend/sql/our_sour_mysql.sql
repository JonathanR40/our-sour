-- =====================================================================
-- Our Sour · consultas útiles para MySQL Workbench
-- (abre este archivo con File > Open SQL Script y ejecuta cada consulta con el rayo ⚡)
-- Las tablas las crea solo el backend (JPA, ddl-auto=update) al encenderse.
-- Este archivo NO hace falta ejecutarlo para que funcione: es para consultar.
-- =====================================================================
USE db_our_sour;

-- 1. Ver las tablas que creó el backend
SHOW TABLES;
-- usuario, producto, ingrediente, receta, receta_ingrediente, pedido, pedido_detalle

-- 2. Usuarios registrados desde la app (la contraseña aparece cifrada con BCrypt: $2a$10$...)
SELECT id, rut, nombre, mail, rol, pass FROM usuario;

-- 3. Catálogo y stock (el stock baja cuando un cliente confirma un pedido)
SELECT id, nombre, precio, stock FROM producto ORDER BY nombre;

-- 4. Productos con poco stock (el Jarabe Maracuyá parte con 3)
SELECT nombre, stock FROM producto WHERE stock < 5;

-- 5. Recetas con su producto Our Sour
SELECT r.id, r.titulo, p.nombre AS producto
FROM receta r JOIN producto p ON p.id = r.producto_id;

-- 6. Ingredientes de cada receta (tabla intermedia muchos a muchos)
SELECT r.titulo, i.nombre AS ingrediente, i.categoria
FROM receta_ingrediente ri
JOIN receta r      ON r.id = ri.receta_id
JOIN ingrediente i ON i.id = ri.ingrediente_id
ORDER BY r.id, ri.orden;

-- 7. Últimos pedidos con el nombre del cliente
SELECT p.id, u.nombre AS cliente, p.total, p.estado, p.fecha
FROM pedido p JOIN usuario u ON u.id = p.usuario_id
ORDER BY p.fecha DESC;

-- 8. Detalle de un pedido (cambia el 1 por el id del pedido)
SELECT nombre, cantidad, precio, cantidad * precio AS subtotal
FROM pedido_detalle WHERE pedido_id = 1;

-- 9. Total vendido por producto (jarabes, destilados, bebidas, cerveza, vino...)
SELECT nombre, SUM(cantidad) AS unidades, SUM(cantidad * precio) AS total_vendido
FROM pedido_detalle GROUP BY nombre ORDER BY total_vendido DESC;

-- 10. Cambiar el estado de un pedido (también se puede con PUT /api/pedidos/{id}/estado)
-- UPDATE pedido SET estado = 'En preparación' WHERE id = 1;

-- 11. Empezar de cero (borra la base; al encender el backend se vuelve a crear con los datos iniciales)
-- DROP DATABASE db_our_sour;
