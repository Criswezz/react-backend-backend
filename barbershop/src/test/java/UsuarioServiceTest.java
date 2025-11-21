

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;


import com.backend.barbershop.entities.Usuario;

import com.backend.barbershop.repositories.UsuarioRepositories;
import com.backend.barbershop.services.UsuarioServiceImpl;

import java.util.Optional;


import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;








@ExtendWith( MockitoExtension.class)

public class UsuarioServiceTest {


    @Mock
    private UsuarioRepositories usuarioRepositories;
    



    @InjectMocks
    private UsuarioServiceImpl usuarioServiceImpl;

    private Usuario usuario;
  
    @BeforeEach
    void setUp() {
        // Inicializar un objeto Usuario de ejemplo
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNombre("Admin User");
        usuario.setEmail("admin@tienda.com");
        usuario.setPassword("admin123"); // Asume que la contraseña ya está encriptada
        usuario.setRol("ADMIN");
    
    }

    

    

   

    @DisplayName("Test para listar por Id")
    @Test
    void testObtenerUsuarioPorId() {
  
       when(usuarioRepositories.findById(1L)).thenReturn(Optional.of(usuario));


        Usuario usuarioEncontrado = usuarioServiceImpl.obtenerId(1L);

   
        assertNotNull(usuarioEncontrado);
        assertThat(usuarioEncontrado.getId()).isEqualTo(1L);
    }




}

