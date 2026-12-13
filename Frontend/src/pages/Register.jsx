import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';

const GENDERS = ['Female', 'Male'];
const AGES = ['Under 18', '18-24', '25-34', '35-44', '45-49', '50-55', '56+'];
const JOBS = ['Other', 'Academic/educator', 'Artist', 'Clerical/admin',
  'College/grad student', 'Customer service', 'Doctor/health care',
  'Executive/managerial', 'Farmer', 'Homemaker', 'K-12 student', 'Lawyer',
  'Programmer', 'Retired', 'Sales/marketing', 'Scientist', 'Self-employed',
  'Technician/engineer', 'Tradesman/craftsman', 'Unemployed', 'Writer'];

function Dropdown({ name, label, options }) {
  return (
    <select name={name} defaultValue="" required>
      <option value="" disabled>{label}</option>
      {options.map((text, code) => <option key={code} value={code}>{text}</option>)}
    </select>
  );
}

export default function Register() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [error, setError] = useState('');

  async function handleSubmit(e) {
    e.preventDefault();
    const f = Object.fromEntries(new FormData(e.target));
    try {
      await register({
        username: f.username,
        password: f.password,
        genderI: Number(f.genderI),
        ageI: Number(f.ageI),
        occI: Number(f.occI),
      });
      navigate('/');
    } catch (err) {
      setError(err.response?.data?.message ?? 'Something went wrong');
    }
  }

  return (
    <div className="auth-page">
      <form onSubmit={handleSubmit} className="auth-card">
        <h2>Create your account</h2>
        <p className="muted">Your profile helps us recommend movies you will like.</p>
        <input name="username" placeholder="Username" minLength={3} required />
        <input name="password" type="password" placeholder="Password (8+ characters)" minLength={8} required />
        <Dropdown name="genderI" label="Gender" options={GENDERS} />
        <Dropdown name="ageI" label="Age group" options={AGES} />
        <Dropdown name="occI" label="Occupation" options={JOBS} />
        {error && <div className="notice err">{error}</div>}
        <button className="btn btn-primary">Create account</button>
        <p className="alt">Already have an account? <Link to="/login">Login</Link></p>
      </form>
    </div>
  );
}
