-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1
-- Tiempo de generación: 24-07-2024 a las 04:36:04
-- Versión del servidor: 10.4.32-MariaDB
-- Versión de PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `db_ventas`
--

DELIMITER $$
--
-- Procedimientos
--
CREATE DEFINER=`root`@`localhost` PROCEDURE `RegistrarCategoria` (IN `descripcion` VARCHAR(15))   BEGIN
    INSERT INTO categoria(descripcion) VALUES (descripcion);
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_buscar_cliente` (IN `p_dni` VARCHAR(8))   BEGIN
    SELECT * FROM clientes
    WHERE dni LIKE CONCAT(p_dni, '%');
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_buscar_empleado` (IN `p_dni` VARCHAR(8))   BEGIN
    SELECT * FROM empleados WHERE dni LIKE CONCAT(p_dni, '%');
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_buscar_proveedor` (IN `nombre` VARCHAR(30))   BEGIN
    SELECT * FROM proveedor WHERE razonsocial LIKE CONCAT(nombre, '%');
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_editar_clientes` (IN `p_codigo` VARCHAR(10), IN `p_nombre` VARCHAR(20), IN `p_apellido` VARCHAR(20), IN `p_dni` INT, IN `p_ruc` VARCHAR(11), IN `p_edad` INT, IN `p_sexo` CHAR(1), IN `p_telef` CHAR(9), IN `p_direc` VARCHAR(50))   BEGIN
    UPDATE clientes
    SET nombre = p_nombre,
        apellido = p_apellido,
        dni = p_dni,
        ruc = p_ruc,
        edad = p_edad,
        sexo = p_sexo,
        telef = p_telef,
        direc = p_direc
    WHERE idcliente = p_codigo;
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_editar_empleados` (IN `p_idempleado` VARCHAR(5), IN `p_nombre` VARCHAR(20), IN `p_apellido` VARCHAR(20), IN `p_dni` VARCHAR(8), IN `p_telef` VARCHAR(9), IN `p_direc` VARCHAR(50))   BEGIN
    UPDATE empleados 
    SET nombre = p_nombre, apellidos = p_apellido, dni = p_dni, telefono = p_telef, direccion = p_direc
    WHERE idempleado = p_idempleado;
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_editar_producto` (IN `codigo` VARCHAR(10), IN `serie` VARCHAR(10), IN `nombre` VARCHAR(30), IN `fecha_ingre` VARCHAR(15), IN `fecha_cadu` VARCHAR(15), IN `prec_compra` DECIMAL(9,2), IN `prec_venta` DECIMAL(9,2), IN `categoria` INT)   BEGIN
    UPDATE productos
    SET serie = serie,
        nombre = nombre,
        f_ingreso = fecha_ingre,
        f_vencimiento = fecha_cadu,
        prec_compra = prec_compra,
        prec_venta = prec_venta,
        idcategoria = categoria
    WHERE idproducto = codigo;
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_editar_proveedor` (IN `codigo` VARCHAR(10), IN `razon` VARCHAR(30), IN `ruc` VARCHAR(10), IN `telf` VARCHAR(10), IN `direct` VARCHAR(50))   BEGIN
    UPDATE proveedor
    SET razonsocial = razon, ruc = ruc, telefono = telf, direccion = direct
    WHERE idproveedor = codigo;
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_editar_usuario` (IN `p_idempleado` VARCHAR(5), IN `p_usuario` VARCHAR(20), IN `p_password` VARCHAR(20), IN `p_acceso` VARCHAR(20), IN `p_estado` CHAR(2))   BEGIN
    UPDATE usuarios 
    SET usuario = p_usuario, pass = p_password, acceso = p_acceso, estado = p_estado
    WHERE idempleado = p_idempleado;
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_editar_usuarios` (IN `p_idempleado` VARCHAR(5), IN `p_usuario` VARCHAR(20), IN `p_password` VARCHAR(20), IN `p_acceso` VARCHAR(20), IN `p_estado` CHAR(2))   BEGIN
    UPDATE usuarios
    SET usuario = p_usuario,
        password = p_password,
        acceso = p_acceso,
        estado = p_estado
    WHERE idempleado = p_idempleado;
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_eliminar_cliente` (IN `codigo` VARCHAR(10))   BEGIN
    DELETE FROM clientes WHERE idcliente = codigo;
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_eliminar_empleado` (IN `p_idempleado` VARCHAR(5))   BEGIN
    DELETE FROM empleados WHERE idempleado = p_idempleado;
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_eliminar_producto` (IN `codigo` VARCHAR(10))   BEGIN
    DELETE FROM productos WHERE idproducto = codigo;
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_eliminar_proveedor` (IN `codigo` VARCHAR(10))   BEGIN
    DELETE FROM proveedor WHERE idproveedor = codigo;
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_eliminar_usuario` (IN `p_idusuario` INT)   BEGIN
    DELETE FROM usuarios WHERE idusuario = p_idusuario;
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_guardar_clientes` (IN `p_codigo` VARCHAR(10), IN `p_nombre` VARCHAR(20), IN `p_apellido` VARCHAR(20), IN `p_dni` INT, IN `p_ruc` VARCHAR(11), IN `p_edad` INT, IN `p_sexo` CHAR(1), IN `p_telef` CHAR(9), IN `p_direc` VARCHAR(50))   BEGIN
    INSERT INTO clientes (idcliente, nombre, apellidos, dni, ruc, edad, sexo, telefono, direccion)
    VALUES (p_codigo, p_nombre, p_apellido, p_dni, p_ruc, p_edad, p_sexo, p_telef, p_direc);
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_guardar_compra` (IN `fecha` VARCHAR(10), IN `hora` VARCHAR(10), IN `num_documento` VARCHAR(7), IN `tipo_documento` VARCHAR(7), IN `subtotal` DECIMAL(8,2), IN `igv` DECIMAL(8,2), IN `total` DECIMAL(8,2), IN `estado` VARCHAR(20), IN `idusuario` INT, IN `idproveedor` VARCHAR(10))   BEGIN
    INSERT INTO compras (
        fecha, hora, num_documento, tipo_documento, subtotal, 
        igv, total, estado, idusuario, idproveedor
    ) 
    VALUES (
        fecha, hora, num_documento, tipo_documento, subtotal, 
        igv, total, estado, idusuario, idproveedor
    );
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_guardar_detalle_compras` (IN `idcompra` INT, IN `idproducto` VARCHAR(10), IN `cantidad` INT, IN `precio` DECIMAL(8,2), IN `total` DECIMAL(8,2))   BEGIN
    INSERT INTO detalle_compras (
        idcompra, idproducto, cantidad, precio, total
    ) 
    VALUES (
        idcompra, idproducto, cantidad, precio, total
    );
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_guardar_detalle_venta` (IN `idventa` INT, IN `idproducto` VARCHAR(10), IN `cant` INT, IN `precio` DECIMAL(8,2), IN `total` DECIMAL(8,2))   BEGIN
    INSERT INTO detalle_ventas (
        idventa, idproducto, cant, precio, total
    ) 
    VALUES (
        idventa, idproducto, cant, precio, total
    );
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_guardar_empleados` (IN `p_idempleado` VARCHAR(5), IN `p_nombre` VARCHAR(20), IN `p_apellido` VARCHAR(20), IN `p_dni` VARCHAR(8), IN `p_telef` VARCHAR(9), IN `p_direc` VARCHAR(50))   BEGIN
    INSERT INTO empleados (idempleado, nombre, apellidos, dni, telefono, direccion)
    VALUES (p_idempleado, p_nombre, p_apellido, p_dni, p_telef, p_direc);
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_guardar_producto` (IN `codigo` VARCHAR(10), IN `serie` VARCHAR(10), IN `nombre` VARCHAR(30), IN `fecha_ingre` VARCHAR(15), IN `fecha_cadu` VARCHAR(15), IN `prec_compra` DECIMAL(9,2), IN `prec_venta` DECIMAL(9,2), IN `categoria` INT)   BEGIN
    INSERT INTO productos
    VALUES (codigo, serie, nombre, fecha_ingre, fecha_cadu, prec_compra, prec_venta, 0, categoria);
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_guardar_proveedor` (IN `codigo` VARCHAR(10), IN `razon` VARCHAR(30), IN `ruc` VARCHAR(10), IN `telf` VARCHAR(10), IN `direct` VARCHAR(50))   BEGIN
    INSERT INTO proveedor (idproveedor, razonsocial, ruc, telefono, direccion)
    VALUES (codigo, razon, ruc, telf, direct);
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_guardar_usuario` (IN `p_idempleado` VARCHAR(5), IN `p_usuario` VARCHAR(20), IN `p_password` VARCHAR(20), IN `p_acceso` VARCHAR(20), IN `p_estado` CHAR(2))   BEGIN
    INSERT INTO usuarios (idempleado, usuario, pass, acceso, estado) 
    VALUES (p_idempleado, p_usuario, p_password, p_acceso, p_estado);
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_guardar_usuarios` (IN `p_idempleado` VARCHAR(5), IN `p_usuario` VARCHAR(20), IN `p_password` VARCHAR(20), IN `p_acceso` VARCHAR(20), IN `p_estado` CHAR(2))   BEGIN
    INSERT INTO usuarios (idempleado, usuario, password, acceso, estado)
    VALUES (p_idempleado, p_usuario, p_password, p_acceso, p_estado);
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_guardar_venta` (IN `fecha` VARCHAR(10), IN `hora` VARCHAR(10), IN `serie` VARCHAR(7), IN `num_documento` VARCHAR(7), IN `tipo_documento` VARCHAR(7), IN `subtotal` DECIMAL(8,2), IN `igv` DECIMAL(8,2), IN `total` DECIMAL(8,2), IN `estado` VARCHAR(20), IN `idusuario` INT, IN `idcliente` VARCHAR(10))   BEGIN
    INSERT INTO ventas (
        fecha, hora, serie, num_documento, tipo_documento, 
        subtotal, igv, total, estado, idusuario, idcliente
    ) 
    VALUES (
        fecha, hora, serie, num_documento, tipo_documento, 
        subtotal, igv, total, estado, idusuario, idcliente
    );
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_listar_categoria` ()   BEGIN
    SELECT * FROM categoria;
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_listar_clientes` ()   BEGIN
    SELECT * FROM clientes;
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_listar_compras` ()   BEGIN
    SELECT 
        compras.idcompra,
        proveedor.razonsocial,
        compras.fecha,
        CONCAT(empleados.nombre, ' ', empleados.apellidos) AS empleado,
        compras.tipo_documento,
        compras.num_documento,
        compras.estado,
        compras.subtotal,
        compras.igv,
        compras.total
    FROM compras 
    INNER JOIN proveedor ON compras.idproveedor = proveedor.idproveedor 
    INNER JOIN usuarios ON compras.idusuario = usuarios.idusuario 
    INNER JOIN empleados ON usuarios.idempleado = empleados.idempleado;
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_listar_detalle_compra` (IN `idcompra` INT)   BEGIN
    SELECT 
        detalle_compras.iddetallecompra,
        detalle_compras.idcompra,
        productos.nombre,
        detalle_compras.cantidad,
        productos.prec_compra,
        detalle_compras.total
    FROM detalle_compras 
    INNER JOIN productos ON detalle_compras.idproducto = productos.idproducto
    WHERE detalle_compras.idcompra = idcompra;
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_listar_empleados` ()   BEGIN
    SELECT * FROM empleados;
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_listar_producto` (IN `nombre` VARCHAR(30))   BEGIN
    SELECT productos.idproducto, productos.serie, productos.nombre, productos.f_ingreso,
           productos.f_vencimiento, productos.prec_compra,
           productos.prec_venta, productos.cantidad,
           productos.idcategoria, categoria.descripcion AS categ
    FROM categoria
    INNER JOIN productos ON categoria.idcategoria = productos.idcategoria
    WHERE productos.nombre LIKE CONCAT(nombre, '%')
    ORDER BY productos.idcategoria;
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_listar_proveedor` ()   BEGIN
    SELECT * FROM proveedor;
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_listar_usuario` (IN `p_usuario` VARCHAR(20))   BEGIN
    SELECT usuarios.idusuario, usuarios.idempleado, empleados.nombr AS nombre, empleados.apellidos, 
           usuarios.usuario, usuarios.pass, usuarios.acceso, usuarios.estado 
    FROM usuarios 
    INNER JOIN empleados ON usuarios.idempleado = empleados.idempleado
    WHERE usuarios.usuario LIKE CONCAT(p_usuario, '%');
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_listar_ventas` ()   BEGIN
    SELECT 
        ventas.idventa,
        CONCAT(clientes.nombre, ' ', clientes.apellidos) AS cliente,
        ventas.fecha,
        CONCAT(empleados.nombre, ' ', empleados.apellidos) AS empleado,
        ventas.tipo_documento,
        ventas.num_documento,
        ventas.estado,
        ventas.subtotal,
        ventas.igv,
        ventas.total
    FROM ventas 
    INNER JOIN clientes ON ventas.idcliente = clientes.idcliente 
    INNER JOIN usuarios ON ventas.idusuario = usuarios.idusuario 
    INNER JOIN empleados ON usuarios.idempleado = empleados.idempleado;
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_sesion` (IN `p_usuario` VARCHAR(20), IN `p_password` VARCHAR(20))   BEGIN
    SELECT usuarios.idusuario, usuarios.idempleado AS idemple, empleados.nombre AS nombre, 
           empleados.apellidos, usuarios.usuario, usuarios.password, usuarios.acceso, usuarios.estado
    FROM usuarios 
    INNER JOIN empleados ON usuarios.idempleado = empleados.idempleado
    WHERE usuarios.usuario = p_usuario AND usuarios.password = p_password AND usuarios.estado = 'Si';
