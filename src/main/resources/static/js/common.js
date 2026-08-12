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

// 朗读：英文用有道真人发音（国内网络稳定），失败降级浏览器 TTS；
// 拼音识字册（grade=0 上册）的声母/韵母/整体认读播放「标准音节音频」
// （声母呼读音、韵母纯音、整体认读音节，来自 vaebe/pinyin-audio 开源音节库），
// 失败降级百度翻译 TTS 读示范字（有道对单个汉字基本返回 500，不可用），再失败浏览器中文语音。
// 注意：浏览器规定用户点击页面前不允许自动发声，首次自动朗读可能被拦截

const PINYIN_AUDIO_URL = 'audio/pinyin/';
const PINYIN_CAT = (() => {
  const cat = {};
  ['b','p','m','f','d','t','n','l','g','k','h','j','q','x','zh','ch','sh','r','z','c','s','y','w'].forEach(k => { cat[k] = 'sheng'; });
  ['a','o','e','i','u','ü','ai','ei','ui','ao','ou','iu','ie','üe','er','an','en','in','un','ün','ang','eng','ing','ong'].forEach(k => { cat[k] = 'yun'; });
  ['zhi','chi','shi','ri','zi','ci','si','yi','wu','yu','ye','yue','yuan','yin','yun','ying'].forEach(k => { cat[k] = 'zheng'; });
  return cat;
})();
// 拼音音节分类：sheng=声母 yun=韵母 zheng=整体认读，识字字返回空
function pinyinCategory(key) {
  return PINYIN_CAT[String(key || '').trim().toLowerCase()] || '';
}
const PINYIN_AUDIO = (() => {
  const map = {};
  // 声母（呼读音音节）
  const sm = ['b','p','m','f','d','t','n','l','g','k','h','j','q','x','zh','ch','sh','r','z','c','s','y','w'];
  sm.forEach(k => { map[k] = PINYIN_AUDIO_URL + 'sheng-mu/' + k + '.mp3'; });
  // 韵母（标准纯音；ü 系在库里写作 v/ve/vn）
  const ymFile = { 'ü':'v', 'üe':'ve', 'ün':'vn' };
  const ym = ['a','o','e','i','u','ü','ai','ei','ui','ao','ou','iu','ie','üe','er','an','en','in','un','ün','ang','eng','ing','ong'];
  ym.forEach(k => { map[k] = PINYIN_AUDIO_URL + 'yun-mu/' + (ymFile[k] || k) + '.mp3'; });
  // 整体认读音节（第一声）
  const zt = ['zhi','chi','shi','ri','zi','ci','si','yi','wu','yu','ye','yue','yuan','yin','yun','ying'];
  zt.forEach(k => { map[k] = PINYIN_AUDIO_URL + 'zheng-ti/' + k + '1.mp3'; });
  return map;
})();

// 拼音册 english -> 朗读项：{url, text} 音节 MP3 + 示范字兜底；识字示范字只有 {text} 读 chinese
let ttsPinyinMap = null;
function setPinyinScope(words, opts) {
  ttsPinyinMap = null;  // 清空旧映射，防止不同单元的同音字互相覆盖（如 si→丝/四）
  const prepScope = opts && +opts.grade === 0 && +opts.semester === 1;
  const map = {};
  (words || []).forEach(w => {
    const isPrep = prepScope || (+w.grade === 0 && +w.semester === 1);
    if (isPrep) {
      const key = String(w.english).trim().toLowerCase();
      const url = PINYIN_AUDIO[key];
      map[key] = url ? { url, text: w.chinese } : { text: w.chinese };
    }
  });
  ttsPinyinMap = Object.keys(map).length ? map : null;
}

// 解析朗读文本：返回 {url?, text, zh}，zh=true 表示中文语音（音节 MP3 或读汉字）
function ttsInfo(text) {
  const m = ttsPinyinMap && ttsPinyinMap[String(text).trim().toLowerCase()];
  if (m) {
    if (m.url) return { url: m.url, text: m.text, zh: true };
    return { text: m.text, zh: true };
  }
  return { text, zh: false };
}

