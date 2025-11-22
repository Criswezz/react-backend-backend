package com.backend.barbershop.services;



import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.backend.barbershop.entities.Producto;
import com.backend.barbershop.repositories.ProductoRepositories;

@Service
public class ProductoServiceImpl implements ProductoService {

    

    @Autowired
    public ProductoRepositories productoRepositories;
    

    @Override
    public Producto crear(Producto producto) {
        // Implementacion del metodo para crear un producto

        return productoRepositories.save(producto);  // Ejemplo de guardado usando un repositorio
    }

    @Override
    public Producto obtenerId(Long id) {
        // Implementacion del metodo para obtener un producto por ID
        return productoRepositories.findById(id)
                .orElseThrow(()  -> new RuntimeException("Producto no encontrado")); // Retorna null si no se encuentra el producto
    }

    @Override
    public List<Producto> listarProductos() {
        // Implementacion del metodo para listar todos los productos
        return (List<Producto>) productoRepositories.findAll(); 
    }

    @Override
    public void eliminar(Long id) {
        // Implementacion del metodo para eliminar un producto por ID
        if (!productoRepositories.existsById(id)) {
            throw new RuntimeException("Producto no encontrado ");
        }
        productoRepositories.deleteById(id); // Elimina el producto por ID
    }

    @Override
    public Producto actualizar(Long id, Producto productoActualizado) {
        // Implementacion del metodo para actualizar un producto por ID
        Producto existente = obtenerId(id);
        existente.setNombre(productoActualizado.getNombre());
        existente.setDescripcion(productoActualizado.getDescripcion());
        existente.setPrecio(productoActualizado.getPrecio());
        existente.setStock(productoActualizado.getStock());
        existente.setCategoria(productoActualizado.getCategoria());

        //existente.setImageUrl(productoActualizado.getImageUrl()); // Actualiza la URL de la imagen no aplica

        return productoRepositories.save(existente); // Guarda y retorna el producto actualizado
    }

 @Override
    public Producto desactivarProducto(Long id) {
        // 1. Buscar el producto
        Producto producto = productoRepositories.findById(id) // O productoRepository según tu nombre
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
        
        // 2. EL FIX: INTERRUPTOR (Toggle)
        // Si está true lo vuelve false. Si está false lo vuelve true.
        if (producto.getActivo() == null) {
            producto.setActivo(true); // Por si viene nulo, lo activamos
        } else {
            producto.setActivo(!producto.getActivo());
        }
        
        // 3. Guardar cambios
        return productoRepositories.save(producto);
    }
}
