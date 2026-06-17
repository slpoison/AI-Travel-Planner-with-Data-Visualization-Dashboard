package com.ai.tourism.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ai.tourism.entity.Attraction;
import com.ai.tourism.mapper.AttractionMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

@Service
public class AttractionCrawlerService {

    @Autowired
    private AttractionMapper attractionMapper;

    private static final Map<String, List<String>> PROVINCE_CITIES = new HashMap<>();

    static {
        PROVINCE_CITIES.put("北京", Arrays.asList("北京"));
        PROVINCE_CITIES.put("上海", Arrays.asList("上海"));
        PROVINCE_CITIES.put("广东", Arrays.asList("广州", "深圳", "珠海", "佛山"));
        PROVINCE_CITIES.put("浙江", Arrays.asList("杭州", "宁波", "温州", "绍兴"));
        PROVINCE_CITIES.put("江苏", Arrays.asList("南京", "苏州", "无锡", "常州"));
        PROVINCE_CITIES.put("四川", Arrays.asList("成都", "重庆", "绵阳", "乐山"));
        PROVINCE_CITIES.put("云南", Arrays.asList("昆明", "大理", "丽江", "香格里拉"));
        PROVINCE_CITIES.put("陕西", Arrays.asList("西安", "咸阳", "宝鸡", "延安"));
        PROVINCE_CITIES.put("河南", Arrays.asList("郑州", "洛阳", "开封", "安阳"));
        PROVINCE_CITIES.put("山东", Arrays.asList("济南", "青岛", "烟台", "威海"));
        PROVINCE_CITIES.put("湖南", Arrays.asList("长沙", "张家界", "岳阳", "衡阳"));
        PROVINCE_CITIES.put("湖北", Arrays.asList("武汉", "宜昌", "襄阳", "荆州"));
        PROVINCE_CITIES.put("福建", Arrays.asList("福州", "厦门", "泉州", "漳州"));
        PROVINCE_CITIES.put("安徽", Arrays.asList("合肥", "黄山", "芜湖", "安庆"));
        PROVINCE_CITIES.put("江西", Arrays.asList("南昌", "九江", "景德镇", "上饶"));
        PROVINCE_CITIES.put("广西", Arrays.asList("南宁", "桂林", "北海", "柳州"));
        PROVINCE_CITIES.put("贵州", Arrays.asList("贵阳", "遵义", "安顺", "凯里"));
        PROVINCE_CITIES.put("甘肃", Arrays.asList("兰州", "敦煌", "嘉峪关", "天水"));
        PROVINCE_CITIES.put("新疆", Arrays.asList("乌鲁木齐", "喀什", "伊犁", "吐鲁番"));
        PROVINCE_CITIES.put("西藏", Arrays.asList("拉萨", "日喀则", "林芝", "山南"));
    }

    private static final Map<String, List<AttractionData>> CITY_ATTRACTIONS = new HashMap<>();

