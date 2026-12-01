package cl.pzdream.contacto.config;

import cl.pzdream.contacto.model.PublicacionContacto;
import cl.pzdream.contacto.repository.PublicacionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class ContactoDataSeeder {

    @Bean
    CommandLineRunner initContacto(PublicacionRepository repo) {
        return args -> {
            if (repo.count() == 0) {
                PublicacionContacto p1 = new PublicacionContacto();
                p1.setType("duda");
                p1.setTitle("Compatibilidad de RAM con Ryzen 7000");
                p1.setContent("¿Es preferible ir por 6000MHz CL30 o la diferencia frente a CL36 es mínima en juegos?");
                p1.setAuthor("Usuario");

                PublicacionContacto p2 = new PublicacionContacto();
                p2.setType("recomendacion");
                p2.setTitle("Build para edición de video por $800.000 CLP");
                p2.setContent("Busco armar un PC optimizado para Premiere Pro y After Effects.");
                p2.setAuthor("Usuario");

                repo.saveAll(List.of(p1, p2));
            }
        };
    }
}