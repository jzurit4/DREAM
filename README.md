PZDREAM - Tienda de Tecnología (E-commerce Full Stack)
Este proyecto es la migración y actualización de una tienda online de tecnología a React.js en el frontend, complementada con un backend real basado en microservicios Spring Boot (productos + autenticación) desplegado en AWS EC2.

Originalmente construida en HTML/CSS/JS básico y refactorizada primero a una SPA con persistencia en localStorage, la plataforma evolucionó a una arquitectura full stack: el frontend consume APIs REST para catálogo, autenticación y usuarios, mientras mantiene localStorage para estado puramente del cliente (carrito, sesión visual, preferencias).

Arquitectura del Sistema
┌────────────────────────┐         ┌──────────────────────────┐
│  Frontend React (SPA)  │ ──────▶ │  backend (productos)     │
│  Vite + React Router   │         │  Spring Boot · :8081     │
│  Consumido vía Axios   │         │  /api/productos          │
└────────────────────────┘         └──────────────────────────┘
            │
            │                        ┌──────────────────────────┐
            └──────────────────────▶ │  auth-service            │
                                     │  Spring Boot · :8082     │
                                     │  /api/auth, /api/usuarios│
                                     │  JWT + Spring Security   │
                                     └──────────────────────────┘
                                     
Frontend: React 19 + Vite + React Router DOM 7.

Backend de productos: Spring Boot 4.1.2 + Spring Data JPA + H2.

Servicio de autenticación: Spring Boot 4.1.2 + Spring Security + JWT (jjwt 0.12.6) + H2.

Infraestructura: Backend desplegado en una instancia AWS EC2. El frontend apunta a los servicios mediante variables de entorno configurables.

--Características Principales--

Para Clientes (Tienda)
Catálogo Interactivo: Visualización de productos con filtros dinámicos por categoría y buscador en tiempo real (datos servidos desde backend).

Buscador con Preview: Barra de búsqueda en el inicio que muestra un autocompletado con imágenes y precios de los productos.

Detalle del Producto: Página individual con especificaciones técnicas, cálculo automático de descuentos y botón de compra.

Carrito de Compras: Gestión de productos añadidos (modificar cantidades, eliminar, vaciar). Persiste en el navegador (localStorage).

Checkout Realista: Proceso de pago que requiere inicio de sesión, autocompleta los datos del cliente, valida la existencia del correo y bloquea la edición del mismo.

Autenticación Real con JWT: Registro con validación de formato de teléfono, correo único y contraseña segura. Login contra el auth-service, que emite un JSON Web Token que el frontend adjunta en cada petición protegida.

Contacto y Foro: Sección comunitaria donde los usuarios pueden publicar dudas o recomendaciones (requiere inicio de sesión).

--Para Administradores (Panel Admin)--

Acceso Restringido: Inicio de sesión independiente para el administrador (rol ROLE_ADMIN en el JWT).

Dashboard: Estadísticas en tiempo real con accesos rápidos a todas las secciones.

Órdenes y Boletas: Historial de compras reales generadas por los clientes.

Gestión de Productos (CRUD): Crear, leer, actualizar y eliminar productos contra backend (/api/productos). Reabastecimiento y alertas de stock crítico (< 5 unidades o agotado).

Gestión de Categorías (CRUD): Creación y edición de las categorías que alimentan el catálogo público.

Gestión de Usuarios: CRUD completo contra auth-service (/api/usuarios, protegido por ROLE_ADMIN) e historial de compras por cliente.

Reportes Dinámicos: Ingresos, ticket promedio, valor de inventario, ventas por categoría y alertas de bajo stock.

Perfil de Administrador: Opción para reiniciar la tienda por completo.

Tecnologías Utilizadas
--Frontend--
React 19	Framework principal para la construcción de interfaces basadas en componentes.
Vite 8	Empaquetador y entorno de desarrollo ultrarrápido.
React Router DOM 7	Enrutamiento dinámico del lado del cliente (SPA).
Context API	Gestión del estado global (Auth, Cart, Products, Users, Categories, Orders).
localStorage	Persistencia del lado del cliente (carrito, sesión, preferencias).
Bootstrap 5.3	Framework CSS para un diseño responsivo y adaptativo.
Font Awesome 6	Iconografía del sitio web.

