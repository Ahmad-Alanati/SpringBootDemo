// Shared behaviour for the demo project docs: scroll progress, nav highlighting,
// reveal-on-scroll, staggered diagram animation, typing effect, stepper, tabs.
(function () {
  const reduced = window.matchMedia('(prefers-reduced-motion: reduce)').matches;

  // Scroll progress bar
  const bar = document.getElementById('progress');
  const onScroll = () => {
    const h = document.documentElement;
    const max = h.scrollHeight - h.clientHeight;
    if (bar) bar.style.width = (max > 0 ? (h.scrollTop / max) * 100 : 0) + '%';
  };
  document.addEventListener('scroll', onScroll, { passive: true });
  onScroll();

  // Highlight the nav link of the section in view
  const links = [...document.querySelectorAll('nav.top a[href^="#"]')];
  const byId = new Map(links.map(a => [a.getAttribute('href').slice(1), a]));
  const navObs = new IntersectionObserver(entries => {
    entries.forEach(e => {
      if (e.isIntersecting) {
        links.forEach(a => a.classList.remove('active'));
        const a = byId.get(e.target.id);
        if (a) a.classList.add('active');
      }
    });
  }, { rootMargin: '-45% 0px -50% 0px' });
  document.querySelectorAll('section[id]').forEach(s => navObs.observe(s));

  // Stagger diagram nodes: each .n gets a growing delay
  document.querySelectorAll('.diagram.animate').forEach(d => {
    d.querySelectorAll('.n').forEach((n, i) => { n.style.transitionDelay = (i * 0.12) + 's'; });
  });

  // Reveal elements and diagrams when they scroll into view
  const revealObs = new IntersectionObserver(entries => {
    entries.forEach(e => {
      if (e.isIntersecting) { e.target.classList.add('in'); revealObs.unobserve(e.target); }
    });
  }, { threshold: 0.15 });
  document.querySelectorAll('.reveal, .diagram.animate, .meters').forEach(el => revealObs.observe(el));

  // Typing effect: <div class="typed" data-lines='["a","b"]'>
  document.querySelectorAll('.typed[data-lines]').forEach(el => {
    const lines = JSON.parse(el.dataset.lines);
    if (reduced) { el.textContent = lines[0]; return; }
    let li = 0, ci = 0, deleting = false;
    const tick = () => {
      const line = lines[li];
      el.textContent = line.slice(0, ci);
      if (!deleting && ci < line.length) { ci++; setTimeout(tick, 45); }
      else if (!deleting) { deleting = true; setTimeout(tick, 1800); }
      else if (ci > 0) { ci--; setTimeout(tick, 18); }
      else { deleting = false; li = (li + 1) % lines.length; setTimeout(tick, 300); }
    };
    tick();
  });

  // Stepper: <div class="stepper"><div class="pipeline"><div class="step" data-detail="...">
  document.querySelectorAll('.stepper').forEach(root => {
    const steps = [...root.querySelectorAll('.step')];
    const detail = root.querySelector('.step-detail');
    let i = 0, timer = null;
    const show = k => {
      i = (k + steps.length) % steps.length;
      steps.forEach((s, j) => s.classList.toggle('active', j === i));
      if (detail) detail.innerHTML = '<p>' + steps[i].dataset.detail + '</p>';
    };
    const play = () => { stop(); if (!reduced) timer = setInterval(() => show(i + 1), 3500); };
    const stop = () => { if (timer) clearInterval(timer); timer = null; };
    steps.forEach((s, j) => s.addEventListener('click', () => { show(j); stop(); }));
    const prev = root.querySelector('[data-prev]'), next = root.querySelector('[data-next]'), pp = root.querySelector('[data-play]');
    if (prev) prev.addEventListener('click', () => { stop(); show(i - 1); });
    if (next) next.addEventListener('click', () => { stop(); show(i + 1); });
    if (pp) pp.addEventListener('click', () => { timer ? stop() : play(); pp.textContent = timer ? 'Pause' : 'Play'; });
    show(0);
    // Start auto-play once the stepper is visible
    new IntersectionObserver((es, o) => { if (es[0].isIntersecting) { play(); o.disconnect(); } }, { threshold: .4 }).observe(root);
  });

  // Tabs: <div class="tabset"><div class="tabs"><button data-tab="x">  <div class="tabpanel" data-panel="x">
  document.querySelectorAll('.tabset').forEach(set => {
    const buttons = set.querySelectorAll('.tabs button');
    const panels = set.querySelectorAll('.tabpanel');
    buttons.forEach(b => b.addEventListener('click', () => {
      buttons.forEach(x => x.classList.toggle('active', x === b));
      panels.forEach(p => p.classList.toggle('active', p.dataset.panel === b.dataset.tab));
    }));
  });

  // Approach switch (combined doc): <div class="switcher"><div class="switch"><button data-show="spec">
  document.querySelectorAll('.switcher').forEach(root => {
    const buttons = root.querySelectorAll('.switch button');
    const views = root.querySelectorAll('[data-view]');
    const pick = name => {
      buttons.forEach(b => {
        b.classList.remove('on-spec', 'on-code');
        if (b.dataset.show === name) b.classList.add('on-' + name);
      });
      views.forEach(v => {
        const on = v.dataset.view === name;
        v.style.display = on ? '' : 'none';
        if (on) { v.classList.remove('in'); void v.offsetWidth; v.classList.add('in'); }
      });
    };
    buttons.forEach(b => b.addEventListener('click', () => pick(b.dataset.show)));
    pick(buttons[0].dataset.show);
  });
})();
