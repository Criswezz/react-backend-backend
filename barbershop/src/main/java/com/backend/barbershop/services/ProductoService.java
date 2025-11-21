package com.backend.barbershop.services;


import java.util.List;

import com.backend.barbershop.entities.Producto;

// Define metodos para CRUD Producto en el restcontroller

public interface ProductoService {

    Producto crear (Producto producto) ;   
    Producto obtenerId( Long id);
    List<Producto> listarProductos();
    void eliminar (Long id);
    Producto actualizar(Long id, Producto productoActualizado);
    Producto desactivarProducto(Long id);

}
