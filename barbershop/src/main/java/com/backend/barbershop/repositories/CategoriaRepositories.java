package com.backend.barbershop.repositories;

import org.springframework.data.repository.CrudRepository;

import com.backend.barbershop.entities.Categoria;

public interface CategoriaRepositories extends CrudRepository <Categoria, Long>{

}