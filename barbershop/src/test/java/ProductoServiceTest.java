
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.backend.barbershop.entities.Producto;
import com.backend.barbershop.repositories.ProductoRepositories;
import com.backend.barbershop.services.ProductoServiceImpl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;







@ExtendWith( MockitoExtension.class)

public class ProductoServiceTest {

    @Mock
    private ProductoRepositories productoRepositories;

    @InjectMocks
    private ProductoServiceImpl productoServiceImpl;

    private Producto producto;

    @BeforeEach
    void setUp() {
    // Inicializar un objeto Producto de ejemplo
    producto = new Producto();
    producto.setId(1L);
    producto.setNombre("Clipper Wahl");
    producto.setDescripcion("Maquina de cortar cabello profesional");
    
   
    producto.setPrecio(new BigDecimal("10000.00"));
    producto.setActivo(true);
}

    @DisplayName("Test para crear un producto")
    @Test
    void testCrearProducto() {
        // Lógica del test para crear un producto
        when(productoRepositories.save(any(Producto.class))).thenReturn(producto);

        Producto productoGuardado = productoServiceImpl.crear(producto);

        assertNotNull(productoGuardado); // Verifica que el producto guardado no sea nulo
        assertThat(productoGuardado.getNombre()).isEqualTo("Clipper Wahl"); // Verifica que el nombre del producto sea correcto
    }


    @DisplayName("Test para obtener un producto por ID")
    @Test
    void testObtenerProductoPorId() {
        // Lógica del test para obtener un producto por ID
        when(productoRepositories.findById(1L)).thenReturn(Optional.of(producto));

        Producto productoObtenido = productoServiceImpl.obtenerId(1L);

        assertNotNull(productoObtenido); // Verificamos que el Optional contiene un valor.
        assertEquals("Clipper Wahl", productoObtenido.getNombre());
    }

    @DisplayName("Test para listar productos")
    @Test
    void testListarProductos(){
        Producto producto2= new Producto();
        producto2.setId(2L);
        producto2.setNombre("Tijera Profesional");
        when(productoRepositories.findAll()).thenReturn(List.of(producto, producto2));

        List<Producto> listarProductos = productoServiceImpl.listarProductos();

        assertNotNull(listarProductos);
        assertEquals(2, listarProductos.size());
   

    }

    @DisplayName("Test para eliminar un producto")
    @Test
   void testEliminarProducto() {
    // Given (Dado): Preparamos el escenario
    long productoId = 1L;

    // PASO 1: Le decimos al mock que el producto SÍ existe.
    when(productoRepositories.existsById(productoId)).thenReturn(true);

    doNothing().when(productoRepositories).deleteById(productoId);
    productoServiceImpl.eliminar(productoId); 
    verify(productoRepositories, times(1)).deleteById(productoId);
}

}
