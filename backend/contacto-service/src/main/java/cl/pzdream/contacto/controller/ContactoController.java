package cl.pzdream.contacto.controller;

import cl.pzdream.contacto.model.PublicacionContacto;
import cl.pzdream.contacto.model.RespuestaContacto;
import cl.pzdream.contacto.service.ContactoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contacto")
public class ContactoController {

    private final ContactoService contactoService;

    public ContactoController(ContactoService contactoService) {
        this.contactoService = contactoService;
    }

    @GetMapping
    public List<PublicacionContacto> obtenerPublicaciones() {
        return contactoService.listarTodas();
    }

    @PostMapping
    public PublicacionContacto crearPublicacion(@RequestBody PublicacionContacto post) {
        return contactoService.crearPublicacion(post);
    }

    @PostMapping("/{id}/respuestas")
    public ResponseEntity<PublicacionContacto> responderPublicacion(
            @PathVariable Long id,
            @RequestBody RespuestaContacto respuesta) {
        try {
            return ResponseEntity.ok(contactoService.agregarRespuesta(id, respuesta));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarPublicacion(@PathVariable Long id) {
        contactoService.eliminarPublicacion(id);
        return ResponseEntity.noContent().build();
    }
}