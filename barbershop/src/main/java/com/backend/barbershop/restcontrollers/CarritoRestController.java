package com.backend.barbershop.restcontrollers;

import com.backend.barbershop.entities.Carrito;
import com.backend.barbershop.services.CarritoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import lombok.Getter;
import lombok.Setter;

@RestController
@RequestMapping("/api/carrito") // Ruta base para todos los endpoints del carrito
public class CarritoRestController {

    @Autowired
    private CarritoService carritoService;


    @GetMapping("/{idUsuario}")
    public ResponseEntity<Carrito> obtenerCarrito(@PathVariable Long idUsuario) {
        try {
            Carrito carrito = carritoService.obtenerCarritoPorUsuario(idUsuario);
            return ResponseEntity.ok(carrito);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    
    @PostMapping("/agregar")
    public ResponseEntity<Carrito> agregarProducto(
            @RequestParam Long idUsuario,
            @RequestBody ItemRequest request) {

        try {
            Carrito carritoActualizado = carritoService.agregarProducto(
                idUsuario,
                request.getIdProducto(),
                request.getCantidad()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(carritoActualizado);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PutMapping("/item/{idItemCarrito}")
    public ResponseEntity<Carrito> actualizarCantidad(
            @PathVariable Long idItemCarrito,
            @RequestBody CantidadUpdate request) {

        try {
            Carrito carritoActualizado = carritoService.actualizarCantidadItem(idItemCarrito, request.getNuevaCantidad());
            return ResponseEntity.ok(carritoActualizado);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/item/{idItemCarrito}")
    public ResponseEntity<Void> eliminarItem(@PathVariable Long idItemCarrito) {
        try {
            carritoService.eliminarItem(idItemCarrito);
            return ResponseEntity.noContent().build(); // Retorna 204 No Content
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

  
    @DeleteMapping("/vaciar/{idUsuario}")
    public ResponseEntity<Void> vaciarCarrito(@PathVariable Long idUsuario) {
        try {
            carritoService.vaciarCarrito(idUsuario);
            return ResponseEntity.noContent().build(); // Retorna 204 No Content
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

 
    @Getter
    @Setter
    public static class ItemRequest {
        private Long idProducto;
        private int cantidad;
    }

  
    @Getter
    @Setter
    public static class CantidadUpdate {
        private int nuevaCantidad;
    }
}
