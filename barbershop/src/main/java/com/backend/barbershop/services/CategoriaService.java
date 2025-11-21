    package com.backend.barbershop.services;

import java.util.List;

import com.backend.barbershop.entities.Categoria;

public interface CategoriaService {

        Categoria crear (Categoria categoria);
        Categoria obtenerId (Long id);
        List<Categoria> listarTodas();
        void eliminar (Long id);
        Categoria actualizar(Long id, Categoria categoriaActualizada);
    
    }
    