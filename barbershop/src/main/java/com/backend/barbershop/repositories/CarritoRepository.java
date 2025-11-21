package com.backend.barbershop.repositories;



import com.backend.barbershop.entities.Carrito;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarritoRepository extends JpaRepository<Carrito, Long> {
    // Método para encontrar un carrito por el ID del usuario (clave del negocio)
    Optional<Carrito> findByUsuarioId(Long usuarioId);
}
