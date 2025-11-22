package com.backend.barbershop.entities;

// Importaciones
import jakarta.persistence.*;
import lombok.Getter; // Importa Getter
import lombok.Setter; // Importa Setter
import lombok.NoArgsConstructor;
import lombok.EqualsAndHashCode; // Importa
import lombok.ToString; // Importa
import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

// --- REEMPLAZA @Data POR ESTO ---
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(exclude = "carrito") 
@ToString(exclude = "carrito") 

@Entity
@Table(name = "items_carrito")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class ItemCarrito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Relación Muchos a Uno con Carrito (Lado Dueño: contiene la clave foránea)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "carrito_id", nullable = false)
    @JsonIgnore  // <--- IMPORTANTE: Corta el bucle aquí también
    private Carrito carrito; 

   
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto; 

    @Column(nullable = false)
    private Integer cantidad; 
    
    private BigDecimal precioUnitario; 
}