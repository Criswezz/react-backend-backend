package com.backend.barbershop.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.backend.barbershop.entities.Usuario;

public interface UsuarioRepositories extends JpaRepository <Usuario, Long>{
    Optional<Usuario> findByEmail(String email);  // busca usuario por email (para login/validaciones)
}
