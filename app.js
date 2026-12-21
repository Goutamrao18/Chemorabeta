/* Chemora: plain JavaScript, no libraries, works offline from a local file. */
(function () {
  'use strict';

  var app = document.getElementById('app');
  var modal = document.getElementById('modal');
  var modalBody = document.getElementById('modalBody');
  var lastFocus = null;

  /* ---------- helpers ---------- */
  function esc(v) {
    return String(v == null ? '' : v).replace(/[&<>"']/g, function (c) {
      return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c];
    });
  }
  function store(key, fallback) {
    try { var raw = localStorage.getItem(key); return raw ? JSON.parse(raw) : fallback; } catch (e) { return fallback; }
  }
  function save(key, value) {
    try { localStorage.setItem(key, JSON.stringify(value)); } catch (e) { /* storage blocked: progress just won't persist */ }
  }
  function todayStr(d) { d = d || new Date(); return d.getFullYear() + '-' + (d.getMonth() + 1) + '-' + d.getDate(); }

  /* ---------- progress + streak ---------- */
  var PROGRESS_KEY = 'chemora:progress';
  var STREAK_KEY = 'chemora:streak';
  function num(v) { v = Number(v); return isFinite(v) && v >= 0 ? v : 0; }
  function getProgress() {
    var p = store(PROGRESS_KEY, null), out = { levels: {} };
    if (!p || typeof p !== 'object' || !p.levels || typeof p.levels !== 'object' || Array.isArray(p.levels)) return out;
    Object.keys(p.levels).forEach(function (k) {
      var r = p.levels[k];
      if (r && typeof r === 'object') out.levels[k] = { bestCorrect: Math.min(10, num(r.bestCorrect)), bestPoints: num(r.bestPoints), done: r.done === true };
    });
    return out;
  }
  function getStreak() {
    var s = store(STREAK_KEY, null);
    if (!s || typeof s !== 'object') return { last: '', count: 0 };
    return { last: typeof s.last === 'string' ? s.last : '', count: Math.floor(num(s.count)) };
  }
  function updateStreak() {
    var s = getStreak();
    var t = todayStr();
    if (s.last !== t) {
      var y = new Date(); y.setDate(y.getDate() - 1);
      s.count = s.last === todayStr(y) ? s.count + 1 : 1;
      s.last = t;
      save(STREAK_KEY, s);
    }
    document.getElementById('streakNum').textContent = s.count;
    return s;
  }

  /* ---------- modal ---------- */
  function openModal(html) {
    lastFocus = document.activeElement;
    modalBody.innerHTML = html;
    modal.hidden = false;
    document.body.style.overflow = 'hidden';
    document.getElementById('modalClose').focus();
  }
  function closeModal() {
    modal.hidden = true;
    document.body.style.overflow = '';
    modalBody.innerHTML = '';
    if (lastFocus && lastFocus.focus) lastFocus.focus();
  }
  document.getElementById('modalClose').addEventListener('click', closeModal);
  modal.addEventListener('click', function (e) { if (e.target === modal) closeModal(); });
  document.addEventListener('keydown', function (e) {
    if (modal.hidden) return;
    if (e.key === 'Escape') { closeModal(); return; }
    if (e.key !== 'Tab') return;
    var f = modal.querySelectorAll('button, a[href], input, [tabindex]:not([tabindex="-1"])');
    if (!f.length) return;
    var first = f[0], last = f[f.length - 1];
    if (e.shiftKey && document.activeElement === first) { e.preventDefault(); last.focus(); }
    else if (!e.shiftKey && document.activeElement === last) { e.preventDefault(); first.focus(); }
    else if (!modal.contains(document.activeElement)) { e.preventDefault(); first.focus(); }
  });
  // broken image -> placeholder (error events do not bubble, so capture)
  document.addEventListener('error', function (e) {
    var t = e.target;
    if (t && t.tagName === 'IMG' && t.dataset.fallback) {
      var box = t.parentNode; box.classList.add('empty'); box.textContent = '⚗';
    }
  }, true);

  /* ---------- HOME ---------- */
  function viewHome() {
    var k = window.KNOWLEDGE.length, q = Object.keys(window.CHALLENGE).length;
    app.innerHTML =
      '<section class="hero">' +
        '<video class="hero-video" autoplay muted loop playsinline preload="auto" poster="assets/hero-poster.jpg" aria-hidden="true" tabindex="-1">' +
          '<source src="assets/hero.webm" type="video/webm" /><source src="assets/hero.mp4" type="video/mp4" /></video>' +
        '<div class="hero-scrim"></div>' +
        '<div class="eyebrow">Virtual chemistry lab</div>' +
        '<h1>Learn the lab. Test yourself.</h1>' +
        '<p class="muted" style="max-width:620px">Chemora is a study companion for chemistry students: explore apparatus and reagents, browse the periodic table and glossary, then work through quiz levels.</p>' +
        '<div class="row"><a class="btn primary" href="#challenge">Start a challenge</a><a class="btn" href="#know">Explore the library</a></div>' +
      '</section>' +
      '<div class="grid cols3" style="margin-top:14px" aria-label="What Chemora offers">' +
        '<div class="card"><h3>Know the lab</h3><p class="muted">Explore ' + k + ' apparatus and chemical reagents, the periodic table and a chemistry glossary.</p></div>' +
        '<div class="card"><h3>Test yourself</h3><p class="muted">Work through ' + q + ' progressive challenge levels, from basic concepts to harder problems.</p></div>' +
        '<div class="card"><h3>Track progress</h3><p class="muted">Your progress and daily streak are saved in this browser. No sign-in needed.</p></div>' +
      '</div>' +
      '<h2>Frequently asked questions</h2>' +
      '<details><summary>Do I need an account or internet?</summary><p class="muted">No. Everything runs in your browser and works offline. Your progress is stored on this device only.</p></details>' +
      '<details><summary>How do the challenges work?</summary><p class="muted">Each level has 10 multiple-choice questions with an explanation after every answer. Score at least 7 out of 10 to complete a level.</p></details>' +
      '<details><summary>Where is my progress saved?</summary><p class="muted">In this browser\'s local storage. Clearing site data or using another browser starts fresh.</p></details>';
    heroVideo();
  }

  function heroVideo() {
    var v = app.querySelector('.hero-video');
    if (!v) return;
    v.muted = true; // some browsers only allow autoplay when muted is set in script too
    var reduce = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    if (reduce) { v.removeAttribute('autoplay'); v.pause(); return; }
    var p = v.play(); if (p && p.catch) p.catch(function () { /* autoplay blocked: poster stays visible */ });
    if ('IntersectionObserver' in window) {
      new IntersectionObserver(function (en) {
        if (en[0].isIntersecting) { var q = v.play(); if (q && q.catch) q.catch(function () {}); } else v.pause();
      }, { threshold: 0.05 }).observe(v);
    }
  }

  /* ---------- KNOW ---------- */
  var know = { tab: 'catalog', q: '', cat: 'all', gcat: 'All Terms', gq: '' };

  function viewKnow() {
    app.innerHTML =
      '<h1 style="font-size:2rem">Know library</h1>' +
      '<div class="subtabs" role="tablist">' +
        ['catalog:Catalog', 'periodic:Periodic table', 'glossary:Glossary'].map(function (s) {
          var p = s.split(':');
          return '<button role="tab" data-sub="' + p[0] + '" class="' + (know.tab === p[0] ? 'active' : '') + '">' + p[1] + '</button>';
        }).join('') +
      '</div><div id="knowBody"></div>';
    app.querySelector('.subtabs').addEventListener('click', function (e) {
      var b = e.target.closest('button[data-sub]'); if (!b) return;
      know.tab = b.dataset.sub; viewKnow();
    });
    if (know.tab === 'catalog') knowCatalog();
    else if (know.tab === 'periodic') knowPeriodic();
    else knowGlossary();
  }

  function knowCatalog() {
    var cats = ['all'].concat(Array.from(new Set(window.KNOWLEDGE.map(function (i) { return i.category; }))));
    var body = document.getElementById('knowBody');
    body.innerHTML =
      '<input type="search" id="kq" placeholder="Search apparatus and chemicals..." value="' + esc(know.q) + '" aria-label="Search the catalog" />' +
      '<div class="chips" id="kcats">' + cats.map(function (c) {
        return '<button class="chip ' + (know.cat === c ? 'active' : '') + '" data-cat="' + esc(c) + '">' + esc(c === 'all' ? 'All' : c) + '</button>';
      }).join('') + '</div><p class="muted" id="kcount"></p><div class="grid cards" id="klist"></div>';
    function draw() {
      var q = know.q.trim().toLowerCase();
      var items = window.KNOWLEDGE.filter(function (i) {
        return (know.cat === 'all' || i.category === know.cat) &&
          (!q || (i.name + ' ' + i.description + ' ' + (i.formula || '') + ' ' + (i.formulaName || '')).toLowerCase().indexOf(q) !== -1);
      });
      document.getElementById('kcount').textContent = items.length + ' item' + (items.length === 1 ? '' : 's');
      document.getElementById('klist').innerHTML = items.map(function (i) {
        var thumb = i.image
          ? '<div class="thumb"><img src="' + esc(i.image) + '" alt="' + esc(i.name) + '" loading="lazy" data-fallback="1" /></div>'
          : '<div class="thumb empty">⚗</div>';
        return '<button class="card click" data-id="' + esc(i.id) + '">' + thumb +
          '<span class="tag">' + esc(i.tag || i.category) + '</span><h3>' + esc(i.name) + '</h3>' +
          (i.formula ? '<div class="muted">' + esc(i.formula) + '</div>' : '') + '</button>';
      }).join('') || '<p class="muted">No matches. Try a different search.</p>';
    }
    draw();
    document.getElementById('kq').addEventListener('input', function (e) { know.q = e.target.value; draw(); });
    document.getElementById('kcats').addEventListener('click', function (e) {
      var b = e.target.closest('[data-cat]'); if (!b) return;
      know.cat = b.dataset.cat;
      Array.prototype.forEach.call(document.querySelectorAll('#kcats .chip'), function (c) { c.classList.toggle('active', c === b); });
      draw();
    });
    document.getElementById('klist').addEventListener('click', function (e) {
      var b = e.target.closest('[data-id]'); if (!b) return;
      var i = window.KNOWLEDGE.filter(function (x) { return x.id === b.dataset.id; })[0]; if (!i) return;
      openModal(
        '<span class="tag">' + esc(i.tag || i.category) + '</span><h2 id="modalTitle" style="margin-top:8px">' + esc(i.name) + '</h2>' +
        (i.image ? '<div class="thumb" style="height:180px"><img style="max-height:170px" src="' + esc(i.image) + '" alt="' + esc(i.name) + '" data-fallback="1" /></div>' : '') +
        '<p>' + esc(i.description) + '</p>' +
        (i.formula ? '<p><span class="formula">' + esc(i.formula) + '</span>' + (i.formulaName ? ' <span class="muted">' + esc(i.formulaName) + '</span>' : '') + '</p>' : '') +
        (i.info ? '<p class="muted">' + esc(i.info) + '</p>' : ''));
    });
  }

  function fmt(v, unit) { return v == null || v === '' ? 'Unknown' : esc(v) + (unit || ''); }

  function knowPeriodic() {
    var labels = window.ELEMENT_CATEGORIES, cells = [];
    var els = window.ELEMENTS;
    els.forEach(function (e) {
      var row, col;
      if (e.category === 'lanthanoid') { row = 9; col = e.number - 57 + 3; }
      else if (e.category === 'actinoid') { row = 10; col = e.number - 89 + 3; }
      else { row = e.period; col = e.group; }
      cells.push('<button class="el c-' + esc(e.category) + '" style="grid-row:' + row + ';grid-column:' + col + '" data-n="' + e.number + '" aria-label="' + esc(e.name) + '">' +
        '<i>' + e.number + '</i><b>' + esc(e.symbol) + '</b><span>' + esc(e.name) + '</span></button>');
    });
    cells.push('<div class="ph" style="grid-row:6;grid-column:3">57-71</div><div class="ph" style="grid-row:7;grid-column:3">89-103</div>');
    var legend = Object.keys(labels).map(function (k) { return '<span class="c-' + k + '">' + esc(labels[k]) + '</span>'; }).join('');
    document.getElementById('knowBody').innerHTML =
      '<p class="muted">Tap an element for its details.</p><div class="legend">' + legend + '</div>' +
      '<div class="ptwrap"><div class="pt" style="grid-template-rows:repeat(7,auto) 12px repeat(2,auto)">' + cells.join('') + '</div></div>';
    document.querySelector('.pt').addEventListener('click', function (ev) {
      var b = ev.target.closest('[data-n]'); if (!b) return;
      var e = els.filter(function (x) { return x.number === +b.dataset.n; })[0]; if (!e) return;
      openModal(
        '<span class="tag">' + esc(labels[e.category] || e.category) + '</span>' +
        '<h2 id="modalTitle" style="margin-top:8px">' + esc(e.name) + ' (' + esc(e.symbol) + ')</h2>' +
        '<p>' + esc(e.summary) + '</p><dl class="facts">' +
        '<dt>Atomic number</dt><dd>' + e.number + '</dd>' +
        '<dt>Atomic mass</dt><dd>' + fmt(e.atomicMass) + '</dd>' +
        '<dt>Period / group</dt><dd>' + e.period + ' / ' + (e.category === 'lanthanoid' || e.category === 'actinoid' ? 'f-block' : e.group) + '</dd>' +
        '<dt>Block</dt><dd>' + esc(e.block) + '</dd>' +
        '<dt>Phase</dt><dd>' + esc(e.phase) + '</dd>' +
        '<dt>Electron configuration</dt><dd>' + fmt(e.electronConfiguration) + '</dd>' +
        '<dt>Electronegativity</dt><dd>' + fmt(e.electronegativity) + '</dd>' +
        '<dt>Melting point</dt><dd>' + fmt(e.meltingPoint, ' K') + '</dd>' +
        '<dt>Boiling point</dt><dd>' + fmt(e.boilingPoint, ' K') + '</dd>' +
        '<dt>Density</dt><dd>' + fmt(e.density, ' g/cm³ (g/L for gases)') + '</dd>' +
        '<dt>Oxidation states</dt><dd>' + fmt(e.oxidationStates) + '</dd>' +
        '<dt>Discovered</dt><dd>' + fmt(e.discoveredYear) + '</dd></dl>');
    });
  }

  function knowGlossary() {
    var cats = window.GLOSSARY_CATEGORIES;
    var body = document.getElementById('knowBody');
    body.innerHTML =
      '<input type="search" id="gq" placeholder="Search terms..." value="' + esc(know.gq) + '" aria-label="Search the glossary" />' +
      '<div class="chips" id="gcats">' + cats.map(function (c) {
        return '<button class="chip ' + (know.gcat === c ? 'active' : '') + '" data-cat="' + esc(c) + '">' + esc(c) + '</button>';
      }).join('') + '</div><div id="glist"></div>';
    function draw() {
      var q = know.gq.trim().toLowerCase();
      var items = window.GLOSSARY.filter(function (t) {
        return (know.gcat === 'All Terms' || t.category === know.gcat) &&
          (!q || (t.term + ' ' + t.definition).toLowerCase().indexOf(q) !== -1);
      });
      document.getElementById('glist').innerHTML = items.map(function (t) {
        return '<details><summary>' + esc(t.term) + ' <span class="tag">' + esc(t.category) + '</span></summary>' +
          '<p>' + esc(t.definition) + '</p>' +
          (t.formula ? '<p><span class="formula">' + esc(t.formula) + '</span></p>' : '') +
          '<p class="muted"><strong>Example:</strong> ' + esc(t.example) + '</p>' +
          (t.relatedTerms && t.relatedTerms.length ? '<p class="muted">Related: ' + t.relatedTerms.map(esc).join(', ') + '</p>' : '') +
          '</details>';
      }).join('') || '<p class="muted">No matching terms.</p>';
    }
    draw();
    document.getElementById('gq').addEventListener('input', function (e) { know.gq = e.target.value; draw(); });
    document.getElementById('gcats').addEventListener('click', function (e) {
      var b = e.target.closest('[data-cat]'); if (!b) return;
      know.gcat = b.dataset.cat;
      Array.prototype.forEach.call(document.querySelectorAll('#gcats .chip'), function (c) { c.classList.toggle('active', c === b); });
      draw();
    });
  }

  /* ---------- CHALLENGE ---------- */
  var PASS = 7; // correct answers needed to complete a level
  var quiz = null, pendingLevel = 0;

  function viewChallenge() {
    quiz = null;
    if (pendingLevel) { var lv = pendingLevel; pendingLevel = 0; startLevel(lv); return; }
    var prog = getProgress(), total = Object.keys(window.CHALLENGE).length, done = 0, cells = [];
    for (var n = 1; n <= total; n++) {
      var r = prog.levels[n], ok = r && r.done;
      if (ok) done++;
      cells.push('<button class="lvl ' + (ok ? 'done' : '') + '" data-level="' + n + '" aria-label="Level ' + n + (ok ? ', completed' : '') + '">' + n +
        '<small>' + (r ? r.bestCorrect + '/10' : '·') + '</small></button>');
    }
    app.innerHTML = '<h1 style="font-size:2rem">Challenge arena</h1>' +
      '<p class="muted">' + done + ' of ' + total + ' levels completed. Score ' + PASS + '/10 or more to complete a level.</p>' +
      '<div class="levels">' + cells.join('') + '</div>';
    app.querySelector('.levels').addEventListener('click', function (e) {
      var b = e.target.closest('[data-level]'); if (b) startLevel(+b.dataset.level);
    });
  }

  function startLevel(n) {
    quiz = { level: n, i: 0, correct: 0, points: 0, answered: false, qs: window.CHALLENGE[n] };
    drawQuestion();
    window.scrollTo(0, 0);
  }

  function drawQuestion() {
    var q = quiz.qs[quiz.i], total = quiz.qs.length;
    app.innerHTML = '<div class="quiz">' +
      '<div class="muted">Level ' + quiz.level + ' · Question ' + (quiz.i + 1) + ' of ' + total + ' · ' + esc(q.topic) + ' · ' + esc(q.difficulty) + '</div>' +
      '<div class="bar"><div style="width:' + (quiz.i / total * 100) + '%"></div></div>' +
      '<h2 id="qTitle" tabindex="-1" style="margin-top:0;outline:none">' + esc(q.question) + '</h2>' +
      '<div id="opts">' + q.options.map(function (o, idx) {
        return '<button class="opt" data-i="' + idx + '">' + esc(o) + '</button>';
      }).join('') + '</div><div id="fb"></div>' +
      '<div class="row"><a class="btn" href="#challenge">Quit level</a></div></div>';
    quiz.answered = false;
    if (quiz.i > 0) document.getElementById('qTitle').focus({ preventScroll: true });
    document.getElementById('opts').addEventListener('click', function (e) {
      var b = e.target.closest('.opt'); if (!b || quiz.answered) return;
      quiz.answered = true;
      var pick = +b.dataset.i, right = pick === q.answer;
      if (right) { quiz.correct++; quiz.points += q.points || 100; }
      Array.prototype.forEach.call(document.querySelectorAll('.opt'), function (o) {
        o.disabled = true;
        if (+o.dataset.i === q.answer) o.classList.add('right');
        else if (o === b) o.classList.add('wrong');
      });
      var last = quiz.i === total - 1;
      document.getElementById('fb').innerHTML =
        '<div class="explain"><strong>' + (right ? 'Correct!' : 'Not quite.') + '</strong> ' + esc(q.explanation) + '</div>' +
        '<div class="row"><button class="btn primary" id="nextBtn">' + (last ? 'See results' : 'Next question') + '</button></div>';
      document.getElementById('nextBtn').focus();
      document.getElementById('nextBtn').addEventListener('click', function () {
        if (last) finishLevel(); else { quiz.i++; drawQuestion(); window.scrollTo(0, 0); }
      });
    });
  }

  function finishLevel() {
    var n = quiz.level, total = quiz.qs.length, passed = quiz.correct >= PASS;
    var prog = getProgress(), prev = prog.levels[n] || { bestCorrect: 0, bestPoints: 0, done: false };
    prog.levels[n] = {
      bestCorrect: Math.max(prev.bestCorrect, quiz.correct),
      bestPoints: Math.max(prev.bestPoints, quiz.points),
      done: prev.done || passed
    };
    save(PROGRESS_KEY, prog);
    var hasNext = n < Object.keys(window.CHALLENGE).length;
    app.innerHTML = '<div class="quiz card" style="text-align:center">' +
      '<div class="eyebrow">Level ' + n + ' ' + (passed ? 'complete' : 'not yet complete') + '</div>' +
      '<div class="stat">' + quiz.correct + ' / ' + total + '<small>' + quiz.points + ' points this run</small></div>' +
      '<p class="muted">' + (passed ? 'Well done! You can move on to the next level.' : 'You need ' + PASS + ' correct answers to complete this level. Try again!') + '</p>' +
      '<div class="row" style="justify-content:center">' +
        '<button class="btn" id="again">Try again</button>' +
        (hasNext ? '<button class="btn primary" id="nextLvl">Next level</button>' : '') +
        '<a class="btn" href="#challenge">All levels</a><a class="btn" href="#progress">My progress</a></div></div>';
    document.getElementById('again').addEventListener('click', function () { startLevel(n); });
    var nl = document.getElementById('nextLvl'); if (nl) nl.addEventListener('click', function () { startLevel(n + 1); });
  }

  /* ---------- PROGRESS ---------- */
  function viewProgress() {
    var prog = getProgress(), streak = getStreak();
    var total = Object.keys(window.CHALLENGE).length, attempted = 0, done = 0, points = 0, correct = 0, nextLevel = 1;
    for (var n = 1; n <= total; n++) {
      var r = prog.levels[n];
      if (r) { attempted++; points += r.bestPoints; correct += r.bestCorrect; if (r.done) done++; }
    }
    for (var m = 1; m <= total; m++) { if (!(prog.levels[m] && prog.levels[m].done)) { nextLevel = m; break; } nextLevel = total; }
    var acc = attempted ? Math.round(correct / (attempted * 10) * 100) : 0;
    app.innerHTML = '<h1 style="font-size:2rem">Learning progress</h1>' +
      '<div class="grid cols3">' +
        '<div class="card stat">' + done + ' / ' + total + '<small>Levels completed</small></div>' +
        '<div class="card stat">' + points + '<small>Best points</small></div>' +
        '<div class="card stat">' + acc + '%<small>Accuracy on attempted levels</small></div>' +
        '<div class="card stat">' + (streak.count || 0) + ' days<small>Daily streak</small></div>' +
      '</div>' +
      '<div class="bar" style="margin-top:20px"><div style="width:' + (done / total * 100) + '%"></div></div>' +
      '<div class="row"><button class="btn primary" id="cont">' + (done === total ? 'Replay level ' + total : (attempted ? 'Continue with level ' + nextLevel : 'Start level 1')) + '</button>' +
      '<button class="btn" id="reset">Reset progress</button></div>';
    document.getElementById('cont').addEventListener('click', function () { pendingLevel = nextLevel; if (location.hash === '#challenge') route(); else location.hash = '#challenge'; });
    document.getElementById('reset').addEventListener('click', function () {
      if (confirm('Reset all levels and points on this device?')) { save(PROGRESS_KEY, { levels: {} }); viewProgress(); }
    });
  }

  /* ---------- router ---------- */
  var views = { home: viewHome, know: viewKnow, challenge: viewChallenge, progress: viewProgress };
  function route() {
    var tab = (location.hash || '#home').replace('#', '').split('/')[0];
    if (!Object.prototype.hasOwnProperty.call(views, tab)) tab = 'home';
    Array.prototype.forEach.call(document.querySelectorAll('.tabs a'), function (a) {
      a.classList.toggle('active', a.dataset.tab === tab);
    });
    document.title = { home: 'Home', know: 'Know library', challenge: 'Challenge arena', progress: 'Learning progress' }[tab] + ' | Chemora';
    closeModal();
    views[tab]();
    window.scrollTo(0, 0);
  }
  window.addEventListener('hashchange', route);
  /* ---------- installable app: offline cache + install button ---------- */
  var deferredInstall = null, installBtn = document.getElementById('installBtn');
  window.addEventListener('beforeinstallprompt', function (e) {
    e.preventDefault(); deferredInstall = e; if (installBtn) installBtn.hidden = false;
  });
  window.addEventListener('appinstalled', function () { deferredInstall = null; if (installBtn) installBtn.hidden = true; });
  if (installBtn) installBtn.addEventListener('click', function () {
    if (!deferredInstall) return;
    deferredInstall.prompt();
    deferredInstall.userChoice.then(function () { deferredInstall = null; installBtn.hidden = true; });
  });
  // Service workers only run on http(s); opening index.html from a folder still works without one.
  if ('serviceWorker' in navigator && /^https?:$/.test(location.protocol)) {
    window.addEventListener('load', function () { navigator.serviceWorker.register('sw.js').catch(function () { /* app still works online */ }); });
  }

  updateStreak();
  route();
})();
