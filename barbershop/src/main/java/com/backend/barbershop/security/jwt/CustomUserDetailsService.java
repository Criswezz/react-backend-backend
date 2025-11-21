package com.backend.barbershop.security.jwt;

import com.backend.barbershop.entities.Usuario;
import com.backend.barbershop.repositories.UsuarioRepositories;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepositories usuarioRepo;

    public CustomUserDetailsService(UsuarioRepositories usuarioRepo) {
        this.usuarioRepo = usuarioRepo;
    }

    @Override
    public UserDetails loadUserByUsername(String emailDesdeLogin) throws UsernameNotFoundException {
        // 1. Usamos el método que acabas de crear: findByEmail
        Usuario usuario = usuarioRepo.findByEmail(emailDesdeLogin)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado con email: " + emailDesdeLogin));

        // 2. Convertimos tu Rol (String) a lo que espera Spring Security
        var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRol()));

        // 3. Retornamos el usuario de Spring con tus datos
        return new org.springframework.security.core.userdetails.User(
                usuario.getEmail(),     // Tu identificador (email)
                usuario.getPassword(),  // Tu contraseña (que debe estar encriptada en BD)
                usuario.getActivo(),    // Tu campo 'activo' en lugar de 'enabled'
                true,
                true,
                true,
                authorities
        );
    }
}