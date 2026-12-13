import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useState } from 'react';
import { Link } from 'react-router-dom';
import client from '../api/client';
import { useAuth } from '../auth/AuthContext';

const MESSAGES = {
  PUBLISH: 'Your review was published.',
  PENDING: 'Your review is waiting for moderator approval. Only you can see it for now.',
  BLOCK: 'Your review was blocked because it looks like a fake review.',
};

const REASONS = {
  gibberish: 'Your review was blocked: the text does not look like real words.',
  spam: 'Your review was blocked: it repeats the same words too much.',
};

function errorText(err) {
  const status = err.response?.status;
  return err.response?.data?.message
    ?? (status ? `The server returned an error (${status}).` : 'Cannot reach the server.');
}

export default function ReviewForm({ movieId }) {
  const { token } = useAuth();
  const queryClient = useQueryClient();
  const [text, setText] = useState('');

  const mutation = useMutation({
    mutationFn: () => client.post(`/movies/${movieId}/reviews`, { text }).then((r) => r.data),
    onSuccess: () => {
      setText('');
      queryClient.invalidateQueries({ queryKey: ['reviews', movieId] });
    },
  });

  if (!token) {
    return <p className="muted"><Link to="/login" style={{ color: '#b9a8ff' }}>Log in</Link> to write a review.</p>;
  }

  function handleSubmit(e) {
    e.preventDefault();
    mutation.mutate();
  }

  return (
    <form onSubmit={handleSubmit} className="review-form">
      <textarea value={text} onChange={(e) => setText(e.target.value)}
                placeholder="What did you think of this movie?" maxLength={2000} required />
      <div className="review-form-footer">
        <span>{text.length} / 2000</span>
        <button className="btn btn-primary" disabled={mutation.isPending || !text.trim()}>
          {mutation.isPending ? 'Sending...' : 'Post review'}
        </button>
      </div>
      {mutation.isSuccess && (
        <div className={`notice ${mutation.data.status.toLowerCase()}`}>
          {REASONS[mutation.data.reason] ?? MESSAGES[mutation.data.status] ?? 'Review received.'}
        </div>
      )}
      {mutation.isError && <div className="notice err">{errorText(mutation.error)}</div>}
    </form>
  );
}
