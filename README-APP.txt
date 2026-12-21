Chemora: installable app version
================================
This folder is a complete, offline-capable app. No packages, no build step.

WAYS TO USE IT
1. Quickest: open index.html in Chrome. Works offline (no install, no hosting).

2. Install it as an app (recommended):
   a. Put this folder online on any free static host. All of these are HTTPS:
        - GitHub Pages: upload the files to a new repository, then Settings > Pages >
          "Deploy from a branch" > main > / (root).
        - Netlify Drop: drag this folder onto https://app.netlify.com/drop
   b. Open the link in Chrome on your Android phone.
   c. Tap the "Install app" button in the header
      (or Chrome menu > "Install app" / "Add to Home screen").
   d. Chemora now has its own icon, opens full screen, and works with no internet
      after the first visit.

3. Make an Android APK file (optional):
   Host the folder (step 2a), then open https://www.pwabuilder.com, paste your link,
   choose Android and download the package.

IF YOU CHANGE ANY FILE
Edit sw.js and change the version in the first line, for example
  var CACHE = 'chemora-b1b3e231f8';  ->  var CACHE = 'chemora-v2';
so phones that already installed the app download your update.

WHAT IS INSIDE
  index.html, style.css, app.js     the app
  data/                             148 items, 118 elements, 35 terms, 1,000 questions
  know/image/, assets/              pictures, logo, hero video
  icons/                            app icons (including the Android adaptive icon)
  manifest.webmanifest              app name, colours, icons, shortcuts
  sw.js                             offline cache (service worker)
