import { Link } from 'react-router-dom';
import LikeButton from './LikeButton';
import Poster from './Poster';

export default function MovieCard({ movie }) {
  const firstGenre = movie.genres?.split('|')[0];
  return (
    <Link to={`/movies/${movie.id}`} className="card">
      <div className="card-poster">
        <Poster movie={movie} />
        <LikeButton movieId={movie.id} />
      </div>
      <div className="card-body">
        <div className="card-title">{movie.title}</div>
        <div className="card-meta">{[movie.year, firstGenre].filter(Boolean).join(' · ')}</div>
      </div>
    </Link>
  );
}
