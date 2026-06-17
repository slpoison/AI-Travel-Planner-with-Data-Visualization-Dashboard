package com.ai.tourism.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ai.tourism.agent.DeepSeekClient;
import com.ai.tourism.common.Result;
import com.ai.tourism.entity.Attraction;
import com.ai.tourism.service.AttractionService;
import com.ai.tourism.service.WeatherService;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin
public class AIController {

    @Autowired
    private DeepSeekClient deepSeekClient;

    @Autowired
    private WeatherService weatherService;

    @Autowired
    private AttractionService attractionService;

    @PostMapping("/chat")
    public Result<String> chat(@RequestBody Map<String, String> request) {
        try {
            String message = request.get("message");
            if (message == null || message.isEmpty()) {
                return Result.error("消息不能为空");
            }

            String response = deepSeekClient.chat(message);
            return Result.success(response);
        } catch (Exception e) {
            return Result.error("AI服务异常: " + e.getMessage());
        }
    }

    @PostMapping("/chat-with-history")
    public Result<String> chatWithHistory(@RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, String>> conversation = (List<Map<String, String>>) request.get("conversation");

            if (conversation == null || conversation.isEmpty()) {
                return Result.error("对话历史不能为空");
            }

            String response = deepSeekClient.chatWithHistory(conversation);
            return Result.success(response);
        } catch (Exception e) {
            return Result.error("AI服务异常: " + e.getMessage());
        }
    }

    @GetMapping("/attractions")
    public Result<List<Map<String, Object>>> getCityAttractions(@RequestParam(required = false) String city) {
        try {
            List<Attraction> attractions;
            if (city != null && !city.isEmpty()) {
                attractions = attractionService.getAttractionsByCity(city);
            } else {
                attractions = attractionService.getAllAttractions();
            }

            List<Map<String, Object>> result = new ArrayList<>();
            for (Attraction attraction : attractions) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", attraction.getId());
                item.put("name", attraction.getName());
                item.put("city", attraction.getCity());
                item.put("address", attraction.getAddress());
                item.put("latitude", attraction.getLatitude());
                item.put("longitude", attraction.getLongitude());
                item.put("category", attraction.getCategory());
                item.put("rating", attraction.getRating());
                item.put("ticketPrice", attraction.getTicketPrice());
                item.put("description", attraction.getDescription());
                item.put("imageUrl", attraction.getImageUrl());
                item.put("visitDuration", attraction.getVisitDuration());
                result.add(item);
            }

            return Result.success(result);
        } catch (Exception e) {
            return Result.error("获取景点失败: " + e.getMessage());
        }
    }

    @PostMapping("/generate-itinerary")
    public Result<Map<String, Object>> generateItinerary(@RequestBody Map<String, String> request) {
        try {
            String message = request.get("message");
            if (message == null || message.isEmpty()) {
                return Result.error("消息不能为空");
            }

            String destination = extractDestination(message);
            Integer days = extractDays(message);

            System.out.println("=== AI行程生成调试 ===");
            System.out.println("用户消息: " + message);
            System.out.println("提取的目的地: " + destination);
            System.out.println("提取的天数: " + days);

            // 获取用户提到的所有城市的景点
            List<Attraction> cityAttractions = new ArrayList<>();
            List<String> citiesMentioned = extractAllCities(message);

            if (citiesMentioned.isEmpty() && destination != null) {
                citiesMentioned.add(destination);
            }

            System.out.println("提到的城市: " + citiesMentioned);

            for (String city : citiesMentioned) {
                List<Attraction> attractions = attractionService.getAttractionsByCity(city);
                cityAttractions.addAll(attractions);
            }

            // 如果某个城市没有数据，获取所有热门城市的景点
            if (cityAttractions.isEmpty()) {
                System.out.println("没有找到景点数据，加载所有热门景点");
                cityAttractions = attractionService.getAllAttractions();
            }

            String attractionsInfo = formatAttractionsForPrompt(cityAttractions);
            System.out.println("景点数据数量: " + cityAttractions.size());

            String weatherInfo = "";
            Map<String, Object> weather = null;
            if (destination != null && !destination.equals("广州")) {
                weather = weatherService.getDailyWeather(destination);
                System.out.println("天气获取结果: " + (weather != null ? "成功" : "失败"));
                if (weather != null && weather.containsKey("daily")) {
                    weatherInfo = formatWeatherForPrompt(weather);
                }
            }

            StringBuilder prompt = new StringBuilder();
            prompt.append("你是一个专业的旅行规划师，擅长根据用户需求生成详细的旅行行程方案。\n\n");
            prompt.append("【用户需求】\n").append(message).append("\n\n");

            if (!weatherInfo.isEmpty()) {
                prompt.append("【目的地天气预报】（未来3天）\n").append(weatherInfo).append("\n\n");
            }

            if (!attractionsInfo.isEmpty()) {
                prompt.append("【热门景点推荐】（以下是我们收集的真实景点信息，请优先参考）\n")
                        .append(attractionsInfo).append("\n\n");
            }

            prompt.append("【重要要求】\n");
            prompt.append("1. 请根据用户提到的具体城市生成行程，不要默认只推荐广州！\n");
            prompt.append("2. 如果用户没有明确城市，请根据用户描述合理推断目的地\n");
            prompt.append("3. 如果用户提到多个城市，请分别规划每个城市的行程\n");
            if (days != null) {
                prompt.append("4. 行程天数：").append(days).append("天\n");
            }
            prompt.append("5. 请结合天气情况合理安排室内外活动\n");
            prompt.append("6. 每天的景点行程要包含具体景点名称、开放时间、游览时长\n");
            prompt.append("7. 如果我们有景点数据，请优先使用我们提供的景点信息\n");
            prompt.append("\n【输出格式要求】\n");
            prompt.append("请提供详细的行程安排，包括：\n");
            prompt.append("1. 每日时间安排（时间、景点名称、开放时间、游览时长、活动内容）\n");
            prompt.append("2. 餐饮推荐（早餐、午餐、晚餐，包含餐厅推荐）\n");
            prompt.append("3. 交通建议（景点之间的交通方式）\n");
            prompt.append("4. 注意事项（根据天气情况特别提醒）\n");
            prompt.append("\n请用友好的中文回复，语言生动有趣。格式清晰美观，便于阅读。");

            System.out.println("发送Prompt到AI，目的地=" + destination);
            System.out.println("包含景点数量: " + cityAttractions.size());
            String itinerary = deepSeekClient.chat(prompt.toString());
            System.out.println("AI返回内容长度: " + (itinerary != null ? itinerary.length() : "null"));
            System.out.println("=========================");

            if (itinerary == null || itinerary.trim().isEmpty()) {
                itinerary = "您好！我已收到您的旅行需求。\n\n" +
                        "我正在为您规划详细的行程，请稍等...\n\n" +
                        "如果您能提供更具体的信息（比如想去哪个城市、旅行天数等），我可以为您提供更精准的规划！";
            }

            Map<String, Object> result = new HashMap<>();
            result.put("destination", destination != null ? destination : "热门城市");
            result.put("days", days != null ? days : 3);
            result.put("weather", weather);
            result.put("itinerary", itinerary);

            List<Map<String, Object>> attractionsList = new ArrayList<>();
            for (Attraction attraction : cityAttractions) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", attraction.getId());
                item.put("name", attraction.getName());
                item.put("city", attraction.getCity());
                item.put("address", attraction.getAddress());
                item.put("latitude", attraction.getLatitude());
                item.put("longitude", attraction.getLongitude());
                item.put("category", attraction.getCategory());
                item.put("rating", attraction.getRating());
                item.put("ticketPrice", attraction.getTicketPrice());
                item.put("description", attraction.getDescription());
                item.put("imageUrl", attraction.getImageUrl());
                item.put("visitDuration", attraction.getVisitDuration());
                attractionsList.add(item);
            }
            result.put("attractions", attractionsList);

            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("生成行程失败: " + e.getMessage());
        }
    }

    @GetMapping("/weather/{city}")
    public Result<Map<String, Object>> getWeather(@PathVariable String city) {
        try {
            Map<String, Object> weather = weatherService.getDailyWeather(city);
            if (weather != null) {
                return Result.success(weather);
            } else {
                return Result.error("获取天气失败，请检查城市名称是否正确");
            }
        } catch (Exception e) {
            return Result.error("获取天气异常: " + e.getMessage());
        }
    }

    private String formatAttractionsForPrompt(List<Attraction> attractions) {
        if (attractions == null || attractions.isEmpty()) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        int count = 0;
        for (Attraction attraction : attractions) {
            if (count >= 15)
                break;
            sb.append("- ").append(attraction.getName())
                    .append("（").append(attraction.getCity()).append("，")
                    .append(attraction.getCategory() != null ? attraction.getCategory() : "景点").append("）");
            if (attraction.getDescription() != null && !attraction.getDescription().isEmpty()) {
                String desc = attraction.getDescription();
                if (desc.length() > 80) {
                    desc = desc.substring(0, 80) + "...";
                }
                sb.append(": ").append(desc);
            }
            if (attraction.getTicketPrice() != null && attraction.getTicketPrice().doubleValue() > 0) {
                sb.append(" | 门票: ").append(attraction.getTicketPrice()).append("元");
            }
            if (attraction.getRating() != null && attraction.getRating().doubleValue() > 0) {
                sb.append(" | 评分: ").append(attraction.getRating()).append("分");
            }
            sb.append("\n");
            count++;
        }
        return sb.toString();
    }

    private List<String> extractAllCities(String message) {
        List<String> cities = new ArrayList<>();
        if (message == null || message.isEmpty()) {
            return cities;
        }

        String[] knownDestinations = { "北京", "上海", "广州", "深圳", "杭州", "成都", "重庆", "西安", "厦门", "珠海", "三亚", "青岛", "大连",
                "苏州", "南京", "武汉", "长沙", "昆明", "丽江", "桂林", "海口", "天津", "沈阳", "哈尔滨", "长春", "郑州", "济南", "太原", "石家庄", "福州",
                "南昌", "合肥", "贵阳", "南宁", "东莞", "佛山", "中山", "惠州", "香港", "澳门", "台北" };

        for (String dest : knownDestinations) {
            if (message.contains(dest) && !cities.contains(dest)) {
                cities.add(dest);
            }
        }

        return cities;
    }

    private String extractDestination(String message) {
        if (message == null || message.isEmpty()) {
            return null;
        }

        String[] knownDestinations = { "北京", "上海", "广州", "深圳", "杭州", "成都", "重庆", "西安", "厦门", "珠海", "三亚", "青岛", "大连",
                "苏州", "南京", "武汉", "长沙", "昆明", "丽江", "桂林", "海口", "天津", "沈阳", "哈尔滨", "长春", "郑州", "济南", "太原", "石家庄", "福州",
                "南昌", "合肥", "贵阳", "南宁", "东莞", "佛山", "中山", "惠州", "香港", "澳门", "台北" };

        for (String dest : knownDestinations) {
            if (message.contains(dest)) {
                return dest;
            }
        }

        String[] patterns = { "去", "到", "飞", "前往" };
        for (String pattern : patterns) {
            int index = message.indexOf(pattern);
            if (index != -1 && index + pattern.length() < message.length()) {
                String after = message.substring(index + pattern.length()).trim();
                String[] words = after.split("[\\s,，、。.!！?？\\d]+");
                for (String word : words) {
                    word = word.trim();
                    if (word.length() >= 2 && word.length() <= 6 && !word.matches("\\d+")) {
                        for (String dest : knownDestinations) {
                            if (word.contains(dest) || dest.contains(word)) {
                                return dest;
                            }
                        }
                    }
                }
            }
        }

        return null;
    }

    private Integer extractDays(String message) {
        if (message == null || message.isEmpty()) {
            return null;
        }

        java.util.regex.Pattern p = java.util.regex.Pattern.compile("(\\d+)\\s*(?:天|日)");
        java.util.regex.Matcher m = p.matcher(message);
        if (m.find()) {
            return Integer.parseInt(m.group(1));
        }
        return null;
    }

    private String formatWeatherForPrompt(Map<String, Object> weather) {
        StringBuilder sb = new StringBuilder();
        try {
            Object dailyObj = weather.get("daily");
            if (dailyObj instanceof List) {
                List<?> dailyList = (List<?>) dailyObj;
                for (int i = 0; i < Math.min(3, dailyList.size()); i++) {
                    Object dayObj = dailyList.get(i);
                    if (dayObj instanceof Map) {
                        Map<?, ?> day = (Map<?, ?>) dayObj;
                        String date = String.valueOf(day.get("fxDate") != null ? day.get("fxDate") : "");
                        String tempMax = String.valueOf(day.get("tempMax") != null ? day.get("tempMax") : "");
                        String tempMin = String.valueOf(day.get("tempMin") != null ? day.get("tempMin") : "");
                        String textDay = String.valueOf(day.get("textDay") != null ? day.get("textDay") : "");
                        String textNight = String.valueOf(day.get("textNight") != null ? day.get("textNight") : "");
                        String windDir = String.valueOf(day.get("windDirDay") != null ? day.get("windDirDay") : "");
                        String windScale = String
                                .valueOf(day.get("windScaleDay") != null ? day.get("windScaleDay") : "");
                        String humidity = String.valueOf(day.get("humidity") != null ? day.get("humidity") : "");

                        sb.append(String.format("%s: 白天%s, 夜晚%s, 温度%s~%s℃, %s%s风, 湿度%s%%\n",
                                date, textDay, textNight, tempMin, tempMax, windDir, windScale, humidity));
                    }
                }
            }
        } catch (Exception e) {
            return "";
        }
        return sb.toString();
    }
}