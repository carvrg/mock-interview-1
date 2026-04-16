import { useState, useEffect, useRef } from 'react';

/**
 * SearchAutocomplete
 *
 * Requirements:
 *  - As the user types, fetch suggestions from `fetchSuggestions(query)`
 *    which returns Promise<string[]>.
 *  - Must DEBOUNCE input by 300ms (no request per keystroke).
 *  - Must CANCEL / ignore stale responses — if the user types fast,
 *    an earlier request that resolves later must NOT overwrite newer results.
 *  - Empty query should show no suggestions and should not call fetch.
 *  - While a fetch is in flight, `loading` should be true.
 *  - If the fetch throws, show the error message, clear loading,
 *    and do not crash.
 *
 * Do NOT change the props or the JSX structure below.
 * Implement the logic inside the marked section.
 */
export default function SearchAutocomplete({ fetchSuggestions }) {
  const [query, setQuery] = useState('');
  const [suggestions, setSuggestions] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  // =========================================================
  // TODO: Implement the debounced, race-safe fetching logic.
  //
  // You may add useEffect, useRef, or any other hooks you need.
  // Everything must live between these two markers.
  // =========================================================

  // Your implementation here

  // =========================================================
  // END OF AREA TO IMPLEMENT
  // =========================================================

  return (
    <div className="autocomplete">
      <input
        type="text"
        value={query}
        onChange={(e) => setQuery(e.target.value)}
        placeholder="Search..."
        aria-label="search"
      />
      {loading && <div className="status">Loading...</div>}
      {error && <div className="status error">Error: {error}</div>}
      <ul className="suggestions">
        {suggestions.map((s, i) => (
          <li key={i}>{s}</li>
        ))}
      </ul>
    </div>
  );
}
