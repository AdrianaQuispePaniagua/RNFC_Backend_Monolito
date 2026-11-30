package com.rnfc.monolito.usuario.DTO;

import com.rnfc.monolito.usuario.model.Usuario;

/**
 * Respuesta de PUT /api/usuarios/{id}. Si el usuario se editó a sí mismo trae un token nuevo,
 * porque el anterior lleva su correo y su rol de antes; si no, token es null.
 */
public record UsuarioEditadoDTO(Usuario usuario, String token) {
}
