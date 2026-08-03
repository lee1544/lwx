// 单词专属可爱插画（AI 生成，存 img/words/ 目录）
// 列表里有的词用插画，没有的词自动退回 emoji 配图
const WORD_IMAGE_LIST = [
  // 英语启蒙数字
  'one','two','three','four','five','six','seven','eight','nine','ten','zero',
  // 颜色（CSS圆块，不用图片）
  // 五年级上册 Unit 1（食物与健康）
  'plate', 'group', 'food-group', 'fruit', 'candy', 'chocolate', 'cola', 'chips',
  'soup', 'potato', 'choose', 'meat', 'letter', 'stomach', 'enough', 'thats-enough',
  'bad', 'bread', 'a-few', 'biscuit', 'heavy', 'sleepy', 'always', 'change',
  'healthy', 'problem', 'slow', 'whoa', 'oats', 'nut', 'bar', 'teaspoon',
  'sugar', 'bottle', 'oil', 'snack',
  // Unit 2（环保回收）
  'waste', 'plastic', 'throw', 'useful', 'yours', 'recycle', 'each', 'over',
  'metal', 'into', 'turn-into', 'newspaper', 'flat', 'beginning', 'off',
  'take-off', 'seat', 'land', 'shop',
  // Unit 3（友谊）
  'friendship', 'unhappy', 'both', 'funny', 'musical', 'difference',
  'rabbit', 'key', 'parent', 'tip', 'similar', 'plan', 'openly',
  // Unit 4（健康目标）
  'goal', 'drink', 'healthily', 'exercise', 'survey', 'top', 'test', 'october',
  'complete', 'sentence', 'november', 'match', 'late', 'be-late-for-school',
  'before', 'sell', 'buy', 'medicine', 'hurry', 'classroom', 'afraid', 'set',
  'record', 'metre',
  // Unit 5（未来畅想）
  'future', 'drive', 'pet', 'space', 'danger', 'glass', 'celebrate', 'hundred',
  'pie', 'fries', 'bright', 'shape', 'pill',
  // Unit 6（节日庆祝）
  'september', 'mooncake', 'zookeeper', 'candle', 'merry', 'merry-christmas',
  'celebration', 'bell'
];

// 单词 → 图片文件名：小写、去 '!?.，空格转 -
function wordImageSlug(english) {
  return (english || '').toLowerCase().trim().replace(/['!?.]/g, '').replace(/\s+/g, '-');
}

function wordImage(english) {
  const slug = wordImageSlug(english);
  return WORD_IMAGE_LIST.includes(slug) ? `img/words/${slug}.png` : '';
}
