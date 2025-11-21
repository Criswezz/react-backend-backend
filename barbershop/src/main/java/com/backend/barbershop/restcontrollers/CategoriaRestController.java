package com.backend.barbershop.restcontrollers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.backend.barbershop.entities.Categoria;
import com.backend.barbershop.services.CategoriaService;

@CrossOrigin  // Permitir solicitudes desde cualquier origen
@RestController
@RequestMapping( "/api/categorias")

public class CategoriaRestController {

    @Autowired
    CategoriaService categoriaService;

    @PostMapping  
    public ResponseEntity <Categoria> categoria( @RequestBody Categoria categoria){  // Mapea el cuerpo de la solicitud a un objeto Usuario
        Categoria nuevaCategoria = categoriaService.crear(categoria);
        return ResponseEntity.ok( nuevaCategoria );
    }
    
     @GetMapping ( "/{id}")
     public ResponseEntity <Categoria> obtenerUsuarioId( @PathVariable Long id){  // Mapea la variable de ruta {id} 
        Categoria categoria = categoriaService.obtenerId(id);
        return ResponseEntity.ok( categoria);
    }
    
     @GetMapping
    public ResponseEntity<List<Categoria>> listarTodas() {  // Lista todas las categorias
        List<Categoria> categoria = categoriaService.listarTodas();
        return ResponseEntity.ok(categoria);
    }
    @DeleteMapping ( "/{id}")
    public ResponseEntity<Void> eliminarCategoria(@PathVariable Long id) {       // Elimina una categoria por ID
        categoriaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
    @PutMapping("/{id}")
    public ResponseEntity<Categoria> actualizarCategoria(@PathVariable Long id, @RequestBody Categoria categoriaActualizada) {  // Actualiza una categoria por ID
        Categoria categoria = categoriaService.actualizar(id, categoriaActualizada);
        return ResponseEntity.ok(categoria);
    }

}
