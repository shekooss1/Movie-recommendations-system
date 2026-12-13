import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useState } from 'react';
import { Navigate } from 'react-router-dom';
import client from '../api/client';
import { useAuth } from '../auth/AuthContext';
import Pagination from '../components/Pagination';

export default function Admin() {
  const { user } = useAuth();
  const queryClient = useQueryClient();
  const [status, setStatus] = useState('PENDING');
  const [page, setPage] = useState(0);
  const isAdmin = user?.role === 'ADMIN';

  const { data, isLoading, isError } = useQuery({
    queryKey: ['admin-reviews', status, page],
    queryFn: () => client.get('/admin/reviews', { params: { status, page } }).then((r) => r.data),
    enabled: isAdmin,
  });

  const decide = useMutation({
    mutationFn: ({ id, action }) => client.post(`/admin/reviews/${id}/${action}`),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['admin-reviews'] });
      queryClient.invalidateQueries({ queryKey: ['reviews'] });
    },
  });

  if (!isAdmin) return <Navigate to="/" replace />;   // the backend also checks the role

  return (
    <div className="container section">
      <h2 className="section-title">Moderation</h2>
      <div className="tabs">
        {['PENDING', 'BLOCK', 'PUBLISH'].map((s) => (
          <button key={s} className={`btn ${s === status ? 'btn-primary' : 'btn-ghost'}`}
                  onClick={() => { setStatus(s); setPage(0); }}>{s}</button>
        ))}
      </div>
      {isLoading && <p className="muted">Loading...</p>}
      {(isError || decide.isError) && <p className="error">Request failed.</p>}
      {data?.content.length === 0 && <p className="muted">Nothing here.</p>}
      <ul className="reviews">
        {data?.content.map((r) => (
          <li key={r.id} className="review">
            <div>
              <div className="review-head">
                <strong>{r.username}</strong>
                <small>{r.movie} · {r.fakeScore == null ? 'rule' : `fake score ${r.fakeScore.toFixed(2)}`}</small>
              </div>
              <p>{r.text}</p>
              <div className="tabs">
                {status !== 'PUBLISH' && (
                  <button className="btn btn-primary" disabled={decide.isPending}
                          onClick={() => decide.mutate({ id: r.id, action: 'approve' })}>Approve</button>
                )}
                <button className="btn btn-ghost" disabled={decide.isPending}
                        onClick={() => decide.mutate({ id: r.id, action: 'reject' })}>Reject</button>
              </div>
            </div>
          </li>
        ))}
      </ul>
      {data && <Pagination page={page} totalPages={data.page.totalPages} onChange={setPage} />}
    </div>
  );
}
