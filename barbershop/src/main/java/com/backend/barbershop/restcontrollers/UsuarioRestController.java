package com.backend.barbershop.restcontrollers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.backend.barbershop.dto.LoginRequest;
import com.backend.barbershop.dto.LoginResponse;
import com.backend.barbershop.entities.Usuario;
import com.backend.barbershop.services.UsuarioServiceImpl;


@CrossOrigin// Permitir solicitudes desde cualquier origen
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioRestController {

   
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    UsuarioServiceImpl usuarioService;

    @PostMapping  
    public ResponseEntity <Usuario> usuario( @RequestBody Usuario usuario){  // Mapea el cuerpo de la solicitud a un objeto Usuario
        Usuario nuevoUsuario = usuarioService.crear(usuario);
        return ResponseEntity.ok( nuevoUsuario );
    }
    
     @GetMapping ( "/{id}")
     public ResponseEntity <Usuario> obtenerUsuarioId( @PathVariable Long id){  // Mapea la variable de ruta {id} 
        Usuario usuario = usuarioService.obtenerId(id);
        return ResponseEntity.ok( usuario);
    }
    
     @GetMapping
    public ResponseEntity<List<Usuario>> listarUsuarios() {  // Lista todos los usuarios
        List<Usuario> usuarios = usuarioService.listarUsuarios();
        return ResponseEntity.ok(usuarios);
    }
    @DeleteMapping ( "/{id}")
    public ResponseEntity<Void> eliminarUsuario(@PathVariable Long id) {       // Elimina un usuario por ID
        usuarioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
    @PutMapping("/{id}")
    public ResponseEntity<Usuario> actualizarUsuario(@PathVariable Long id, @RequestBody Usuario usuarioActualizado) {  // Actualiza un usuario por ID
        Usuario usuario = usuarioService.actualizar(id, usuarioActualizado);
        return ResponseEntity.ok(usuario);
    }
    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<Usuario> desactivar(@PathVariable Long id) {  // Nuevo endpoint para desactivar un usuario
        return ResponseEntity.ok(usuarioService.desactivarUsuario(id));
    }

    // Endpoint de login: valida credenciales y retorna datos del usuario (sin password)
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest) {
        try {
            System.out.println("Intentando login con: " + loginRequest.getEmail());
            
            Usuario usuario = usuarioService.obtenerPorEmail(loginRequest.getEmail());

            if (usuario == null) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas");
            }

            // 1. VALIDACIÓN DE PASSWORD (USANDO BCRYPT)
            // passwordEncoder.matches(textoPlano, hashEnBaseDeDatos)
            if (!passwordEncoder.matches(loginRequest.getPassword(), usuario.getPassword())) {
                // Si tus passwords en BD NO están encriptadas todavía, usa el .equals antiguo temporalmente
                // Pero lo ideal es usar matches
                System.out.println("Password incorrecta para: " + loginRequest.getEmail());
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas");
            }

            // 2. VALIDACIÓN DE ROL (MÁS FLEXIBLE)
            String rol = usuario.getRol();
            System.out.println("Rol del usuario en BD: " + rol);

            // Aceptamos "ADMIN" o "ROLE_ADMIN" para evitar errores tontos
            if (rol == null || (!rol.equalsIgnoreCase("ADMIN") && !rol.equalsIgnoreCase("ROLE_ADMIN"))) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No autorizado: se requiere rol ADMIN");
            }

            LoginResponse resp = new LoginResponse(usuario.getId(), usuario.getEmail(), usuario.getRol(), usuario.getNombre());
            return ResponseEntity.ok(resp);

        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (Exception ex) {
            ex.printStackTrace(); // Imprime el error real en consola
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error en autenticación");
        }
    }
}
