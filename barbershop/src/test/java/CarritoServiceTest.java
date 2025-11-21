

import com.backend.barbershop.entities.Carrito;
import com.backend.barbershop.entities.ItemCarrito;
import com.backend.barbershop.entities.Producto; // Importamos la entidad real
import com.backend.barbershop.entities.Usuario; // Importamos la entidad real
import com.backend.barbershop.repositories.CarritoRepository;
import com.backend.barbershop.repositories.ItemCarritoRepository;
import com.backend.barbershop.repositories.ProductoRepositories;
import com.backend.barbershop.repositories.UsuarioRepositories;
import com.backend.barbershop.services.CarritoServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*; // Importación de AssertJ
import static org.junit.jupiter.api.Assertions.*; // Importación de JUnit

@ExtendWith(MockitoExtension.class)
public class CarritoServiceTest {

    // Repositorios (Mocks)
    @Mock
    private CarritoRepository carritoRepository;
    @Mock
    private ItemCarritoRepository itemCarritoRepository;
    @Mock
    private ProductoRepositories productoRepositories;
    @Mock
    private UsuarioRepositories usuarioRepositories;

    // Servicio a probar (inyectando los mocks)
    @InjectMocks
    private CarritoServiceImpl carritoService;

    // Datos de prueba comunes
    private Usuario usuario;
    private Producto producto;
    private Carrito carrito;
    private ItemCarrito item;

    private final Long ID_USUARIO = 1L;
    private final Long ID_PRODUCTO = 10L;
    private final Long ID_ITEM = 50L;

    @BeforeEach
    void setUp() {
        // 1. Configurar Usuario
        usuario = new Usuario();
        usuario.setId(ID_USUARIO);

        // 2. Configurar Producto
        producto = new Producto();
        producto.setId(ID_PRODUCTO);
        producto.setNombre("Clipper Wahl");
        producto.setPrecio(new BigDecimal("50.00")); // Precio base: 50.00

        // 3. Configurar Carrito (con 1 item de 2 unidades = 100.00)
        carrito = new Carrito();
        carrito.setId(ID_USUARIO);
        carrito.setUsuario(usuario);
        carrito.setTotal(new BigDecimal("100.00"));

        // 4. Configurar ItemCarrito (2 unidades)
        item = new ItemCarrito();
        item.setId(ID_ITEM);
        item.setProducto(producto);
        item.setCantidad(2);
        item.setPrecioUnitario(producto.getPrecio());
        item.setCarrito(carrito);

        // 5. Vincular el item al carrito
        Set<ItemCarrito> items = new HashSet<>();
        items.add(item);
        carrito.setItems(items);
    }

    @DisplayName("Test para obtener un carrito por ID de usuario")
    @Test
    void testObtenerCarritoPorUsuario() {
        // Given (Dado que)
        when(carritoRepository.findByUsuarioId(ID_USUARIO)).thenReturn(Optional.of(carrito));

        // When (Cuando)
        Carrito carritoObtenido = carritoService.obtenerCarritoPorUsuario(ID_USUARIO);

        // Then (Entonces)
        assertNotNull(carritoObtenido, "El carrito no debería ser nulo");
        assertThat(carritoObtenido.getId()).isEqualTo(ID_USUARIO);
        verify(carritoRepository, times(1)).findByUsuarioId(ID_USUARIO);
    }

    @DisplayName("Test para lanzar excepción si el carrito no existe")
    @Test
    void testObtenerCarritoPorUsuario_LanzaExcepcion() {
        // Given
        when(carritoRepository.findByUsuarioId(ID_USUARIO)).thenReturn(Optional.empty());

        // When & Then
        // Verificamos que se lanza la excepción esperada (RuntimeException en tu ServiceImpl)
        assertThrows(RuntimeException.class, () -> {
            carritoService.obtenerCarritoPorUsuario(ID_USUARIO);
        }, "Debe lanzar RuntimeException si el carrito no se encuentra");

        verify(carritoRepository, times(1)).findByUsuarioId(ID_USUARIO);
    }

