export default function Skeletons({ count = 10 }) {
  return Array.from({ length: count }, (_, i) => <div key={i} className="skeleton" />);
}
