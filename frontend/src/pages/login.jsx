import { useState } from 'react';
import { useNavigate } from 'react-router-dom';

import Layout from '../components/layout/Layout';
import { useAuth } from '../context/AuthContext';
import '../assets/css/login.css';

function Login() {
  const navigate = useNavigate();
  const { loginUser } = useAuth();

  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [enviando, setEnviando] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setEnviando(true);
    try {
      await loginUser({ email: email.trim().toLowerCase(), password });
      navigate('/');
    } catch (loginError) {
      setError(loginError.message || 'No se pudo iniciar sesión.');
    } finally {
      setEnviando(false);
    }
  };

  return (
    <Layout container={false}>
      <div className="login-page">
        <div className="login-card">
          <div className="logo">
            <i className="fas fa-user-circle"></i>
            <h2>Bienvenido</h2>
            <p className="text-muted">Inicia sesión en tu cuenta</p>
          </div>

          {error && (
            <div className="alert alert-danger py-2 text-center small">
              <i className="fas fa-exclamation-circle me-2"></i>
              {error}
            </div>
          )}

          <form onSubmit={handleSubmit}>
            <div className="mb-3">
              <label htmlFor="email" className="form-label fw-semibold">Correo electrónico</label>
              <div className="input-group">
                <span className="input-group-text"><i className="fas fa-envelope"></i></span>
                <input 
                  type="email" 
                  className="form-control" 
                  id="email" 
                  placeholder="ejemplo@correo.com" 
                  value={email} 
                  onChange={(e) => setEmail(e.target.value)} 
                  required 
                />
              </div>
            </div>

            <div className="mb-3">
              <label htmlFor="password" className="form-label fw-semibold">Contraseña</label>
              <div className="input-group">
                <span className="input-group-text"><i className="fas fa-lock"></i></span>
                <input 
                  type="password" 
                  className="form-control" 
                  id="password" 
                  placeholder="••••••••" 
                  value={password} 
                  onChange={(e) => setPassword(e.target.value)} 
                  required 
                />
              </div>
            </div>

            <button type="submit" className="btn btn-login" disabled={enviando}>
              <i className="fas fa-sign-in-alt me-2"></i>{enviando ? 'Ingresando...' : 'Iniciar sesión'}
            </button>
          </form>

          <div className="register-link">
            ¿No tienes cuenta? <a href="/registro">Regístrate aquí</a>
          </div>

          <div className="back-home">
            <a href="/"><i className="fas fa-arrow-left me-1"></i>Volver al inicio</a>
          </div>
        </div>
      </div>
    </Layout>
  );
}

export default Login;
