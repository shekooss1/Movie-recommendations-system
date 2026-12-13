import { useQuery } from '@tanstack/react-query';
import client from '../api/client';
import { useAuth } from '../auth/AuthContext';
import MovieCard from './MovieCard';
import Skeletons from './Skeletons';

export default function RecommendedRow() {
  const { token } = useAuth();

  const { data, isLoading, isError } = useQuery({
    queryKey: ['recommendations', token],
    queryFn: () => client.get('/recommendations').then((r) => r.data),
    enabled: !!token,
  });

  if (!token) return null;   // recommendations are personal: only for logged-in users

  return (
    <section className="section">
      <h2 className="section-title">Recommended for you</h2>
      {isError && <p className="error">Could not load recommendations.</p>}
      <div className="row">
        {isLoading && <Skeletons count={6} />}
        {data && data.map((m) => <MovieCard key={m.id} movie={m} />)}
      </div>
    </section>
  );
}
