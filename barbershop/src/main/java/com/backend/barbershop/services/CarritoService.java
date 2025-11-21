package com.backend.barbershop.services;

import com.backend.barbershop.entities.Carrito;


public interface CarritoService {


    Carrito agregarProducto(Long idUsuario, Long idProducto, int cantidad); 
    Carrito obtenerCarritoPorUsuario(Long idUsuario);
    void eliminarItem(Long idItemCarrito); 
    void vaciarCarrito(Long idUsuario);
    Carrito actualizarCantidadItem(Long idItemCarrito, int nuevaCantidad); 
}