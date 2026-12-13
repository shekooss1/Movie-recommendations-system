import { useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { fetchMovies } from '../api/movies';
import MovieCard from './MovieCard';
import Pagination from './Pagination';
import Skeletons from './Skeletons';

export default function MovieList() {
  const [page, setPage] = useState(0);

  const { data, isLoading, isError } = useQuery({
    queryKey: ['movies', page],
    queryFn: () => fetchMovies(page),
    placeholderData: (previous) => previous,   // keep the old page visible while loading the next
  });

  if (isError) return <p className="error">Could not load movies. Is the backend running?</p>;

  return (
    <>
      <div className="grid">
        {isLoading
          ? <Skeletons count={10} />
          : data.content.map((m) => <MovieCard key={m.id} movie={m} />)}
      </div>
      {data && (
        <Pagination page={page} totalPages={data.page.totalPages}
                    onChange={(p) => { setPage(p); window.scrollTo({ top: 0, behavior: 'smooth' }); }} />
      )}
    </>
  );
}
