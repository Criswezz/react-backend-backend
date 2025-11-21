package com.backend.barbershop.restcontrollers;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.backend.barbershop.entities.Categoria;
import com.backend.barbershop.entities.Producto;
import com.backend.barbershop.services.CategoriaService;
import com.backend.barbershop.services.ProductoService;

@CrossOrigin(origins = "*") // Permitir solicitudes desde cualquier origen
@RestController
@RequestMapping("/api/productos")
public class ProductoRestController {

    @Autowired // Inyeccion de dependencia del servicio ProductoService
    private ProductoService productoService;

    @Autowired
    private CategoriaService categoriaService;
    // Define el directorio donde se guardarán las imágenes
    private final Path rootLocation = Paths.get("uploads");
    private String baseUrl = "http://localhost:9090"; // Cambia esto según la configuración de tu servidor

    public ProductoRestController() {
        try {
            Files.createDirectories(rootLocation);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo inicializar el almacenamiento de archivos", e);
        }
    }

    @PostMapping("/upload")
    public ResponseEntity<?> crearProductoConImagen(
            @RequestParam("nombre") String nombre,
            @RequestParam("descripcion") String descripcion,
            @RequestParam("precio") BigDecimal precio,
            @RequestParam("stock") Integer stock,
            @RequestParam("categoriaId") Long categoriaId,
            @RequestParam("imageFile") MultipartFile imageFile) {

        // Validación simple del archivo
        if (imageFile == null || imageFile.isEmpty()) {
            return ResponseEntity.badRequest().body("La imagen es requerida");
        }

        try {
            String contentType = imageFile.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return ResponseEntity.badRequest().body("El archivo debe ser una imagen");
            }

            // Asegurar que exista el directorio de uploads (ruta absoluta)
            Path uploadsDir = this.rootLocation.toAbsolutePath();
            Files.createDirectories(uploadsDir);

            // Sanitizar el nombre y generar filename único
            String originalFilename = imageFile.getOriginalFilename();
            String extension = ".jpg";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String filename = System.currentTimeMillis() + extension;

            // Resolver y normalizar la ruta destino
            Path destinationFile = uploadsDir.resolve(filename).normalize();

            // Validación de seguridad: comprobar que el archivo queda dentro del directorio
            // uploads
            if (!destinationFile.getParent().equals(uploadsDir)) {
                return ResponseEntity.badRequest().body("Ruta de archivo no válida");
            }

            // Guardar el archivo
            Files.copy(imageFile.getInputStream(), destinationFile, StandardCopyOption.REPLACE_EXISTING);

            // Buscar la categoría y validar
            Categoria categoria = null;
            try {
                categoria = categoriaService.obtenerId(categoriaId);
            } catch (Exception ex) {
                // categoriaService.obtenerId puede lanzar si no existe; manejarlo abajo
            }
            if (categoria == null) {
                return ResponseEntity.badRequest().body("Categoría no encontrada");
            }

            // Crear y persistir el producto
            Producto producto = new Producto();
            producto.setNombre(nombre);
            producto.setDescripcion(descripcion);
            producto.setPrecio(precio);
            producto.setStock(stock);
            producto.setCategoria(categoria);
            // Ruta pública relativa a servir (ajusta si tienes otro endpoint público)
            producto.setImageUrl(baseUrl + "/uploads/" + filename);

            Producto nuevoProducto = productoService.crear(producto);
            return ResponseEntity.ok(nuevoProducto);

        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error al guardar la imagen");
        }
    }

    @PostMapping
    public ResponseEntity<Producto> crearProducto(@RequestBody Producto producto) { // Mapea el cuerpo de la solicitud a
                                                                                    // un objeto Producto
        Producto nuevoProducto = productoService.crear(producto);
        return ResponseEntity.ok(nuevoProducto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Producto> obtenerProductoId(@PathVariable Long id) { // Mapea la variable de ruta {id} al
                                                                               // parametro id
        Producto producto = productoService.obtenerId(id);
        return ResponseEntity.ok(producto);
    }

    @GetMapping
    public ResponseEntity<List<Producto>> listarProductos() { // Lista todos los productos
        List<Producto> productos = productoService.listarProductos();
        return ResponseEntity.ok(productos);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProducto(@PathVariable Long id) { // Elimina un producto por ID
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Producto> actualizarProducto(@PathVariable Long id,
            @RequestBody Producto productoActualizado) { // Actualiza un producto por ID
        Producto producto = productoService.actualizar(id, productoActualizado);
        return ResponseEntity.ok(producto);
    }

    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<Producto> desactivar(@PathVariable Long id) { // Nuevo endpoint para desactivar un producto
        return ResponseEntity.ok(productoService.desactivarProducto(id));
    }

}
