import { useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import client from '../api/client';
import { useAuth } from '../auth/AuthContext';
import Pagination from './Pagination';

const BADGES = {
  PENDING: 'Awaiting approval · only you can see this',
  BLOCK: 'Blocked as fake · only you can see this',
  REJECTED: 'Rejected by a moderator · only you can see this',
};

export default function ReviewList({ movieId }) {
  const { token } = useAuth();
  const [page, setPage] = useState(0);

  const { data, isLoading, isError, error } = useQuery({
    queryKey: ['reviews', movieId, token, page],   // token: logged-in users also get their own pending reviews
    queryFn: () => client.get(`/movies/${movieId}/reviews`, { params: { page, size: 10 } })
      .then((r) => r.data),
    placeholderData: (previous) => previous,
  });

  if (isLoading) return <p className="muted">Loading reviews...</p>;
  if (isError) {
    const status = error.response?.status;
    return <p className="error">Could not load reviews{status ? ` (server error ${status})` : ' (cannot reach the server)'}.</p>;
  }
  if (data.content.length === 0) return <p className="muted">No reviews yet. Be the first to write one.</p>;

  return (
    <>
      <ul className="reviews">
        {data.content.map((r) => (
          <li key={r.id} className="review">
            <div className="avatar">{r.username[0].toUpperCase()}</div>
            <div>
              <div className="review-head">
                <strong>{r.username}</strong>
                <small>{new Date(r.createdAt).toLocaleDateString()}</small>
                {r.status !== 'PUBLISH' && (
                  <span className={`badge ${r.status.toLowerCase()}`}>{BADGES[r.status]}</span>
                )}
              </div>
              <p>{r.text}</p>
            </div>
          </li>
        ))}
      </ul>
      <Pagination page={page} totalPages={data.page.totalPages} onChange={setPage} />
    </>
  );
}
