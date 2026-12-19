/* PixelAds - rewarded ad bridge.
 *
 * On Android (WebView wrapper in /mobile) the native layer injects `window.AndroidAds`
 * and calls `window.__onAdResult(placement, earned)` when the AdMob rewarded ad closes.
 * In a normal browser this file shows a small simulated ad so the reward flow can be tested.
 */
(function () {
  'use strict';

  let pending = null;

  function simulate(placement) {
    return new Promise(resolve => {
      const box = document.getElementById('adbox');
      const label = document.getElementById('ad-count');
      const bar = document.getElementById('ad-bar');
      if (!box) { resolve({ earned: true }); return; }
      box.classList.remove('hidden');
      let left = 3.0;
      label.textContent = 'Your reward is ready in 3...';
      bar.style.width = '0%';
      const started = performance.now();
      const timer = setInterval(() => {
        const el = (performance.now() - started) / 1000;
        left = Math.max(0, 3.0 - el);
        bar.style.width = Math.min(100, (el / 3.0) * 100) + '%';
        if (left > 0) {
          label.textContent = 'Your reward is ready in ' + Math.ceil(left) + '...';
        } else {
          clearInterval(timer);
          label.textContent = 'Reward granted!';
          setTimeout(() => {
            box.classList.add('hidden');
            resolve({ earned: true, placement });
          }, 700);
        }
      }, 60);
    });
  }

  window.PixelAds = {
    isNative: !!(window.AndroidAds && typeof window.AndroidAds.showRewarded === 'function'),

    /** Shows a rewarded ad. Resolves { earned: true|false, placement }. */
    showRewarded(placement) {
      return new Promise(resolve => {
        if (this.isNative) {
          pending = { placement, resolve };
          try {
            window.AndroidAds.showRewarded(String(placement));
          } catch (e) {
            pending = null;
            resolve({ earned: false, placement, error: String(e) });
          }
          return;
        }
        simulate(placement).then(resolve);
      });
    },
  };

  // Called from the Android native layer (MainActivity.java).
  window.__onAdResult = function (placement, earned) {
    if (!pending) return;
    const p = pending;
    pending = null;
    p.resolve({ earned: !!earned, placement: p.placement });
  };
})();
