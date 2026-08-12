// 精选古诗库（幼小衔接 / 小学1-3年级）：每首含标题/作者/朝代、正文逐句（字+标点+拼音）、译文
// 拼音为逐字注音（多音字按诗义标），供朗读展示与发音参考
const POEMS = [
  {
    id: 1, title: '静夜思', emoji: '🌙', author: '李白', dynasty: '唐',
    lines: [
      { text: '床前明月光', punct: '，', pinyin: 'chuáng qián míng yuè guāng' },
      { text: '疑是地上霜', punct: '。', pinyin: 'yí shì dì shàng shuāng' },
      { text: '举头望明月', punct: '，', pinyin: 'jǔ tóu wàng míng yuè' },
      { text: '低头思故乡', punct: '。', pinyin: 'dī tóu sī gù xiāng' },
    ],
    meaning: '明亮的月光照在床前，好像地上结了一层白霜。抬头望着天上明月，低头想起了自己的家乡。'
  },
  {
    id: 2, title: '春晓', emoji: '🌸', author: '孟浩然', dynasty: '唐',
    lines: [
      { text: '春眠不觉晓', punct: '，', pinyin: 'chūn mián bù jué xiǎo' },
      { text: '处处闻啼鸟', punct: '。', pinyin: 'chù chù wén tí niǎo' },
      { text: '夜来风雨声', punct: '，', pinyin: 'yè lái fēng yǔ shēng' },
      { text: '花落知多少', punct: '。', pinyin: 'huā luò zhī duō shǎo' },
    ],
    meaning: '春天睡得香甜，不知不觉天就亮了，到处都能听到鸟儿的叫声。昨夜的风雨声，不知吹落了多少花瓣。'
  },
  {
    id: 3, title: '咏鹅', emoji: '🦢', author: '骆宾王', dynasty: '唐',
    lines: [
      { text: '鹅鹅鹅', punct: '，', pinyin: 'é é é' },
      { text: '曲项向天歌', punct: '。', pinyin: 'qū xiàng xiàng tiān gē' },
      { text: '白毛浮绿水', punct: '，', pinyin: 'bái máo fú lǜ shuǐ' },
      { text: '红掌拨清波', punct: '。', pinyin: 'hóng zhǎng bō qīng bō' },
    ],
    meaning: '大白鹅伸着弯曲的脖子朝着天空唱歌。洁白的羽毛漂浮在碧绿的水上，红色的脚掌轻轻拨动清清的波纹。'
  },
  {
    id: 4, title: '悯农·其二', emoji: '🌾', author: '李绅', dynasty: '唐',
    lines: [
      { text: '锄禾日当午', punct: '，', pinyin: 'chú hé rì dāng wǔ' },
      { text: '汗滴禾下土', punct: '。', pinyin: 'hàn dī hé xià tǔ' },
      { text: '谁知盘中餐', punct: '，', pinyin: 'shuí zhī pán zhōng cān' },
      { text: '粒粒皆辛苦', punct: '。', pinyin: 'lì lì jiē xīn kǔ' },
    ],
    meaning: '农民顶着正午的太阳锄地，汗水滴进禾苗下的泥土。谁知道碗里的每一粒米饭，都饱含着农民多少辛苦。'
  },
  {
    id: 5, title: '登鹳雀楼', emoji: '🏔️', author: '王之涣', dynasty: '唐',
    lines: [
      { text: '白日依山尽', punct: '，', pinyin: 'bái rì yī shān jìn' },
      { text: '黄河入海流', punct: '。', pinyin: 'huáng hé rù hǎi liú' },
      { text: '欲穷千里目', punct: '，', pinyin: 'yù qióng qiān lǐ mù' },
      { text: '更上一层楼', punct: '。', pinyin: 'gèng shàng yī céng lóu' },
    ],
    meaning: '太阳靠着远山慢慢落下，黄河向着大海奔流。想看到更远的地方，就要再登上一层高楼。'
  },
  {
    id: 6, title: '咏柳', emoji: '🌿', author: '贺知章', dynasty: '唐',
    lines: [
      { text: '碧玉妆成一树高', punct: '，', pinyin: 'bì yù zhuāng chéng yī shù gāo' },
      { text: '万条垂下绿丝绦', punct: '。', pinyin: 'wàn tiáo chuí xià lǜ sī tāo' },
      { text: '不知细叶谁裁出', punct: '，', pinyin: 'bù zhī xì yè shuí cái chū' },
      { text: '二月春风似剪刀', punct: '。', pinyin: 'èr yuè chūn fēng sì jiǎn dāo' },
    ],
    meaning: '高高的柳树像用碧玉装扮起来，千万条柳枝像绿色的丝带垂下来。这细细的柳叶是谁裁出来的？原来是二月的春风，像一把灵巧的剪刀。'
  },
  {
    id: 7, title: '望庐山瀑布', emoji: '💦', author: '李白', dynasty: '唐',
    lines: [
      { text: '日照香炉生紫烟', punct: '，', pinyin: 'rì zhào xiāng lú shēng zǐ yān' },
      { text: '遥看瀑布挂前川', punct: '。', pinyin: 'yáo kàn pù bù guà qián chuān' },
      { text: '飞流直下三千尺', punct: '，', pinyin: 'fēi liú zhí xià sān qiān chǐ' },
      { text: '疑是银河落九天', punct: '。', pinyin: 'yí shì yín hé luò jiǔ tiān' },
    ],
    meaning: '太阳照着香炉峰升起紫色烟雾，远远看去瀑布像挂在山前的大河。飞流直下三千尺，让人怀疑是天上的银河落到了人间。'
  },
  {
    id: 8, title: '池上', emoji: '🪷', author: '白居易', dynasty: '唐',
    lines: [
      { text: '小娃撑小艇', punct: '，', pinyin: 'xiǎo wá chēng xiǎo tǐng' },
      { text: '偷采白莲回', punct: '。', pinyin: 'tōu cǎi bái lián huí' },
      { text: '不解藏踪迹', punct: '，', pinyin: 'bù jiě cáng zōng jì' },
      { text: '浮萍一道开', punct: '。', pinyin: 'fú píng yī dào kāi' },
    ],
    meaning: '小孩子撑着小船，偷偷去池塘里采了白莲花回来。他不知道怎么藏住踪迹，船驶过的地方，水面浮萍留下一条清清楚楚的航道。'
  },
  {
    id: 9, title: '画', emoji: '🎨', author: '王维', dynasty: '唐',
    lines: [
      { text: '远看山有色', punct: '，', pinyin: 'yuǎn kàn shān yǒu sè' },
      { text: '近听水无声', punct: '。', pinyin: 'jìn tīng shuǐ wú shēng' },
      { text: '春去花还在', punct: '，', pinyin: 'chūn qù huā hái zài' },
      { text: '人来鸟不惊', punct: '。', pinyin: 'rén lái niǎo bù jīng' },
    ],
    meaning: '远远看去山色青翠，走近去听却听不到水声。春天过去了花还开着，人来了鸟儿也不惊慌——原来这是一幅画呀！'
  },
  {
    id: 10, title: '江南·汉乐府', emoji: '🐟', author: '佚名', dynasty: '汉',
    lines: [
      { text: '江南可采莲', punct: '，', pinyin: 'jiāng nán kě cǎi lián' },
      { text: '莲叶何田田', punct: '。', pinyin: 'lián yè hé tián tián' },
      { text: '鱼戏莲叶间', punct: '。', pinyin: 'yú xì lián yè jiān' },
      { text: '鱼戏莲叶东', punct: '，', pinyin: 'yú xì lián yè dōng' },
      { text: '鱼戏莲叶西', punct: '，', pinyin: 'yú xì lián yè xī' },
      { text: '鱼戏莲叶南', punct: '，', pinyin: 'yú xì lián yè nán' },
      { text: '鱼戏莲叶北', punct: '。', pinyin: 'yú xì lián yè běi' },
    ],
    meaning: '江南水乡可以采莲，莲叶长得多么茂盛。鱼儿在莲叶间嬉戏，一会儿游到东，一会儿游到西，一会儿游到南，一会儿游到北。'
  },
  {
    id: 11, title: '风', emoji: '🍃', author: '李峤', dynasty: '唐',
    lines: [
      { text: '解落三秋叶', punct: '，', pinyin: 'jiě luò sān qiū yè' },
      { text: '能开二月花', punct: '。', pinyin: 'néng kāi èr yuè huā' },
      { text: '过江千尺浪', punct: '，', pinyin: 'guò jiāng qiān chǐ làng' },
      { text: '入竹万竿斜', punct: '。', pinyin: 'rù zhú wàn gān xiá' },
    ],
    meaning: '风能吹落秋天的落叶，能吹开二月的春花。吹过江面掀起千尺巨浪，吹进竹林让万竿翠竹倾斜。'
  },
  {
    id: 12, title: '山村·一去二三里', emoji: '🏡', author: '邵雍', dynasty: '宋',
    lines: [
      { text: '一去二三里', punct: '，', pinyin: 'yī qù èr sān lǐ' },
      { text: '烟村四五家', punct: '。', pinyin: 'yān cūn sì wǔ jiā' },
      { text: '亭台六七座', punct: '，', pinyin: 'tíng tái liù qī zuò' },
      { text: '八九十枝花', punct: '。', pinyin: 'bā jiǔ shí zhī huā' },
    ],
    meaning: '一路走出一二三里，看到炊烟袅袅的村庄里住着四五户人家，路边有六七座亭台，还有八九十枝盛开的花。'
  },
  {
    id: 13, title: '古朗月行', emoji: '🌕', author: '李白', dynasty: '唐',
    lines: [
      { text: '小时不识月', punct: '，', pinyin: 'xiǎo shí bù shí yuè' },
      { text: '呼作白玉盘', punct: '。', pinyin: 'hū zuò bái yù pán' },
      { text: '又疑瑶台镜', punct: '，', pinyin: 'yòu yí yáo tái jìng' },
      { text: '飞在青云端', punct: '。', pinyin: 'fēi zài qīng yún duān' },
    ],
    meaning: '小时候不认识月亮，把它叫做白玉盘。又怀疑它是瑶台仙人的镜子，飞在青云的上端。'
  },
  {
    id: 14, title: '悯农·其一', emoji: '🌱', author: '李绅', dynasty: '唐',
    lines: [
      { text: '春种一粒粟', punct: '，', pinyin: 'chūn zhòng yī lì sù' },
      { text: '秋收万颗子', punct: '。', pinyin: 'qiū shōu wàn kē zǐ' },
      { text: '四海无闲田', punct: '，', pinyin: 'sì hǎi wú xián tián' },
      { text: '农夫犹饿死', punct: '。', pinyin: 'nóng fū yóu è sǐ' },
    ],
    meaning: '春天种下一粒种子，秋天收获万颗粮食。天下没有闲置的农田，可农民们还是常常饿死。'
  },
  {
    id: 15, title: '寻隐者不遇', emoji: '⛰️', author: '贾岛', dynasty: '唐',
    lines: [
      { text: '松下问童子', punct: '，', pinyin: 'sōng xià wèn tóng zǐ' },
      { text: '言师采药去', punct: '。', pinyin: 'yán shī cǎi yào qù' },
      { text: '只在此山中', punct: '，', pinyin: 'zhǐ zài cǐ shān zhōng' },
      { text: '云深不知处', punct: '。', pinyin: 'yún shēn bù zhī chù' },
    ],
    meaning: '松树下询问学童，他说师傅采药去了。就在这座山里，可是云雾深深，不知在什么地方。'
  },
  {
    id: 16, title: '小池', emoji: '🪷', author: '杨万里', dynasty: '宋',
    lines: [
      { text: '泉眼无声惜细流', punct: '，', pinyin: 'quán yǎn wú shēng xī xì liú' },
      { text: '树阴照水爱晴柔', punct: '。', pinyin: 'shù yīn zhào shuǐ ài qíng róu' },
      { text: '小荷才露尖尖角', punct: '，', pinyin: 'xiǎo hé cái lù jiān jiān jiǎo' },
      { text: '早有蜻蜓立上头', punct: '。', pinyin: 'zǎo yǒu qīng tíng lì shàng tóu' },
    ],
    meaning: '泉眼悄无声息地珍惜细小的水流，树荫倒映水中喜爱晴天的柔和。小荷才露出尖尖的角，早就有蜻蜓立在上面。'
  },
  {
    id: 17, title: '赠汪伦', emoji: '🚣', author: '李白', dynasty: '唐',
    lines: [
      { text: '李白乘舟将欲行', punct: '，', pinyin: 'lǐ bái chéng zhōu jiāng yù xíng' },
      { text: '忽闻岸上踏歌声', punct: '。', pinyin: 'hū wén àn shàng tà gē shēng' },
      { text: '桃花潭水深千尺', punct: '，', pinyin: 'táo huā tán shuǐ shēn qiān chǐ' },
      { text: '不及汪伦送我情', punct: '。', pinyin: 'bù jí wāng lún sòng wǒ qíng' },
    ],
    meaning: '李白乘船将要远行，忽然听到岸上传来踏着节拍唱歌的声音。桃花潭水即使深千尺，也比不上汪伦送我的情谊。'
  },
  {
    id: 18, title: '梅花', emoji: '🌺', author: '王安石', dynasty: '宋',
    lines: [
      { text: '墙角数枝梅', punct: '，', pinyin: 'qiáng jiǎo shù zhī méi' },
      { text: '凌寒独自开', punct: '。', pinyin: 'líng hán dú zì kāi' },
      { text: '遥知不是雪', punct: '，', pinyin: 'yáo zhī bù shì xuě' },
      { text: '为有暗香来', punct: '。', pinyin: 'wèi yǒu àn xiāng lái' },
    ],
    meaning: '墙角有几枝梅花，迎着严寒独自开放。远远看去就知道那不是雪，因为有一阵淡淡的清香飘来。'
  },
  {
    id: 19, title: '小儿垂钓', emoji: '🎣', author: '胡令能', dynasty: '唐',
    lines: [
      { text: '蓬头稚子学垂纶', punct: '，', pinyin: 'péng tóu zhì zǐ xué chuí lún' },
      { text: '侧坐莓苔草映身', punct: '。', pinyin: 'cè zuò méi tái cǎo yìng shēn' },
      { text: '路人借问遥招手', punct: '，', pinyin: 'lù rén jiè wèn yáo zhāo shǒu' },
      { text: '怕得鱼惊不应人', punct: '。', pinyin: 'pà dé yú jīng bù yìng rén' },
    ],
    meaning: '一个头发蓬乱的小孩子学着钓鱼，侧身坐在莓苔上，青草遮住了他的身影。路人问路他远远地摆手，怕惊动了鱼儿不敢应答。'
  },
  {
    id: 20, title: '江雪', emoji: '❄️', author: '柳宗元', dynasty: '唐',
    lines: [
      { text: '千山鸟飞绝', punct: '，', pinyin: 'qiān shān niǎo fēi jué' },
      { text: '万径人踪灭', punct: '。', pinyin: 'wàn jìng rén zōng miè' },
      { text: '孤舟蓑笠翁', punct: '，', pinyin: 'gū zhōu suō lì wēng' },
      { text: '独钓寒江雪', punct: '。', pinyin: 'dú diào hán jiāng xuě' },
    ],
    meaning: '千座山上的鸟儿都飞走了，万条小路不见人的踪迹。一叶孤舟上一个披蓑衣戴斗笠的老翁，独自在寒冷的江面上垂钓。'
  },
  {
    id: 21, title: '夜宿山寺', emoji: '🏯', author: '李白', dynasty: '唐',
    lines: [
      { text: '危楼高百尺', punct: '，', pinyin: 'wēi lóu gāo bǎi chǐ' },
      { text: '手可摘星辰', punct: '。', pinyin: 'shǒu kě zhāi xīng chén' },
      { text: '不敢高声语', punct: '，', pinyin: 'bù gǎn gāo shēng yǔ' },
      { text: '恐惊天上人', punct: '。', pinyin: 'kǒng jīng tiān shàng rén' },
    ],
    meaning: '山寺的楼很高，好像有百尺高，伸手就能摘到星星。不敢大声说话，恐怕惊动了天上的仙人。'
  },
  {
    id: 22, title: '敕勒歌', emoji: '🐑', author: '北朝民歌', dynasty: '南北朝',
    lines: [
      { text: '敕勒川', punct: '，', pinyin: 'chì lè chuān' },
      { text: '阴山下', punct: '。', pinyin: 'yīn shān xià' },
      { text: '天似穹庐', punct: '，', pinyin: 'tiān sì qióng lú' },
      { text: '笼盖四野', punct: '。', pinyin: 'lǒng gài sì yě' },
      { text: '天苍苍', punct: '，', pinyin: 'tiān cāng cāng' },
      { text: '野茫茫', punct: '，', pinyin: 'yě máng máng' },
      { text: '风吹草低见牛羊', punct: '。', pinyin: 'fēng chuī cǎo dī xiàn niú yáng' },
    ],
    meaning: '敕勒川就在阴山脚下。天空像圆顶大帐，笼罩着四面的原野。天空苍茫辽阔，草原一望无际，风儿吹过草低下去，露出了成群的牛羊。'
  },
  {
    id: 23, title: '村居', emoji: '🪁', author: '高鼎', dynasty: '清',
    lines: [
      { text: '草长莺飞二月天', punct: '，', pinyin: 'cǎo zhǎng yīng fēi èr yuè tiān' },
      { text: '拂堤杨柳醉春烟', punct: '。', pinyin: 'fú dī yáng liǔ zuì chūn yān' },
      { text: '儿童散学归来早', punct: '，', pinyin: 'ér tóng sàn xué guī lái zǎo' },
      { text: '忙趁东风放纸鸢', punct: '。', pinyin: 'máng chèn dōng fēng fàng zhǐ yuān' },
    ],
    meaning: '早春二月，草长莺飞，杨柳拂着堤岸，好像陶醉在春烟里。孩子们放学早回家，连忙趁着东风放起纸风筝。'
  },
  {
    id: 24, title: '绝句', emoji: '🐦', author: '杜甫', dynasty: '唐',
    lines: [
      { text: '迟日江山丽', punct: '，', pinyin: 'chí rì jiāng shān lì' },
      { text: '春风花草香', punct: '。', pinyin: 'chūn fēng huā cǎo xiāng' },
      { text: '泥融飞燕子', punct: '，', pinyin: 'ní róng fēi yàn zi' },
      { text: '沙暖睡鸳鸯', punct: '。', pinyin: 'shā nuǎn shuì yuān yāng' },
    ],
    meaning: '春日的江山格外秀丽，春风吹来花草的芳香。泥土湿软，燕子衔泥飞舞，暖暖的沙地上睡着成双的鸳鸯。'
  },
  {
    id: 25, title: '望天门山', emoji: '⛵', author: '李白', dynasty: '唐',
    lines: [
      { text: '天门中断楚江开', punct: '，', pinyin: 'tiān mén zhōng duàn chǔ jiāng kāi' },
      { text: '碧水东流至此回', punct: '。', pinyin: 'bì shuǐ dōng liú zhì cǐ huí' },
      { text: '两岸青山相对出', punct: '，', pinyin: 'liǎng àn qīng shān xiāng duì chū' },
      { text: '孤帆一片日边来', punct: '。', pinyin: 'gū fān yī piàn rì biān lái' },
    ],
    meaning: '天门山从中间断开，长江水奔流而出，碧绿的江水东流到这里打了一个回旋。两岸青山相对耸立，一片孤帆从日边驶来。'
  },
  {
    id: 26, title: '山行', emoji: '🍁', author: '杜牧', dynasty: '唐',
    lines: [
      { text: '远上寒山石径斜', punct: '，', pinyin: 'yuǎn shàng hán shān shí jìng xiá' },
      { text: '白云生处有人家', punct: '。', pinyin: 'bái yún shēng chù yǒu rén jiā' },
      { text: '停车坐爱枫林晚', punct: '，', pinyin: 'tíng chē zuò ài fēng lín wǎn' },
      { text: '霜叶红于二月花', punct: '。', pinyin: 'shuāng yè hóng yú èr yuè huā' },
    ],
    meaning: '沿着弯弯曲曲的石径登上秋天的深山，白云飘起的地方住着人家。停下车来是因为喜爱这枫林的晚景，经霜的枫叶比二月的春花还红。'
  },
  {
    id: 27, title: '赠刘景文', emoji: '🍊', author: '苏轼', dynasty: '宋',
    lines: [
      { text: '荷尽已无擎雨盖', punct: '，', pinyin: 'hé jìn yǐ wú qíng yǔ gài' },
      { text: '菊残犹有傲霜枝', punct: '。', pinyin: 'jú cán yóu yǒu ào shuāng zhī' },
      { text: '一年好景君须记', punct: '，', pinyin: 'yī nián hǎo jǐng jūn xū jì' },
      { text: '正是橙黄橘绿时', punct: '。', pinyin: 'zhèng shì chéng huáng jú lǜ shí' },
    ],
    meaning: '荷花谢尽连擎雨的荷叶也枯了，菊花残了但还有傲霜的枝干。一年中最好的景致你要记住，正是橙黄橘绿的时候。'
  },
  {
    id: 28, title: '九月九日忆山东兄弟', emoji: '🏮', author: '王维', dynasty: '唐',
    lines: [
      { text: '独在异乡为异客', punct: '，', pinyin: 'dú zài yì xiāng wéi yì kè' },
      { text: '每逢佳节倍思亲', punct: '。', pinyin: 'měi féng jiā jié bèi sī qīn' },
      { text: '遥知兄弟登高处', punct: '，', pinyin: 'yáo zhī xiōng dì dēng gāo chù' },
      { text: '遍插茱萸少一人', punct: '。', pinyin: 'biàn chā zhū yú shǎo yī rén' },
    ],
    meaning: '独自在他乡做异地的客人，每到佳节就加倍思念亲人。遥想兄弟们登高的时候，身上插遍茱萸，只少了我一个人。'
  },
  {
    id: 29, title: '元日', emoji: '🧨', author: '王安石', dynasty: '宋',
    lines: [
      { text: '爆竹声中一岁除', punct: '，', pinyin: 'bào zhú shēng zhōng yī suì chú' },
      { text: '春风送暖入屠苏', punct: '。', pinyin: 'chūn fēng sòng nuǎn rù tú sū' },
      { text: '千门万户曈曈日', punct: '，', pinyin: 'qiān mén wàn hù tóng tóng rì' },
      { text: '总把新桃换旧符', punct: '。', pinyin: 'zǒng bǎ xīn táo huàn jiù fú' },
    ],
    meaning: '爆竹声中旧的一年过去了，春风把温暖送进屠苏酒里。初升的太阳照亮千家万户，家家都把新的桃符换下旧的桃符。'
  },
  {
    id: 30, title: '清明', emoji: '☔', author: '杜牧', dynasty: '唐',
    lines: [
      { text: '清明时节雨纷纷', punct: '，', pinyin: 'qīng míng shí jié yǔ fēn fēn' },
      { text: '路上行人欲断魂', punct: '。', pinyin: 'lù shàng xíng rén yù duàn hún' },
      { text: '借问酒家何处有', punct: '，', pinyin: 'jiè wèn jiǔ jiā hé chù yǒu' },
      { text: '牧童遥指杏花村', punct: '。', pinyin: 'mù tóng yáo zhǐ xìng huā cūn' },
    ],
    meaning: '清明时节细雨纷纷，路上的行人愁绪满怀。向人打听哪里有酒家，放牛的牧童远远地指着杏花村。'
  },
  {
    id: 31, title: '早发白帝城', emoji: '🛶', author: '李白', dynasty: '唐',
    lines: [
      { text: '朝辞白帝彩云间', punct: '，', pinyin: 'zhāo cí bái dì cǎi yún jiān' },
      { text: '千里江陵一日还', punct: '。', pinyin: 'qiān lǐ jiāng líng yī rì huán' },
      { text: '两岸猿声啼不住', punct: '，', pinyin: 'liǎng àn yuán shēng tí bù zhù' },
      { text: '轻舟已过万重山', punct: '。', pinyin: 'qīng zhōu yǐ guò wàn chóng shān' },
    ],
    meaning: '清晨辞别彩云间的白帝城，千里之外的江陵一天就能回来。两岸的猿声还在耳边啼叫不停，轻快的小船已经越过了万重青山。'
  },
  {
    id: 32, title: '所见', emoji: '🐂', author: '袁枚', dynasty: '清',
    lines: [
      { text: '牧童骑黄牛', punct: '，', pinyin: 'mù tóng qí huáng niú' },
      { text: '歌声振林樾', punct: '。', pinyin: 'gē shēng zhèn lín yuè' },
      { text: '意欲捕鸣蝉', punct: '，', pinyin: 'yì yù bǔ míng chán' },
      { text: '忽然闭口立', punct: '。', pinyin: 'hū rán bì kǒu lì' },
    ],
    meaning: '牧童骑在黄牛背上，嘹亮的歌声在树林里回荡。他忽然想捉住树上鸣叫的知了，就马上停止歌唱，静静地站在树下。'
  },
  {
    id: 33, title: '舟夜书所见', emoji: '✨', author: '查慎行', dynasty: '清',
    lines: [
      { text: '月黑见渔灯', punct: '，', pinyin: 'yuè hēi jiàn yú dēng' },
      { text: '孤光一点萤', punct: '。', pinyin: 'gū guāng yī diǎn yíng' },
      { text: '微微风簇浪', punct: '，', pinyin: 'wēi wēi fēng cù làng' },
      { text: '散作满河星', punct: '。', pinyin: 'sàn zuò mǎn hé xīng' },
    ],
    meaning: '月黑之夜，看见一盏渔灯，那一点孤独的亮光像一只萤火虫。微微的风簇起层层细浪，灯光散开化作满河的星星。'
  },
];
