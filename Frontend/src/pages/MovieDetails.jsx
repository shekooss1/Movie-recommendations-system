import { useQuery } from '@tanstack/react-query';
import { Link, useParams } from 'react-router-dom';
import client from '../api/client';
import { useAuth } from '../auth/AuthContext';
import LikeButton from '../components/LikeButton';
import Poster from '../components/Poster';
import ReviewForm from '../components/ReviewForm';
import ReviewList from '../components/ReviewList';
import StarRating from '../components/StarRating';
import PosterForm from '../components/PosterForm';

export default function MovieDetails() {
  const { id } = useParams();
  const movieId = Number(id);
  const { user } = useAuth();

  const { data: movie, isLoading, isError } = useQuery({
    queryKey: ['movie', movieId],
    queryFn: () => client.get(`/movies/${movieId}`).then((r) => r.data),
  });

  if (isLoading) return <div className="container section"><p className="muted">Loading...</p></div>;
  if (isError) {
    return (
      <div className="container section">
        <p className="error">Movie not found.</p>
        <Link to="/" className="back">← Back to movies</Link>
      </div>
    );
  }

  return (
    <>
      <div className="details-hero">
        {movie.posterUrl && <div className="details-bg" style={{ backgroundImage: `url(${movie.posterUrl})` }} />}
        <div className="container">
          <Link to="/" className="back">← All movies</Link>
          <div className="details">
            <div className="poster-wrap"><Poster movie={movie} /></div>
            <div className="info">
              <h1>{movie.title}</h1>
              <div className="chips">
                {movie.year && <span className="chip year">{movie.year}</span>}
                {movie.genres?.split('|').map((g) => <span className="chip" key={g}>{g}</span>)}
              </div>
              <StarRating movieId={movie.id} />
              <LikeButton movieId={movie.id} variant="pill" />
              {user?.role === 'ADMIN' && <PosterForm movieId={movie.id} />}
            </div>
          </div>
        </div>
      </div>

      <div className="container">
        <section className="section">
          <h2 className="section-title">Write a review</h2>
          <ReviewForm movieId={movie.id} />
        </section>
        <section className="section">
          <h2 className="section-title">Reviews</h2>
          <ReviewList movieId={movie.id} />
        </section>
      </div>
    </>
  );
}
