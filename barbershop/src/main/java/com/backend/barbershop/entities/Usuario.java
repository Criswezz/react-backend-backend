package com.backend.barbershop.entities;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nombre;
    private String email;
    private String password;
    private String rol; // Ejemplo: "ADMIN", "USER"
    private Boolean activo = true;

    @Temporal(TemporalType.TIMESTAMP) // Indica el tipo de datos de fecha/hora
    @Column(name = "created_at", nullable = false) // Asegura que sea NOT NULL si lo es en DB
    private Date createdAt;

    @OneToOne(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true)   // Cascade.ALL asegura que si se elimina el Usuario, el Carrito asociado también se elimine.
    @JsonIgnore  // <--- AGREGA ESTO AQUÍ
    private Carrito carrito;

    // Método que se ejecuta JUSTO antes de que la entidad se guarde por primera vez
    @PrePersist
    protected void onCreate() {
        this.createdAt = new Date(); // Asigna la fecha y hora actual

    }

}
