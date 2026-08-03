// 幼小衔接识字类 AI 插画（商汤 SenseNova U1 Fast 生成）
const PREP_IMAGE_LIST = [
  'ri','yue','shui','huo','shan','shi2','tu','di','tian','yang','feng','yu',
  'ma','niu','yang2','ji','yu2','niao','long','hu','xiang','mao','gou',
  'tou','lian','yan','er2','kou','bi','ya','she','shou','zu',
  'ba2','ma2','ye','nai','ge','jie','di2','mei','jia','ren','tu2','chong',
];

// 数字复用英语启蒙图片
const NUM_TO_EN = { 'yi':'one','er':'two','san':'three','si':'four','wu':'five','liu':'six','qi':'seven','ba':'eight','jiu':'nine','shi':'ten','ling':'zero' };

function prepImagePath(chinese) {
  const map = {
    '一':'yi','二':'er','三':'san','四':'si','五':'wu','六':'liu','七':'qi',
    '八':'ba','九':'jiu','十':'shi','百':'bai','零':'ling',
    '日':'ri','月':'yue','水':'shui','火':'huo','山':'shan','石':'shi2',
    '土':'tu','地':'di','天':'tian','阳':'yang','风':'feng','雨':'yu',
    '马':'ma','牛':'niu','羊':'yang2','鸡':'ji','鱼':'yu2','鸟':'niao',
    '龙':'long','虎':'hu','象':'xiang','猫':'mao','狗':'gou',
    '头':'tou','脸':'lian','眼':'yan','耳':'er2','口':'kou','鼻':'bi',
    '牙':'ya','舌':'she','手':'shou','足':'zu',
    '爸':'ba2','妈':'ma2','爷':'ye','奶':'nai','哥':'ge','姐':'jie',
    '弟':'di2','妹':'mei','家':'jia','人':'ren','兔':'tu2','虫':'chong',
  };
  const slug = map[chinese];
  if (!slug) return '';
  if (NUM_TO_EN[slug]) return `img/words/${NUM_TO_EN[slug]}.png`;
  if (slug === 'bai') return 'img/numbers/bai.png';
  return PREP_IMAGE_LIST.includes(slug) ? `img/prep/${slug}.png` : '';
}
