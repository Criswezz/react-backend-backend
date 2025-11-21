
package com.backend.barbershop.services;

import com.backend.barbershop.entities.*;
import com.backend.barbershop.repositories.*;
import org.springframework.beans.factory.annotation.Autowired; // Usamos @Autowired para seguir tu patrón
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.Optional;

@Service
public class CarritoServiceImpl implements CarritoService {

    // Dependencias Inyectadas (asumiendo que estos Repositorios existen)
    @Autowired
    private CarritoRepository carritoRepository;
    @Autowired
    private ItemCarritoRepository itemCarritoRepository;
    @Autowired
    private ProductoRepositories productoRepositories;
    @Autowired
    private UsuarioRepositories usuarioRepositories;


    // --- LÓGICA DE UTILIDAD ---
    
    /**
     * Helper: Obtiene el carrito del usuario por ID. Si no existe, lo crea.
     */
    private Carrito obtenerOCrearCarrito(Long idUsuario) {
        return carritoRepository.findByUsuarioId(idUsuario)
                .orElseGet(() -> {
                    Usuario usuario = usuarioRepositories.findById(idUsuario)
                            .orElseThrow(() -> new RuntimeException("Usuario no encontrado: ID " + idUsuario));
                    
                    Carrito nuevoCarrito = new Carrito();
                    // Importante: Si usas @MapsId en Carrito, necesitas setear el objeto Usuario
                    nuevoCarrito.setUsuario(usuario); 
                    return carritoRepository.save(nuevoCarrito);
                });
    }

    /**
     * Helper: Recalcula el total del carrito y lo guarda.
     */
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

        // Validación de Stock (se puede agregar aquí)
        
        Optional<ItemCarrito> itemExistenteOpt = itemCarritoRepository.findByCarritoIdAndProductoId(carrito.getId(), idProducto);
        
        if (itemExistenteOpt.isPresent()) {
            // Actualizar cantidad si ya existe
            ItemCarrito item = itemExistenteOpt.get();
            item.setCantidad(item.getCantidad() + cantidad);
            itemCarritoRepository.save(item);
        } else {
            // Crear nuevo item
            ItemCarrito nuevoItem = new ItemCarrito();
            nuevoItem.setCarrito(carrito);
            nuevoItem.setProducto(producto);
            nuevoItem.setCantidad(cantidad);
            nuevoItem.setPrecioUnitario(producto.getPrecio()); 
            itemCarritoRepository.save(nuevoItem);
        }

        actualizarTotalCarrito(carrito);
        return carrito;
    }

    @Override
    public Carrito obtenerCarritoPorUsuario(Long idUsuario) {
        // Busca el carrito existente o lanza excepción si no se quiere crear automáticamente
        return carritoRepository.findByUsuarioId(idUsuario)
                .orElseThrow(() -> new RuntimeException("Carrito no encontrado para el usuario: " + idUsuario));
    }

    @Override
    @Transactional
    public void eliminarItem(Long idItemCarrito) {
        ItemCarrito item = itemCarritoRepository.findById(idItemCarrito)
                .orElseThrow(() -> new RuntimeException("Item de Carrito no encontrado: ID " + idItemCarrito));
        
        Carrito carrito = item.getCarrito();
        itemCarritoRepository.delete(item);

        actualizarTotalCarrito(carrito);
    }

    @Override
    @Transactional
    public Carrito actualizarCantidadItem(Long idItemCarrito, int nuevaCantidad) {
        if (nuevaCantidad <= 0) {
             throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }
        
        ItemCarrito item = itemCarritoRepository.findById(idItemCarrito)
                .orElseThrow(() -> new RuntimeException("Item de Carrito no encontrado: ID " + idItemCarrito));
        
        // Asumimos que la nuevaCantidad ya fue validada contra el stock
        item.setCantidad(nuevaCantidad);
        itemCarritoRepository.save(item);
        
        actualizarTotalCarrito(item.getCarrito());
        return item.getCarrito();
    }
    
    @Override
    @Transactional
    public void vaciarCarrito(Long idUsuario) {
        Carrito carrito = obtenerOCrearCarrito(idUsuario);
        // Borra todos los items asociados al carrito
        itemCarritoRepository.deleteAll(carrito.getItems()); 
        carrito.getItems().clear(); 
        carrito.setTotal(BigDecimal.ZERO);
        carritoRepository.save(carrito);
    }
}