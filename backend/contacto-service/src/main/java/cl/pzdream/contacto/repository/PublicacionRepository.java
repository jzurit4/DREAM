package cl.pzdream.contacto.repository;

import cl.pzdream.contacto.model.PublicacionContacto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PublicacionRepository extends JpaRepository<PublicacionContacto, Long> {
    List<PublicacionContacto> findAllByOrderByIdDesc();
}