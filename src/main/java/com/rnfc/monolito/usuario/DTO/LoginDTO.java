package com.rnfc.monolito.usuario.DTO;

import com.rnfc.monolito.usuario.model.Usuario;

public record LoginDTO() {

    public record LoginRequestDTO(String email, String password) {
    }

    public record LoginResponseDTO(String token, Usuario usuario) {
    }
}
