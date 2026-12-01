package cl.pzdream.contacto.service;

import cl.pzdream.contacto.model.PublicacionContacto;
import cl.pzdream.contacto.model.RespuestaContacto;
import cl.pzdream.contacto.repository.PublicacionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ContactoService {

    private final PublicacionRepository repository;

    public ContactoService(PublicacionRepository repository) {
        this.repository = repository;
    }

    public List<PublicacionContacto> listarTodas() {
        return repository.findAllByOrderByIdDesc();
    }

    public PublicacionContacto crearPublicacion(PublicacionContacto post) {
        return repository.save(post);
    }

    public PublicacionContacto agregarRespuesta(Long postId, RespuestaContacto respuesta) {
        PublicacionContacto post = repository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Publicación no encontrada: " + postId));
        respuesta.setPublicacion(post);
        post.getReplies().add(respuesta);
        return repository.save(post);
    }

    public void eliminarPublicacion(Long id) {
        repository.deleteById(id);
    }
}