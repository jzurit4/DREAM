# PZDREAM — Tienda de Tecnología (E-commerce Full Stack)

![React](https://img.shields.io/badge/React-19-61DAFB?logo=react&logoColor=white)
![Vite](https://img.shields.io/badge/Vite-8-646CFF?logo=vite&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.2-6DB33F?logo=springboot&logoColor=white)
![Java](https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white)
![JWT](https://img.shields.io/badge/Auth-JWT-000000?logo=jsonwebtokens&logoColor=white)
![AWS EC2](https://img.shields.io/badge/Deploy-AWS%20EC2-FF9900?logo=amazonaws&logoColor=white)

Migración y actualización de una tienda online de tecnología a **React.js**, complementada con un **backend real basado en microservicios Spring Boot** (productos + autenticación) desplegado en **AWS EC2**.

Originalmente construida en HTML/CSS/JS básico y refactorizada primero a una SPA con persistencia en `localStorage`, la plataforma evolucionó a una arquitectura full stack: el frontend consume APIs REST para catálogo, autenticación y usuarios, y mantiene `localStorage` solo para el estado puramente del cliente (carrito, sesión visual, preferencias).

---

## Tabla de contenidos

1. [Stack tecnológico](#-stack-tecnológico)
2. [Características principales](#-características-principales)
3. [Backend: servicios y endpoints](#-backend-servicios-y-endpoints)
4. [Estructura del proyecto](#-estructura-del-proyecto)
5. [Ejecución local](#-ejecución-local)
6. [Testing](#-testing)
7. [Despliegue en AWS EC2](#-despliegue-en-aws-ec2)
8. [Persistencia de datos](#-persistencia-de-datos)
9. [Credenciales de demostración](#-credenciales-de-demostración)
10. [Seguridad](#-seguridad)

---

## Stack tecnológico

### Frontend

| Tecnología             | Uso                                                               |
| ---------------------- | ----------------------------------------------------------------- |
| **React 19**           | Construcción de interfaces basadas en componentes                 |
| **Vite 8**             | Empaquetador y entorno de desarrollo ultrarrápido                 |
| **React Router DOM 7** | Enrutamiento dinámico del lado del cliente (SPA)                  |
| **Context API**        | Estado global (Auth, Cart, Products, Users, Categories, Orders)   |
| **localStorage**       | Persistencia del lado del cliente (carrito, sesión, preferencias) |
| **Bootstrap 5.3**      | Diseño responsivo y adaptativo                                    |
| **Font Awesome 6**     | Iconografía                                                       |

### Backend

| Tecnología                 | Uso                                                             |
| -------------------------- | --------------------------------------------------------------- |
| **Spring Boot 4.1.2**      | Framework base de ambos microservicios                          |
| **Java 21**                | Versión de JDK requerida                                        |
| **Spring Web MVC**         | Exposición de APIs REST                                         |
| **Spring Data JPA**        | Persistencia de entidades (`Producto`, `Usuario`) contra H2     |
| **Spring Security**        | Protección de endpoints, autenticación y autorización por roles |
| **JWT (jjwt 0.12.6)**      | Emisión y validación de tokens de sesión sin estado             |
| **H2 (in-memory)**         | Base de datos en memoria con consola web (`/h2-console`)        |
| **Hibernate Validator**    | Validación de DTOs (`@NotBlank`, `@Email`, `@Size`, etc.)       |
| **Maven Wrapper (`mvnw`)** | Ejecución reproducible sin requerir Maven instalado             |
| **AWS EC2**                | Instancia donde corren los servicios en producción/demostración |

### Testing

| Tecnología           | Uso                                                                           |
| -------------------- | ----------------------------------------------------------------------------- |
| **Jasmine / Jest**   | Suite `test/backend-api.spec.js` que valida los endpoints de productos y auth |
| **Spring Boot Test** | Test de carga de contexto (`BackendApplicationTests`)                         |

---

## Características principales

### Para clientes (tienda)

- **Catálogo interactivo:** filtros dinámicos por categoría y buscador en tiempo real (datos servidos desde el backend).
- **Buscador con preview:** autocompletado en el inicio con imágenes y precios de los productos.
- **Detalle del producto:** especificaciones técnicas, cálculo automático de descuentos y botón de compra.
- **Carrito de compras:** modificar cantidades, eliminar y vaciar. Persiste en `localStorage`.
- **Checkout realista:** requiere inicio de sesión, autocompleta los datos del cliente, valida la existencia del correo y bloquea su edición.
- **Autenticación real con JWT:** registro con validación de formato de teléfono, correo único y contraseña segura. El login contra `auth-service` emite un token que el frontend adjunta en cada petición protegida.
- **Contacto y foro:** sección comunitaria para publicar dudas o recomendaciones (requiere inicio de sesión).

### Para administradores (panel admin)

- **Acceso restringido:** inicio de sesión independiente (rol `ROLE_ADMIN` en el JWT).
- **Dashboard:** estadísticas en tiempo real con accesos rápidos a todas las secciones.
- **Órdenes y boletas:** historial de compras reales generadas por los clientes.
- **Gestión de productos (CRUD):** crear, leer, actualizar y eliminar contra `/api/productos`. Incluye reabastecimiento y alertas de stock crítico (< 5 unidades o agotado).
- **Gestión de categorías (CRUD):** creación y edición de las categorías que alimentan el catálogo público.
- **Gestión de usuarios:** CRUD completo contra `auth-service` (`/api/usuarios`, protegido por `ROLE_ADMIN`) e historial de compras por cliente.
- **Reportes dinámicos:** ingresos, ticket promedio, valor de inventario, ventas por categoría y alertas de bajo stock.
- **Perfil de administrador:** opción para reiniciar la tienda por completo.

---

## Backend: servicios y endpoints

El backend está dividido en **dos servicios Spring Boot independientes**, cada uno con su propio `pom.xml`, su puerto y su base H2 en memoria.

### 1. `backend` — Servicio de productos (`:8081`)

Responsable del catálogo público y del CRUD administrativo de productos.

| Método   | Endpoint              | Descripción                     |
| -------- | --------------------- | ------------------------------- |
| `GET`    | `/api/productos`      | Lista todos los productos       |
| `GET`    | `/api/productos/{id}` | Obtiene un producto por ID      |
| `POST`   | `/api/productos`      | Crea un producto                |
| `PUT`    | `/api/productos/{id}` | Actualiza un producto existente |
| `DELETE` | `/api/productos/{id}` | Elimina un producto             |

**Notas:**

- **Seeder:** `ProductoDataSeeder` inserta 16 productos iniciales (notebooks, PCs, SSD, GPU, monitores, RAM, teclados, mouse, procesador) al arrancar si la tabla está vacía.
- **Especificaciones técnicas:** se modelan como `Map<String,String>` y se persisten en una columna JSON mediante `EspecificacionesConverter`.
- **CORS:** habilitado para `http://localhost:5173` (configurable vía `app.cors.allowed-origins`).

### 2. `auth-service` — Autenticación y usuarios (`:8082`)

Responsable de registro, login con JWT y CRUD administrativo de usuarios.

| Método   | Endpoint             | Auth requerida | Descripción                                        |
| -------- | -------------------- | -------------- | -------------------------------------------------- |
| `POST`   | `/api/auth/registro` | No             | Registro de cliente. Devuelve `201` con el usuario |
| `POST`   | `/api/auth/login`    | No             | Login. Devuelve `{ token, user }`                  |
| `GET`    | `/api/auth/me`       | JWT            | Devuelve el usuario autenticado                    |
| `GET`    | `/api/usuarios`      | `ROLE_ADMIN`   | Lista todos los usuarios                           |
| `GET`    | `/api/usuarios/{id}` | `ROLE_ADMIN`   | Obtiene un usuario por ID                          |
| `POST`   | `/api/usuarios`      | `ROLE_ADMIN`   | Crea un usuario                                    |
| `PUT`    | `/api/usuarios/{id}` | `ROLE_ADMIN`   | Actualiza un usuario                               |
| `DELETE` | `/api/usuarios/{id}` | `ROLE_ADMIN`   | Elimina un usuario                                 |

**Notas:**

- **Registro:** valida email único, formato de email y contraseña ≥ 6 caracteres; crea el usuario con rol `ROLE_CLIENTE`.
- **Login:** acepta email o username como `identifier`. Usa `AuthenticationManager` de Spring Security y emite un JWT firmado (HS256, expiración 1 h).
- **Roles disponibles:** `ROLE_CLIENTE`, `ROLE_ADMIN`.
- **JWT:** el filtro `JwtAuthFilter` intercepta cada request, valida el token y carga el `Authentication` con el rol embebido en el claim.
- **CORS:** configurado igual que el servicio de productos.
- **Seeder (`DataSeeder`):** crea los usuarios de demostración (ver [credenciales](#-credenciales-de-demostración)).

---

## Estructura del proyecto

```text
.
├── frontend/                         # Frontend React
│   ├── src/
│   │   ├── assets/css/               # Hojas de estilo modularizadas
│   │   ├── components/
│   │   │   ├── admin/                # AdminLayout, AdminCard
│   │   │   ├── layout/               # Navbar, Footer, Layout
│   │   │   └── productos/            # ProductCard, ProductCarousel, MiniCard
│   │   ├── context/                  # Auth, Cart, Products, Users, Categories, Orders
│   │   ├── data/                     # Datos semilla (productos.js) — fallback local
│   │   ├── hooks/                    # useLocalStorage, useFilteredProducts
│   │   ├── pages/                    # Vistas principales
│   │   │   └── admin/                # CRUD Productos, Usuarios, Categorías, Órdenes, Reportes
│   │   ├── utils/                    # format.js (formato CLP)
│   │   ├── App.jsx                   # Configuración de rutas
│   │   └── main.jsx                  # Punto de entrada y proveedores
│   ├── test/backend-api.spec.js      # Suite de integración de los endpoints REST
│   └── package.json
│
└── backend/                          # Microservicio de productos (Spring Boot)
    ├── pom.xml
    ├── mvnw / mvnw.cmd               # Maven Wrapper (compartido con auth-service)
    ├── .mvn/wrapper/                 # Configuración del wrapper
    ├── src/main/java/cl/pzdream/backend/
    │   ├── BackendApplication.java
    │   ├── config/                   # CorsConfig, ProductoDataSeeder
    │   ├── controller/               # ProductoController
    │   ├── model/                    # Producto, EspecificacionesConverter
    │   ├── repository/               # ProductoRepository
    │   └── service/                  # ProductoService
    │
    └── auth-service/                 # Microservicio de autenticación (Spring Boot)
        ├── pom.xml
        └── src/main/java/cl/pzdream/auth/
            ├── AuthServiceApplication.java
            ├── config/               # CorsConfig, DataSeeder, GlobalExceptionHandler, SecurityConfig
            ├── controller/           # AuthController, UsuarioController
            ├── dto/                  # AuthResponse, LoginRequest, RegisterRequest, Usuario*
            ├── model/                # Usuario, Role
            ├── repository/           # UsuarioRepository
            ├── security/             # JwtAuthFilter, JwtService, UserDetailsServiceImpl
            └── service/              # AuthService, UsuarioService
```

---

## Ejecución local

**Requisitos:** Node.js y JDK 21. Los comandos están pensados para **PowerShell** (Windows), ejecutados desde la raíz del repositorio. Usa una terminal por cada servicio.

### Modo 1 — Todo en local

| #   | Servicio      | Directorio               | Comando                             | URL                                 |
| --- | ------------- | ------------------------ | ----------------------------------- | ----------------------------------- |
| 1   | Productos     | `.\backend`              | `.\mvnw.cmd spring-boot:run`        | http://localhost:8081/api/productos |
| 2   | Autenticación | `.\backend\auth-service` | `..\mvnw.cmd spring-boot:run`       | http://localhost:8082/api/auth      |
| 3   | Frontend      | `.\frontend`             | `npm install` y luego `npm run dev` | http://localhost:5173               |

```powershell
# Terminal 1 — Productos
cd ".\backend"
.\mvnw.cmd spring-boot:run

# Terminal 2 — Autenticación
cd ".\backend\auth-service"
..\mvnw.cmd spring-boot:run

# Terminal 3 — Frontend
cd ".\frontend"
npm install
npm run dev
```

### Modo 2 — Solo frontend (backend en EC2)

Si los servicios ya corren en EC2, basta con levantar el frontend (con las variables `VITE_API_*` apuntando a la IP elástica, ver [Despliegue](#️-despliegue-en-aws-ec2)):

```powershell
cd ".\frontend"
npm run dev
```

### Consolas H2

Disponibles en `/h2-console` de cada servicio (usuario `sa`, sin contraseña):

| Servicio  | JDBC URL                |
| --------- | ----------------------- |
| Productos | `jdbc:h2:mem:pzdreamdb` |
| Auth      | `jdbc:h2:mem:authdb`    |

---

## Testing

Los tests de integración usan **puertos distintos** a los de desarrollo (`8183` y `8184`) y un origen CORS dedicado (`http://localhost:9877`), para no chocar con los servicios que uses a diario. Levanta cada servicio con esos parámetros y luego ejecuta la suite.

| #   | Servicio       | Directorio               | Puerto |
| --- | -------------- | ------------------------ | ------ |
| 1   | Productos      | `.\backend`              | `8183` |
| 2   | Autenticación  | `.\backend\auth-service` | `8184` |
| 3   | Suite de tests | `.\frontend`             | —      |

```powershell
# Terminal 1 — Productos (puerto de test)
cd ".\backend"
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.jvmArguments=-Dserver.port=8183 -Dapp.cors.allowed-origins=http://localhost:9877"

# Terminal 2 — Autenticación (puerto de test)
cd ".\backend\auth-service"
..\mvnw.cmd spring-boot:run "-Dspring-boot.run.jvmArguments=-Dserver.port=8184 -Dapp.cors.allowed-origins=http://localhost:9877"

# Terminal 3 — Ejecutar los tests (con ambos servicios ya levantados)
cd ".\frontend"
npm run test:backend
```

La suite (`frontend/test/backend-api.spec.js`) valida:

- Listado, detalle, 404, creación, actualización y eliminación de productos.
- Registro, rechazo de duplicados, login con JWT y validación del token en `/api/auth/me`.

> Las constantes `PRODUCTOS_API` y `AUTH_API` del spec apuntan a `:8183` y `:8184`; si cambias los puertos, ajústalas.

---

## Despliegue en AWS EC2

Los dos servicios Spring Boot y (opcionalmente) el build estático del frontend se despliegan en una instancia EC2.

**Puertos por defecto**

| Servicio      | Puerto |
| ------------- | ------ |
| Productos     | `8081` |
| Autenticación | `8082` |

**IP elástica:** `18.214.179.43`

**Configuración del frontend** — la URL base de cada API se define por variable de entorno:

```env
VITE_API_PRODUCTOS=http://18.214.179.43:8081
VITE_API_AUTH=http://18.214.179.43:8082
```

**Comprobar que los servicios corren en EC2** (PowerShell):

```powershell
# Productos: debe devolver el listado de productos
Invoke-RestMethod "http://18.214.179.43:8081/api/productos"

# Auth: TcpTestSucceeded debe ser True
Test-NetConnection 18.214.179.43 -Port 8082
```

**Consideraciones operativas**

- **Security Group:** debe permitir tráfico entrante en `8081` y `8082` (o los puertos configurados), además del puerto del frontend.
- **Persistencia:** ambos servicios usan H2 en memoria, por lo que los datos se reinician al reiniciar el proceso. Ideal para demo; para producción se recomienda migrar a una base persistente (RDS, PostgreSQL, etc.).
- **Secretos:** el secreto JWT se inyecta vía variable de entorno:

  ```env
  APP_JWT_SECRET=<secreto-largo-y-aleatorio>
  ```

  El valor por defecto del repo (`dev-only-pzdream-jwt-secret-...`) **no debe usarse en producción**.

- **CORS:** si el frontend se sirve desde un dominio distinto al de los servicios, actualiza `app.cors.allowed-origins` en ambos `application.properties` (o vía variable de entorno) para incluir la URL pública del frontend.

---

## Persistencia de datos

### Backend (H2 en memoria)

| Servicio       | Entidad    | Tabla       | Notas                                                 |
| -------------- | ---------- | ----------- | ----------------------------------------------------- |
| `backend`      | `Producto` | `productos` | Especificaciones como JSON (converter dedicado)       |
| `auth-service` | `Usuario`  | `usuarios`  | Password hasheado con BCrypt; email y username únicos |

### Frontend (localStorage)

| Clave                  | Propósito                                     |
| ---------------------- | --------------------------------------------- |
| `pz_carrito`           | Productos en el carrito de compras            |
| `pz_user` / `pz_admin` | Sesión visual del cliente y del administrador |
| `pz_categorias`        | Categorías para filtros del catálogo público  |

> Los datos de productos, usuarios y sesiones JWT viven en el backend y se consultan por API.

---

## Credenciales de demostración

| Rol     | Identificador        | Contraseña   |
| ------- | -------------------- | ------------ |
| Admin   | `admin`              | `admin123`   |
| Cliente | `cliente@pzdream.cl` | `cliente123` |

---

## Seguridad

- **Contraseñas:** almacenadas como hash BCrypt (nunca en texto plano).
- **JWT:** firmados con HS256; el secreto debe rotarse y no versionarse.
- **CORS:** restringido por origen; actualizar al dominio productivo.
- **Endpoints administrativos:** `/api/usuarios/**` exige `ROLE_ADMIN`; el frontend debe enviar `Authorization: Bearer <token>`.
