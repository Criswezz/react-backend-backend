package com.backend.barbershop.services;

import java.util.Collections;
import java.util.List;
import java.util.Optional; // Asegúrate de tener esta importación si es necesaria, aunque no la usas en este código

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder; // <--- Importación clave
import org.springframework.stereotype.Service;

import com.backend.barbershop.entities.Usuario;
import com.backend.barbershop.repositories.UsuarioRepositories;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    @Autowired
    private UsuarioRepositories usuarioRepositories;
    
    @Autowired
    private PasswordEncoder passwordEncoder; // <--- INYECCIÓN DEL ENCRIPTADOR


    // ----------------------------------------------------------------------
    // 1. CREAR: Encripta la contraseña antes de guardarla.
    // ----------------------------------------------------------------------
    @Override
    public Usuario crear(Usuario usuario){
        // 1. Obtener la contraseña en texto plano (plana)
        String contrasenaPlana = usuario.getPassword();
        
        // 2. Encriptar la contraseña usando BCrypt
        String contrasenaHash = passwordEncoder.encode(contrasenaPlana);
        
        // 3. Sobreescribir la contraseña plana con el hash
        usuario.setPassword(contrasenaHash); 

        return usuarioRepositories.save (usuario);
    }


    @Override
    public Usuario actualizar (Long id, Usuario usuarioActualizado){
        Usuario existente = obtenerId(id);
        
        // Actualizar datos básicos
        existente.setNombre(usuarioActualizado.getNombre());
        existente.setEmail(usuarioActualizado.getEmail());
        existente.setRol(usuarioActualizado.getRol());

        // Manejo de la Contraseña: Solo si se proporciona una nueva (no debe ser null/vacía)
        String nuevaContrasena = usuarioActualizado.getPassword();
        if (nuevaContrasena != null && !nuevaContrasena.isEmpty()) {
            // Encriptar la nueva contraseña
            String contrasenaHash = passwordEncoder.encode(nuevaContrasena);
            existente.setPassword(contrasenaHash);
        }
        // Si la contraseña en 'usuarioActualizado' es null o vacía, se mantiene la existente 
        
        return usuarioRepositories.save(existente);
    }
    
    
    
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepositories.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + email));

        // Mapear el rol del usuario a GrantedAuthority
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
            new SimpleGrantedAuthority("ROLE_" + usuario.getRol().toUpperCase())
        );

        // Devolver un objeto UserDetails (usa la clase User de Spring Security)
        return new org.springframework.security.core.userdetails.User(
            usuario.getEmail(),
            usuario.getPassword(), // Ya está hasheada
            authorities
        );
    }
    

    @Override
    public Usuario obtenerId(Long id) {
        return usuarioRepositories.findById( id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }
    @Override
    public List<Usuario> listarUsuarios(){
        return (List<Usuario>) usuarioRepositories.findAll();
    }

    @Override
    public void eliminar(Long id) {
        if (!usuarioRepositories.existsById(id)) {
            throw new RuntimeException("Categoria no existente");
        }
        usuarioRepositories.deleteById(id);
    
    }
    
  @Override
    public Usuario desactivarUsuario(Long id){
        Usuario usuario = obtenerId(id);
        
        // INTERRUPTOR: Si es true -> false. Si es false -> true.
        usuario.setActivo(!usuario.getActivo()); 
        
        return usuarioRepositories.save(usuario);
    }

    @Override
    public Usuario obtenerPorEmail(String email) {
        return usuarioRepositories.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }
}