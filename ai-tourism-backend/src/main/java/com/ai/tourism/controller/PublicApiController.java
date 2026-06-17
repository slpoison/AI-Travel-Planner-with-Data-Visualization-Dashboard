package com.ai.tourism.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ai.tourism.common.Result;
import com.ai.tourism.service.WeatherService;

@RestController
@RequestMapping("/api/public")
@CrossOrigin
public class PublicApiController {

    @Autowired
    private WeatherService weatherService;

    @GetMapping("/weather")
    public Result<?> getWeather(@RequestParam(required = false, defaultValue = "广州") String city) {
        try {
            Map<String, Object> weather = weatherService.getCurrentWeather(city);
            if (weather != null) {
                return Result.success(weather);
            } else {
                return Result.error("获取天气失败，请稍后重试");
            }
        } catch (Exception e) {
            return Result.error("获取天气异常: " + e.getMessage());
        }
    }

    @PostMapping("/demo/chat")
    public Result<?> demoChat(@RequestBody Map<String, String> request) {
        try {
            String message = request.get("message");
            System.out.println("=== DEMO接口被调用 ===");
            System.out.println("用户消息: " + message);
            if (message == null || message.isEmpty()) {
                return Result.error("消息不能为空");
            }

            Map<String, Object> demoTrip = getDemoTrip(message);
            System.out.println("Demo接口返回的目的地: " + demoTrip.get("destination"));
            System.out.println("========================");
            return Result.success(demoTrip);
        } catch (Exception e) {
            return Result.error("演示服务异常: " + e.getMessage());
        }
    }

    @GetMapping("/hot-cities")
    public Result<?> getHotCities() {
        try {
            return Result.success(getDemoHotCities());
        } catch (Exception e) {
            return Result.error("获取热门城市异常: " + e.getMessage());
        }
    }

    @GetMapping("/geo/top-cities")
    public Result<?> getTopCities(
            @RequestParam(required = false) String range,
            @RequestParam(required = false, defaultValue = "10") Integer number,
            @RequestParam(required = false) String lang) {
        try {
            Map<String, Object> topCities = weatherService.getTopCities(range, number, lang);
            if (topCities != null) {
                return Result.success(topCities);
            } else {
                return Result.error("获取热门城市失败，请稍后重试");
            }
        } catch (Exception e) {
            return Result.error("获取热门城市异常: " + e.getMessage());
        }
    }

    private Map<String, Object> getDemoTrip(String userMessage) {
        String destination = extractDestination(userMessage);

        Map<String, Object> trip = new HashMap<>();
        trip.put("id", 0);
        trip.put("title", destination + "旅行规划");
        trip.put("destination", destination);
        trip.put("days", 2);
        trip.put("nights", 1);
        trip.put("totalBudget", 1500);
        trip.put("status", "demo");
        trip.put("isDemo", true);

        java.util.List<Map<String, Object>> itinerary = new java.util.ArrayList<>();

        Map<String, Object> day1 = new HashMap<>();
        day1.put("day", 1);
        day1.put("theme", "历史文化之旅");
        day1.put("date", "2024年任意一天");

        java.util.List<Map<String, Object>> day1Plan = new java.util.ArrayList<>();

        Map<String, Object> spot1 = new HashMap<>();
        spot1.put("time", "09:00-11:30");
        spot1.put("name", "陈家祠");
        spot1.put("type", "景点");
        spot1.put("description", "广东最著名的祠堂建筑，感受岭南建筑艺术精华");
        spot1.put("budget", 10);
        spot1.put("crowdLevel", "low");
        spot1.put("tips", "建议提前预约，周末人流量较大");
        day1Plan.add(spot1);

        Map<String, Object> spot2 = new HashMap<>();
        spot2.put("time", "12:00-13:30");
        spot2.put("name", "上下九步行街");
        spot2.put("type", "美食");
        spot2.put("description", "广州最繁华的商业街，品尝地道广式美食");
        spot2.put("budget", 50);
        spot2.put("crowdLevel", "high");
        spot2.put("tips", "推荐品尝云吞面、虾饺、叉烧包");
        day1Plan.add(spot2);

        Map<String, Object> spot3 = new HashMap<>();
        spot3.put("time", "14:30-17:00");
        spot3.put("name", "沙面");
        spot3.put("type", "景点");
        spot3.put("description", "充满欧洲风情的历史街区，拍照圣地");
        spot3.put("budget", 0);
        spot3.put("crowdLevel", "medium");
        spot3.put("tips", "建议下午前往，光线最适合拍照");
        day1Plan.add(spot3);

        Map<String, Object> spot4 = new HashMap<>();
        spot4.put("time", "18:00-20:00");
        spot4.put("name", "珠江夜游");
        spot4.put("type", "体验");
        spot4.put("description", "乘坐游船欣赏珠江两岸夜景");
        spot4.put("budget", 80);
        spot4.put("crowdLevel", "medium");
        spot4.put("tips", "建议提前订票，选择靠窗位置");
        day1Plan.add(spot4);

        day1.put("plan", day1Plan);

        Map<String, Object> day1Budget = new HashMap<>();
        day1Budget.put("transport", 20);
        day1Budget.put("food", 100);
        day1Budget.put("tickets", 90);
        day1Budget.put("shopping", 50);
        day1.put("dailyBudget", day1Budget);
        day1.put("totalBudget", 260);

        itinerary.add(day1);

        Map<String, Object> day2 = new HashMap<>();
        day2.put("day", 2);
        day2.put("theme", "现代都市之旅");

        java.util.List<Map<String, Object>> day2Plan = new java.util.ArrayList<>();

        Map<String, Object> spot5 = new HashMap<>();
        spot5.put("time", "09:00-11:30");
        spot5.put("name", "广州塔");
        spot5.put("type", "景点");
        spot5.put("description", "广州地标建筑，可俯瞰全城美景");
        spot5.put("budget", 150);
        spot5.put("crowdLevel", "high");
        spot5.put("tips", "建议早晨前往，避开排队高峰");
        day2Plan.add(spot5);

        Map<String, Object> spot6 = new HashMap<>();
        spot6.put("time", "12:00-14:00");
        spot6.put("name", "花城广场");
        spot6.put("type", "休闲");
        spot6.put("description", "城市中心广场，周围是广州图书馆、博物馆等");
        spot6.put("budget", 0);
        spot6.put("crowdLevel", "low");
        spot6.put("tips", "可以顺便参观广东省博物馆");
        day2Plan.add(spot6);

        Map<String, Object> spot7 = new HashMap<>();
        spot7.put("time", "14:30-17:00");
        spot7.put("name", "白云山");
        spot7.put("type", "自然");
        spot7.put("description", "广州最高峰，登山观景，呼吸新鲜空气");
        spot7.put("budget", 5);
        spot7.put("crowdLevel", "medium");
        spot7.put("tips", "建议乘坐缆车上山，步行下山");
        day2Plan.add(spot7);

        day2.put("plan", day2Plan);

        Map<String, Object> day2Budget = new HashMap<>();
        day2Budget.put("transport", 30);
        day2Budget.put("food", 80);
        day2Budget.put("tickets", 155);
        day2Budget.put("shopping", 100);
        day2.put("dailyBudget", day2Budget);
        day2.put("totalBudget", 365);

        itinerary.add(day2);

        trip.put("itinerary", itinerary);

        Map<String, Object> totalBudget = new HashMap<>();
        totalBudget.put("transport", 50);
        totalBudget.put("food", 180);
        totalBudget.put("tickets", 245);
        totalBudget.put("shopping", 150);
        totalBudget.put("accommodation", 0);
        trip.put("budgetBreakdown", totalBudget);

        trip.put("tips", java.util.Arrays.asList(
                "建议购买广州公交卡，出行更方便",
                "天气炎热，记得带好防晒用品",
                "热门景点建议提前在官网预约",
                "珠江夜游建议提前订票"));

        trip.put("notice", "【演示数据】这是AI模拟生成的示例行程，登录后可获取真实个性化行程规划服务。");

        return trip;
    }

