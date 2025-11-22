package com.backend.barbershop.entities;

import jakarta.persistence.*;
import lombok.Data; 
import lombok.NoArgsConstructor;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.HashSet; // Necesario para inicializar Set
import java.math.BigDecimal; 

@Data
@NoArgsConstructor
@Entity
@Table(name = "carritos")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Carrito {

    @Id
    private Long id; 


    @OneToOne(fetch = FetchType.LAZY)
    @MapsId 
    @JoinColumn(name = "usuario_id") 
    private Usuario usuario; 

    
    @OneToMany(mappedBy = "carrito", cascade = CascadeType.ALL, orphanRemoval = true)

    private Set<ItemCarrito> items = new HashSet<>(); 
    
    private BigDecimal total = BigDecimal.ZERO; 
}