END$$

DELIMITER ;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `categoria`
--

CREATE TABLE `categoria` (
  `idcategoria` int(11) NOT NULL,
  `descripcion` varchar(15) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `categoria`
--

INSERT INTO `categoria` (`idcategoria`, `descripcion`) VALUES
(2, 'Laptop'),
(3, 'Computadora'),
(4, 'Audifonos'),
(5, 'Vehiculos');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `clientes`
--

CREATE TABLE `clientes` (
  `idcliente` varchar(10) NOT NULL,
  `nombre` varchar(20) DEFAULT NULL,
  `apellidos` varchar(20) DEFAULT NULL,
  `dni` varchar(8) DEFAULT NULL,
  `ruc` varchar(11) DEFAULT NULL,
  `edad` int(11) DEFAULT NULL,
  `sexo` char(1) DEFAULT NULL,
  `telefono` char(9) DEFAULT NULL,
  `direccion` varchar(50) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `clientes`
--

INSERT INTO `clientes` (`idcliente`, `nombre`, `apellidos`, `dni`, `ruc`, `edad`, `sexo`, `telefono`, `direccion`) VALUES
('1', 'Juan Carlos', 'Castillo Diaz', '92344834', '845843922', 25, 'M', '922750888', 'jr.manuel del pino');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `compras`
--

CREATE TABLE `compras` (
  `idcompra` int(11) NOT NULL,
  `fecha` date DEFAULT NULL,
  `hora` varchar(10) DEFAULT NULL,
  `num_documento` varchar(7) DEFAULT NULL,
  `tipo_documento` varchar(7) DEFAULT NULL,
  `subtotal` decimal(8,2) DEFAULT NULL,
  `igv` decimal(8,2) DEFAULT NULL,
  `total` decimal(8,2) DEFAULT NULL,
  `estado` varchar(20) DEFAULT NULL,
  `idusuario` int(11) DEFAULT NULL,
  `idproveedor` varchar(10) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `compras`
--

INSERT INTO `compras` (`idcompra`, `fecha`, `hora`, `num_documento`, `tipo_documento`, `subtotal`, `igv`, `total`, `estado`, `idusuario`, `idproveedor`) VALUES
(3, '2024-05-31', '07,15,48', '0001', 'BOLETA', 90000.00, 16200.00, 106200.00, 'RECIVIDO', 7, '0001'),
(4, '2026-08-19', '05,54,44', '0002', 'BOLETA', 72000.00, 12960.00, 84960.00, 'RECIVIDO', 4, '0001');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `detalle_compras`
--

CREATE TABLE `detalle_compras` (
  `iddetallecompra` int(11) NOT NULL,
  `idcompra` int(11) DEFAULT NULL,
  `idproducto` varchar(10) DEFAULT NULL,
  `cantidad` int(11) DEFAULT NULL,
  `precio` decimal(8,2) DEFAULT NULL,
  `total` decimal(8,2) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `detalle_compras`
--

INSERT INTO `detalle_compras` (`iddetallecompra`, `idcompra`, `idproducto`, `cantidad`, `precio`, `total`) VALUES
(4, 3, '0001', 15, 6000.00, 106200.00),
(5, 4, '0001', 12, 6000.00, 84960.00);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `detalle_ventas`
--

CREATE TABLE `detalle_ventas` (
  `iddetalleventas` int(11) NOT NULL,
  `idvent` int(11) DEFAULT NULL,
  `idproducto` varchar(10) DEFAULT NULL,
  `cantidad` int(11) DEFAULT NULL,
  `precio` decimal(8,2) DEFAULT NULL,
  `total` decimal(8,2) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `detalle_ventas`
--

INSERT INTO `detalle_ventas` (`iddetalleventas`, `idvent`, `idproducto`, `cantidad`, `precio`, `total`) VALUES
(1, 10, '0001', 2, 200.00, 472.00);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `empleados`
--

CREATE TABLE `empleados` (
  `idempleado` varchar(5) NOT NULL,
  `nombre` varchar(20) DEFAULT NULL,
  `apellidos` varchar(20) DEFAULT NULL,
  `dni` varchar(8) DEFAULT NULL,
  `telefono` varchar(9) DEFAULT NULL,
  `direccion` varchar(50) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `empleados`
--

INSERT INTO `empleados` (`idempleado`, `nombre`, `apellidos`, `dni`, `telefono`, `direccion`) VALUES
('0001', 'jersson', 'fernandez', '73137996', '922750888', 'av manuel cisneros');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `productos`
--

CREATE TABLE `productos` (
  `idproducto` varchar(10) NOT NULL,
  `serie` varchar(30) DEFAULT NULL,
  `nombre` varchar(30) DEFAULT NULL,
  `f_ingreso` date DEFAULT NULL,
  `f_vencimiento` date DEFAULT NULL,
  `prec_compra` decimal(9,2) DEFAULT NULL,
  `prec_venta` decimal(9,2) DEFAULT NULL,
  `cantidad` int(11) DEFAULT NULL,
  `idcategoria` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `productos`
--

INSERT INTO `productos` (`idproducto`, `serie`, `nombre`, `f_ingreso`, `f_vencimiento`, `prec_compra`, `prec_venta`, `cantidad`, `idcategoria`) VALUES
('0001', '1', 'asus rog', '2024-05-01', '2024-05-10', 6000.00, 200.00, 33, 2);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `proveedor`
--

CREATE TABLE `proveedor` (
  `idproveedor` varchar(10) NOT NULL,
  `razonsocial` varchar(30) DEFAULT NULL,
  `ruc` varchar(11) DEFAULT NULL,
  `telefono` char(9) DEFAULT NULL,
  `direccion` varchar(50) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `proveedor`
--

INSERT INTO `proveedor` (`idproveedor`, `razonsocial`, `ruc`, `telefono`, `direccion`) VALUES
('0001', 'SynetBlur', '25943837457', '844747272', 'jr.manco capac 4352');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `usuarios`
--

CREATE TABLE `usuarios` (
  `idusuario` int(11) NOT NULL,
  `idempleado` varchar(5) DEFAULT NULL,
  `usuario` varchar(20) DEFAULT NULL,
  `password` varchar(20) DEFAULT NULL,
  `acceso` varchar(20) DEFAULT NULL,
  `estado` char(2) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `usuarios`
--

INSERT INTO `usuarios` (`idusuario`, `idempleado`, `usuario`, `password`, `acceso`, `estado`) VALUES
(4, '0001', 'Alonex', '123', 'Adminstrador', 'SI'),
(7, '0001', 'Jersson', '123', 'Adminstrador', 'SI');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `ventas`
--

CREATE TABLE `ventas` (
  `idventa` int(11) NOT NULL,
  `fecha` date DEFAULT NULL,
  `hora` varchar(10) DEFAULT NULL,
  `serie` varchar(7) DEFAULT NULL,
  `num_documento` varchar(7) DEFAULT NULL,
  `tipo_documento` varchar(7) DEFAULT NULL,
  `subtotal` decimal(8,2) DEFAULT NULL,
  `igv` decimal(8,2) DEFAULT NULL,
  `total` decimal(8,2) DEFAULT NULL,
  `estado` varchar(20) DEFAULT NULL,
  `idusuario` int(11) DEFAULT NULL,
  `idcliente` varchar(10) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `ventas`
--

INSERT INTO `ventas` (`idventa`, `fecha`, `hora`, `serie`, `num_documento`, `tipo_documento`, `subtotal`, `igv`, `total`, `estado`, `idusuario`, `idcliente`) VALUES
(9, '2026-08-19', '05,24,34', '0001', '0001', 'BOLETA', 2400.00, 24.00, 2424.00, 'EMITIDO', 4, '1'),
(10, '2026-08-19', '05,49,53', '0001', '0002', 'BOLETA', 400.00, 72.00, 472.00, 'EMITIDO', 4, '1');

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `categoria`
--
ALTER TABLE `categoria`
  ADD PRIMARY KEY (`idcategoria`);

--
-- Indices de la tabla `clientes`
--
ALTER TABLE `clientes`
  ADD PRIMARY KEY (`idcliente`);

--
-- Indices de la tabla `compras`
--
ALTER TABLE `compras`
  ADD PRIMARY KEY (`idcompra`),
  ADD KEY `idusuario` (`idusuario`),
  ADD KEY `idproveedor` (`idproveedor`);

--
-- Indices de la tabla `detalle_compras`
--
ALTER TABLE `detalle_compras`
  ADD PRIMARY KEY (`iddetallecompra`),
  ADD KEY `idcompra` (`idcompra`),
  ADD KEY `idproducto` (`idproducto`);

--
-- Indices de la tabla `detalle_ventas`
--
ALTER TABLE `detalle_ventas`
  ADD PRIMARY KEY (`iddetalleventas`),
  ADD KEY `idvent` (`idvent`),
  ADD KEY `idproducto` (`idproducto`);

--
-- Indices de la tabla `empleados`
--
ALTER TABLE `empleados`
  ADD PRIMARY KEY (`idempleado`);

--
-- Indices de la tabla `productos`
--
ALTER TABLE `productos`
  ADD PRIMARY KEY (`idproducto`),
  ADD KEY `idcategoria` (`idcategoria`);

--
-- Indices de la tabla `proveedor`
--
ALTER TABLE `proveedor`
  ADD PRIMARY KEY (`idproveedor`);

--
-- Indices de la tabla `usuarios`
--
ALTER TABLE `usuarios`
  ADD PRIMARY KEY (`idusuario`),
  ADD KEY `idempleado` (`idempleado`);

--
-- Indices de la tabla `ventas`
--
ALTER TABLE `ventas`
  ADD PRIMARY KEY (`idventa`),
  ADD KEY `idusuario` (`idusuario`),
  ADD KEY `idcliente` (`idcliente`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

--
-- AUTO_INCREMENT de la tabla `categoria`
--
ALTER TABLE `categoria`
  MODIFY `idcategoria` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT de la tabla `compras`
--
ALTER TABLE `compras`
  MODIFY `idcompra` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT de la tabla `detalle_compras`
--
ALTER TABLE `detalle_compras`
  MODIFY `iddetallecompra` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT de la tabla `detalle_ventas`
--
ALTER TABLE `detalle_ventas`
  MODIFY `iddetalleventas` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT de la tabla `usuarios`
--
ALTER TABLE `usuarios`
  MODIFY `idusuario` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=10;

--
-- AUTO_INCREMENT de la tabla `ventas`
--
ALTER TABLE `ventas`
  MODIFY `idventa` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `compras`
--
ALTER TABLE `compras`
  ADD CONSTRAINT `compras_ibfk_1` FOREIGN KEY (`idusuario`) REFERENCES `usuarios` (`idusuario`),
  ADD CONSTRAINT `compras_ibfk_2` FOREIGN KEY (`idproveedor`) REFERENCES `proveedor` (`idproveedor`);

--
-- Filtros para la tabla `detalle_compras`
--
ALTER TABLE `detalle_compras`
  ADD CONSTRAINT `detalle_compras_ibfk_1` FOREIGN KEY (`idcompra`) REFERENCES `compras` (`idcompra`),
  ADD CONSTRAINT `detalle_compras_ibfk_2` FOREIGN KEY (`idproducto`) REFERENCES `productos` (`idproducto`);

--
-- Filtros para la tabla `detalle_ventas`
--
ALTER TABLE `detalle_ventas`
  ADD CONSTRAINT `detalle_ventas_ibfk_1` FOREIGN KEY (`idvent`) REFERENCES `ventas` (`idventa`),
  ADD CONSTRAINT `detalle_ventas_ibfk_2` FOREIGN KEY (`idproducto`) REFERENCES `productos` (`idproducto`);

--
-- Filtros para la tabla `productos`
--
ALTER TABLE `productos`
  ADD CONSTRAINT `productos_ibfk_1` FOREIGN KEY (`idcategoria`) REFERENCES `categoria` (`idcategoria`);

--
-- Filtros para la tabla `usuarios`
--
ALTER TABLE `usuarios`
  ADD CONSTRAINT `usuarios_ibfk_1` FOREIGN KEY (`idempleado`) REFERENCES `empleados` (`idempleado`);

--
-- Filtros para la tabla `ventas`
--
ALTER TABLE `ventas`
  ADD CONSTRAINT `ventas_ibfk_1` FOREIGN KEY (`idusuario`) REFERENCES `usuarios` (`idusuario`),
  ADD CONSTRAINT `ventas_ibfk_2` FOREIGN KEY (`idcliente`) REFERENCES `clientes` (`idcliente`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
