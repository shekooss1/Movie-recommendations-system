import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useState } from 'react';
import client from '../api/client';

export default function PosterForm({ movieId }) {
  const queryClient = useQueryClient();
  const [url, setUrl] = useState('');
  const mutation = useMutation({
    mutationFn: () => client.put(`/admin/movies/${movieId}/poster`, { posterUrl: url.trim() }),
    onSuccess: () => {
      setUrl('');
      queryClient.invalidateQueries();
    },
  });

  return (
    <form className="poster-form" onSubmit={(e) => { e.preventDefault(); mutation.mutate(); }}>
      <input type="url" placeholder="Admin: poster image link (https://...)" value={url}
             onChange={(e) => setUrl(e.target.value)} maxLength={500} required />
      <button className="btn btn-ghost" disabled={mutation.isPending}>Save poster</button>
      {mutation.isError && <span className="error">Could not save.</span>}
    </form>
  );
}
