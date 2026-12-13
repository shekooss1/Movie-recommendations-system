import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';

export default function Login() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [error, setError] = useState('');

  async function handleSubmit(e) {
    e.preventDefault();
    const form = Object.fromEntries(new FormData(e.target));
    try {
      await login(form);
      navigate('/');
    } catch (err) {
      setError(err.response?.data?.message ?? 'Something went wrong');
    }
  }

  return (
    <div className="auth-page">
      <form onSubmit={handleSubmit} className="auth-card">
        <h2>Welcome back</h2>
        <p className="muted">Log in to like movies and get recommendations.</p>
        <input name="username" placeholder="Username" required />
        <input name="password" type="password" placeholder="Password" required />
        {error && <div className="notice err">{error}</div>}
        <button className="btn btn-primary">Login</button>
        <p className="alt">New here? <Link to="/register">Create an account</Link></p>
      </form>
    </div>
  );
}
