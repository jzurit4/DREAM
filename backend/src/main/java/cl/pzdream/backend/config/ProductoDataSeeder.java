package cl.pzdream.backend.config;

import cl.pzdream.backend.model.Producto;
import cl.pzdream.backend.repository.ProductoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Configuration
public class ProductoDataSeeder {
    @Bean
    CommandLineRunner seedProductos(ProductoRepository repository) {
        return args -> {
            if (repository.count() != 0) return;
            repository.saveAll(List.of(
                    producto("Notebook Gamer", 1299990, null, 15, "notebook", false, "Notebook gamer Intel Core i7 + RTX 4060.", "Procesador", "Intel Core i7-13700H", "RAM", "16GB DDR5", "Almacenamiento", "1TB SSD", "GPU", "RTX 4060 8GB", "Pantalla", "15.6\" 144Hz"),
                    producto("PC Escritorio", 899990, null, 3, "computador", false, "All-in-one 24\" para oficina.", "Procesador", "Intel Core i5-12400", "RAM", "8GB DDR4", "Almacenamiento", "512GB SSD", "Pantalla", "24\" FHD"),
                    producto("SSD 1TB", 149990, null, 25, "disco-duro", false, "SSD NVMe 1TB.", "Capacidad", "1TB", "Interfaz", "M.2 NVMe PCIe 4.0", "Lectura", "5000 MB/s", "Garantía", "5 años"),
                    producto("Tarjeta Gráfica", 499990, null, 0, "tarjeta-grafica", false, "NVIDIA RTX 4060 8GB GDDR6.", "GPU", "RTX 4060", "VRAM", "8GB GDDR6", "Interfaz", "PCIe 4.0", "Consumo", "115W"),
                    producto("Monitor 27\"", 299990, null, 8, "monitor", false, "Monitor curvo 27\" WQHD 165Hz.", "Pantalla", "27\" Curvo", "Resolución", "2560x1440", "Refresco", "165Hz", "Panel", "VA"),
                    producto("Memoria RAM 16GB", 89990, null, 1, "ram", false, "Kit 2x8GB DDR4 3200MHz.", "Capacidad", "16GB (2x8GB)", "Tipo", "DDR4", "Frecuencia", "3200MHz", "Latencia", "CL16"),
                    producto("Teclado Mecánico", 79990, null, 15, "teclado", false, "Teclado mecánico Outemu Red, RGB.", "Switches", "Outemu Red", "Iluminación", "RGB", "Formato", "TKL"),
                    producto("Mouse Inalámbrico", 19990, null, 30, "mouse", false, "Mouse inalámbrico ergonómico 1200 DPI.", "Conexión", "2.4GHz", "DPI", "1200", "Batería", "1 x AA (hasta 12 meses)"),
                    producto("Notebook Gamer", 1049990, 1499990.0, 4, "notebook", true, "HP Victus Ryzen 7 + RTX 4050.", "Procesador", "Ryzen 7 8845HS", "RAM", "16GB DDR5", "GPU", "RTX 4050 6GB", "Pantalla", "15.6\" 144Hz"),
                    producto("PC Escritorio", 1899990, 2599990.0, 2, "computador", true, "Ryzen 7 7800X3D + RTX 4070.", "Procesador", "Ryzen 7 7800X3D", "RAM", "32GB DDR5", "GPU", "RTX 4070 12GB", "Fuente", "750W 80+ Gold"),
                    producto("SSD 1TB", 219490, 249990.0, 10, "disco-duro", true, "Kingston NV3 1TB NVMe.", "Capacidad", "1TB", "Interfaz", "M.2 NVMe PCIe 4.0", "Lectura", "6000 MB/s"),
                    producto("Tarjeta Gráfica", 374990, 499990.0, 5, "tarjeta-grafica", true, "RTX 4060 Ti 8GB.", "GPU", "RTX 4060 Ti", "VRAM", "8GB GDDR6", "Consumo", "160W"),
                    producto("Monitor 27\"", 269990, 299990.0, 0, "monitor", true, "Monitor curvo 1440p 165Hz.", "Pantalla", "27\" Curvo", "Resolución", "2560x1440", "Refresco", "165Hz"),
                    producto("Memoria RAM 16GB", 79190, 89990.0, 20, "ram", true, "2x8GB DDR5 4800MHz.", "Capacidad", "16GB (2x8GB)", "Tipo", "DDR5", "Frecuencia", "4800MHz"),
                    producto("Teclado Mecánico", 65590, 79990.0, 3, "teclado", true, "Teclado mecánico full size RGB.", "Switches", "Outemu Red", "Formato", "Full size", "Reposamuñecas", "Incluido"),
                    producto("Procesador Ryzen", 100190, 129990.0, 7, "procesador", true, "AMD Ryzen 5 7600X, 6 núcleos.", "Núcleos", "6", "Hilos", "12", "Turbo", "5.3GHz", "Socket", "AM5")
            ));
        };
    }