    static {
        CITY_ATTRACTIONS.put("北京", Arrays.asList(
                new AttractionData("故宫博物院", "北京市东城区景山前街4号", "历史古迹", 4.9, 60, "世界上现存规模最大、保存最为完整的木质结构古建筑群", 39.9163,
                        116.3972),
                new AttractionData("天安门广场", "北京市东城区天安门广场", "地标建筑", 4.8, 0, "世界最大的城市广场", 39.9042, 116.3974),
                new AttractionData("八达岭长城", "北京市延庆区军都山关沟古道北口", "历史古迹", 4.8, 40, "万里长城的重要组成部分", 40.3669, 116.0153),
                new AttractionData("颐和园", "北京市海淀区新建宫门路19号", "园林景观", 4.8, 30, "中国现存规模最大、保存最完整的皇家园林", 39.9999, 116.2755),
                new AttractionData("天坛公园", "北京市东城区天坛路甲1号", "历史古迹", 4.7, 15, "明清两代皇帝祭天祈谷的场所", 39.8822, 116.4066)));

        CITY_ATTRACTIONS.put("上海", Arrays.asList(
                new AttractionData("外滩", "上海市黄浦区中山东一路", "地标建筑", 4.8, 0, "上海最具标志性的景观之一", 31.2304, 121.4737),
                new AttractionData("东方明珠塔", "上海市浦东新区世纪大道1号", "地标建筑", 4.7, 199, "上海标志性文化景观之一", 31.2397, 121.4998),
                new AttractionData("上海迪士尼乐园", "上海市浦东新区川沙新镇", "主题乐园", 4.8, 399, "中国大陆首座迪士尼主题乐园", 31.1443, 121.7892),
                new AttractionData("豫园", "上海市黄浦区豫园老街1号", "园林景观", 4.6, 40, "江南古典园林的代表", 31.2336, 121.4923),
                new AttractionData("南京路步行街", "上海市黄浦区南京东路", "购物商圈", 4.6, 0, "中国最繁华的商业街之一", 31.2397, 121.4792)));

        CITY_ATTRACTIONS.put("广州", Arrays.asList(
                new AttractionData("广州塔", "广州市海珠区阅江西路222号", "地标建筑", 4.7, 150, "中国第一高塔", 23.1291, 113.3070),
                new AttractionData("白云山", "广州市白云区广园中路801号", "自然景观", 4.6, 5, "南粤名山之一", 23.1841, 113.2169),
                new AttractionData("陈家祠", "广州市荔湾区中山七路恩龙里34号", "历史古迹", 4.7, 10, "岭南建筑艺术的典范", 23.1336, 113.2439),
                new AttractionData("沙面岛", "广州市荔湾区沙面街道", "历史古迹", 4.6, 0, "具有欧陆风情的旅游景区", 23.1207, 113.2449),
                new AttractionData("长隆野生动物世界", "广州市番禺区汉溪大道东299号", "主题乐园", 4.8, 250, "中国最大的野生动物主题公园", 23.0039,
                        113.3398)));

        CITY_ATTRACTIONS.put("深圳", Arrays.asList(
                new AttractionData("深圳欢乐谷", "深圳市南山区侨城西街18号", "主题乐园", 4.6, 200, "大型综合性主题乐园", 22.5431, 114.0579),
                new AttractionData("世界之窗", "深圳市南山区深南大道9037号", "主题乐园", 4.5, 200, "微缩景观主题公园", 22.5470, 114.0587),
                new AttractionData("东部华侨城", "深圳市盐田区艺海路", "主题乐园", 4.5, 220, "大型综合性旅游度假区", 22.5701, 114.3106),
                new AttractionData("莲花山公园", "深圳市福田区红荔路6030号", "城市公园", 4.6, 0, "深圳市民休闲好去处", 22.5469, 114.0669),
                new AttractionData("大梅沙海滨公园", "深圳市盐田区盐梅路33号", "海滨浴场", 4.4, 0, "深圳最受欢迎的海滩之一", 22.5553, 114.3146)));

        CITY_ATTRACTIONS.put("杭州", Arrays.asList(
                new AttractionData("西湖", "杭州市西湖区西湖风景区", "自然景观", 4.9, 0, "杭州的标志性景点", 30.2741, 120.1552),
                new AttractionData("灵隐寺", "杭州市西湖区灵隐路法云弄1号", "历史古迹", 4.7, 75, "江南著名古刹", 30.2978, 120.1508),
                new AttractionData("千岛湖", "杭州市淳安县千岛湖镇", "自然景观", 4.7, 150, "中国东部著名的人工湖", 29.6077, 119.0508),
                new AttractionData("雷峰塔", "杭州市西湖区南山路15号", "历史古迹", 4.5, 40, "西湖十景之一", 30.2557, 120.1614),
                new AttractionData("西溪国家湿地公园", "杭州市西湖区天目山路", "自然景观", 4.6, 80, "中国首个国家湿地公园", 30.2922, 120.0692)));

        CITY_ATTRACTIONS.put("成都", Arrays.asList(
                new AttractionData("大熊猫繁育研究基地", "成都市成华区外北熊猫大道1375号", "主题乐园", 4.8, 55, "全球最大的大熊猫保护机构", 30.6745,
                        104.1205),
                new AttractionData("宽窄巷子", "成都市青羊区金河宾馆北侧", "历史古迹", 4.5, 0, "成都历史文化街区", 30.6619, 104.0367),
                new AttractionData("都江堰", "成都市都江堰市公园路都江堰景区", "历史古迹", 4.7, 80, "世界文化遗产", 30.9422, 103.6168),
                new AttractionData("青城山", "成都市都江堰市青城山镇", "自然景观", 4.6, 80, "中国道教发源地之一", 30.9647, 103.5852),
                new AttractionData("锦里古街", "成都市武侯区武侯祠大街231号", "历史古迹", 4.6, 0, "成都著名的仿古商业街", 30.6467, 104.0346)));

        CITY_ATTRACTIONS.put("重庆", Arrays.asList(
                new AttractionData("洪崖洞", "重庆市渝中区嘉陵江滨江路88号", "地标建筑", 4.8, 0, "重庆地标性景观", 29.4316, 106.5861),
                new AttractionData("长江索道", "重庆市渝中区新华路151号", "地标建筑", 4.5, 20, "重庆特色交通方式", 29.4310, 106.5880),
                new AttractionData("解放碑", "重庆市渝中区民族路177号", "地标建筑", 4.5, 0, "重庆商业中心地标", 29.4322, 106.5873),
                new AttractionData("武隆天生三桥", "重庆市武隆区仙女山镇", "自然景观", 4.7, 125, "世界自然遗产", 29.3399, 107.8991),
                new AttractionData("磁器口古镇", "重庆市沙坪坝区磁器口镇", "历史古迹", 4.4, 0, "重庆历史文化名镇", 29.4919, 106.4667)));

        CITY_ATTRACTIONS.put("西安", Arrays.asList(
                new AttractionData("兵马俑", "西安市临潼区秦陵北路", "历史古迹", 4.9, 150, "世界第八大奇迹", 34.3853, 109.2723),
                new AttractionData("大雁塔", "西安市雁塔区慈恩路1号", "历史古迹", 4.6, 30, "西安标志性建筑", 34.2257, 108.9513),
                new AttractionData("古城墙", "西安市碑林区南大街2号", "历史古迹", 4.7, 54, "中国现存规模最大的古城墙", 34.2619, 108.9463),
                new AttractionData("华清宫", "西安市临潼区华清路38号", "历史古迹", 4.6, 150, "唐代皇家温泉园林", 34.3292, 109.2165),
                new AttractionData("陕西历史博物馆", "西安市雁塔区小寨东路91号", "文化场馆", 4.8, 0, "中国第一座现代化国家级博物馆", 34.2207, 108.9498)));

        CITY_ATTRACTIONS.put("丽江", Arrays.asList(
                new AttractionData("丽江古城", "丽江市古城区", "历史古迹", 4.8, 0, "世界文化遗产", 26.8641, 100.2365),
                new AttractionData("玉龙雪山", "丽江市玉龙纳西族自治县", "自然景观", 4.8, 100, "北半球最南端的雪山", 27.0319, 100.1998),
                new AttractionData("束河古镇", "丽江市古城区束河街道", "历史古迹", 4.6, 0, "茶马古道重镇", 26.8961, 100.1812),
                new AttractionData("黑龙潭公园", "丽江市古城区民主路1号", "自然景观", 4.5, 0, "丽江古城的水源地", 26.8747, 100.2386),
                new AttractionData("拉市海", "丽江市玉龙纳西族自治县拉市海", "自然景观", 4.4, 30, "高原湖泊", 26.8208, 100.1188)));

        CITY_ATTRACTIONS.put("大理", Arrays.asList(
                new AttractionData("洱海", "大理白族自治州大理市", "自然景观", 4.8, 0, "云南第二大淡水湖", 25.7025, 100.1868),
                new AttractionData("大理古城", "大理白族自治州大理市大理古城", "历史古迹", 4.7, 0, "历史文化名城", 25.6067, 100.1983),
                new AttractionData("崇圣寺三塔", "大理白族自治州大理市崇圣寺三塔文化旅游区", "历史古迹", 4.6, 75, "大理标志性景点", 25.6138, 100.1827),
                new AttractionData("苍山", "大理白族自治州大理市", "自然景观", 4.6, 0, "大理著名的山脉", 25.6468, 100.1683),
                new AttractionData("双廊古镇", "大理白族自治州大理市双廊镇", "历史古迹", 4.5, 0, "洱海东岸的古镇", 25.8208, 100.1312)));

        CITY_ATTRACTIONS.put("张家界", Arrays.asList(
                new AttractionData("张家界国家森林公园", "张家界市武陵源区", "自然景观", 4.8, 225, "世界自然遗产", 29.1158, 110.4726),
                new AttractionData("天门山", "张家界市永定区天门山索道站", "自然景观", 4.7, 258, "世界最高海拔天然穿山溶洞", 29.1934, 110.4035),
                new AttractionData("黄龙洞", "张家界市武陵源区", "自然景观", 4.5, 100, "中国最美的旅游溶洞", 29.1385, 110.5061),
                new AttractionData("宝峰湖", "张家界市武陵源区", "自然景观", 4.4, 96, "高峡平湖景观", 29.1133, 110.4971),
                new AttractionData("土家风情园", "张家界市永定区南庄坪", "文化场馆", 4.3, 80, "土家族文化展示", 29.1365, 110.4218)));

        CITY_ATTRACTIONS.put("桂林", Arrays.asList(
                new AttractionData("漓江", "桂林市阳朔县", "自然景观", 4.9, 215, "桂林山水甲天下", 24.8067, 110.2821),
                new AttractionData("阳朔西街", "桂林市阳朔县阳朔镇", "历史古迹", 4.5, 0, "阳朔最繁华的商业街", 24.7768, 110.4527),
                new AttractionData("象鼻山", "桂林市象山区滨江路1号", "自然景观", 4.5, 55, "桂林城徽", 25.2769, 110.2993),
                new AttractionData("遇龙河", "桂林市阳朔县遇龙河景区", "自然景观", 4.7, 0, "小漓江", 24.7854, 110.4189),
                new AttractionData("两江四湖", "桂林市象山区", "自然景观", 4.6, 210, "桂林环城水系", 25.2800, 110.3015)));

        CITY_ATTRACTIONS.put("苏州", Arrays.asList(
                new AttractionData("拙政园", "苏州市姑苏区东北街178号", "园林景观", 4.8, 80, "中国四大名园之一", 31.3207, 120.6294),
                new AttractionData("留园", "苏州市姑苏区留园路338号", "园林景观", 4.7, 45, "中国四大名园之一", 31.3225, 120.6062),
                new AttractionData("虎丘", "苏州市姑苏区虎丘山门内8号", "历史古迹", 4.6, 70, "吴中第一名胜", 31.3399, 120.5781),
                new AttractionData("寒山寺", "苏州市姑苏区寒山寺弄24号", "历史古迹", 4.5, 20, "著名古刹", 31.3166, 120.5647),
                new AttractionData("周庄古镇", "苏州市昆山市周庄镇", "历史古迹", 4.6, 100, "中国第一水乡", 31.1143, 120.8338)));

        CITY_ATTRACTIONS.put("南京", Arrays.asList(
                new AttractionData("中山陵", "南京市玄武区中山陵园风景区", "历史古迹", 4.7, 0, "孙中山先生的陵寝", 32.0603, 118.8118),
                new AttractionData("夫子庙", "南京市秦淮区贡院街152号", "历史古迹", 4.5, 0, "南京文化地标", 32.0263, 118.7918),
                new AttractionData("明孝陵", "南京市玄武区石象路7号", "历史古迹", 4.6, 70, "世界文化遗产", 32.0472, 118.8168),
                new AttractionData("南京博物院", "南京市玄武区中山东路321号", "文化场馆", 4.7, 0, "中国三大博物馆之一", 32.0488, 118.8021),
                new AttractionData("玄武湖", "南京市玄武区玄武巷1号", "自然景观", 4.5, 0, "南京城内的天然湖泊", 32.0696, 118.7997)));

        CITY_ATTRACTIONS.put("厦门", Arrays.asList(
                new AttractionData("鼓浪屿", "厦门市思明区鼓浪屿", "历史古迹", 4.8, 0, "世界文化遗产", 24.4679, 118.0895),
                new AttractionData("南普陀寺", "厦门市思明区思明南路515号", "历史古迹", 4.6, 0, "闽南著名古刹", 24.4532, 118.0861),
                new AttractionData("厦门大学", "厦门市思明区思明南路422号", "文化场馆", 4.7, 0, "中国最美大学之一", 24.4518, 118.0870),
                new AttractionData("环岛路", "厦门市思明区环岛路", "自然景观", 4.6, 0, "厦门海滨风景线", 24.4606, 118.1448),
                new AttractionData("胡里山炮台", "厦门市思明区曾厝垵路2号", "历史古迹", 4.5, 25, "清代海防炮台", 24.4567, 118.1164)));

        CITY_ATTRACTIONS.put("青岛", Arrays.asList(
                new AttractionData("崂山", "青岛市崂山区崂山风景区", "自然景观", 4.7, 130, "中国海岸线第一高峰", 36.1562, 120.6943),
                new AttractionData("八大关", "青岛市市南区八大关景区", "历史古迹", 4.6, 0, "万国建筑博览苑", 36.0567, 120.3287),
                new AttractionData("栈桥", "青岛市市南区太平路14号", "地标建筑", 4.5, 0, "青岛标志性景点", 36.0606, 120.3826),
                new AttractionData("五四广场", "青岛市市南区东海西路", "地标建筑", 4.5, 0, "青岛城市地标", 36.0661, 120.3895),
                new AttractionData("啤酒博物馆", "青岛市市北区登州路56号", "文化场馆", 4.6, 60, "青岛啤酒发源地", 36.0765, 120.3368)));

        CITY_ATTRACTIONS.put("武汉", Arrays.asList(
                new AttractionData("黄鹤楼", "武汉市武昌区蛇山西山坡特1号", "历史古迹", 4.6, 80, "江南三大名楼之一", 30.5511, 114.3060),
                new AttractionData("东湖", "武汉市武昌区东湖生态旅游风景区", "自然景观", 4.7, 0, "中国最大的城中湖", 30.5452, 114.3686),
                new AttractionData("武汉大学", "武汉市武昌区珞珈山街16号", "文化场馆", 4.7, 0, "中国最美大学之一", 30.5432, 114.3636),
                new AttractionData("户部巷", "武汉市武昌区户部巷", "历史古迹", 4.4, 0, "武汉著名的小吃街", 30.5505, 114.3032),
                new AttractionData("长江大桥", "武汉市武昌区临江大道", "地标建筑", 4.6, 0, "武汉标志性建筑", 30.5528, 114.2962)));

        CITY_ATTRACTIONS.put("长沙", Arrays.asList(
                new AttractionData("橘子洲", "长沙市岳麓区橘子洲头", "自然景观", 4.6, 0, "湘江中的江心洲", 28.2280, 112.9388),
                new AttractionData("岳麓山", "长沙市岳麓区登高路58号", "自然景观", 4.6, 0, "长沙著名的风景名胜区", 28.2395, 112.9269),
                new AttractionData("岳麓书院", "长沙市岳麓区岳麓山风景区", "历史古迹", 4.7, 40, "中国四大书院之一", 28.2355, 112.9285),
                new AttractionData("太平街", "长沙市芙蓉区太平街", "历史古迹", 4.4, 0, "长沙历史文化街区", 28.2250, 112.9408),
                new AttractionData("湖南博物院", "长沙市开福区东风路50号", "文化场馆", 4.7, 0, "湖南省最大的博物馆", 28.2345, 112.9530)));
    }

