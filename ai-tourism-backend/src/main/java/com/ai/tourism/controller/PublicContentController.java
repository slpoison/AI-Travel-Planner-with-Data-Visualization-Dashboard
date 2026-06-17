package com.ai.tourism.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ai.tourism.common.Result;

@RestController
@RequestMapping("/api/public")
@CrossOrigin
public class PublicContentController {

    @GetMapping("/news")
    public Result<List<Map<String, Object>>> getNews() {
        List<Map<String, Object>> newsList = getDemoNews();
        return Result.success(newsList);
    }

    @GetMapping("/news/{id}")
    public Result<Map<String, Object>> getNewsById(@PathVariable Long id) {
        List<Map<String, Object>> newsList = getDemoNews();
        Map<String, Object> news = newsList.stream()
                .filter(n -> id.equals(n.get("id")))
                .findFirst()
                .orElse(null);

        if (news == null) {
            return Result.error("新闻不存在");
        }

        return Result.success(news);
    }

    @GetMapping("/heatmap")
    public Result<List<Map<String, Object>>> getHeatmap() {
        List<Map<String, Object>> heatmapData = getDemoHeatmap();
        return Result.success(heatmapData);
    }

    @GetMapping("/recommended-trips")
    public Result<List<Map<String, Object>>> getRecommendedTrips() {
        List<Map<String, Object>> trips = getDemoRecommendedTrips();
        return Result.success(trips);
    }

    @GetMapping("/recommended-trips/{id}")
    public Result<Map<String, Object>> getTripById(@PathVariable Long id) {
        List<Map<String, Object>> trips = getDemoRecommendedTrips();
        Map<String, Object> trip = trips.stream()
                .filter(t -> id.equals(((Number) t.get("id")).longValue()))
                .findFirst()
                .orElse(null);

        if (trip == null) {
            return Result.error("行程不存在");
        }

        return Result.success(trip);
    }

    @GetMapping("/faq")
    public Result<List<Map<String, Object>>> getFAQ() {
        List<Map<String, Object>> faqList = getDemoFAQ();
        return Result.success(faqList);
    }

    @GetMapping("/faq/{id}")
    public Result<Map<String, Object>> getFAQById(@PathVariable Long id) {
        List<Map<String, Object>> faqList = getDemoFAQ();
        Map<String, Object> faq = faqList.stream()
                .filter(f -> id.equals(((Number) f.get("id")).longValue()))
                .findFirst()
                .orElse(null);

        if (faq == null) {
            return Result.error("问答不存在");
        }

        return Result.success(faq);
    }