    private Producto producto(String nombre, double precio, Double precioOriginal, int stock,
                              String categoria, boolean oferta, String descripcion, String... specs) {
        Producto producto = new Producto();
        producto.setNombre(nombre);
        producto.setPrecio(precio);
        producto.setPrecioOriginal(precioOriginal);
        producto.setStock(stock);
        producto.setCategoria(categoria);
        producto.setOferta(oferta);
        producto.setDescripcion(descripcion);
        producto.setImagen(imagenPara(categoria, oferta));
        Map<String, String> especificaciones = new HashMap<>();
        for (int i = 0; i + 1 < specs.length; i += 2) {
            especificaciones.put(specs[i], specs[i + 1]);
        }
        producto.setEspecificaciones(especificaciones);
        return producto;
    }

    private String imagenPara(String categoria, boolean oferta) {
        return switch (categoria) {
            case "notebook" -> oferta
                    ? "https://scglobal.cl/4992-large_default/notebook-hp-gamer-victus-15-fb3007la-r7-8845hs-16gb-1tb-r4050-w11h.jpg"
                    : "https://i5.walmartimages.cl/asr/a7dd66c0-f691-4227-8a40-47fec2456f1c.1bb6f0270e2d01383eafa4204eb5a0ff.png?odnHeight=612&odnWidth=612&odnBg=FFFFFF";
            case "computador" -> oferta
                    ? "https://clonesyperifericos.com/wp-content/uploads/2026/08/PC_GAMER_STRIKE.png"
                    : "https://minisitios.ripley.cl/minisitios/icdinamica/2024/09-septiembre/ICD%20computaci%C3%B3n%20110924/AllInOne.jpg";
            case "disco-duro" -> oferta
                    ? "https://centrale.cl/wp-content/uploads/Disco-SSD-1TB-Kingston-NV3-M.2-2230-NVMe-PCIe-4.0-x4-Nand-3D-1.webp"
                    : "https://media.spdigital.cl/thumbnails/products/rz7s3jb4_d0d6821a_thumbnail_4096.jpg";
            case "tarjeta-grafica" -> oferta
                    ? "https://media.spdigital.cl/thumbnails/products/_xv8eamf_253e1f5d_thumbnail_512.jpg"
                    : "https://static.myshop.cl/fotos/3/1/5/3/5/1_1764687802000.png";
            case "monitor" -> oferta
                    ? "https://media.falabella.com/falabellaCL/152191364_01/w=1500,h=1500,fit=cover"
                    : "https://rimage.ripley.cl/home.ripley/Attachment/MKP/8117/MPM10002882701/imagen2-1";
            case "ram" -> oferta
                    ? "https://m.media-amazon.com/images/I/41XJ679agFL._SL500_.jpg"
                    : "https://natcomchile.cl/wp-content/uploads/2021/06/memoria-ram-HyperX-81410057.jpg";
            case "teclado" -> oferta
                    ? "https://static.wixstatic.com/media/19e3c3_ef7569780f3b4a489f4d063817491d71~mv2.jpg/v1/fill/w_560,h_560,al_c,q_80,usm_0.66_1.00_0.01,enc_avif,quality_auto/19e3c3_ef7569780f3b4a489f4d063817491d71~mv2.jpg"
                    : "https://todoclick.cl/6732674-large_default/teclado-mecanico-hibrido-cougar-core-negro-spa.jpg";
            case "mouse" -> "https://fotosol.cl/cdn/shop/products/1-19.jpg?crop=center&height=617&v=1623961130&width=617";
            case "procesador" -> "https://assets.pcfactory.cl/public/foto/46284/2_500.jpg?t=1661280777450";
            default -> "https://via.placeholder.com/300";
        };
    }
}