--Backend--
Spring Boot 4.1.2	Framework base de ambos microservicios (productos y autenticación).
Java 21	Versión de JDK requerida.
Spring Web MVC	Exposición de APIs REST.
Spring Data JPA	Persistencia de entidades (Producto, Usuario) contra H2.
Spring Security	Protección de endpoints, autenticación y autorización por roles.
JWT (jjwt 0.12.6)	Emisión y validación de tokens de sesión sin estado.
H2 (in-memory)	Base de datos en memoria con consola web (/h2-console).
Hibernate Validator	Validación de DTOs (@NotBlank, @Email, @Size, etc.).
Maven Wrapper (mvnw)	Ejecución reproducible sin requerir Maven instalado.
AWS EC2	Instancia donde corren los servicios en producción/demostración.
Testing
Tecnología	Uso en el Proyecto
Jasmine / Jest	Suite test/backend-api.spec.js que valida los endpoints de productos y auth.
Spring Boot Test	Test de carga de contexto (BackendApplicationTests).
Backend — Servicios y Endpoints
El backend está dividido en dos servicios Spring Boot independientes, cada uno con su propio pom.xml, su puerto y su base H2 en memoria.

1. backend — Servicio de Productos (:8081)
Responsable del catálogo público y del CRUD administrativo de productos.

Método	Endpoint	Descripción
GET	/api/productos	Lista todos los productos.
GET	/api/productos/{id}	Obtiene un producto por ID.
POST	/api/productos	Crea un producto.
PUT	/api/productos/{id}	Actualiza un producto existente.
DELETE	/api/productos/{id}	Elimina un producto.
Seeder: ProductoDataSeeder inserta 16 productos iniciales (notebooks, PCs, SSD, GPU, monitores, RAM, teclados, mouse, procesador) al arrancar si la tabla está vacía.

Las especificaciones técnicas se modelan como Map<String,String> y se persisten en una columna JSON mediante EspecificacionesConverter.

CORS habilitado para http://localhost:5173 (configurable vía app.cors.allowed-origins).

2. auth-service — Autenticación y Usuarios (:8082)
Responsable de registro, login con JWT y CRUD administrativo de usuarios.

Método	Endpoint	Auth requerida	Descripción
POST	/api/auth/registro	No	Registro de cliente. Devuelve 201 con el usuario.
POST	/api/auth/login	No	Login. Devuelve { token, user }.
GET	/api/auth/me	JWT	Devuelve el usuario autenticado.
GET	/api/usuarios	ROLE_ADMIN	Lista todos los usuarios.
GET	/api/usuarios/{id}	ROLE_ADMIN	Obtiene un usuario por ID.
POST	/api/usuarios	ROLE_ADMIN	Crea un usuario.
PUT	/api/usuarios/{id}	ROLE_ADMIN	Actualiza un usuario.
DELETE	/api/usuarios/{id}	ROLE_ADMIN	Elimina un usuario.
Registro (POST /api/auth/registro) valida email único, formato de email, contraseña ≥ 6 caracteres, y crea el usuario con rol ROLE_CLIENTE.

Login (POST /api/auth/login) acepta email o username como identifier. Usa AuthenticationManager de Spring Security y emite un JWT firmado (HS256, expiración 1 h).

Roles disponibles: ROLE_CLIENTE, ROLE_ADMIN.

Seeder de usuarios (DataSeeder):

admin / admin123 (rol ROLE_ADMIN)

cliente@pzdream.cl / cliente123 (rol ROLE_CLIENTE)

JWT: filtro JwtAuthFilter intercepta cada request, valida el token y carga el Authentication con el rol embebido en el claim.

CORS: configurado igual que el servicio de productos.

Despliegue en AWS EC2
Los dos servicios Spring Boot y (opcionalmente) el build estático del frontend se despliegan en una instancia EC2. Consideraciones operativas:

Puertos de los servicios (por defecto):

Productos: 8081

Autenticación: 8082

Configuración del frontend: la URL base de cada API se define por variable de entorno, por ejemplo:

env
VITE_API_PRODUCTOS=http://<EC2_PUBLIC_HOST>:8081
VITE_API_AUTH=http://<EC2_PUBLIC_HOST>:8082
Security Group: debe permitir tráfico entrante en 8081 y 8082 (o los puertos configurados) además del puerto del frontend.

Persistencia: ambos servicios usan H2 en memoria, por lo que los datos se reinician al reiniciar el proceso. Ideal para demo; para producción se recomienda migrar a una base persistente (RDS, PostgreSQL, etc.).

Secretos: el secreto JWT se inyecta vía variable de entorno:

env
APP_JWT_SECRET=<secreto-largo-y-aleatorio>
El valor por defecto del repo (dev-only-pzdream-jwt-secret-...) no debe usarse en producción.

CORS: si el frontend se sirve desde un dominio distinto al de los servicios, actualizar app.cors.allowed-origins en ambos application.properties (o vía variable de entorno) para incluir la URL pública del frontend.

