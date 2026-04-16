# Problem 2: Debounced Autocomplete (React)

Open `src/SearchAutocomplete.jsx` and implement the logic inside the marked section.

## Requirements

- Debounce user input by **300ms**.
- Cancel/ignore stale responses (typing fast must not show old results).
- Empty query → no fetch, no suggestions.
- `loading` must reflect in-flight state.
- Errors must display, not crash.

## How to run

```bash
npm install
npm run dev
```

Then open the URL Vite prints. The test harness (`App.jsx`) provides
a fake API and a checklist of behaviors to verify manually.
