import client from './client';

// one place for the movie list request, so Hero and MovieList share the same cache entry
export const fetchMovies = (page) =>
  client.get('/movies', { params: { page, size: 20 } }).then((r) => r.data);
