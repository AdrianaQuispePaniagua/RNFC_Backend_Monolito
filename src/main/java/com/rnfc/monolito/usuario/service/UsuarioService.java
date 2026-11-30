package com.rnfc.monolito.usuario.service;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.rnfc.monolito.jugador.repository.JugadorRepository;
import com.rnfc.monolito.usuario.model.TipoUsuario;
import com.rnfc.monolito.usuario.model.Usuario;
import com.rnfc.monolito.usuario.repository.TipoUsuarioRepository;
import com.rnfc.monolito.usuario.repository.UsuarioRepository;

@Service
public class UsuarioService {

    // Tipo que recibe quien se registra por su cuenta (ver SeedersService.CUENTAS_PRUEBA)
    public static final String TIPO_USUARIO_COMUN = "USUARIO COMUN";
    public static final int LARGO_MINIMO_PASSWORD = 8;
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private TipoUsuarioRepository tipoUsuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JugadorRepository jugadorRepository;

    public List<Usuario> ListaUsuario (){
        return this.usuarioRepository.findAll();
    }

    public Usuario obtenerUsuarioPorId(Integer id){
        return this.usuarioRepository.findById(id)
        .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
    }

    /** Alta hecha por un administrador: el tipo de usuario viene en el cuerpo. */
    public Usuario crearUsuario(Usuario usuario){
        if (usuario.getIdTipoUsuario() == null || usuario.getIdTipoUsuario().getIdTipoUsuario() == null) {
            throw new IllegalArgumentException("Error: Debe proporcionar un idTipoUsuario.");
        }
        Integer idBuscado = usuario.getIdTipoUsuario().getIdTipoUsuario();
        TipoUsuario tipo = tipoUsuarioRepository.findById(idBuscado)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Error: El usuario no se ha creado. El tipo de usuario con ID " + idBuscado + " no es válido o no existe."));
        return guardarNuevo(usuario, tipo);
    }

    /**
     * Registro público: siempre queda como usuario común, aunque el cuerpo traiga otro tipo.
     * Así nadie puede crearse una cuenta de administrador o gestor.
     */
    public Usuario registrarUsuario(Usuario usuario) {
        TipoUsuario comun = tipoUsuarioRepository.findAll().stream()
                .filter(tipo -> tipo.getNombre() != null
                        && tipo.getNombre().trim().equalsIgnoreCase(TIPO_USUARIO_COMUN))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Falta el tipo de usuario " + TIPO_USUARIO_COMUN));
        return guardarNuevo(usuario, comun);
    }

    private Usuario guardarNuevo(Usuario usuario, TipoUsuario tipo) {
        String email = normalizarEmail(usuario.getEmail());
        if (this.usuarioRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado.");
        }
        validarPassword(usuario.getPassword());
        usuario.setIdUsuario(null);
        usuario.setEmail(email);
        usuario.setIdTipoUsuario(tipo);
        usuario.setEstado(true);
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        return this.usuarioRepository.save(usuario);
    }

    /**
     * Edita nombres, correo y, si viene, la contraseña. Solo un administrador puede cambiar el
     * tipo de usuario. Si cambia el correo, los jugadores creados con el anterior pasan al nuevo
     * (de ese correo depende quién puede editarlos).
     */
    @Transactional
    public Usuario editarUsuario(Integer idUsuario, Usuario usuario, boolean puedeCambiarTipo) {
        Usuario usuarioExistente = this.usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        if (usuario.getIdTipoUsuario() != null && usuario.getIdTipoUsuario().getIdTipoUsuario() != null) {
            Integer idBuscado = usuario.getIdTipoUsuario().getIdTipoUsuario();
            Integer idActual = usuarioExistente.getIdTipoUsuario() == null
                    ? null : usuarioExistente.getIdTipoUsuario().getIdTipoUsuario();
            if (!Objects.equals(idBuscado, idActual)) {
                if (!puedeCambiarTipo) {
                    throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                            "Solo un administrador puede cambiar el rol de un usuario.");
                }
                usuarioExistente.setIdTipoUsuario(tipoUsuarioRepository.findById(idBuscado)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Error: El usuario no se ha editado. El tipo de usuario con ID " + idBuscado + " no es válido o no existe.")));
            }
        }

        usuarioExistente.setPrimerNombre(obligatorio(usuario.getPrimerNombre(), "El nombre es obligatorio."));
        usuarioExistente.setSegundoNombre(opcional(usuario.getSegundoNombre()));
        usuarioExistente.setPrimerApellido(obligatorio(usuario.getPrimerApellido(), "El apellido es obligatorio."));
        usuarioExistente.setSegundoApellido(opcional(usuario.getSegundoApellido()));

        String emailAnterior = usuarioExistente.getEmail();
        String email = normalizarEmail(usuario.getEmail());
        if (!email.equalsIgnoreCase(emailAnterior)) {
            if (this.usuarioRepository.existsByEmail(email)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado por otro usuario.");
            }
            usuarioExistente.setEmail(email);
            this.jugadorRepository.actualizarEmailCreador(emailAnterior, email);
        }

        String nuevaPassword = usuario.getPassword();
        if (nuevaPassword != null && !nuevaPassword.isBlank()) {
            validarPassword(nuevaPassword);
            usuarioExistente.setPassword(passwordEncoder.encode(nuevaPassword));
        }

        return this.usuarioRepository.save(usuarioExistente);
    }

    public Usuario findByEmail(String email) {
        return this.usuarioRepository.findByEmail(email);
    }

    // Usuario dueño del token (GET /api/usuarios/me)
    public Usuario obtenerPorEmail(String email) {
        Usuario usuario = this.usuarioRepository.findByEmail(email);
        if (usuario == null) {
            throw new IllegalArgumentException("Usuario no encontrado");
        }
        return usuario;
    }

    public void borrarUsuario (Integer id){

     Usuario usuario = this.usuarioRepository.findById(id)
        .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        this.usuarioRepository.delete(usuario);
    }

    public void cambiarEstadoUsuario(Integer idUsuario, boolean nuevoEstado) {
        Usuario usuarioExistente = this.usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        usuarioExistente.setEstado(nuevoEstado);
        this.usuarioRepository.save(usuarioExistente);
    }

    private static String normalizarEmail(String email) {
        String normalizado = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (!EMAIL.matcher(normalizado).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ingresa un correo electrónico válido.");
        }
        return normalizado;
    }

    private static void validarPassword(String password) {
        if (password == null || password.trim().length() < LARGO_MINIMO_PASSWORD) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La contraseña debe tener al menos " + LARGO_MINIMO_PASSWORD + " caracteres.");
        }
    }

    private static String obligatorio(String valor, String mensaje) {
        if (valor == null || valor.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, mensaje);
        }
        return valor.trim();
    }

    private static String opcional(String valor) {
        return valor == null ? "" : valor.trim();
    }
}
