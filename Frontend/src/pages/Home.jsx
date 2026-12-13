import Hero from '../components/Hero';
import MovieList from '../components/MovieList';
import RecommendedRow from '../components/RecommendedRow';

export default function Home() {
  return (
    <>
      <Hero />
      <div className="container">
        <RecommendedRow />
        <section className="section" id="all-movies">
          <h2 className="section-title">All movies</h2>
          <MovieList />
        </section>
      </div>
    </>
  );
}
