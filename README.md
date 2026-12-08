# Chemora Beta (College Project Version)

A lightweight virtual chemistry lab for students. This beta is a static
front-end app: no login, no database, no server, and no AI services.

## Features
- **Home:** overview and FAQ
- **Know:** apparatus and chemicals catalog, periodic table, chemistry glossary
- **Challenge:** 100 practice quiz levels
- **Progress:** learning progress and daily streak, saved in the browser

## Run locally
```bash
npm install
npm run dev      # open http://localhost:5173
npm run build    # production build in dist/
```

## Videos
Place video files in the `videos/` folder. Files are referenced by name
through `src/data/videoManifest.ts`.

## Tech stack
React 19, TypeScript, Vite, Tailwind CSS, lucide-react, motion.
