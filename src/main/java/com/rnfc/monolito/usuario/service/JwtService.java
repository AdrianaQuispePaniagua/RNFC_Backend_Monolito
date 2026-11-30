package com.rnfc.monolito.usuario.service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.rnfc.monolito.usuario.model.TipoUsuario;
import com.rnfc.monolito.usuario.model.Usuario;

import io.jsonwebtoken.Jwts;

@Service
public class JwtService {
    @Value("${jwt.secret}")
    private String secret;

    // Vigencia del token: 8 horas por defecto, como la sesión de la app
    @Value("${jwt.duracion-segundos:28800}")
    private long duracionSegundos;

    public String generarToken(Usuario usuario) {
        SecretKey key = new SecretKeySpec(
                secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        Instant ahora = Instant.now();

        return Jwts.builder()
                .subject(usuario.getEmail())
                .claim("roles", List.of(obtenerRol(usuario.getIdTipoUsuario())))
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plusSeconds(duracionSegundos)))
                .signWith(key)
                .compact();
    }

    private String obtenerRol(TipoUsuario tipoUsuario) {
        String nombre = tipoUsuario != null && tipoUsuario.getNombre() != null
                ? tipoUsuario.getNombre().toLowerCase(Locale.ROOT)
                : "";

        if (nombre.contains("admin")) {
            return "ROL_ADM";
        }
        if (nombre.contains("gestor")) {
            return "ROL_GESTOR";
        }
        if (nombre.contains("soporte") || nombre.contains("disciplina")) {
            return "ROL_SOPORTE";
        }
        return "ROL_USUARIO";
    }
}
