create database Backend_Oficial;
use backend_oficial;

SELECT* FROM usuario;

-- Insertando Usuario Admin--
INSERT INTO usuario (nombre, email, password, rol, activo, created_at) VALUES ('javierex', 'javierex@gmail.com', 'javi123', 'ADMIN', true, NOW());
INSERT INTO usuario (nombre, email, password, rol, activo, created_at) VALUES ('Cristopher', 'cristopher@gmail.com', 'cris123', 'ADMIN', true, NOW());

-- Insertando Usuario Cliente--

INSERT INTO usuario (nombre, email, password, rol, activo, created_at) VALUES ('Lukas', 'lukas@gmail.com', 'lukas123', 'USER', true, NOW());
INSERT INTO usuario (nombre, email, password, rol, activo, created_at) VALUES ('Carlos', 'carlos@gmail.com', 'carlos123', 'USER', true, NOW());




-- Insertando Categorias --

SELECT*FROM categoria;

insert into categoria (id, nombre) values (1,"Cosmeticos");
insert into categoria (id, nombre) values (2, "Maquinas");
insert into categoria (id, nombre) values (3, "Afeitado");
insert into categoria (id, nombre) values (4, "Accesorios");
insert into categoria (id, nombre) values (5, "Repuestos");



-- Insertando Productos --

SELECT*FROM producto;

INSERT INTO producto(id, nombre, descripcion, precio, stock, categoria_id, activo, created_at, image_url) VALUES 
(1, "Clipper Whal", "Maquina para todo tipo de corte", 120000, 100, 2, TRUE, NOW(), "http://localhost:9090/uploads/1761191866233.png");

INSERT INTO producto(id, nombre, descripcion, precio, stock, categoria_id, activo, created_at, image_url) VALUES 
(2, "Trimmer BabyLiss", "Maquina para detallar tus cortes", 70990, 100, 2, TRUE, NOW(), "http://localhost:9090/uploads/1761191866233.png");

INSERT INTO producto(id, nombre, descripcion, precio, stock, categoria_id, activo, created_at, image_url) VALUES 
(3, "Shaver Jrl", "Maquina Afeitadora para limpiar tus cortes", 90990, 100, 2, TRUE, NOW(), "http://localhost:9090/uploads/1761191866233.png");

INSERT INTO producto(id, nombre, descripcion, precio, stock, categoria_id, activo, created_at, image_url) VALUES 
(4, "Cera", "fundamental para dar forma, textura y fijación al peinado", 13990, 100, 1, TRUE, NOW(), "http://localhost:9090/uploads/1761191866233.png");

INSERT INTO producto(id, nombre, descripcion, precio, stock, categoria_id, activo, created_at, image_url) VALUES 
(5, "Aceite Para Barba", "Hidratar profundamente el vello de la barba y la piel debajo", 15990, 100, 1, TRUE, NOW(), "http://localhost:9090/uploads/1761191866233.png");

INSERT INTO producto(id, nombre, descripcion, precio, stock, categoria_id, activo, created_at, image_url) VALUES 
(6, "After Shave", "Aplicado después del afeitado para calmar la irritación de la piel", 12990, 100, 1, TRUE, NOW(), "http://localhost:9090/uploads/1761191866233.png");

INSERT INTO producto(id, nombre, descripcion, precio, stock, categoria_id, activo, created_at, image_url) VALUES 
(7, "Cepillo", "se usa para limpiar los pequeños cabellos cortados del cuero cabelludo", 4990, 100, 4, TRUE, NOW(), "http://localhost:9090/uploads/1761191866233.png");

INSERT INTO producto(id, nombre, descripcion, precio, stock, categoria_id, activo, created_at, image_url) VALUES 
(8, "Peines Especializados", "Son esenciales para guiar las tijeras o la máquina de corte", 6990, 100, 4, TRUE, NOW(), "http://localhost:9090/uploads/1761191866233.png");

INSERT INTO producto(id, nombre, descripcion, precio, stock, categoria_id, activo, created_at, image_url) VALUES 
(9, "Porta Navajas", "herramienta principal para el afeitado, el perfilado de barbas, y para detallar líneas", 3990, 100, 4, TRUE, NOW(), "http://localhost:9090/uploads/1761191866233.png");

INSERT INTO producto(id, nombre, descripcion, precio, stock, categoria_id, activo, created_at, image_url) VALUES 
(10, "Crema de Afeitar", "Lubricación, protección y visibilidad de los contornos.", 15990, 100, 3, TRUE, NOW(), "http://localhost:9090/uploads/1761191866233.png");

INSERT INTO producto(id, nombre, descripcion, precio, stock, categoria_id, activo, created_at, image_url) VALUES 
(11, "Aceite Pre-Afeitado", "Preparación de la piel y el vello, prevención de cortes e irritación.", 10990, 100, 3, TRUE, NOW(), "http://localhost:9090/uploads/1761191866233.png");

INSERT INTO producto(id, nombre, descripcion, precio, stock, categoria_id, activo, created_at, image_url) VALUES 
(12, "Loción", "Calmar, refrescar, desinfectar y rehidratar la piel.", 8990, 100, 3, TRUE, NOW(), "http://localhost:9090/uploads/1761191866233.png");

INSERT INTO producto(id, nombre, descripcion, precio, stock, categoria_id, activo, created_at, image_url) VALUES 
(13, "Hojas de Afeitar", "Proporcionar un corte limpio, preciso y sanitario en el afeitado", 2990, 100, 5, TRUE, NOW(), "http://localhost:9090/uploads/1761191866233.png");

INSERT INTO producto(id, nombre, descripcion, precio, stock, categoria_id, activo, created_at, image_url) VALUES 
(14, "Cuchillas de Repuesto", "Mantener la máxima precisión y rendimiento de las máquinas de corte.", 15990, 100, 5, TRUE, NOW(), "http://localhost:9090/uploads/1761191866233.png");

INSERT INTO producto(id, nombre, descripcion, precio, stock, categoria_id, activo, created_at, image_url) VALUES 
(15, "Peines Guía", "Asegurar cortes a longitudes específicas (los números del degradado).", 13990, 100, 5, TRUE, NOW(), "http://localhost:9090/uploads/1761191866233.png");






