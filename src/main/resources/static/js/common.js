// 通用工具：API 请求、TTS 发音、反馈提示

async function api(path, options = {}) {
  const resp = await fetch(path, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  });
  const body = await resp.json();
  if (body.code !== 200) {
    throw new Error(body.message || '出错了，再试一次吧');
  }
  return body.data;
}

// 朗读英文：优先用有道真人发音（国内网络稳定），失败时降级浏览器 TTS
// 注意：浏览器规定用户点击页面前不允许自动发声，首次自动朗读可能被拦截，属正常现象
let ttsAudio = null;
function speak(text) {
  if (ttsAudio) { ttsAudio.pause(); ttsAudio = null; }
  const audio = new Audio('https://dict.youdao.com/dictvoice?type=2&audio=' + encodeURIComponent(text));
  ttsAudio = audio;
  audio.onerror = () => speakLocal(text);
  audio.play().catch(err => {
    console.warn('有道发音播放失败，降级浏览器 TTS:', err && err.name);
    speakLocal(text);
  });
}

// 浏览器 TTS 兜底方案（备用）
function speakLocal(text) {
  if (!window.speechSynthesis) return;
  const synth = window.speechSynthesis;
  synth.cancel();
  if (synth.paused) synth.resume(); // Chrome 偶发卡在暂停态，先恢复
  const utter = new SpeechSynthesisUtterance(text);
  // 优先本地英文发音人：Chrome 默认的 Google 在线语音国内网络连不上，会静默失败
  const voices = synth.getVoices();
  const en = voices.find(v => v.localService && v.lang && v.lang.toLowerCase().startsWith('en'))
          || voices.find(v => v.lang && v.lang.toLowerCase().startsWith('en'));
  if (en) utter.voice = en;
  utter.lang = 'en-US';
  utter.rate = 0.8;
  utter.onerror = e => console.warn('TTS error:', e.error);
  synth.speak(utter);
}

// 预加载语音列表（Chrome 首次 getVoices 返回空数组，异步加载完才有）
if (window.speechSynthesis) {
  window.speechSynthesis.getVoices();
  window.speechSynthesis.onvoiceschanged = () => window.speechSynthesis.getVoices();
}

// 朗读英文并在播放结束后 resolve，供单词表连续朗读使用
function speakAsync(text) {
  return new Promise(resolve => {
    if (ttsAudio) { ttsAudio.pause(); ttsAudio = null; }
    const audio = new Audio('https://dict.youdao.com/dictvoice?type=2&audio=' + encodeURIComponent(text));
    ttsAudio = audio;
    let settled = false;
    const done = () => { if (!settled) { settled = true; resolve(); } };
    audio.onended = done;
    audio.onerror = () => { speakLocal(text); setTimeout(done, 1500); };
    audio.play().catch(() => { speakLocal(text); setTimeout(done, 1500); });
    setTimeout(done, 6000); // 兜底超时，避免网络异常卡住队列
  });
}

// 提交答题结果，返回 {starsEarned,totalStars,streakDays,wrongResolved}
function submitAnswer(wordId, mode, correct) {
  return api('/api/study/answer', {
    method: 'POST',
    body: JSON.stringify({ wordId, mode, correct }),
  });
}

// 顶部浮动提示（答对答错通用）
function showToast(text, ok = true) {
  const el = document.createElement('div');
  el.className = 'toast ' + (ok ? 'toast-ok' : 'toast-err');
  el.textContent = text;
  document.body.appendChild(el);
  setTimeout(() => el.remove(), 1600);
}

// 答对庆祝动效：彩带纸屑 + 随机鼓励语 + 星星展示
const PRAISES = ['太棒啦！', '你真厉害！', '完美！', '好聪明！', '单词小达人！', '继续冲呀！', '无敌了！', 'Excellent!', 'Great job!'];
const PRAISE_EMOJIS = ['🎉', '🌟', '🏆', '👍', '🥳', '🚀', '🌈', '💪'];
const CONFETTI_COLORS = ['#ff8c42', '#52b788', '#4ea8de', '#9d6bce', '#ffd166', '#ef767a', '#06d6a0'];

function celebrate(stars = 0) {
  // 彩带纸屑
  for (let i = 0; i < 26; i++) {
    const c = document.createElement('div');
    c.className = 'confetti';
    c.style.left = Math.random() * 100 + 'vw';
    c.style.background = CONFETTI_COLORS[Math.floor(Math.random() * CONFETTI_COLORS.length)];
    c.style.animationDuration = (0.9 + Math.random() * 0.9) + 's';
    c.style.animationDelay = (Math.random() * 0.25) + 's';
    c.style.transform = `rotate(${Math.random() * 360}deg)`;
    document.body.appendChild(c);
    setTimeout(() => c.remove(), 2200);
  }
  // 中央鼓励语
  const layer = document.createElement('div');
  layer.className = 'celebrate-layer';
  const emoji = PRAISE_EMOJIS[Math.floor(Math.random() * PRAISE_EMOJIS.length)];
  const praise = PRAISES[Math.floor(Math.random() * PRAISES.length)];
  layer.innerHTML = `
    <div class="celebrate-emoji">${emoji}</div>
    <div class="celebrate-text">${praise}</div>
    ${stars > 0 ? `<div class="celebrate-stars">+${stars} ⭐</div>` : ''}`;
  document.body.appendChild(layer);
  setTimeout(() => layer.classList.add('fade-out'), 1000);
  setTimeout(() => layer.remove(), 1350);
}

// 从 URL 取学习范围参数
function getScopeParams() {
  const p = new URLSearchParams(location.search);
  return {
    grade: p.get('grade'),
    semester: p.get('semester'),
    unit: p.get('unit'),
    scope: p.get('scope'),
    mode: p.get('mode'),
  };
}