    private List<Map<String, Object>> getDemoNews() {
        List<Map<String, Object>> newsList = new ArrayList<>();

        Map<String, Object> news1 = new HashMap<>();
        news1.put("id", 1);
        news1.put("title", "2024年春季最佳旅游目的地推荐");
        news1.put("coverImage", "https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800");
        news1.put("summary", "春天是旅游的黄金季节，本文为您推荐国内多个适合春季出游的目的地...");
        news1.put("content",
                "<h2>2024年春季最佳旅游目的地推荐</h2><p>春天是旅游的黄金季节，万物复苏，百花盛开。以下是为您精选的春季旅游目的地：</p><h3>1. 杭州西湖</h3><p>春天的西湖美不胜收，桃花、樱花、柳树构成一幅美丽的画卷。建议游玩时间2-3天。</p><h3>2. 云南大理</h3><p>苍山洱海，春暖花开。可以骑行环湖，品尝当地美食。</p><h3>3. 四川成都</h3><p>看熊猫、吃火锅、逛宽窄巷子，感受巴蜀文化。</p><h3>4. 江苏苏州</h3><p>古典园林与春日花卉相映成趣，是文人墨客的最爱。</p><p>温馨提示：春季出行请注意天气变化，随身携带雨具。</p>");
        news1.put("publishTime", "2024-03-15 10:00:00");
        news1.put("keywords", Arrays.asList("春季", "旅游", "推荐", "目的地"));
        newsList.add(news1);

        Map<String, Object> news2 = new HashMap<>();
        news2.put("id", 2);
        news2.put("title", "五一假期出行指南：如何避开人潮");
        news2.put("coverImage", "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=五一假期出行+旅游高峰+人群熙攘&image_size=landscape_16_9");
        news2.put("summary", "五一假期即将来临，如何在热门景点避开人潮？本文为您提供实用攻略...");
        news2.put("content",
                "<h2>五一假期出行指南</h2><p>五一假期是全年旅游最火爆的时期之一，如何在热门景点避开人潮？</p><h3>错峰出行技巧</h3><ul><li>早起早去，避开上午10点到下午3点的高峰期</li><li>选择冷门时段入园</li><li>利用反向游览策略</li></ul><h3>热门景点的替代方案</h3><p>与其去人满为患的景点，不如考虑周边的特色小镇或自然风光。</p><h3>提前规划的重要性</h3><p>提前预订门票和酒店，使用官方APP预约入园时间段。</p>");
        news2.put("publishTime", "2024-04-20 14:30:00");
        news2.put("keywords", Arrays.asList("五一", "出行", "攻略", "避峰"));
        newsList.add(news2);

        Map<String, Object> news3 = new HashMap<>();
        news3.put("id", 3);
        news3.put("title", "夏日海边度假：国内最美海滩盘点");
        news3.put("coverImage", "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=800");
        news3.put("summary", "夏日炎炎，去海边是最棒的避暑方式。本文为您盘点国内最美的海滩...");
        news3.put("content",
                "<h2>国内最美海滩推荐</h2><p>夏日度假，海滩是最佳选择。以下是国内最美的海滩目的地：</p><h3>1. 海南三亚亚龙湾</h3><p>被誉为\"天下第一湾\"，沙质细腻，海水清澈。</p><h3>2. 青岛金沙滩</h3><p>水质清澈，是避暑休闲的好去处。</p><h3>3. 厦门鼓浪屿</h3><p>既有美丽的海滩，又有深厚的历史文化底蕴。</p><h3>4. 广西北海银滩</h3><p>滩长平、沙细白、浪柔软，被誉为\"中国第一滩\"。</p>");
        news3.put("publishTime", "2024-06-01 09:00:00");
        news3.put("keywords", Arrays.asList("夏日", "海滩", "度假", "海边"));
        newsList.add(news3);

        Map<String, Object> news4 = new HashMap<>();
        news4.put("id", 4);
        news4.put("title", "秋季摄影攻略：如何拍出最美的秋色");
        news4.put("coverImage", "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=秋季摄影+枫叶银杏+金黄落叶+自然风光&image_size=landscape_16_9");
        news4.put("summary", "秋天是摄影的黄金季节，本文教您如何捕捉最美的秋色...");
        news4.put("content",
                "<h2>秋季摄影技巧指南</h2><p>秋天是摄影的黄金季节，金黄的落叶、火红的枫叶都是绝佳的拍摄对象。</p><h3>最佳拍摄时间</h3><ul><li>清晨日出后1-2小时</li><li>傍晚日落前1-2小时</li><li>阴天光线柔和，适合拍摄枫叶特写</li></ul><h3>推荐目的地</h3><p>北京香山、四川九寨沟、南京栖霞山等地都是秋季摄影的绝佳去处。</p>");
        news4.put("publishTime", "2024-09-15 11:00:00");
        news4.put("keywords", Arrays.asList("秋季", "摄影", "攻略", "秋色"));
        newsList.add(news4);

        return newsList;
    }

    private List<Map<String, Object>> getDemoHeatmap() {
        List<Map<String, Object>> heatmapData = new ArrayList<>();

        heatmapData.add(createHeatmapPoint("广州塔", 23.1062, 113.3189, 95));
        heatmapData.add(createHeatmapPoint("北京故宫", 39.9163, 116.3972, 98));
        heatmapData.add(createHeatmapPoint("上海外滩", 31.2400, 121.4900, 92));
        heatmapData.add(createHeatmapPoint("杭州西湖", 30.2465, 120.1488, 88));
        heatmapData.add(createHeatmapPoint("成都宽窄巷子", 30.6598, 104.0565, 85));
        heatmapData.add(createHeatmapPoint("重庆洪崖洞", 29.5628, 106.5828, 82));
        heatmapData.add(createHeatmapPoint("西安兵马俑", 34.3843, 109.2785, 80));
        heatmapData.add(createHeatmapPoint("厦门鼓浪屿", 24.4467, 118.0676, 78));
        heatmapData.add(createHeatmapPoint("深圳世界之窗", 22.5400, 113.9700, 75));
        heatmapData.add(createHeatmapPoint("苏州拙政园", 31.3222, 120.6222, 72));
        heatmapData.add(createHeatmapPoint("南京中山陵", 32.0603, 118.8678, 70));
        heatmapData.add(createHeatmapPoint("青岛栈桥", 36.0670, 120.3826, 68));
        heatmapData.add(createHeatmapPoint("武汉黄鹤楼", 30.5483, 114.3055, 65));
        heatmapData.add(createHeatmapPoint("长沙橘子洲头", 28.2320, 112.9388, 62));
        heatmapData.add(createHeatmapPoint("三亚亚龙湾", 18.1690, 109.6420, 60));

        return heatmapData;
    }

    private Map<String, Object> createHeatmapPoint(String name, double lat, double lng, int intensity) {
        Map<String, Object> point = new HashMap<>();
        point.put("name", name);
        point.put("lat", lat);
        point.put("lng", lng);
        point.put("intensity", intensity);
        return point;
    }

