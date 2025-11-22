package com.backend.barbershop.services;

import com.backend.barbershop.entities.*;
import com.backend.barbershop.repositories.*;
import org.springframework.beans.factory.annotation.Autowired; 
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.Optional;

@Service
public class CarritoServiceImpl implements CarritoService {

    @Autowired
    private CarritoRepository carritoRepository;
    @Autowired
    private ItemCarritoRepository itemCarritoRepository;
    @Autowired
    private ProductoRepositories productoRepositories;
    @Autowired
    private UsuarioRepositories usuarioRepositories;


    // --- LÓGICA DE UTILIDAD ---
    
    private Carrito obtenerOCrearCarrito(Long idUsuario) {
        return carritoRepository.findByUsuarioId(idUsuario)
                .orElseGet(() -> {
                    Usuario usuario = usuarioRepositories.findById(idUsuario)
                            .orElseThrow(() -> new RuntimeException("Usuario no encontrado: ID " + idUsuario));
                    
                    Carrito nuevoCarrito = new Carrito();
                    nuevoCarrito.setUsuario(usuario); 
                    return carritoRepository.save(nuevoCarrito);
                });
    }

    private void actualizarTotalCarrito(Carrito carrito) {
        BigDecimal total = carrito.getItems().stream()
            .map(item -> item.getPrecioUnitario().multiply(BigDecimal.valueOf(item.getCantidad())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        carrito.setTotal(total);
        carritoRepository.save(carrito);
    }
    

    @Override
    @Transactional 
    public Carrito agregarProducto(Long idUsuario, Long idProducto, int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }

        Carrito carrito = obtenerOCrearCarrito(idUsuario);
        Producto producto = productoRepositories.findById(idProducto)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado: ID " + idProducto));

        Optional<ItemCarrito> itemExistenteOpt = itemCarritoRepository.findByCarritoIdAndProductoId(carrito.getId(), idProducto);
        
        if (itemExistenteOpt.isPresent()) {
            ItemCarrito item = itemExistenteOpt.get();
            item.setCantidad(item.getCantidad() + cantidad);
            itemCarritoRepository.save(item);
        } else {
            ItemCarrito nuevoItem = new ItemCarrito();
            nuevoItem.setCarrito(carrito);
            nuevoItem.setProducto(producto);
            nuevoItem.setCantidad(cantidad);
            nuevoItem.setPrecioUnitario(producto.getPrecio()); 
            itemCarritoRepository.save(nuevoItem);
            // Importante: Agregar a la lista en memoria para que el cálculo del total sea correcto inmediatamente
            carrito.getItems().add(nuevoItem); 
        }

        actualizarTotalCarrito(carrito);
        return carrito;
    }

    @Override
    public Carrito obtenerCarritoPorUsuario(Long idUsuario) {
        return carritoRepository.findByUsuarioId(idUsuario)
                .orElseThrow(() -> new RuntimeException("Carrito no encontrado para el usuario: " + idUsuario));
    }

    @Override
    @Transactional
    public void eliminarItem(Long idItemCarrito) {
        // 1. Buscar el item
        ItemCarrito item = itemCarritoRepository.findById(idItemCarrito)
                .orElseThrow(() -> new RuntimeException("Item de Carrito no encontrado: ID " + idItemCarrito));
        
        Carrito carrito = item.getCarrito();
        
        // 2. CRUCIAL: Eliminar el item de la lista del padre (Carrito) en memoria.
        // Si no haces esto, al llamar a actualizarTotalCarrito -> save(carrito),
        // Hibernate intentará volver a guardar el item que querías borrar, causando error.
        if (carrito != null) {
            carrito.getItems().remove(item);
        }

        // 3. Borrar el item de la base de datos
        itemCarritoRepository.delete(item);

        // 4. Recalcular y guardar el carrito (ahora sin el item en la lista)
        if (carrito != null) {
            actualizarTotalCarrito(carrito);
        }
    }

    @Override
    @Transactional
    public Carrito actualizarCantidadItem(Long idItemCarrito, int nuevaCantidad) {
        if (nuevaCantidad <= 0) {
             // Si la cantidad es 0 o menos, mejor llamamos a eliminar
             eliminarItem(idItemCarrito);
             // Retornamos el carrito actualizado (hay que buscarlo de nuevo o devolver void,
             // pero como la firma pide Carrito, buscamos el del item antes de borrarlo con cuidado)
             // Para simplificar y evitar errores de referencia nula, lanzamos excepción o cambiamos lógica.
             // Lo ideal aquí sería lanzar excepción de argumento o manejar el retorno.
             throw new IllegalArgumentException("La cantidad debe ser mayor que cero. Usa eliminarItem si quieres borrarlo.");
        }
        
        ItemCarrito item = itemCarritoRepository.findById(idItemCarrito)
                .orElseThrow(() -> new RuntimeException("Item de Carrito no encontrado: ID " + idItemCarrito));
        
        item.setCantidad(nuevaCantidad);
        itemCarritoRepository.save(item);
        
        actualizarTotalCarrito(item.getCarrito());
        return item.getCarrito();
    }
    
    @Override
    @Transactional
    public void vaciarCarrito(Long idUsuario) {
        Carrito carrito = obtenerOCrearCarrito(idUsuario);
        
        // 1. Borrar los items de la BD
        itemCarritoRepository.deleteAll(carrito.getItems()); 
        
        // 2. Limpiar la lista en memoria (Igual de importante que en eliminarItem)
        carrito.getItems().clear(); 
        
        // 3. Resetear total y guardar
        carrito.setTotal(BigDecimal.ZERO);
        carritoRepository.save(carrito);
    }
}