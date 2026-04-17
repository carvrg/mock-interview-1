import { useState, useCallback } from 'react';
import SearchAutocomplete from './SearchAutocomplete';

// Simulated API. Includes artificial delays that vary by query length
// to make the race-condition scenario observable:
//   - shorter queries resolve SLOWER than longer ones (classic stale-response trap).
const fakeDatabase = [
  'apple', 'apricot', 'avocado', 'banana', 'blueberry', 'blackberry',
  'cherry', 'coconut', 'cranberry', 'date', 'dragonfruit', 'elderberry',
  'fig', 'grape', 'grapefruit', 'guava', 'honeydew', 'kiwi', 'lemon',
  'lime', 'mango', 'melon', 'nectarine', 'orange', 'papaya', 'peach',
  'pear', 'pineapple', 'plum', 'pomegranate', 'raspberry', 'strawberry',
  'tangerine', 'watermelon',
];

export default function App() {
  const [failRate, setFailRate] = useState(0);
  const [callLog, setCallLog] = useState([]);

  // useCallback keeps the fetcher reference stable across renders.
  // Without this, every render creates a new function, which would cause
  // the child effect to re-run infinitely if it depends on fetchSuggestions.
  const fetcher = useCallback((query) => {
    const t = new Date().toLocaleTimeString();
    setCallLog((prev) => [`[${t}] fetch("${query}")`, ...prev].slice(0, 15));

    // Shorter queries are slower -> exposes race conditions.
    const delay = Math.max(50, 800 - query.length * 150);
    return new Promise((resolve, reject) => {
      setTimeout(() => {
        if (Math.random() < failRate) {
          reject(new Error('Network failed'));
          return;
        }
        const q = query.toLowerCase();
        resolve(fakeDatabase.filter((x) => x.includes(q)).slice(0, 8));
      }, delay);
    });
  }, [failRate]);

  return (
    <div style={{ fontFamily: 'system-ui', padding: 24, maxWidth: 600 }}>
      <h1>SearchAutocomplete — manual test harness</h1>
      <p>
        Type quickly to test debouncing & race conditions. Shorter queries
        are intentionally SLOWER to expose stale-response bugs.
      </p>
      <label>
        Fail rate:{' '}
        <input
          type="number" min="0" max="1" step="0.1"
          value={failRate}
          onChange={(e) => setFailRate(parseFloat(e.target.value) || 0)}
        />
      </label>
      <hr />
      <SearchAutocomplete fetchSuggestions={fetcher} />
      <hr />
      <h3>Fetch call log (most recent first)</h3>
      <pre style={{ background: '#f4f4f4', padding: 12, fontSize: 12 }}>
        {callLog.join('\n') || '(no calls yet)'}
      </pre>
      <h3>Things to verify manually</h3>
      <ol>
        <li>Typing "apple" fast should result in ~1 fetch, not 5.</li>
        <li>Type "a", wait ~200ms, then type "apple" — final list must be for "apple", not "a".</li>
        <li>Clearing the input should clear suggestions and not fire a fetch.</li>
        <li>Set fail rate to 1 — errors should display, not crash.</li>
      </ol>
    </div>
  );
}
