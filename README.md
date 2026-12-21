# Chemora (Android)

Native Android rewrite of **Chemora Beta**, a virtual chemistry lab study companion built with Kotlin and Jetpack Compose. Everything works completely offline with no sign-in, database server, or external API required.

## Features
- **Home:** Hero overview card, quick actions, lab summary cards, and expandable FAQ accordions.
- **Know library:**
  - **Catalog:** Searchable and category-filterable grid of 148 apparatus, chemicals, concepts, and experiments with detail dialogs and bundled WebP imagery.
  - **Periodic table:** Full 18-column interactive table of all 118 elements with category legend and 12-field element detail dialogs.
  - **Glossary:** Searchable and filterable list of 35 chemistry terms with expandable definitions, formulas, examples, and related terms.
- **Challenge arena:** 100 progressive quiz levels (1,000 multiple-choice questions total) with instant feedback, explanations, score tracking, and a 7/10 pass threshold.
- **Progress:** Completed levels, best points, accuracy across attempted levels, daily streak tracking, continue CTA, and reset confirmation dialog persisted locally via Jetpack DataStore.

## Tech Stack
- Kotlin, Jetpack Compose, Material 3
- Navigation Compose & ViewModel / StateFlow
- Jetpack DataStore Preferences
- Coil (for bundled asset image loading)
- Bundled local Google Fonts (`Space Grotesk`, `Inter`, `JetBrains Mono`)
- Gradle Kotlin DSL (`compileSdk 36`, `minSdk 24`, JDK 21)

## Notes
- The looping hero background video (`hero.mp4` / `hero.webm`) from the web version was replaced with the bundled hero poster (`img_hero_poster.jpg`) to keep the APK lightweight and reliable offline.
- Service worker / web install prompt logic from the web app is not needed on native Android.
