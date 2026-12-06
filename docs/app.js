// ===== 1. PENGATURAN: ganti USERNAME dengan nama akun GitHub kamu =====
const REPO = "habib240170138/SnapBook";               // contoh: "budi123/SnapBook"
const APK_NAME = "SnapBook.apk";                // nama file APK yang diunggah di GitHub Releases

(function () {
  "use strict";
  const reduce = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
  const $ = (s, r = document) => r.querySelector(s);
  const $$ = (s, r = document) => Array.from(r.querySelectorAll(s));

  // ===== 2. TOMBOL UNDUH (mengarah ke rilis terbaru di GitHub) =====
  const belumDiatur = REPO.startsWith("USERNAME");
  const apkUrl = `https://github.com/${REPO}/releases/latest/download/${APK_NAME}`;
  $$("[data-download]").forEach(a => { a.href = belumDiatur ? "#unduh" : apkUrl; });
  $("#dlBtn").href = belumDiatur ? "#unduh" : apkUrl;
  $("#dlNote").textContent = belumDiatur
    ? "Pemilik situs: buka docs/app.js lalu isi REPO dengan nama akun GitHub kamu."
    : "Versi terbaru selalu diambil dari GitHub Releases.";
  $("#year").textContent = new Date().getFullYear();

  // ===== 3. PECAH TEKS JADI KATA (dipakai untuk animasi judul per kata) =====
  function splitWords(el) {
    const kata = el.textContent.trim().split(/\s+/);
    el.setAttribute("aria-label", el.textContent.trim());
    el.innerHTML = kata.map(k => `<span class="w" aria-hidden="true">${k}</span>`).join(" ");
    return $$(".w", el);
  }
  const hero = $("#heroTitle");
  const heroWords = splitWords(hero);
  const headings = $$("h2.split").map(h => ({ h, words: splitWords(h) }));
  $$(".split").forEach(el => (el.style.visibility = "visible"));

  if (reduce || !window.gsap) return;   // pengguna minta tanpa animasi / library gagal dimuat

  // ===== 4. LENIS: smooth scroll, disinkronkan dengan GSAP ScrollTrigger =====
  gsap.registerPlugin(ScrollTrigger);
  const lenis = new Lenis({ duration: 1.15, smoothWheel: true });
  lenis.on("scroll", ScrollTrigger.update);
  gsap.ticker.add(t => lenis.raf(t * 1000));
  gsap.ticker.lagSmoothing(0);
  $$('a[href^="#"]').forEach(a => a.addEventListener("click", e => {
    const id = a.getAttribute("href");
    if (id.length > 1 && $(id)) { e.preventDefault(); lenis.scrollTo(id, { offset: -60 }); }
  }));

  // ===== 5. HERO (GSAP timeline saat halaman dibuka) =====
  gsap.set(heroWords, { opacity: 0, yPercent: 80 });
  gsap.timeline({ defaults: { ease: "power3.out" } })
    .to(".eyebrow", { opacity: 1, duration: .6 })
    .to(heroWords, { opacity: 1, yPercent: 0, duration: .8, stagger: .07 }, "-=.3")
    .to("#heroLead", { opacity: 1, duration: .7 }, "-=.3")
    .to(".cta", { opacity: 1, duration: .7 }, "-=.5")
    .from("#phone", { y: 80, opacity: 0, rotate: 6, duration: 1.1 }, 0.2);

  // ===== 6. SCROLLTRIGGER: judul section muncul PER KATA mengikuti scroll =====
  headings.forEach(({ h, words }) => {
    gsap.fromTo(words, { opacity: .12, yPercent: 40 }, {
      opacity: 1, yPercent: 0, ease: "none", stagger: .15,
      scrollTrigger: { trigger: h, start: "top 88%", end: "top 38%", scrub: true }
    });
  });

  // ===== 7. SCROLLTRIGGER: ponsel parallax + progress bar =====
  gsap.to("#phone", { yPercent: -12, rotate: -3, ease: "none",
    scrollTrigger: { trigger: ".hero", start: "top top", end: "bottom top", scrub: true } });
  gsap.to("#progress", { scaleX: 1, ease: "none",
    scrollTrigger: { start: 0, end: "max", scrub: .2 } });

  // ===== 8. MOTION: kartu masuk bertahap + efek hover =====
  if (window.Motion) {
    const { animate, inView, hover, stagger } = Motion;
    ["#featureGrid", "#paketGrid", "#steps"].forEach(sel => {
      const wadah = $(sel);
      inView(wadah, () => {
        animate($$(".card, li", wadah), { opacity: [0, 1], y: [48, 0] },
          { duration: .7, delay: stagger(.09), ease: [.22, 1, .36, 1] });
      }, { amount: .2 });
    });
    hover(".card", el => {
      animate(el, { y: -10, scale: 1.025 }, { duration: .25 });
      el.style.borderColor = "#D4AF37";
      return () => { animate(el, { y: 0, scale: 1 }, { duration: .35 }); el.style.borderColor = ""; };
    });
  } else {
    $$(".card, .steps li").forEach(el => (el.style.opacity = 1));
  }
})();