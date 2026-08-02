// 单词配图（emoji 图卡）：帮助小朋友建立图像记忆
// 键统一小写、去掉 !?. 标点；查不到时返回空串，页面不显示图
const WORD_EMOJI = {
  // ===== 五年级上册（新版教材 Unit 1~6）=====
  // Unit 1 食物与健康
  'plate': '🍽️', 'group': '👨‍👩‍👧‍👦', 'food group': '🥗', 'fruit': '🍎', 'candy': '🍬',
  'chocolate': '🍫', 'cola': '🥤', 'chips': '🍟', 'soup': '🍲', 'potato': '🥔',
  'choose': '🤔☝️', 'meat': '🥩', 'letter': '✉️', 'stomach': '🫃', 'enough': '🙅',
  "that's enough": '🙅‍♀️', 'bad': '👎', 'bread': '🍞', 'a few': '🤏', 'biscuit': '🍪',
  'heavy': '🏋️', 'sleepy': '😴', 'always': '🔁', 'change': '🔄', 'healthy': '💪',
  'problem': '❓', 'slow': '🐌', 'whoa': '😲', 'oats': '🌾', 'nut': '🥜',
  'bar': '🍫📏', 'teaspoon': '🥄', 'sugar': '🧂', 'bottle': '🍼', 'oil': '🫒', 'snack': '🍿',
  // Unit 2 环保回收
  'waste': '🗑️', 'plastic': '🧴', 'throw': '🤾', 'useful': '👍', 'yours': '✍️',
  'recycle': '♻️', 'each': '1️⃣', 'over': '🏁', 'metal': '🔩', 'into': '➡️',
  'turn into': '🐛➡️🦋', 'newspaper': '📰', 'flat': '📏', 'beginning': '🌅',
  'off': '📴', 'take off': '🛫', 'seat': '💺', 'land': '🛬', 'shop': '🏪',
  // Unit 3 友谊
  'friendship': '🤝', 'unhappy': '😞', 'both': '👫', 'funny': '🤣', 'musical': '🎵',
  'difference': '🔍', 'er': '😅', 'rabbit': '🐰', 'key': '🔑', 'parent': '👨‍👩‍👧',
  'tip': '💡', 'similar': '👯', 'plan': '📝', 'openly': '💬',
  // Unit 4 健康目标
  'goal': '🎯', 'drink': '🥛', 'healthily': '🥗💪', 'exercise': '🏃', 'survey': '📊',
  'top': '🔝', 'test': '💯', 'october': '🎃', 'complete': '✅', 'sentence': '💬📖',
  'november': '🍂', 'match': '⚽', 'late': '⏰', 'be late for school': '🏃⏰',
  'before': '⏮️', 'sell': '💰', 'buy': '🛒', 'medicine': '💊', 'hurry': '🏃💨',
  'classroom': '🏫', 'afraid': '😨', 'set': '🏅', 'record': '🏆', 'metre': '📏',
  // Unit 5 未来畅想
  'future': '🔮', 'drive': '🚗', 'pet': '🐶', 'space': '🚀', 'danger': '⚠️',
  'glass': '🪟', 'celebrate': '🎉', 'hundred': '💯', 'pie': '🥧', 'fries': '🍟',
  'bright': '✨', 'shape': '🔷', 'pill': '💊',
  // Unit 6 节日庆祝
  'september': '🎒', 'mooncake': '🥮', 'zookeeper': '🧑‍🦺🦁', 'candle': '🕯️',
  'merry': '😄', 'merry christmas': '🎄🎅', 'celebration': '🎊', 'bell': '🔔',

  // ===== 老版词库常用词（四五六年级 Module 教材）=====
  // 动物
  'cat': '🐱', 'dog': '🐶', 'bird': '🐦', 'fish': '🐟', 'horse': '🐴', 'pig': '🐷',
  'cow': '🐮', 'sheep': '🐑', 'chicken': '🐔', 'duck': '🦆', 'elephant': '🐘',
  'monkey': '🐵', 'tiger': '🐯', 'lion': '🦁', 'panda': '🐼', 'snake': '🐍',
  'mouse': '🐭', 'bear': '🐻', 'dragon': '🐲', 'whale': '🐳', 'bee': '🐝',
  // 食物饮品
  'apple': '🍎', 'banana': '🍌', 'orange': '🍊', 'pear': '🍐', 'grape': '🍇',
  'watermelon': '🍉', 'peach': '🍑', 'rice': '🍚', 'noodles': '🍜', 'egg': '🥚',
  'milk': '🥛', 'tea': '🍵', 'water': '💧', 'juice': '🧃', 'cake': '🍰',
  'hamburger': '🍔', 'ice cream': '🍦', 'sweets': '🍬', 'fish and chips': '🐟🍟',
  'breakfast': '🥣', 'lunch': '🍱', 'dinner': '🍽️', 'food': '🍲', 'vegetable': '🥦',
  // 学习用品与学校
  'school': '🏫', 'book': '📖', 'pen': '🖊️', 'pencil': '✏️', 'bag': '🎒',
  'ruler': '📏', 'desk': '🪑', 'chair': '🪑', 'door': '🚪', 'window': '🪟',
  'teacher': '👩‍🏫', 'student': '🧑‍🎓', 'class': '🏫', 'lesson': '📚', 'homework': '📓',
  'library': '📚', 'english': '🇬🇧', 'maths': '🔢', 'music': '🎵', 'art': '🎨',
  // 家庭与人物
  'father': '👨', 'mother': '👩', 'dad': '👨', 'mum': '👩', 'brother': '👦',
  'sister': '👧', 'grandma': '👵', 'grandpa': '👴', 'family': '👨‍👩‍👧‍👦', 'friend': '🤝',
  'boy': '👦', 'girl': '👧', 'man': '👨', 'woman': '👩', 'baby': '👶',
  'doctor': '👨‍⚕️', 'nurse': '👩‍⚕️', 'policeman': '👮', 'driver': '👨‍✈️', 'farmer': '👨‍🌾',
  // 身体部位
  'head': '👤', 'eye': '👁️', 'ear': '👂', 'nose': '👃', 'mouth': '👄',
  'hand': '✋', 'foot': '🦶', 'leg': '🦵', 'arm': '💪', 'face': '😊', 'hair': '💇',
  // 动作
  'run': '🏃', 'jump': '🦘', 'swim': '🏊', 'fly': '🕊️', 'walk': '🚶',
  'sing': '🎤', 'dance': '💃', 'read': '📖', 'write': '✍️', 'draw': '🎨',
  'play': '🤸', 'eat': '🍽️', 'sleep': '😴', 'sit': '🪑', 'stand': '🧍',
  'listen': '👂', 'speak': '🗣️', 'look': '👀', 'ride': '🚴', 'skate': '⛸️',
  'climb': '🧗', 'cook': '👨‍🍳', 'clean': '🧹', 'wash': '🧼', 'help': '🤲',
  // 自然与天气
  'sun': '☀️', 'moon': '🌙', 'star': '⭐', 'rain': '🌧️', 'snow': '❄️',
  'wind': '🌬️', 'cloud': '☁️', 'hot': '🥵', 'cold': '🥶', 'warm': '🌤️',
  'cool': '😎', 'spring': '🌸', 'summer': '☀️', 'autumn': '🍂', 'winter': '⛄',
  'tree': '🌳', 'flower': '🌸', 'river': '🏞️', 'mountain': '⛰️', 'sea': '🌊',
  // 交通与地点
  'bus': '🚌', 'car': '🚗', 'bike': '🚲', 'train': '🚄', 'plane': '✈️',
  'ship': '🚢', 'boat': '⛵', 'taxi': '🚕', 'park': '🏞️', 'zoo': '🦁',
  'hospital': '🏥', 'house': '🏠', 'home': '🏡', 'room': '🛏️', 'bed': '🛏️',
  'kitchen': '🍳', 'supermarket': '🛒', 'cinema': '🎬', 'street': '🛣️',
  // 运动与玩乐
  'ball': '⚽', 'football': '⚽', 'basketball': '🏀', 'table tennis': '🏓',
  'swimming': '🏊', 'running': '🏃', 'game': '🎮', 'toy': '🧸', 'kite': '🪁',
  'gift': '🎁', 'present': '🎁', 'party': '🥳', 'birthday': '🎂',
  // 时间与常用
  'morning': '🌅', 'afternoon': '🌇', 'evening': '🌆', 'night': '🌃',
  'today': '📅', 'tomorrow': '➡️📅', 'yesterday': '⬅️📅', 'week': '🗓️', 'year': '🗓️',
  'happy': '😄', 'sad': '😢', 'angry': '😠', 'big': '🐘', 'small': '🐜',
  'tall': '🦒', 'short': '🐹', 'long': '📏', 'new': '✨', 'old': '🏚️',
  'young': '👶', 'beautiful': '🌺', 'fast': '🚀', 'strong': '💪', 'clever': '🧠',
  'red': '🔴', 'blue': '🔵', 'green': '🟢', 'yellow': '🟡', 'black': '⚫',
  'white': '⚪', 'pink': '🩷', 'purple': '🟣',
  'money': '💰', 'phone': '📱', 'computer': '💻', 'television': '📺', 'tv': '📺',
  'email': '📧', 'photo': '📷', 'picture': '🖼️', 'map': '🗺️', 'clock': '🕐',
  'umbrella': '☂️', 'hat': '👒', 'shoes': '👟', 'dress': '👗', 'coat': '🧥',
};

// 取单词配图：精确匹配 → 去复数 s 再试 → 查不到返回空串
function wordEmoji(english) {
  if (!english) return '';
  const k = english.toLowerCase().trim()
    .replace(/’/g, "'").replace(/[!?.]/g, '').replace(/\s+/g, ' ');
  if (WORD_EMOJI[k]) return WORD_EMOJI[k];
  if (k.endsWith('s') && WORD_EMOJI[k.slice(0, -1)]) return WORD_EMOJI[k.slice(0, -1)];
  return '';
}
