package com.backend.barbershop.services;

import java.util.List;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.backend.barbershop.entities.Usuario;

public interface UsuarioService {

    Usuario crear(Usuario usuario);
    Usuario obtenerId(Long id);
    // Buscar usuario por email (necesario para autenticación)
    Usuario obtenerPorEmail(String email);
    List<Usuario> listarUsuarios();
    void eliminar(Long id);
    Usuario actualizar(Long id, Usuario usuarioActualizado);
    Usuario desactivarUsuario(Long id);
    UserDetails loadUserByUsername(String email) throws UsernameNotFoundException;

}
