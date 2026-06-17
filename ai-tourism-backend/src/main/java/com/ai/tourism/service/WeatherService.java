package com.ai.tourism.service;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class WeatherService {

    private static final Logger logger = LoggerFactory.getLogger(WeatherService.class);

    @Value("${weather.api-key}")
    private String apiKey;

    @Value("${weather.api-url}")
    private String apiUrl;

    @Value("${weather.geo-url}")
    private String geoUrl;

    @Value("${weather.top-city-url}")
    private String topCityUrl;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    private static final Map<String, String> CITY_ID_MAP = new LinkedHashMap<>();

    static {
        CITY_ID_MAP.put("北京", "101010100");
        CITY_ID_MAP.put("上海", "101020100");
        CITY_ID_MAP.put("广州", "101280101");
        CITY_ID_MAP.put("深圳", "101280601");
        CITY_ID_MAP.put("杭州", "101210101");
        CITY_ID_MAP.put("成都", "101270101");
        CITY_ID_MAP.put("重庆", "101040100");
        CITY_ID_MAP.put("武汉", "101200101");
        CITY_ID_MAP.put("西安", "101110101");
        CITY_ID_MAP.put("南京", "101190101");
        CITY_ID_MAP.put("天津", "101030100");
        CITY_ID_MAP.put("苏州", "101190401");
        CITY_ID_MAP.put("郑州", "101180101");
        CITY_ID_MAP.put("长沙", "101250101");
        CITY_ID_MAP.put("沈阳", "101070101");
        CITY_ID_MAP.put("青岛", "101120201");
        CITY_ID_MAP.put("济南", "101120601");
        CITY_ID_MAP.put("大连", "101070201");
        CITY_ID_MAP.put("厦门", "101230201");
        CITY_ID_MAP.put("福州", "101230101");
        CITY_ID_MAP.put("昆明", "101290101");
        CITY_ID_MAP.put("贵阳", "101260101");
        CITY_ID_MAP.put("南宁", "101300101");
        CITY_ID_MAP.put("海口", "101310101");
        CITY_ID_MAP.put("太原", "101100101");
        CITY_ID_MAP.put("石家庄", "101090101");
        CITY_ID_MAP.put("哈尔滨", "101050101");
        CITY_ID_MAP.put("长春", "101060101");
        CITY_ID_MAP.put("兰州", "101160101");
        CITY_ID_MAP.put("乌鲁木齐", "101130101");
        CITY_ID_MAP.put("拉萨", "101140101");
        CITY_ID_MAP.put("呼和浩特", "101080101");
        CITY_ID_MAP.put("银川", "101170101");
        CITY_ID_MAP.put("西宁", "101150101");
        CITY_ID_MAP.put("东莞", "101280601");
        CITY_ID_MAP.put("佛山", "101280800");
        CITY_ID_MAP.put("宁波", "101210401");
        CITY_ID_MAP.put("无锡", "101190201");
        CITY_ID_MAP.put("温州", "101270601");
        CITY_ID_MAP.put("珠海", "101280702");
        CITY_ID_MAP.put("中山", "101280703");
        CITY_ID_MAP.put("惠州", "101280902");
        CITY_ID_MAP.put("泉州", "101230501");
        CITY_ID_MAP.put("嘉兴", "101210301");
        CITY_ID_MAP.put("保定", "101090201");
        CITY_ID_MAP.put("唐山", "101090301");
        CITY_ID_MAP.put("廊坊", "101090601");
        CITY_ID_MAP.put("烟台", "101120501");
        CITY_ID_MAP.put("威海", "101120801");
        CITY_ID_MAP.put("淄博", "101121001");
        CITY_ID_MAP.put("潍坊", "101120701");
        CITY_ID_MAP.put("临沂", "101120901");
        CITY_ID_MAP.put("洛阳", "101180901");
        CITY_ID_MAP.put("开封", "101180801");
        CITY_ID_MAP.put("宁波", "101210401");
        CITY_ID_MAP.put("绍兴", "101210501");
        CITY_ID_MAP.put("金华", "101210901");
        CITY_ID_MAP.put("台州", "101211001");
        CITY_ID_MAP.put("嘉兴", "101210301");
        CITY_ID_MAP.put("湖州", "101210201");
        CITY_ID_MAP.put("舟山", "101211101");
        CITY_ID_MAP.put("衢州", "101211001");
        CITY_ID_MAP.put("丽水", "101211201");
        CITY_ID_MAP.put("芜湖", "101220301");
        CITY_ID_MAP.put("蚌埠", "101220201");
        CITY_ID_MAP.put("淮南", "101220401");
        CITY_ID_MAP.put("马鞍山", "101220501");
        CITY_ID_MAP.put("淮北", "101220601");
        CITY_ID_MAP.put("铜陵", "101220701");
        CITY_ID_MAP.put("安庆", "101220801");
        CITY_ID_MAP.put("黄山", "101220901");
        CITY_ID_MAP.put("滁州", "101221001");
        CITY_ID_MAP.put("阜阳", "101220801");
        CITY_ID_MAP.put("宿州", "101221201");
        CITY_ID_MAP.put("六安", "101221501");
        CITY_ID_MAP.put("亳州", "101220901");
        CITY_ID_MAP.put("池州", "101221701");
        CITY_ID_MAP.put("宣城", "101221901");
    }

    public WeatherService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
        this.objectMapper = new ObjectMapper();
    }

    private String getCityId(String cityName) {
        if (cityName == null || cityName.trim().isEmpty()) {
            return null;
        }

        String trimmed = cityName.trim();

        if (trimmed.matches("\\d+")) {
            logger.info("输入为数字ID，直接使用: {}", trimmed);
            return trimmed;
        }

        if (CITY_ID_MAP.containsKey(trimmed)) {
            String cityId = CITY_ID_MAP.get(trimmed);
            logger.info("从本地映射找到城市: {} (ID: {})", trimmed, cityId);
            return cityId;
        }

        String url = null;
        try {
            url = geoUrl + "?location=" + trimmed + "&key=" + apiKey;

            logger.info("获取城市ID (全球搜索): {}", url);

            HttpHeaders headers = new HttpHeaders();
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<String> responseEntity = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            String response = responseEntity.getBody();
            logger.info("城市查询响应: {}", response);

            JsonNode root = objectMapper.readTree(response);

            if (root.has("code") && "200".equals(root.get("code").asText())) {
                JsonNode locations = root.get("location");
                if (locations != null && locations.isArray() && locations.size() > 0) {
                    JsonNode firstResult = locations.get(0);
                    String cityId = firstResult.has("id") ? firstResult.get("id").asText() : null;
                    if (cityId != null) {
                        String cityNameResult = firstResult.has("name") ? firstResult.get("name").asText() : trimmed;
                        logger.info("找到城市: {} (ID: {})", cityNameResult, cityId);
                        return cityId;
                    }
                }
            } else if (root.has("code")) {
                logger.error("城市查询失败, code: {}, message: {}", root.get("code").asText(),
                        root.has("message") ? root.get("message").asText() : "未知错误");
            }
        } catch (HttpClientErrorException e) {
            logger.error("城市查询HTTP错误: {}, URL: {}, 响应体: {}", e.getStatusCode(), url, e.getResponseBodyAsString());
        } catch (Exception e) {
            logger.error("城市查询异常: {}", e.getMessage());
        }

        for (Map.Entry<String, String> entry : CITY_ID_MAP.entrySet()) {
            if (entry.getKey().contains(trimmed) || trimmed.contains(entry.getKey())) {
                logger.info("API失败，使用模糊匹配: {} -> {}", trimmed, entry.getKey());
                return entry.getValue();
            }
        }

        return null;
    }

    public Map<String, Object> getCurrentWeather(String cityName) {
        String url = null;
        try {
            String cityId = getCityId(cityName);
            if (cityId == null) {
                logger.error("无法获取城市ID: {}", cityName);
                return null;
            }

            url = apiUrl + "/now?location=" + cityId + "&key=" + apiKey;

            logger.info("获取实时天气: {}", url);

            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            org.springframework.http.HttpEntity<String> entity = new org.springframework.http.HttpEntity<>(headers);

            ResponseEntity<String> responseEntity = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            String response = responseEntity.getBody();
            logger.info("天气响应: {}", response);

            JsonNode root = objectMapper.readTree(response);

            if (root.has("code") && "200".equals(root.get("code").asText())) {
                Map<String, Object> result = new LinkedHashMap<>();

                JsonNode now = root.get("now");
                result.put("temp", now.get("temp").asText());
                result.put("feelsLike", now.get("feelsLike").asText());
                result.put("text", now.get("text").asText());
                result.put("windDir", now.get("windDir").asText());
                result.put("windScale", now.get("windScale").asText());
                result.put("humidity", now.get("humidity").asText());
                result.put("vis", now.get("vis").asText());
                result.put("updateTime", root.get("updateTime").asText());
                result.put("city", cityName);

                return result;
            } else if (root.has("code")) {
                logger.error("获取天气失败, code: {}, message: {}", root.get("code").asText(),
                        root.has("message") ? root.get("message").asText() : "未知错误");
            }
        } catch (HttpClientErrorException e) {
            logger.error("天气查询HTTP错误: {}, URL: {}, 响应体: {}", e.getStatusCode(), url, e.getResponseBodyAsString());
        } catch (Exception e) {
            logger.error("获取天气异常: {}", e.getMessage(), e);
        }
        return null;
    }

    public Map<String, Object> getDailyWeather(String cityName) {
        String url = null;
        try {
            String cityId = getCityId(cityName);
            if (cityId == null) {
                logger.error("无法获取城市ID: {}", cityName);
                return null;
            }

            url = apiUrl + "/3d?location=" + cityId + "&key=" + apiKey;

            logger.info("获取3天预报: {}", url);

            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            org.springframework.http.HttpEntity<String> entity = new org.springframework.http.HttpEntity<>(headers);

            ResponseEntity<String> responseEntity = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            String response = responseEntity.getBody();
            JsonNode root = objectMapper.readTree(response);

            if (root.has("code") && "200".equals(root.get("code").asText())) {
                Map<String, Object> result = new LinkedHashMap<>();
                result.put("city", cityName);

                java.util.List<Map<String, Object>> daily = new java.util.ArrayList<>();
                JsonNode dailyNode = root.get("daily");
                if (dailyNode.isArray()) {
                    for (JsonNode day : dailyNode) {
                        Map<String, Object> dayData = new LinkedHashMap<>();
                        dayData.put("fxDate", day.get("fxDate").asText());
                        dayData.put("tempMax", day.get("tempMax").asText());
                        dayData.put("tempMin", day.get("tempMin").asText());
                        dayData.put("textDay", day.get("textDay").asText());
                        dayData.put("textNight", day.get("textNight").asText());
                        dayData.put("iconDay", day.has("iconDay") ? day.get("iconDay").asText() : "");
                        dayData.put("iconNight", day.has("iconNight") ? day.get("iconNight").asText() : "");
                        dayData.put("windDirDay", day.get("windDirDay").asText());
                        dayData.put("windScaleDay", day.get("windScaleDay").asText());
                        dayData.put("humidity", day.get("humidity").asText());
                        daily.add(dayData);
                    }
                }
                result.put("daily", daily);
                result.put("updateTime", root.get("updateTime").asText());

                return result;
            } else if (root.has("code")) {
                logger.error("获取天气预报失败, code: {}, message: {}", root.get("code").asText(),
                        root.has("message") ? root.get("message").asText() : "未知错误");
            }
        } catch (HttpClientErrorException e) {
            logger.error("天气预报HTTP错误: {}, URL: {}, 响应体: {}", e.getStatusCode(), url, e.getResponseBodyAsString());
        } catch (Exception e) {
            logger.error("获取天气预报异常: {}", e.getMessage(), e);
        }
        return null;
    }

    public Map<String, Object> getWeeklyWeather(String cityName) {
        return getDailyWeather(cityName);
    }

    public Map<String, Object> getHourlyWeather(String cityName, String hours) {
        String url = null;
        try {
            String cityId = getCityId(cityName);
            if (cityId == null) {
                logger.error("无法获取城市ID: {}", cityName);
                return null;
            }

            if (hours == null || hours.trim().isEmpty()) {
                hours = "24h";
            }
            if (!hours.endsWith("h")) {
                hours = hours + "h";
            }

            url = apiUrl + "/" + hours + "?location=" + cityId + "&key=" + apiKey;

            logger.info("获取逐小时天气预报: {}", url);

            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            org.springframework.http.HttpEntity<String> entity = new org.springframework.http.HttpEntity<>(headers);

            ResponseEntity<String> responseEntity = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            String response = responseEntity.getBody();
            logger.info("逐小时预报响应: {}", response);

            JsonNode root = objectMapper.readTree(response);

            if (root.has("code") && "200".equals(root.get("code").asText())) {
                Map<String, Object> result = new LinkedHashMap<>();

                java.util.List<Map<String, Object>> hourlyList = new java.util.ArrayList<>();
                JsonNode hourlyNode = root.get("hourly");
                if (hourlyNode.isArray()) {
                    for (JsonNode hour : hourlyNode) {
                        Map<String, Object> hourData = new LinkedHashMap<>();
                        hourData.put("time", hour.get("fxTime").asText());
                        hourData.put("temp", hour.get("temp").asText());
                        hourData.put("text", hour.get("text").asText());
                        hourData.put("windDir", hour.get("windDir").asText());
                        hourData.put("windScale", hour.get("windScale").asText());
                        hourData.put("windSpeed", hour.get("windSpeed").asText());
                        hourData.put("humidity", hour.get("humidity").asText());
                        hourData.put("pressure", hour.get("pressure").asText());
                        hourData.put("precip", hour.get("precip").asText());
                        hourData.put("dew", hour.get("dew").asText());
                        hourData.put("cloud", hour.get("cloud").asText());
                        hourData.put("vis", hour.get("vis").asText());
                        hourlyList.add(hourData);
                    }
                }
                result.put("hourly", hourlyList);
                result.put("updateTime", root.get("updateTime").asText());
                result.put("city", cityName);

                return result;
            } else if (root.has("code")) {
                logger.error("获取逐小时预报失败, code: {}, message: {}", root.get("code").asText(),
                        root.has("message") ? root.get("message").asText() : "未知错误");
            }
        } catch (HttpClientErrorException e) {
            logger.error("逐小时预报HTTP错误: {}, URL: {}, 响应体: {}", e.getStatusCode(), url, e.getResponseBodyAsString());
        } catch (Exception e) {
            logger.error("获取逐小时预报异常: {}", e.getMessage(), e);
        }
        return null;
    }

    public Map<String, Object> getTopCities(String range, Integer number, String lang) {
        String url = null;
        try {
            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(topCityUrl);

            builder.queryParam("key", apiKey);
            if (range != null && !range.trim().isEmpty()) {
                builder.queryParam("range", range.trim());
            }
            if (number != null && number > 0 && number <= 20) {
                builder.queryParam("number", number);
            }
            if (lang != null && !lang.trim().isEmpty()) {
                builder.queryParam("lang", lang.trim());
            }

            url = builder.build().toUriString();

            logger.info("获取热门城市列表: {}", url);

            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            org.springframework.http.HttpEntity<String> entity = new org.springframework.http.HttpEntity<>(headers);

            org.springframework.http.ResponseEntity<String> responseEntity = restTemplate.exchange(url,
                    org.springframework.http.HttpMethod.GET, entity, String.class);
            String response = responseEntity.getBody();
            logger.info("热门城市响应: {}", response);

            JsonNode root = objectMapper.readTree(response);

            if (root.has("code") && root.get("code").asInt() == 200) {
                Map<String, Object> result = new LinkedHashMap<>();

                java.util.List<Map<String, Object>> topCityList = new java.util.ArrayList<>();
                JsonNode topCityNode = root.get("topCityList");
                if (topCityNode.isArray()) {
                    for (JsonNode city : topCityNode) {
                        Map<String, Object> cityData = new LinkedHashMap<>();
                        cityData.put("name", city.has("name") ? city.get("name").asText() : "");
                        cityData.put("id", city.has("id") ? city.get("id").asText() : "");
                        cityData.put("lat", city.has("lat") ? city.get("lat").asText() : "");
                        cityData.put("lon", city.has("lon") ? city.get("lon").asText() : "");
                        cityData.put("adm2", city.has("adm2") ? city.get("adm2").asText() : "");
                        cityData.put("adm1", city.has("adm1") ? city.get("adm1").asText() : "");
                        cityData.put("country", city.has("country") ? city.get("country").asText() : "");
                        cityData.put("tz", city.has("tz") ? city.get("tz").asText() : "");
                        cityData.put("utcOffset", city.has("utcOffset") ? city.get("utcOffset").asText() : "");
                        cityData.put("isDst", city.has("isDst") ? city.get("isDst").asText() : "");
                        cityData.put("type", city.has("type") ? city.get("type").asText() : "");
                        cityData.put("rank", city.has("rank") ? city.get("rank").asText() : "");
                        cityData.put("fxLink", city.has("fxLink") ? city.get("fxLink").asText() : "");
                        topCityList.add(cityData);
                    }
                }
                result.put("topCityList", topCityList);

                Map<String, Object> refer = new LinkedHashMap<>();
                JsonNode referNode = root.get("refer");
                if (referNode != null) {
                    if (referNode.has("sources")) {
                        java.util.List<String> sources = new java.util.ArrayList<>();
                        JsonNode sourcesNode = referNode.get("sources");
                        if (sourcesNode.isArray()) {
                            for (JsonNode source : sourcesNode) {
                                sources.add(source.asText());
                            }
                        }
                        refer.put("sources", sources);
                    }
                    if (referNode.has("license")) {
                        java.util.List<String> licenses = new java.util.ArrayList<>();
                        JsonNode licenseNode = referNode.get("license");
                        if (licenseNode.isArray()) {
                            for (JsonNode license : licenseNode) {
                                licenses.add(license.asText());
                            }
                        }
                        refer.put("license", licenses);
                    }
                }
                result.put("refer", refer);

                return result;
            } else if (root.has("code")) {
                logger.error("获取热门城市失败, code: {}, message: {}", root.get("code").asInt(),
                        root.has("message") ? root.get("message").asText() : "未知错误");
            }
        } catch (HttpClientErrorException e) {
            logger.error("热门城市查询HTTP错误: {}, URL: {}, 响应体: {}", e.getStatusCode(), url, e.getResponseBodyAsString());
        } catch (Exception e) {
            logger.error("获取热门城市异常: {}", e.getMessage(), e);
        }

        logger.info("使用预设热门城市数据");
        return getDefaultTopCities(range, number);
    }

    private Map<String, Object> getDefaultTopCities(String range, Integer number) {
        Map<String, Object> result = new LinkedHashMap<>();
        java.util.List<Map<String, Object>> topCityList = new java.util.ArrayList<>();

        int limit = number != null && number > 0 ? number : 10;

        if (range == null || range.isEmpty() || "cn".equalsIgnoreCase(range)) {
            String[][] cities = {
                    { "北京", "101010100", "39.90499", "116.40529", "北京", "北京市", "中国", "Asia/Shanghai", "+08:00", "0",
                            "city", "10" },
                    { "上海", "101020100", "31.23171", "121.47264", "上海", "上海市", "中国", "Asia/Shanghai", "+08:00", "0",
                            "city", "11" },
                    { "广州", "101280101", "23.12911", "113.26438", "广州", "广东省", "中国", "Asia/Shanghai", "+08:00", "0",
                            "city", "12" },
                    { "深圳", "101280601", "22.54700", "114.08595", "深圳", "广东省", "中国", "Asia/Shanghai", "+08:00", "0",
                            "city", "13" },
                    { "杭州", "101210101", "30.27408", "120.15517", "杭州", "浙江省", "中国", "Asia/Shanghai", "+08:00", "0",
                            "city", "14" },
                    { "成都", "101270101", "30.57281", "104.06680", "成都", "四川省", "中国", "Asia/Shanghai", "+08:00", "0",
                            "city", "15" },
                    { "重庆", "101040100", "29.43163", "106.91230", "重庆", "重庆市", "中国", "Asia/Shanghai", "+08:00", "0",
                            "city", "16" },
                    { "武汉", "101200101", "30.59285", "114.30555", "武汉", "湖北省", "中国", "Asia/Shanghai", "+08:00", "0",
                            "city", "17" },
                    { "西安", "101110101", "34.26198", "108.94630", "西安", "陕西省", "中国", "Asia/Shanghai", "+08:00", "0",
                            "city", "18" },
                    { "南京", "101190101", "32.06029", "118.79690", "南京", "江苏省", "中国", "Asia/Shanghai", "+08:00", "0",
                            "city", "19" }
            };

            for (int i = 0; i < Math.min(limit, cities.length); i++) {
                Map<String, Object> cityData = new LinkedHashMap<>();
                cityData.put("name", cities[i][0]);
                cityData.put("id", cities[i][1]);
                cityData.put("lat", cities[i][2]);
                cityData.put("lon", cities[i][3]);
                cityData.put("adm2", cities[i][4]);
                cityData.put("adm1", cities[i][5]);
                cityData.put("country", cities[i][6]);
                cityData.put("tz", cities[i][7]);
                cityData.put("utcOffset", cities[i][8]);
                cityData.put("isDst", cities[i][9]);
                cityData.put("type", cities[i][10]);
                cityData.put("rank", cities[i][11]);
                cityData.put("fxLink", "https://www.qweather.com/weather/" + cities[i][0].toLowerCase() + "-"
                        + cities[i][1] + ".html");
                topCityList.add(cityData);
            }
        } else {
            String[][] worldCities = {
                    { "Tokyo", "140930115", "35.6762", "139.6503", "Tokyo", "Tokyo", "Japan", "Asia/Tokyo", "+09:00",
                            "0", "city", "5" },
                    { "New York", "101280101", "40.7128", "-74.0060", "New York", "New York", "United States",
                            "America/New_York", "-04:00", "1", "city", "3" },
                    { "London", "101280101", "51.5074", "-0.1278", "London", "England", "United Kingdom",
                            "Europe/London", "+01:00", "1", "city", "4" },
                    { "Paris", "101280101", "48.8566", "2.3522", "Paris", "Île-de-France", "France", "Europe/Paris",
                            "+02:00", "1", "city", "6" },
                    { "Sydney", "101280101", "-33.8688", "151.2093", "Sydney", "New South Wales", "Australia",
                            "Australia/Sydney", "+10:00", "0", "city", "7" },
                    { "Singapore", "101280101", "1.3521", "103.8198", "Singapore", "Singapore", "Singapore",
                            "Asia/Singapore", "+08:00", "0", "city", "8" },
                    { "Dubai", "101280101", "25.2048", "55.2708", "Dubai", "Dubai", "United Arab Emirates",
                            "Asia/Dubai", "+04:00", "0", "city", "9" },
                    { "Hong Kong", "101320101", "22.3193", "114.1694", "Hong Kong", "Hong Kong", "China",
                            "Asia/Hong_Kong", "+08:00", "0", "city", "20" }
            };

            for (int i = 0; i < Math.min(limit, worldCities.length); i++) {
                Map<String, Object> cityData = new LinkedHashMap<>();
                cityData.put("name", worldCities[i][0]);
                cityData.put("id", worldCities[i][1]);
                cityData.put("lat", worldCities[i][2]);
                cityData.put("lon", worldCities[i][3]);
                cityData.put("adm2", worldCities[i][4]);
                cityData.put("adm1", worldCities[i][5]);
                cityData.put("country", worldCities[i][6]);
                cityData.put("tz", worldCities[i][7]);
                cityData.put("utcOffset", worldCities[i][8]);
                cityData.put("isDst", worldCities[i][9]);
                cityData.put("type", worldCities[i][10]);
                cityData.put("rank", worldCities[i][11]);
                cityData.put("fxLink", "https://www.qweather.com/weather/"
                        + worldCities[i][0].toLowerCase().replace(" ", "-") + ".html");
                topCityList.add(cityData);
            }
        }

        result.put("topCityList", topCityList);

        Map<String, Object> refer = new LinkedHashMap<>();
        refer.put("sources", java.util.Arrays.asList("QWeather"));
        refer.put("license", java.util.Arrays.asList("QWeather Developers License"));
        result.put("refer", refer);

        return result;
    }
}