    private List<Map<String, Object>> getDemoRecommendedTrips() {
        List<Map<String, Object>> trips = new ArrayList<>();

        Map<String, Object> trip1 = new HashMap<>();
        trip1.put("id", 1);
        trip1.put("title", "广州美食2日游");
        trip1.put("destination", "广州");
        trip1.put("days", 2);
        trip1.put("nights", 1);
        trip1.put("budget", 1200);
        trip1.put("coverImage", "https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=800");
        trip1.put("summary", "品味广州地道美食，从早茶到宵夜，开启味蕾之旅");
        trip1.put("route", "Day1: 陈家祠 → 上下九 → 沙面 → 珠江夜游\nDay2: 广州塔 → 花城广场 → 白云山");
        trips.add(trip1);

        Map<String, Object> trip2 = new HashMap<>();
        trip2.put("id", 2);
        trip2.put("title", "北京文化3日游");
        trip2.put("destination", "北京");
        trip2.put("days", 3);
        trip2.put("nights", 2);
        trip2.put("budget", 2500);
        trip2.put("coverImage", "https://images.unsplash.com/photo-1508804185872-d7badad00f7d?w=800");
        trip2.put("summary", "探访千年古都，感受胡同文化与皇家气派");
        trip2.put("route", "Day1: 天安门 → 故宫 → 王府井\nDay2: 八达岭长城 → 颐和园\nDay3: 天坛 → 雍和宫 → 南锣鼓巷");
        trips.add(trip2);

        Map<String, Object> trip3 = new HashMap<>();
        trip3.put("id", 3);
        trip3.put("title", "成都休闲3日游");
        trip3.put("destination", "成都");
        trip3.put("days", 3);
        trip3.put("nights", 2);
        trip3.put("budget", 1800);
        trip3.put("coverImage", "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=成都大熊猫+宽窄巷子+火锅+川西风情&image_size=landscape_16_9");
        trip3.put("summary", "看熊猫、吃火锅、逛古镇，体验巴适生活");
        trip3.put("route", "Day1: 熊猫基地 → 宽窄巷子\nDay2: 锦里 → 武侯祠 → 杜甫草堂\nDay3: 青城山（或都江堰）");
        trips.add(trip3);

        Map<String, Object> trip4 = new HashMap<>();
        trip4.put("id", 4);
        trip4.put("title", "上海都市2日游");
        trip4.put("destination", "上海");
        trip4.put("days", 2);
        trip4.put("nights", 1);
        trip4.put("budget", 1500);
        trip4.put("coverImage", "https://images.unsplash.com/photo-1541746972996-4e0b0f43e02a?w=800");
        trip4.put("summary", "漫步外滩，感受魔都的时尚与历史");
        trip4.put("route", "Day1: 外滩 → 豫园 → 南京路步行街\nDay2: 东方明珠 → 田子坊 → 新天地");
        trips.add(trip4);

        Map<String, Object> trip5 = new HashMap<>();
        trip5.put("id", 5);
        trip5.put("title", "厦门海岛4日游");
        trip5.put("destination", "厦门");
        trip5.put("days", 4);
        trip5.put("nights", 3);
        trip5.put("budget", 2200);
        trip5.put("coverImage", "https://images.unsplash.com/photo-1565613178695-25c6a7c2e20c?w=800");
        trip5.put("summary", "漫步鼓浪屿，感受海岛风情与文艺气息");
        trip5.put("route", "Day1: 鼓浪屿环岛\nDay2: 日光岩 → 菽庄花园 → 钢琴博物馆\nDay3: 厦门大学 → 南普陀寺 → 环岛路\nDay4: 曾厝垵 → 中山路步行街");
        trips.add(trip5);

        Map<String, Object> trip6 = new HashMap<>();
        trip6.put("id", 6);
        trip6.put("title", "丽江古城4日游");
        trip6.put("destination", "丽江");
        trip6.put("days", 4);
        trip6.put("nights", 3);
        trip6.put("budget", 2000);
        trip6.put("coverImage", "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=丽江古城+玉龙雪山+纳西族风情+古城风貌&image_size=landscape_16_9");
        trip6.put("summary", "探秘古城，感受纳西族文化与玉龙雪山");
        trip6.put("route", "Day1: 丽江古城 → 四方街\nDay2: 玉龙雪山 → 蓝月谷\nDay3: 束河古镇 → 茶马古道\nDay4: 黑龙潭 → 木府");
        trips.add(trip6);

        return trips;
    }

