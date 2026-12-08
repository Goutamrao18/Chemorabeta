# Changes from full Chemora to Chemora Beta

## Removed
- **AI assistant** (Gemini integration, chat widget, "Ask AI" buttons on the AI tutor trigger)
- **Admin panel** (all admin tabs, OTP/2FA login, audit logs, usage dashboard)
- **User accounts** (Supabase authentication, sign-in/sign-up card, profile pictures, account page, sign-out)
- **Backend server** (Express server, API routes, rate limiting, usage tracking, Upstash cache)
- **Reviews and notifications** (peer reviews section, notification board, announcements)
- **Guided Experiments** tab and its server-side science lookups
- **Bioscience & 3D molecules** view and AlphaFold/PDB lookups
- **PWA and offline support** (service worker, install button, offline banner)
- **Command palette, coach tour, cookie banner**
- **SEO generation, security/CSP scripts, deployment config** (Vercel, GitHub workflow)
- **Dark/light theme switching** (dark theme only)

## Kept
- Home, Know (catalog, periodic table, glossary), Challenge (100 levels), Progress
- Video player code (videos to be added to the `videos/` folder)
- Glossary, periodic table, apparatus images, and all challenge data

## Changed
- Progress is saved in the browser (no login required)
- Video URLs point to the local `/videos` folder instead of Supabase
- Dependencies reduced to front-end packages only
