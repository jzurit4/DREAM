const PRODUCTOS_API = 'http://localhost:8183/api/productos';
const AUTH_API = 'http://localhost:8184/api/auth';

describe('Backend API — productos', () => {
  let productoId;

  it('1) lista productos iniciales desde el backend', async () => {
    const response = await fetch(PRODUCTOS_API);
    const productos = await response.json();

    expect(response.status).toBe(200);
    expect(productos.length).toBeGreaterThan(0);
    expect(productos[0].nombre).toBeTruthy();
    productoId = productos[0].id;
  });

  it('2) obtiene un producto por su ID', async () => {
    const response = await fetch(`${PRODUCTOS_API}/${productoId}`);
    const producto = await response.json();

    expect(response.status).toBe(200);
    expect(producto.id).toBe(productoId);
    expect(producto.especificaciones).toBeDefined();
  });

  it('3) responde 404 al solicitar un producto inexistente', async () => {
    const response = await fetch(`${PRODUCTOS_API}/999999999`);
    expect(response.status).toBe(404);
  });

  it('4) crea un producto mediante POST', async () => {
    const response = await fetch(PRODUCTOS_API, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        nombre: 'Producto prueba Jasmine',
        precio: 12345,
        precioOriginal: 15000,
        stock: 4,
        categoria: 'pruebas',
        descripcion: 'Producto temporal de integración',
        imagen: 'https://example.test/producto.png',
        oferta: true,
        especificaciones: { Origen: 'Jasmine/Karma' },
      }),
    });
    const producto = await response.json();

    expect(response.status).toBe(200);
    expect(producto.id).toBeDefined();
    expect(producto.especificaciones.Origen).toBe('Jasmine/Karma');
    productoId = producto.id;
  });

  it('5) actualiza el producto mediante PUT', async () => {
    const response = await fetch(`${PRODUCTOS_API}/${productoId}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        nombre: 'Producto prueba actualizado',
        precio: 23456,
        precioOriginal: null,
        stock: 8,
        categoria: 'pruebas',
        descripcion: 'Producto temporal actualizado',
        imagen: 'https://example.test/producto-actualizado.png',
        oferta: false,
        especificaciones: { Origen: 'Jasmine/Karma', Estado: 'Actualizado' },
      }),
    });
    const producto = await response.json();

    expect(response.status).toBe(200);
    expect(producto.nombre).toBe('Producto prueba actualizado');
    expect(producto.stock).toBe(8);
  });

  it('6) elimina el producto y deja de encontrarlo', async () => {
    const deleted = await fetch(`${PRODUCTOS_API}/${productoId}`, { method: 'DELETE' });
    const missing = await fetch(`${PRODUCTOS_API}/${productoId}`);

    expect(deleted.status).toBe(204);
    expect(missing.status).toBe(404);
  });
});

describe('Backend API — autenticación', () => {
  const email = `karma-${Date.now()}@example.test`;
  const password = 'BackendTest123!';
  let token;

  it('7) registra un usuario y devuelve 201', async () => {
    const response = await fetch(`${AUTH_API}/registro`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        nombre: 'Usuario Jasmine',
        email,
        password,
        telefono: '+56912345678',
        direccion: 'Santiago',
      }),
    });
    const usuario = await response.json();

    expect(response.status).toBe(201);
    expect(usuario.email).toBe(email);
  });

  it('8) rechaza el registro de un correo duplicado', async () => {
    const response = await fetch(`${AUTH_API}/registro`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ nombre: 'Duplicado', email, password }),
    });

    expect(response.status).toBe(400);
  });

  it('9) inicia sesión y entrega un JWT', async () => {
    const response = await fetch(`${AUTH_API}/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ identifier: email, password }),
    });
    const auth = await response.json();

    expect(response.status).toBe(200);
    expect(auth.token).toBeTruthy();
    expect(auth.user.email).toBe(email);
    token = auth.token;
  });

  it('10) valida el JWT y devuelve el usuario autenticado', async () => {
    const response = await fetch(`${AUTH_API}/me`, {
      headers: { Authorization: `Bearer ${token}` },
    });
    const usuario = await response.json();

    expect(response.status).toBe(200);
    expect(usuario.email).toBe(email);
  });
});
