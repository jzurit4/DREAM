import { createContext, useContext, useCallback, useEffect, useState } from 'react';
import { apiProductos } from '../utils/api';

const ProductsContext = createContext(null);

export function ProductsProvider({ children }) {
  const [productos, setProductos] = useState([]);
  const [cargandoProductos, setCargandoProductos] = useState(true);
  const [errorProductos, setErrorProductos] = useState('');

  const cargarProductos = useCallback(async () => {
    setCargandoProductos(true);
    setErrorProductos('');
    try {
      const data = await apiProductos('/api/productos');
      setProductos(data.map((p) => ({ ...p, especificaciones: p.especificaciones || {} })));
    } catch (error) {
      setErrorProductos(error.message || 'No se pudieron cargar los productos.');
    } finally {
      setCargandoProductos(false);
    }
  }, []);

  useEffect(() => {
    cargarProductos();
  }, [cargarProductos]);

  const agregarProducto = useCallback(async (data) => {
    const producto = await apiProductos('/api/productos', {
      method: 'POST',
      body: normalizarProducto(data),
    });
    setProductos((prev) => [...prev, { ...producto, especificaciones: producto.especificaciones || {} }]);
    return producto;
  }, []);

  const modificarProducto = useCallback(async (id, data) => {
    const actual = productos.find((p) => p.id === Number(id));
    if (!actual) throw new Error('No se encontró el producto seleccionado.');
    const actualizado = await apiProductos(`/api/productos/${id}`, {
      method: 'PUT',
      body: normalizarProducto({ ...actual, ...data }),
    });
    setProductos((prev) => prev.map((p) => p.id === Number(id)
      ? { ...actualizado, especificaciones: actualizado.especificaciones || {} }
      : p));
    return actualizado;
  }, [productos]);

  const eliminarProducto = useCallback(async (id) => {
    await apiProductos(`/api/productos/${id}`, { method: 'DELETE' });
    setProductos((prev) => prev.filter((p) => p.id !== Number(id)));
  }, []);

  const getProducto = useCallback(
    (id) => productos.find((p) => p.id === Number(id)) || null,
    [productos]
  );

  return (
    <ProductsContext.Provider value={{
      productos,
      cargandoProductos,
      errorProductos,
      recargarProductos: cargarProductos,
      agregarProducto,
      modificarProducto,
      eliminarProducto,
      getProducto,
    }}>
      {children}
    </ProductsContext.Provider>
  );
}

function normalizarProducto(data) {
  return {
    nombre: data.nombre?.trim() ?? '',
    precio: Number(data.precio) || 0,
    precioOriginal: data.precioOriginal ? Number(data.precioOriginal) : null,
    stock: Number(data.stock) || 0,
    imagen: data.imagen || 'https://via.placeholder.com/300',
    descripcion: data.descripcion || '',
    categoria: data.categoria || 'general',
    especificaciones: data.especificaciones || {},
    oferta: Boolean(data.oferta),
  };
}

export const useProducts = () => {
  const ctx = useContext(ProductsContext);
  if (!ctx) throw new Error('useProducts debe usarse dentro de ProductsProvider');
  return ctx;
};
