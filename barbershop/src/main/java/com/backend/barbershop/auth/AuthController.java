package com.backend.barbershop.auth;

import com.backend.barbershop.dto.LoginRequest;
import com.backend.barbershop.entities.Usuario;
import com.backend.barbershop.security.jwt.JwtService;
import com.backend.barbershop.services.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UsuarioService usuarioService; // Para buscar el usuario por email

    @Autowired
    private PasswordEncoder passwordEncoder; // Para comparar contraseñas

    @Autowired
    private JwtService jwtService; // Para generar el token


    @GetMapping("/encriptar/{texto}")
    public String encriptar(@PathVariable String texto) {
    return passwordEncoder.encode(texto) ;
    }


  @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        System.out.println("--- INTENTO DE LOGIN ---");
        System.out.println("1. Email recibido: " + request.getEmail());
        System.out.println("2. Password recibido: " + request.getPassword());
        // ... dentro del método login, antes de verificar ...
        System.out.println("--- DEBUG HASH ---");
        String hashGenerado = passwordEncoder.encode("cris123");
        System.out.println("Hash generado por el sistema para 'cris123': " + hashGenerado);
// ...

        try {
            // 1. Buscar usuario
            Usuario usuario = usuarioService.obtenerPorEmail(request.getEmail());
            
            System.out.println("3. Usuario encontrado en BD: " + usuario.getEmail());
            System.out.println("4. Hash en BD: " + usuario.getPassword());

            // 2. Verificar contraseña
            boolean coincide = passwordEncoder.matches(request.getPassword(), usuario.getPassword());
            System.out.println("5. ¿Coinciden las contraseñas?: " + coincide);

            if (!coincide) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Contraseña incorrecta (Falló la comparación)");
            }

            // 3. Generar Token
            String token = jwtService.generateToken(usuario.getEmail());
            
            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("usuarioId", usuario.getId());
            response.put("email", usuario.getEmail());
            response.put("rol", usuario.getRol());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            System.out.println("❌ ERROR EN LOGIN: " + e.getMessage());
            e.printStackTrace(); // Esto imprimirá el error real en la consola
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Error: " + e.getMessage());
        }
    }
}


