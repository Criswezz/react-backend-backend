package com.backend.barbershop.security.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtService jwtService; // O JwtUtils, según como se llame tu clase

    @Autowired
    private UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        System.out.println("🔍 [FILTRO] Interceptando petición a: " + request.getRequestURI());

        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String userEmail;

        // 1. Validar si hay token en el header
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            System.out.println("⚠️ [FILTRO] No hay token o no empieza con Bearer. Pasando al siguiente filtro.");
            filterChain.doFilter(request, response);
            return;
        }

        // 2. Extraer el token
        jwt = authHeader.substring(7);
        System.out.println("🔑 [FILTRO] Token recibido: " + jwt.substring(0, 10) + "...");

        // 3. Extraer el email del token
        try {
            // Ajusta este método si en tu JwtService se llama diferente (ej: extractUsername)
            userEmail = jwtService.extractUsername(jwt); 
            System.out.println("👤 [FILTRO] Usuario en token: " + userEmail);
        } catch (Exception e) {
            System.out.println("❌ [FILTRO] Error extrayendo usuario del token: " + e.getMessage());
            filterChain.doFilter(request, response);
            return;
        }

        // 4. Autenticar en el contexto
        if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);

            // Ajusta este método si en tu JwtService se llama diferente (ej: isTokenValid)
            if (jwtService.validateToken(jwt, userDetails)) { 
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                
                // AQUI ES DONDE SE ABRE LA PUERTA
                SecurityContextHolder.getContext().setAuthentication(authToken);
                System.out.println("✅ [FILTRO] Usuario autenticado con éxito en Spring Security");
            } else {
                System.out.println("❌ [FILTRO] El token NO es válido según JwtService");
            }
        }

        filterChain.doFilter(request, response);
    }
}