    public List<String> getProvinces() {
        return new ArrayList<>(PROVINCE_CITIES.keySet());
    }

    public List<String> getCities(String province) {
        return PROVINCE_CITIES.getOrDefault(province, new ArrayList<>());
    }

    public List<Attraction> crawlAttractionsByCity(String city) {
        List<AttractionData> dataList = CITY_ATTRACTIONS.getOrDefault(city, new ArrayList<>());
        List<Attraction> attractions = new ArrayList<>();

        for (AttractionData data : dataList) {
            Attraction attraction = new Attraction();
            attraction.setName(data.name);
            attraction.setCity(city);
            attraction.setAddress(data.address);
            attraction.setLatitude(BigDecimal.valueOf(data.latitude));
            attraction.setLongitude(BigDecimal.valueOf(data.longitude));
            attraction.setCategory(data.category);
            attraction.setRating(BigDecimal.valueOf(data.rating));
            attraction.setTicketPrice(data.ticketPrice > 0 ? BigDecimal.valueOf(data.ticketPrice) : null);
            attraction.setDescription(data.description);
            attraction.setImageUrl(generateImageUrl(data.name));
            attraction.setVisitDuration(estimateVisitDuration(data.category));
            attraction.setCreatedAt(LocalDateTime.now());
            attractions.add(attraction);
        }

        return attractions;
    }

