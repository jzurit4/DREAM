package cl.pzdream.auth.service;

import cl.pzdream.auth.dto.UsuarioRequest;
import cl.pzdream.auth.dto.UsuarioResponse;
import cl.pzdream.auth.model.Role;
import cl.pzdream.auth.model.Usuario;
import cl.pzdream.auth.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return repo.findAll().stream().map(UsuarioResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Long id) {
        return UsuarioResponse.from(buscar(id));
    }

    public UsuarioResponse crear(UsuarioRequest req) {
        if (repo.existsByEmail(req.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El email ya está registrado");
        }
        if (req.username() != null && !req.username().isBlank() && repo.existsByUsername(req.username())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El nombre de usuario ya está registrado");
        }
        if (req.password() == null || req.password().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña es obligatoria");
        }

        Usuario usuario = new Usuario();
        aplicar(usuario, req, true);
        return UsuarioResponse.from(repo.save(usuario));
    }

    public UsuarioResponse actualizar(Long id, UsuarioRequest req) {
        Usuario usuario = buscar(id);
        repo.findByEmail(req.email()).filter(otro -> !otro.getId().equals(id)).ifPresent(otro -> {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El email ya está registrado");
        });
        if (req.username() != null && !req.username().isBlank()) {
            repo.findByUsername(req.username()).filter(otro -> !otro.getId().equals(id)).ifPresent(otro -> {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "El nombre de usuario ya está registrado");
            });
        }
        aplicar(usuario, req, false);
        return UsuarioResponse.from(repo.save(usuario));
    }

    public void eliminar(Long id) {
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado");
        }
        repo.deleteById(id);
    }

    private Usuario buscar(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    private void aplicar(Usuario usuario, UsuarioRequest req, boolean nuevo) {
        usuario.setNombre(req.nombre());
        usuario.setEmail(req.email());
        usuario.setUsername(req.username());
        if (req.password() != null && !req.password().isBlank()) {
            usuario.setPasswordHash(encoder.encode(req.password()));
        }
        if (nuevo && (req.password() == null || req.password().isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña es obligatoria");
        }
        if (req.role() != null) {
            usuario.setRole(req.role());
        } else if (nuevo) {
            usuario.setRole(Role.ROLE_CLIENTE);
        }
        usuario.setTelefono(req.telefono());
        usuario.setDireccion(req.direccion());
        if (req.activo() != null) {
            usuario.setActivo(req.activo());
        }
    }
}
