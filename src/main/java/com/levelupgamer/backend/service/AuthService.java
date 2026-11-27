package com.levelupgamer.backend.service;

import com.levelupgamer.backend.dto.AuthResponse;
import com.levelupgamer.backend.dto.LoginRequest;
import com.levelupgamer.backend.dto.RegisterRequest;
import com.levelupgamer.backend.exception.BusinessRuleException;
import com.levelupgamer.backend.model.Rol;
import com.levelupgamer.backend.model.Usuario;
import com.levelupgamer.backend.repository.UsuarioRepository;
import com.levelupgamer.backend.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String usernameLimpio = request.username().trim();
        String emailLimpio = request.email().trim().toLowerCase();

        if (usuarioRepository.existsByUsername(usernameLimpio)) {
            throw new BusinessRuleException("El nombre de usuario ya está en uso: " + usernameLimpio);
        }
        if (usuarioRepository.existsByEmail(emailLimpio)) {
            throw new BusinessRuleException("El correo ya está registrado: " + emailLimpio);
        }

        Usuario nuevo = new Usuario(
                usernameLimpio,
                emailLimpio,
                passwordEncoder.encode(request.password()),
                request.nombreCompleto().trim(),
                Rol.USER
        );

        Usuario guardado = usuarioRepository.save(nuevo);
        UserDetails userDetails = toUserDetails(guardado);
        String token = jwtService.generateToken(userDetails, guardado.getRol().name());

        return new AuthResponse(
                token,
                "Bearer",
                guardado.getUsername(),
                guardado.getNombreCompleto(),
                guardado.getRol().name()
        );
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String usernameLimpio = request.username().trim();

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(usernameLimpio, request.password())
        );

        Usuario usuario = usuarioRepository.findByUsername(usernameLimpio)
                .orElseThrow(() -> new BusinessRuleException("Credenciales inválidas"));

        UserDetails userDetails = toUserDetails(usuario);
        String token = jwtService.generateToken(userDetails, usuario.getRol().name());

        return new AuthResponse(
                token,
                "Bearer",
                usuario.getUsername(),
                usuario.getNombreCompleto(),
                usuario.getRol().name()
        );
    }

    private UserDetails toUserDetails(Usuario u) {
        return User.withUsername(u.getUsername())
                .password(u.getPassword())
                .roles(u.getRol().name())
                .build();
    }
}