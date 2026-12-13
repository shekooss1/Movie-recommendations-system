import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import client from '../api/client';
import { useAuth } from '../auth/AuthContext';

const Heart = () => (
  <svg viewBox="0 0 24 24" aria-hidden="true">
    <path d="M12 21s-7.5-4.6-9.6-9.2C.9 8.4 2.7 5 6 5c2 0 3.4 1.1 4.2 2.4h.1C11.1 6.1 12.6 5 14.6 5c3.3 0 5.1 3.4 3.6 6.8C16.1 16.4 12 21 12 21z" transform="translate(0 -1)" strokeLinejoin="round" />
  </svg>
);

// variant="icon": round button on the poster. variant="pill": labelled button on the details page.
export default function LikeButton({ movieId, variant = 'icon' }) {
  const { token } = useAuth();
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const KEY = ['likedIds', token];   // token in the key: another user never sees old hearts

  // ids of every movie this user liked (one request shared by all buttons)
  const { data: likedIds = [] } = useQuery({
    queryKey: KEY,
    queryFn: () => client.get('/me/liked-movie-ids').then((r) => r.data),
    enabled: !!token,
  });
  const liked = likedIds.includes(movieId);

  const mutation = useMutation({
    mutationFn: (shouldLike) =>
      shouldLike
        ? client.post(`/movies/${movieId}/like`)
        : client.delete(`/movies/${movieId}/like`),

    // optimistic update: change the heart immediately, undo if the request fails
    onMutate: async (shouldLike) => {
      await queryClient.cancelQueries({ queryKey: KEY });
      const previous = queryClient.getQueryData(KEY);
      queryClient.setQueryData(KEY, (old = []) =>
        shouldLike ? [...old, movieId] : old.filter((id) => id !== movieId));
      return { previous };
    },
    onError: (_err, _vars, context) => queryClient.setQueryData(KEY, context.previous),
    onSettled: () => {
      queryClient.invalidateQueries({ queryKey: KEY });
      queryClient.invalidateQueries({ queryKey: ['recommendations'] });
    },
  });

  function handleClick(e) {
    e.preventDefault();   // the icon button sits inside a link on the movie cards
    e.stopPropagation();
    if (!token) return navigate('/login');
    mutation.mutate(!liked);
  }

  if (variant === 'pill') {
    return (
      <button className={`like-pill ${liked ? 'liked' : ''}`} onClick={handleClick}>
        <Heart /> {liked ? 'In your favorites' : 'Add to favorites'}
      </button>
    );
  }
  return (
    <button className={`like ${liked ? 'liked' : ''}`} onClick={handleClick}
            aria-label={liked ? 'Unlike' : 'Like'} title={liked ? 'Unlike' : 'Like'}>
      <Heart />
    </button>
  );
}