let ttsAudio = null;
// 拼音音节 MP3（标准教学音）；失败降级读示范字
function playUrl(url, onFail) {
  if (ttsAudio) { ttsAudio.pause(); ttsAudio = null; }
  const audio = new Audio(url);
  ttsAudio = audio;
  audio.onerror = () => { if (onFail) onFail(); };
  audio.play().catch(err => {
    console.warn('拼音音节音频播放失败，降级读示范字:', err && err.name);
    if (onFail) onFail();
  });
}
// 中文：百度翻译 TTS（免费稳定，读汉字很准）；失败降级浏览器中文语音
function playZh(text, onFail) {
  if (ttsAudio) { ttsAudio.pause(); ttsAudio = null; }
  const audio = new Audio('https://fanyi.baidu.com/gettts?lan=zh&text=' + encodeURIComponent(text) + '&spd=4&source=web');
  ttsAudio = audio;
  audio.onerror = () => { if (onFail) onFail(); };
  audio.play().catch(err => {
    console.warn('百度发音失败，降级浏览器 TTS:', err && err.name);
    if (onFail) onFail();
  });
}
// 英文：有道真人发音；失败降级浏览器英文 TTS
function playEn(text, onFail) {
  if (ttsAudio) { ttsAudio.pause(); ttsAudio = null; }
  const audio = new Audio('https://dict.youdao.com/dictvoice?type=2&audio=' + encodeURIComponent(text));
  ttsAudio = audio;
  audio.onerror = () => { if (onFail) onFail(); };
  audio.play().catch(err => {
    console.warn('有道发音播放失败，降级浏览器 TTS:', err && err.name);
    if (onFail) onFail();
  });
}

function speak(text, forceZh) {
  const info = ttsInfo(text);
  if (info.url) { playUrl(info.url, () => playZh(info.text, () => speakLocal(info.text, true))); return; }
  if (info.zh || forceZh) { playZh(info.text || text, () => speakLocal(info.text || text, true)); return; }
  playEn(info.text || text, () => speakLocal(info.text || text));
}

// 构造 SpeechSynthesisUtterance，中文优先高质量发音人（Natural/Online）
function makeUtter(text, forceZh) {
  const isZh = forceZh || /[\u4e00-\u9fff]/.test(text);
  const utter = new SpeechSynthesisUtterance(text);
  const voices = window.speechSynthesis.getVoices();
  if (isZh) {
    utter.voice = voices.find(v => v.lang && v.lang.toLowerCase().startsWith('zh') && /natural|online|neural|xiaoxiao|yunxi|huihui/i.test(v.name))
            || voices.find(v => v.localService && v.lang && v.lang.toLowerCase().startsWith('zh'))
            || voices.find(v => v.lang && v.lang.toLowerCase().startsWith('zh'));
  } else {
    utter.voice = voices.find(v => v.localService && v.lang && v.lang.toLowerCase().startsWith('en'))
            || voices.find(v => v.lang && v.lang.toLowerCase().startsWith('en'));
  }
  utter.lang = isZh ? 'zh-CN' : 'en-US';
  utter.rate = isZh ? 0.9 : 0.8;
  utter.onerror = e => console.warn('TTS error:', e.error);
  return utter;
}

// 浏览器 TTS（拼音走这里，英语作为有道失败时的兜底）
function speakLocal(text, forceZh) {
  if (!window.speechSynthesis) return;
  const synth = window.speechSynthesis;
  synth.cancel();
  if (synth.paused) synth.resume(); // Chrome 偶发卡在暂停态，先恢复
  synth.speak(makeUtter(text, forceZh));
}

// 中文自然朗读：优先浏览器神经语音（微软 Xiaoxiao/Yunxi Natural 等，有感情），
// 无中文语音时降级百度 TTS。读完或失败后调用 onDone 回调。
function speakZhNatural(text, onDone) {
  if (!window.speechSynthesis) { playZh(text, () => onDone && onDone()); return; }
  const synth = window.speechSynthesis;
  const hasZhVoice = synth.getVoices().some(v => v.lang && v.lang.toLowerCase().startsWith('zh'));
  if (hasZhVoice) {
    const utter = makeUtter(text, true);
    let settled = false;
    const done = () => { if (!settled) { settled = true; onDone && onDone(); } };
    utter.onend = done;
    utter.onerror = () => { playZh(text, done); };
    synth.cancel();
    if (synth.paused) synth.resume();
    synth.speak(utter);
  } else {
    playZh(text, () => onDone && onDone());
  }
}