    @DisplayName("Test para agregar un producto nuevo al carrito")
    @Test
    void testAgregarProducto_NuevoItem() {
        // Given: Un producto nuevo que no está en el carrito
        Long idNuevoProducto = 20L;
        int cantidad = 1;
        Producto nuevoProducto = new Producto();
        nuevoProducto.setId(idNuevoProducto);
        nuevoProducto.setNombre("Tijera");
        nuevoProducto.setPrecio(new BigDecimal("30.00"));

        // 1. Encontrar carrito
        when(carritoRepository.findByUsuarioId(ID_USUARIO)).thenReturn(Optional.of(carrito));
        // 2. Encontrar producto
        when(productoRepositories.findById(idNuevoProducto)).thenReturn(Optional.of(nuevoProducto));
        // 3. Verificar que el item NO existe
        when(itemCarritoRepository.findByCarritoIdAndProductoId(ID_USUARIO, idNuevoProducto)).thenReturn(Optional.empty());
        // 4. Guardar el nuevo item
        when(itemCarritoRepository.save(any(ItemCarrito.class))).thenAnswer(i -> i.getArgument(0));
        // 5. Guardar el carrito (para actualizar el total)
        when(carritoRepository.save(any(Carrito.class))).thenReturn(carrito);

        // When
        Carrito carritoActualizado = carritoService.agregarProducto(ID_USUARIO, idNuevoProducto, cantidad);

        // Then
        assertNotNull(carritoActualizado);
        // Verificamos que se llamó a guardar el item y el carrito
        verify(itemCarritoRepository, times(1)).save(any(ItemCarrito.class));
        verify(carritoRepository, times(1)).save(carrito);
    }

    @DisplayName("Test para actualizar la cantidad de un item existente")
    @Test
    void testAgregarProducto_ActualizarCantidad() {
        // Given: Agregamos 3 unidades MÁS al item existente (que ya tiene 2)
        int cantidadAAgregar = 3;
        int cantidadFinalEsperada = 5; // 2 (iniciales) + 3 (agregadas)

        // 1. Encontrar carrito
        when(carritoRepository.findByUsuarioId(ID_USUARIO)).thenReturn(Optional.of(carrito));
        // 2. Encontrar producto
        when(productoRepositories.findById(ID_PRODUCTO)).thenReturn(Optional.of(producto));
        // 3. Verificar que el item SÍ existe
        when(itemCarritoRepository.findByCarritoIdAndProductoId(ID_USUARIO, ID_PRODUCTO)).thenReturn(Optional.of(item));
        // 4. Guardar el item actualizado
        when(itemCarritoRepository.save(any(ItemCarrito.class))).thenReturn(item);
        // 5. Guardar el carrito (actualizar total)
        when(carritoRepository.save(any(Carrito.class))).thenReturn(carrito);

        // When
        Carrito carritoActualizado = carritoService.agregarProducto(ID_USUARIO, ID_PRODUCTO, cantidadAAgregar);

        // Then
        assertNotNull(carritoActualizado);
        // Usamos AssertJ para verificar el contenido
        assertThat(item.getCantidad()).isEqualTo(cantidadFinalEsperada);
        // Verificamos que se guardó el item y el carrito
        verify(itemCarritoRepository, times(1)).save(item);
        verify(carritoRepository, times(1)).save(carrito);
    }


    @DisplayName("Test para eliminar un item del carrito")
    @Test
    void testEliminarItem() {
        // Given
        // 1. Encontrar el item
        when(itemCarritoRepository.findById(ID_ITEM)).thenReturn(Optional.of(item));
        // 2. Mockear la eliminación (método void)
        doNothing().when(itemCarritoRepository).delete(item);
        // 3. Mockear el guardado del carrito (para actualizar total)
        when(carritoRepository.save(any(Carrito.class))).thenReturn(carrito);
        
        // Simular que el service remueve el item de la lista (para el cálculo de total)
        // Esto es importante porque el mock de delete no altera el objeto 'carrito'
        carrito.getItems().remove(item);

        // When
        carritoService.eliminarItem(ID_ITEM);

        // Then
        // Verificamos que el método delete fue llamado en el repositorio
        verify(itemCarritoRepository, times(1)).delete(item);
        // Verificamos que el carrito se guardó (para actualizar el total)
        verify(carritoRepository, times(1)).save(carrito);
        // Verificamos que el total se recalculó (a 0, porque era el único item)
        assertThat(carrito.getTotal()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @DisplayName("Test para vaciar el carrito")
    @Test
    void testVaciarCarrito() {
        // Given
        // 1. Encontrar el carrito
        when(carritoRepository.findByUsuarioId(ID_USUARIO)).thenReturn(Optional.of(carrito));
        // 2. Mockear la eliminación de todos los items (método void)
        doNothing().when(itemCarritoRepository).deleteAll(carrito.getItems());
        // 3. Mockear el guardado del carrito (para poner total a CERO)
        when(carritoRepository.save(any(Carrito.class))).thenReturn(carrito);

        // When
        carritoService.vaciarCarrito(ID_USUARIO);

        // Then
        verify(itemCarritoRepository, times(1)).deleteAll(carrito.getItems());
        verify(carritoRepository, times(1)).save(carrito);
        
        // La lógica del servicio también limpia el Set y pone el total a CERO
        assertThat(carrito.getItems()).isEmpty();
        assertThat(carrito.getTotal()).isEqualByComparingTo(BigDecimal.ZERO);
    }
}