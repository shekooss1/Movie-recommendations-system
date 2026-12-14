import client from './client';

// one place for the movie list request, so Hero and MovieList share the same cache entry
export const fetchMovies = (page, filters = {}) =>
  client.get('/movies', { params: { page, size: 20, ...filters } }).then((r) => r.data);