    private List<Map<String, Object>> getDemoFAQ() {
        List<Map<String, Object>> faqList = new ArrayList<>();

        Map<String, Object> faq1 = new HashMap<>();
        faq1.put("id", 1);
        faq1.put("question", "去重庆需要准备什么？");
        faq1.put("browseCount", 1256);
        faq1.put("publishTime", "2024-03-10 10:00:00");
        List<Map<String, Object>> answers1 = new ArrayList<>();

        Map<String, Object> ans1 = new HashMap<>();
        ans1.put("userName", "重庆本地通");
        ans1.put("content", "去重庆旅游需要准备：\n1. 舒适的平底鞋 - 重庆多山路\n2. 肠胃药 - 火锅很辣\n3. 雨具 - 重庆天气多变\n4. 充电宝 - 导航很耗电");
        ans1.put("likes", 328);
        ans1.put("time", "2024-03-10 12:30:00");
        answers1.add(ans1);

        Map<String, Object> ans2 = new HashMap<>();
        ans2.put("userName", "旅行达人小李");
        ans2.put("content", "建议带好防晒用品，即使是山城夏天也很晒。另外重庆口味偏辣，不太能吃辣的朋友可以提前说明要微辣或不辣。");
        ans2.put("likes", 156);
        ans2.put("time", "2024-03-11 09:15:00");
        answers1.add(ans2);

        faq1.put("answers", answers1);
        faqList.add(faq1);

        Map<String, Object> faq2 = new HashMap<>();
        faq2.put("id", 2);
        faq2.put("question", "第一次去西藏要注意什么？");
        faq2.put("browseCount", 2356);
        faq2.put("publishTime", "2024-02-28 14:00:00");
        List<Map<String, Object>> answers2 = new ArrayList<>();

        Map<String, Object> ans3 = new HashMap<>();
        ans3.put("userName", "高原向导");
        ans3.put("content", "西藏是高海拔地区，需要注意：\n1. 提前服用红景天\n2. 避免剧烈运动\n3. 注意保暖，防止感冒\n4. 尊重当地宗教文化");
        ans3.put("likes", 567);
        ans3.put("time", "2024-02-28 16:45:00");
        answers2.add(ans3);

        faq2.put("answers", answers2);
        faqList.add(faq2);

        Map<String, Object> faq3 = new HashMap<>();
        faq3.put("id", 3);
        faq3.put("question", "云南旅游最佳季节是什么时候？");
        faq3.put("browseCount", 1890);
        faq3.put("publishTime", "2024-01-15 11:00:00");
        List<Map<String, Object>> answers3 = new ArrayList<>();

        Map<String, Object> ans4 = new HashMap<>();
        ans4.put("userName", "云南旅游专家");
        ans4.put("content", "云南四季如春，每个季节都有不同的美：\n- 3-5月：看油菜花、杜鹃花\n- 6-8月：避暑好去处\n- 9-11月：秋色最美\n- 12-2月：看雪山、冰川");
        ans4.put("likes", 234);
        ans4.put("time", "2024-01-15 15:20:00");
        answers3.add(ans4);

        faq3.put("answers", answers3);
        faqList.add(faq3);

        Map<String, Object> faq4 = new HashMap<>();
        faq4.put("id", 4);
        faq4.put("question", "带老人和孩子去北京旅游合适吗？");
        faq4.put("browseCount", 1567);
        faq4.put("publishTime", "2024-04-05 09:30:00");
        List<Map<String, Object>> answers4 = new ArrayList<>();

        Map<String, Object> ans5 = new HashMap<>();
        ans5.put("userName", "京城土著");
        ans5.put("content", "北京非常适合带老人和孩子！故宫、天坛等景点都有无障碍通道。建议：\n1. 避开暑期高峰\n2. 选择春季或秋季\n3. 行程安排不要太紧\n4. 提前预约门票");
        ans5.put("likes", 189);
        ans5.put("time", "2024-04-05 11:45:00");
        answers4.add(ans5);

        faq4.put("answers", answers4);
        faqList.add(faq4);

        Map<String, Object> faq5 = new HashMap<>();
        faq5.put("id", 5);
        faq5.put("question", "出国旅游需要准备哪些证件？");
        faq5.put("browseCount", 2100);
        faq5.put("publishTime", "2024-03-20 16:00:00");
        List<Map<String, Object>> answers5 = new ArrayList<>();

        Map<String, Object> ans6 = new HashMap<>();
        ans6.put("userName", "出境游达人");
        ans6.put("content", "出国旅游必备证件：\n1. 护照（有效期6个月以上）\n2. 签证（根据目的地办理）\n3. 身份证\n4. 机票酒店预订单\n5. 旅行保险\n6. 驾照（如需租车）");
        ans6.put("likes", 412);
        ans6.put("time", "2024-03-20 18:30:00");
        answers5.add(ans6);

        faq5.put("answers", answers5);
        faqList.add(faq5);

        return faqList;
    }
}
