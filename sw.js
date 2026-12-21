/* Chemora service worker: caches the whole app so it works offline. Generated file. */
var CACHE = 'chemora-b1b3e231f8';
var ASSETS = [
 "./",
 "app.js",
 "assets/chemora-mark.svg",
 "assets/favicon.png",
 "assets/hero-poster.jpg",
 "assets/hero.mp4",
 "assets/hero.webm",
 "data/challenge.js",
 "data/glossary.js",
 "data/knowledge.js",
 "data/periodic.js",
 "icons/apple-touch-icon.png",
 "icons/icon-192.png",
 "icons/icon-512-maskable.png",
 "icons/icon-512.png",
 "index.html",
 "know/image/balance.png",
 "know/image/beaker.png",
 "know/image/boiling-flask.png",
 "know/image/bunsen-burner.png",
 "know/image/burette.png",
 "know/image/chemical-resistant-gloves.png",
 "know/image/conical-flask.png",
 "know/image/crucible.png",
 "know/image/dropper-bottle.png",
 "know/image/dropping-pipette.png",
 "know/image/evaporating-dish.png",
 "know/image/filter-flask.png",
 "know/image/funnel.png",
 "know/image/gas-jar.png",
 "know/image/glass-rod.png",
 "know/image/lab-coat.png",
 "know/image/litmus-filter-paper.png",
 "know/image/measuring-cylinder.png",
 "know/image/mortar-pestle.png",
 "know/image/pipette.png",
 "know/image/reagent-bottle.png",
 "know/image/retort-stand.png",
 "know/image/ring-stand-clamps.png",
 "know/image/safety-goggles.png",
 "know/image/separating-funnel.png",
 "know/image/spatula-scoop.png",
 "know/image/spatula.png",
 "know/image/test-tube.png",
 "know/image/thermometer.png",
 "know/image/tongs-forceps.png",
 "know/image/tripod-stand.png",
 "know/image/volumetric-flask.png",
 "know/image/wash-bottle.png",
 "know/image/watch-glass.png",
 "know/image/wire-gauze.png",
 "manifest.webmanifest",
 "style.css"
];

self.addEventListener('install', function (e) {
  e.waitUntil(caches.open(CACHE).then(function (c) { return c.addAll(ASSETS); }).then(function () { return self.skipWaiting(); }));
});

self.addEventListener('activate', function (e) {
  e.waitUntil(caches.keys().then(function (keys) {
    return Promise.all(keys.filter(function (k) { return k.indexOf('chemora-') === 0 && k !== CACHE; }).map(function (k) { return caches.delete(k); }));
  }).then(function () { return self.clients.claim(); }));
});

// Browsers ask for video in byte ranges; answer those from the cached copy so video plays offline.
function rangeFromCache(request) {
  return caches.match(request.url, { ignoreSearch: true }).then(function (cached) {
    if (!cached) return fetch(request);
    return cached.arrayBuffer().then(function (buf) {
      var m = /bytes=(\d*)-(\d*)/.exec(request.headers.get('range') || '');
      var start = m && m[1] ? parseInt(m[1], 10) : 0;
      var end = m && m[2] ? parseInt(m[2], 10) : buf.byteLength - 1;
      end = Math.min(end, buf.byteLength - 1);
      var part = buf.slice(start, end + 1);
      return new Response(part, { status: 206, statusText: 'Partial Content', headers: {
        'Content-Type': cached.headers.get('Content-Type') || 'video/mp4',
        'Content-Range': 'bytes ' + start + '-' + end + '/' + buf.byteLength,
        'Content-Length': String(part.byteLength) } });
    });
  });
}

self.addEventListener('fetch', function (e) {
  var req = e.request;
  if (req.method !== 'GET' || new URL(req.url).origin !== self.location.origin) return;
  if (req.headers.has('range')) { e.respondWith(rangeFromCache(req)); return; }
  e.respondWith(caches.match(req, { ignoreSearch: true }).then(function (hit) {
    if (hit) return hit;
    return fetch(req).then(function (res) {
      if (res && res.ok) { var copy = res.clone(); caches.open(CACHE).then(function (c) { c.put(req, copy); }); }
      return res;
    }).catch(function () { if (req.mode === 'navigate') return caches.match('index.html'); });
  }));
});
