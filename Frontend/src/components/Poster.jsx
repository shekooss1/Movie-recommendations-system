import { useState } from 'react';

// Shows the poster, or a coloured placeholder when there is no poster / it fails to load.
function colorFor(title) {
  let h = 0;
  for (const ch of title) h = (h * 31 + ch.charCodeAt(0)) % 360;
  return `linear-gradient(145deg, hsl(${h}, 55%, 38%), hsl(${(h + 40) % 360}, 60%, 22%))`;
}

export default function Poster({ movie }) {
  const [failed, setFailed] = useState(false);

  if (!movie.posterUrl || failed) {
    return (
      <div className="poster placeholder" style={{ background: colorFor(movie.title) }}>
        <span>{movie.title}</span>
      </div>
    );
  }
  return (
    <img className="poster" src={movie.posterUrl} alt={movie.title} loading="lazy"
         onError={() => setFailed(true)} />
  );
}