Persistencia de Datos
Backend (H2 en memoria)
Servicio	Entidad	Tabla	Notas
backend	Producto	productos	Especificaciones como JSON (converter dedicado).
auth-service	Usuario	usuarios	Password hasheado con BCrypt, email y username únicos.
Consolas H2 disponibles en /h2-console de cada servicio (JDBC URL: jdbc:h2:mem:pzdreamdb y jdbc:h2:mem:authdb, usuario sa, sin password).

Frontend (localStorage)
El frontend mantiene persistencia local para estado que no pertenece al backend:

Contexto / Clave	Propósito
pz_carrito	Productos en el carrito de compras.
pz_user / pz_admin	Sesión visual del cliente y del administrador.
pz_categorias	Categorías para filtros del catálogo público.
Los datos de productos, usuarios y sesiones JWT viven en el backend y son consultados por API.

Estructura del Proyecto
text
.
├── src/                          # Frontend React
│   ├── assets/css/               # Hojas de estilo modularizadas
│   ├── components/
│   │   ├── admin/                # AdminLayout, AdminCard
│   │   ├── layout/               # Navbar, Footer, Layout
│   │   └── productos/            # ProductCard, ProductCarousel, MiniCard
│   ├── context/                  # Auth, Cart, Products, Users, Categories, Orders
│   ├── data/                     # Datos semilla (productos.js) — fallback local
│   ├── hooks/                    # useLocalStorage, useFilteredProducts
│   ├── pages/                    # Vistas principales
│   │   └── admin/                # CRUD Productos, Usuarios, Categorías, Órdenes, Reportes
│   ├── utils/                    # format.js (formato CLP)
│   ├── App.jsx                   # Configuración de rutas
│   └── main.jsx                  # Punto de entrada y proveedores
│
├── backend/                      # Microservicio de productos (Spring Boot)
│   ├── pom.xml
│   └── src/main/java/cl/pzdream/backend/
│       ├── BackendApplication.java
│       ├── config/               # CorsConfig, ProductoDataSeeder
│       ├── controller/           # ProductoController
│       ├── model/                # Producto, EspecificacionesConverter
│       ├── repository/           # ProductoRepository
│       └── service/              # ProductoService
│
├── auth-service/                 # Microservicio de autenticación (Spring Boot)
│   ├── pom.xml
│   └── src/main/java/cl/pzdream/auth/
│       ├── AuthServiceApplication.java
│       ├── config/               # CorsConfig, DataSeeder, GlobalExceptionHandler, SecurityConfig
│       ├── controller/           # AuthController, UsuarioController
│       ├── dto/                  # AuthResponse, LoginRequest, RegisterRequest, Usuario*
│       ├── model/                # Usuario, Role
│       ├── repository/           # UsuarioRepository
│       ├── security/             # JwtAuthFilter, JwtService, UserDetailsServiceImpl
│       └── service/              # AuthService, UsuarioService
│
├── test/backend-api.spec.js      # Suite de integración de los endpoints REST
├── pom.xml                       # POM raíz (backend)
├── mvnw / mvnw.cmd               # Maven Wrapper
└── .mvn/wrapper/                 # Configuración del wrapper
Ejecución Local
Frontend
bash
npm install
npm run dev
# http://localhost:5173
Backend de productos
bash
cd backend   # o raíz si es el único POM activo
./mvnw spring-boot:run
# http://localhost:8081/api/productos
Auth Service
bash
cd auth-service
./mvnw spring-boot:run
# http://localhost:8082/api/auth
Tests de integración
Con ambos servicios levantados:

bash
npm test -- test/backend-api.spec.js
La suite valida:

Listado, detalle, 404, creación, actualización y eliminación de productos.

Registro, rechazo de duplicados, login con JWT y validación del token en /api/auth/me.

Nota: los tests asumen los servicios en :8183 (productos) y :8184 (auth). Ajustar las constantes PRODUCTOS_API y AUTH_API o los puertos del despliegue antes de ejecutar.

Credenciales de Demostración
Rol	Identificador	Contraseña
Admin	admin	admin123
Cliente	cliente@pzdream.cl	cliente123
Cambiar estas credenciales antes de cualquier despliegue público.

Seguridad — Consideraciones
Contraseñas: almacenadas como hash BCrypt (nunca en texto plano).

JWT: firmados con HS256; el secreto debe rotarse y no versionarse.

CORS: restringido por origen; actualizar al dominio productivo.

Endpoints administrativos: /api/usuarios/** exige ROLE_ADMIN; el frontend debe enviar Authorization: Bearer <token>.

H2 Console: habilitada para desarrollo; deshabilitar (spring.h2.console.enabled=false) antes de exponer el servicio en EC2.
