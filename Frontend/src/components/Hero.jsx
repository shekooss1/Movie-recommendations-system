import { useQuery } from '@tanstack/react-query';
import { Link } from 'react-router-dom';
import { fetchMovies } from '../api/movies';
import { useAuth } from '../auth/AuthContext';
import Poster from './Poster';

export default function Hero() {
  const { user, token } = useAuth();
  const { data } = useQuery({ queryKey: ['movies', 0], queryFn: () => fetchMovies(0) });
  const featured = data?.content.slice(0, 3) ?? [];

  return (
    <header className="hero">
      <div className="container hero-inner">
        <div>
          <span className="hero-eyebrow">★ Picked by an AI recommender</span>
          <h1>
            {token ? <>Welcome back, <span>{user?.username}</span></> : <>Find your next <span>favorite movie</span></>}
          </h1>
          <p className="lead">
            {token
              ? 'Like the movies you enjoy and we will tune your recommendations to your taste.'
              : 'Like movies, get personal recommendations, and read honest reviews. Fake reviews are filtered out automatically.'}
          </p>
          <div className="hero-actions">
            {token
              ? <a href="#all-movies" className="btn btn-primary">Browse all movies</a>
              : <>
                  <Link to="/register" className="btn btn-primary">Get started - it's free</Link>
                  <a href="#all-movies" className="btn btn-ghost">Browse movies</a>
                </>}
          </div>
          <div className="hero-stats">
            <div><strong>3,500+</strong><span>movies</span></div>
            <div><strong>AI</strong><span>recommendations</span></div>
            <div><strong>Fake-free</strong><span>reviews</span></div>
          </div>
        </div>

        <div className="collage" aria-hidden="true">
          {featured.map((m) => <div className="tile" key={m.id}><Poster movie={m} /></div>)}
        </div>
      </div>
    </header>
  );
}