    public List<Attraction> crawlAttractionsByProvince(String province) {
        List<String> cities = getCities(province);
        List<Attraction> allAttractions = new ArrayList<>();

        for (String city : cities) {
            allAttractions.addAll(crawlAttractionsByCity(city));
        }

        return allAttractions;
    }

    public Map<String, List<Attraction>> crawlAllAttractions() {
        Map<String, List<Attraction>> result = new HashMap<>();

        for (String province : PROVINCE_CITIES.keySet()) {
            result.put(province, crawlAttractionsByProvince(province));
        }

        return result;
    }

    public int crawlAndSaveAttractions(String province) {
        List<Attraction> attractions = crawlAttractionsByProvince(province);
        int count = 0;

        for (Attraction attraction : attractions) {
            try {
                QueryWrapper<Attraction> queryWrapper = new QueryWrapper<>();
                queryWrapper.eq("name", attraction.getName())
                        .eq("city", attraction.getCity());

                Attraction existing = attractionMapper.selectOne(queryWrapper);
                if (existing == null) {
                    attractionMapper.insert(attraction);
                    count++;
                }
            } catch (Exception e) {
                System.err.println("保存景点失败: " + attraction.getName() + ", 错误: " + e.getMessage());
            }
        }

        return count;
    }

    public int crawlAndSaveAllAttractions() {
        int totalCount = 0;

        for (String province : PROVINCE_CITIES.keySet()) {
            totalCount += crawlAndSaveAttractions(province);
        }

        return totalCount;
    }

    private String generateImageUrl(String attractionName) {
        String encodedName;
        try {
            encodedName = java.net.URLEncoder.encode(attractionName + " 风景", "UTF-8");
        } catch (java.io.UnsupportedEncodingException e) {
            encodedName = attractionName + " 风景";
        }
        return "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=" + encodedName
                + "&image_size=landscape_16_9";
    }

    private Integer estimateVisitDuration(String category) {
        switch (category) {
            case "历史古迹":
            case "文化场馆":
                return 120;
            case "自然景观":
                return 180;
            case "主题乐园":
                return 480;
            case "地标建筑":
                return 60;
            case "园林景观":
                return 120;
            case "购物商圈":
                return 180;
            case "海滨浴场":
                return 300;
            default:
                return 120;
        }
    }

    private static class AttractionData {
        String name;
        String address;
        String category;
        double rating;
        int ticketPrice;
        String description;
        double latitude;
        double longitude;

        AttractionData(String name, String address, String category, double rating, int ticketPrice, String description,
                double latitude, double longitude) {
            this.name = name;
            this.address = address;
            this.category = category;
            this.rating = rating;
            this.ticketPrice = ticketPrice;
            this.description = description;
            this.latitude = latitude;
            this.longitude = longitude;
        }
    }
}