// 预加载语音列表（Chrome 首次 getVoices 返回空数组，异步加载完才有）
if (window.speechSynthesis) {
  window.speechSynthesis.getVoices();
  window.speechSynthesis.onvoiceschanged = () => window.speechSynthesis.getVoices();
}

// 朗读并在播放结束后 resolve，供单词表连续朗读使用
function speakAsync(text, forceZh) {
  const info = ttsInfo(text);
  const useZh = info.zh || forceZh;
  if (info.url) {
    if (ttsAudio) { ttsAudio.pause(); ttsAudio = null; }
    return new Promise(resolve => {
      const audio = new Audio(info.url);
      ttsAudio = audio;
      let settled = false;
      const done = () => { if (!settled) { settled = true; resolve(); } };
      const fallback = () => { playZh(info.text, () => speakLocal(info.text, true)); setTimeout(done, 1500); };
      audio.onended = done;
      audio.onerror = fallback;
      audio.play().catch(fallback);
      setTimeout(done, 5000);
    });
  }
  if (useZh) {
    if (ttsAudio) { ttsAudio.pause(); ttsAudio = null; }
    const ttsText = info.text || text;
    return new Promise(resolve => {
      const audio = new Audio('https://fanyi.baidu.com/gettts?lan=zh&text=' + encodeURIComponent(ttsText) + '&spd=4&source=web');
      ttsAudio = audio;
      let settled = false;
      const done = () => { if (!settled) { settled = true; resolve(); } };
      audio.onended = done;
      audio.onerror = () => { speakLocal(ttsText, true); setTimeout(done, 1500); };
      audio.play().catch(() => { speakLocal(ttsText, true); setTimeout(done, 1500); });
      setTimeout(done, 5000);
    });
  }
  return new Promise(resolve => {
    if (ttsAudio) { ttsAudio.pause(); ttsAudio = null; }
    const audio = new Audio('https://dict.youdao.com/dictvoice?type=2&audio=' + encodeURIComponent(info.text || text));
    ttsAudio = audio;
    let settled = false;
    const done = () => { if (!settled) { settled = true; resolve(); } };
    audio.onended = done;
    audio.onerror = () => { speakLocal(info.text || text); setTimeout(done, 1500); };
    audio.play().catch(() => { speakLocal(info.text || text); setTimeout(done, 1500); });
    setTimeout(done, 6000);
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

// 幼小衔接(grade=0)各册的单元名，供年级/单元下拉展示
const PREP_UNITS = {
  '0-1': { 1: '声母', 2: '韵母', 3: '整体认读', 5: '识字·数字', 6: '识字·身体', 7: '识字·自然', 8: '识字·动物', 9: '识字·家庭', 10: '识字·学校' },
  '0-2': { 1: '字母', 2: '数字', 3: '颜色', 4: '动物', 5: '问候', 6: '食物', 7: '常用词' }
};
// 单元显示名：幼小衔接用主题名，四五六年级沿用 U/M 教材编号
function unitLabel(grade, semester, unit) {
  const m = PREP_UNITS[grade + '-' + semester];
  if (m && m[unit]) return m[unit];
  return (grade === 5 && semester === 1 ? 'U' : 'M') + unit;
}

// ===== 账号 / 登录 =====
function apiLogin(username, password) {
  return api('/api/auth/login', {
    method: 'POST',
    body: JSON.stringify({ username, password }),
  });
}

// 登录守卫：除登录页外，未登录一律跳转登录页；管理页仅系统管理员可访问
// 同时根据登录用户昵称动态设置页面标题
(function () {
  const page = (location.pathname.split('/').pop() || 'index.html').toLowerCase();
  if (page === 'login.html') return;
  fetch('/api/auth/me').then(r => r.json()).then(b => {
    if (b.code !== 200) {
      location.href = 'login.html';
      return;
    }
    const u = b.data;
    if (page === 'admin.html' && u.role !== 'ADMIN') {
      location.href = 'index.html';
      return;
    }
    const nick = u.nickname || u.username;
    if (document.title.indexOf('李文馨') >= 0) {
      document.title = document.title.replace('李文馨', nick);
    }
    const titleName = document.getElementById('titleName');
    if (titleName) titleName.textContent = nick;
    renderHeaderUser(u);
  }).catch(() => location.href = 'login.html');
})();

// 退出登录
function doLogout() {
  api('/api/auth/logout', { method: 'POST' })
    .catch(() => {})
    .finally(() => { location.href = 'login.html'; });
}

// 右上角用户头像：点击弹出 个人信息 / 家长管理(仅管理员) / 退出登录
function renderHeaderUser(u) {
  const avatarMenu = document.getElementById('avatarMenu');
  if (!avatarMenu) return;
  const nick = u.nickname || u.username;
  const avatarText = document.getElementById('avatarText');
  if (avatarText) avatarText.textContent = nick.charAt(0);
  const profileNick = document.getElementById('profileNick');
  if (profileNick) profileNick.textContent = nick;
  const profileUsername = document.getElementById('profileUsername');
  if (profileUsername) profileUsername.textContent = u.username;
  const profileRole = document.getElementById('profileRole');
  if (profileRole) profileRole.textContent = u.role === 'ADMIN' ? '系统管理员' : '学生';
  const menuAdmin = document.getElementById('menuAdmin');
  if (menuAdmin) menuAdmin.style.display = u.role === 'ADMIN' ? 'block' : 'none';
  document.getElementById('avatarBtn').addEventListener('click', e => {
    e.stopPropagation();
    avatarMenu.style.display = avatarMenu.style.display === 'block' ? 'none' : 'block';
  });
  document.addEventListener('click', () => { avatarMenu.style.display = 'none'; });
}

function openProfile() {
  const m = document.getElementById('profileModal');
  if (m) m.style.display = 'flex';
}

function closeProfile() {
  const m = document.getElementById('profileModal');
  if (m) m.style.display = 'none';
}

// 秒 → "x分" 或 "x分y秒"（<1分显示秒）
function fmtDuration(s) {
  if (!s) return '0分';
  const m = Math.floor(s / 60), sec = s % 60;
  return m > 0 ? (sec ? `${m}分${sec}秒` : `${m}分`) : `${sec}秒`;
}

// ===== 学习时长统计 =====
// 只在「页面可见且获得焦点」时累计活跃秒数，每 30 秒 POST 上报一次，
// 切后台/关页前把剩余秒数也发出去，保证数据不丢。
(function () {
  const path = location.pathname.toLowerCase();
  if (path.endsWith('/login.html')) return;
  // 分类：数学页面记 math，其余学习页记 word
  const category = /math/.test(path) ? 'math' : 'word';
  const INTERVAL = 30000;     // 上报周期
  const TICK = 1000;          // 累计刻度
  let elapsed = 0;            // 本轮已累计秒数（待上报）
  let active = false;         // 当前是否在计时
  let timer = null;

  function syncActive() {
    const nowActive = document.visibilityState === 'visible' && document.hasFocus();
    if (nowActive === active) return;
    active = nowActive;
    if (active && !timer) {
      timer = setInterval(() => {
        elapsed++;
        if (elapsed >= INTERVAL / 1000) flush();
      }, TICK);
    } else if (!active && timer) {
      clearInterval(timer);
      timer = null;
    }
  }

  function flush() {
    if (elapsed <= 0) return;
    const secs = elapsed;
    elapsed = 0;
    const body = JSON.stringify({ seconds: secs, category });
    if (navigator.sendBeacon) {
      navigator.sendBeacon('/api/dashboard/study-duration',
        new Blob([body], { type: 'application/json' }));
    } else {
      fetch('/api/dashboard/study-duration', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body,
        keepalive: true,
      }).catch(() => {});
    }
  }

  syncActive();
  document.addEventListener('visibilitychange', syncActive);
  window.addEventListener('focus', syncActive);
  window.addEventListener('blur', syncActive);
  window.addEventListener('beforeunload', flush);
})();
