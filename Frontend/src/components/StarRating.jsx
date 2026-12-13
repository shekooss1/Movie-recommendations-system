import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import client from '../api/client';
import { useAuth } from '../auth/AuthContext';

export default function StarRating({ movieId }) {
  const { token } = useAuth();
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const key = ['rating', movieId, token];

  const { data } = useQuery({
    queryKey: key,
    queryFn: () => client.get(`/movies/${movieId}/rating`).then((r) => r.data),
  });

  const mutation = useMutation({
    // clicking your current star again removes the rating
    mutationFn: (stars) =>
      stars === data?.mine
        ? client.delete(`/movies/${movieId}/rating`)
        : client.put(`/movies/${movieId}/rating`, { stars }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: key });
      queryClient.invalidateQueries({ queryKey: ['recommendations'] });
    },
  });

  return (
    <div className="stars">
      {[1, 2, 3, 4, 5].map((n) => (
        <button key={n} type="button" className={n <= (data?.mine ?? 0) ? 'on' : ''}
                aria-label={`Rate ${n} of 5`} disabled={mutation.isPending}
                onClick={() => (token ? mutation.mutate(n) : navigate('/login'))}>★</button>
      ))}
      <span>{data?.count ? `${data.average.toFixed(1)} / 5 (${data.count})` : 'No ratings yet'}</span>
      {mutation.isError && <span className="error">Could not save rating.</span>}
    </div>
  );
}
