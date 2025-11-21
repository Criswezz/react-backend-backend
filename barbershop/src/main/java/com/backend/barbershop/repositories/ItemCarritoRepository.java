package com.backend.barbershop.repositories;

import com.backend.barbershop.entities.ItemCarrito;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemCarritoRepository extends JpaRepository<ItemCarrito, Long> {
    
    // Necesario para verificar si un producto ya existe en un carrito (lógica de consolidación en el servicio)
    Optional<ItemCarrito> findByCarritoIdAndProductoId(Long carritoId, Long productoId);
}