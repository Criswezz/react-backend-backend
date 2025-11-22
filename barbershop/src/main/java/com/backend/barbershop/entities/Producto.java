package com.backend.barbershop.entities;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data // Genera getters y setters automáticamente
@NoArgsConstructor // Genera un constructor sin argumentos
@AllArgsConstructor // Genera un constructor con todos los argumentos
@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Producto {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  private String nombre;
  private String descripcion;
  private BigDecimal precio;
  private Integer stock;
  private Boolean activo = true;

  @ManyToOne // Relación muchos a uno con la entidad Producto
  @JoinColumn(name = "categoria_id") // Nombre de la columna en la tabla de la base de datos, que guarda clave
                                     // foránea
  private Categoria categoria;

  // NUEVO: Campo para la URL de la imagen
  @Column(name = "image_url", length = 1024)
  private String imageUrl;

  // NUEVO: Campo para la fecha de creación
  @CreationTimestamp
  @Column(name = "created_at", updatable = false, nullable = false) // columna fecha de creacion no nula, no
                                                                    // actualizable
  private LocalDateTime createdAt;

  public void setPrecio(BigDecimal precio2) {

    this.precio = precio2;
  }

}
