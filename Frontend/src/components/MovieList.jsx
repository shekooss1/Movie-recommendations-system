import { useQuery } from '@tanstack/react-query';
import { useEffect, useState } from 'react';
import { fetchMovies } from '../api/movies';
import MovieCard from './MovieCard';
import Pagination from './Pagination';
import Skeletons from './Skeletons';

const genres = [
  'Action', 'Adventure', 'Animation', "Children's", 'Comedy', 'Crime',
  'Documentary', 'Drama', 'Fantasy', 'Film-Noir', 'Horror', 'Musical',
  'Mystery', 'Romance', 'Sci-Fi', 'Thriller', 'War', 'Western',
];

export default function MovieList() {
  const [page, setPage] = useState(0);
  const [search, setSearch] = useState('');
  const [activeSearch, setActiveSearch] = useState('');
  const [fromYear, setFromYear] = useState('');
  const [toYear, setToYear] = useState('');
  const [genre, setGenre] = useState('');

  useEffect(() => {
    const timer = window.setTimeout(() => setActiveSearch(search.trim()), 300);
    return () => window.clearTimeout(timer);
  }, [search]);

  const queryKey = activeSearch || fromYear || toYear || genre
    ? ['movies', page, activeSearch, fromYear, toYear, genre]
    : ['movies', page];

  const { data, isLoading, isError } = useQuery({
    queryKey,
    queryFn: () => fetchMovies(page, {
      search: activeSearch || undefined,
      fromYear: fromYear || undefined,
      toYear: toYear || undefined,
      genre: genre || undefined,
    }),
    placeholderData: (previous) => previous,
  });

  if (isError) return <p className="error">Could not load movies. Is the backend running?</p>;

  return (
    <>
      <div className="movie-filters">
        <label className="movie-search">
          <span className="sr-only">Search movies</span>
          <svg viewBox="0 0 24 24" aria-hidden="true">
            <circle cx="11" cy="11" r="7" />
            <path d="m16 16 4 4" />
          </svg>
          <input
            type="search"
            placeholder="Search movies by title"
            value={search}
            onChange={(event) => {
              setSearch(event.target.value);
              setPage(0);
            }}
          />
        </label>
        <div className="filter-fields">
          <label>
            <span>From year</span>
            <input
              type="number"
              min="1900"
              max="2100"
              placeholder="Any"
              value={fromYear}
              onChange={(event) => {
                setFromYear(event.target.value);
                setPage(0);
              }}
            />
          </label>
          <label>
            <span>To year</span>
            <input
              type="number"
              min="1900"
              max="2100"
              placeholder="Any"
              value={toYear}
              onChange={(event) => {
                setToYear(event.target.value);
                setPage(0);
              }}
            />
          </label>
          <label>
            <span>Genre</span>
            <select
              value={genre}
              onChange={(event) => {
                setGenre(event.target.value);
                setPage(0);
              }}
            >
              <option value="">All genres</option>
              {genres.map((item) => <option key={item} value={item}>{item}</option>)}
            </select>
          </label>
        </div>
      </div>
      <div className="grid">
        {isLoading
          ? <Skeletons count={10} />
          : data?.content.map((m) => <MovieCard key={m.id} movie={m} />)}
      </div>
      {!isLoading && data?.content.length === 0 && (
        <p className="empty-results">No movies match those filters.</p>
      )}
      {data && (
        <Pagination page={page} totalPages={data.page.totalPages}
                    onChange={(p) => { setPage(p); window.scrollTo({ top: 0, behavior: 'smooth' }); }} />
      )}
    </>
  );
}