    private java.util.List<Map<String, Object>> getDemoHotCities() {
        java.util.List<Map<String, Object>> cities = new java.util.ArrayList<>();

        Map<String, Object> city1 = new HashMap<>();
        city1.put("name", "广州");
        city1.put("count", 156);
        city1.put("trend", "上升");
        cities.add(city1);

        Map<String, Object> city2 = new HashMap<>();
        city2.put("name", "深圳");
        city2.put("count", 142);
        city2.put("trend", "稳定");
        cities.add(city2);

        Map<String, Object> city3 = new HashMap<>();
        city3.put("name", "珠海");
        city3.put("count", 98);
        city3.put("trend", "上升");
        cities.add(city3);

        Map<String, Object> city4 = new HashMap<>();
        city4.put("name", "厦门");
        city4.put("count", 87);
        city4.put("trend", "下降");
        cities.add(city4);

        Map<String, Object> city5 = new HashMap<>();
        city5.put("name", "杭州");
        city5.put("count", 76);
        city5.put("trend", "稳定");
        cities.add(city5);

        return cities;
    }

    private String extractDestination(String userMessage) {
        if (userMessage == null || userMessage.isEmpty()) {
            return "广州";
        }

        String[] patterns = { "去", "到", "飞", "前往", "旅游", "旅行", "游玩" };
        for (String pattern : patterns) {
            int index = userMessage.indexOf(pattern);
            if (index != -1 && index + pattern.length() < userMessage.length()) {
                String after = userMessage.substring(index + pattern.length()).trim();
                String[] words = after.split("[\\s,，、。.!！?？]+");
                if (words.length > 0 && !words[0].isEmpty()) {
                    return words[0];
                }
            }
        }

        String[] knownDestinations = { "北京", "上海", "广州", "深圳", "杭州", "成都", "重庆", "西安", "厦门", "珠海", "三亚", "青岛", "大连",
                "苏州", "南京", "武汉", "长沙", "昆明", "丽江", "桂林", "海口", "三亚", "天津", "沈阳", "哈尔滨", "长春", "郑州", "济南", "太原", "石家庄",
                "福州", "南昌", "合肥", "贵阳", "南宁", "东莞", "佛山", "中山", "惠州", "汕头", "湛江", "茂名", "江门", "肇庆", "韶关", "梅州", "汕尾",
                "河源", "阳江", "清远", "潮州", "揭州", "云浮" };
        for (String dest : knownDestinations) {
            if (userMessage.contains(dest)) {
                return dest;
            }
        }

        return "广州";
    }
}
