package com.ai.tourism.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class BaiduMapService {

    @Value("${baidu.map.ak}")
    private String ak;

    @Value("${baidu.map.geocode-url}")
    private String geocodeUrl;

    @Value("${baidu.map.reverse-geocode-url}")
    private String reverseGeocodeUrl;

    @Value("${baidu.map.place-search-url}")
    private String placeSearchUrl;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public BaiduMapService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * 地理编码：地址转经纬度
     */
    public Map<String, Double> geocode(String address) {
        try {
            String url = UriComponentsBuilder.fromHttpUrl(geocodeUrl)
                .queryParam("address", address)
                .queryParam("output", "json")
                .queryParam("ak", ak)
                .build()
                .toUriString();

            String response = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(response);

            if (root.has("status") && root.get("status").asInt() == 0) {
                JsonNode result = root.get("result");
                JsonNode location = result.get("location");
                Map<String, Double> coords = new HashMap<>();
                coords.put("lat", location.get("lat").asDouble());
                coords.put("lng", location.get("lng").asDouble());
                return coords;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 逆地理编码：经纬度转地址
     */
    public String reverseGeocode(double lat, double lng) {
        try {
            String url = UriComponentsBuilder.fromHttpUrl(reverseGeocodeUrl)
                .queryParam("location", lat + "," + lng)
                .queryParam("output", "json")
                .queryParam("ak", ak)
                .build()
                .toUriString();

            String response = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(response);

            if (root.has("status") && root.get("status").asInt() == 0) {
                JsonNode result = root.get("result");
                return result.get("formatted_address").asText();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 搜索景点
     */
    public Map<String, Object> searchAttractions(String city, String keyword, int pageSize) {
        try {
            String url = UriComponentsBuilder.fromHttpUrl(placeSearchUrl)
                .queryParam("query", keyword)
                .queryParam("region", city)
                .queryParam("tag", "景点")
                .queryParam("output", "json")
                .queryParam("ak", ak)
                .queryParam("page_size", pageSize)
                .build()
                .toUriString();

            String response = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(response);

            if (root.has("status") && root.get("status").asInt() == 0) {
                Map<String, Object> result = new LinkedHashMap<>();
                result.put("total", root.get("total").asInt());
                
                java.util.List<Map<String, Object>> attractions = new java.util.ArrayList<>();
                JsonNode results = root.get("results");
                if (results.isArray()) {
                    for (JsonNode node : results) {
                        Map<String, Object> attraction = new LinkedHashMap<>();
                        attraction.put("name", node.get("name").asText());
                        attraction.put("address", node.get("address").asText());
                        attraction.put("city", node.has("city") ? node.get("city").asText() : "");
                        attraction.put("area", node.has("area") ? node.get("area").asText() : "");
                        attraction.put("type", node.get("type").asText());
                        
                        if (node.has("location")) {
                            JsonNode loc = node.get("location");
                            Map<String, Double> location = new HashMap<>();
                            location.put("lat", loc.get("lat").asDouble());
                            location.put("lng", loc.get("lng").asDouble());
                            attraction.put("location", location);
                        }
                        
                        if (node.has("detail_info")) {
                            JsonNode detail = node.get("detail_info");
                            if (detail.has("score")) {
                                attraction.put("score", detail.get("score").asDouble());
                            }
                            if (detail.has("cost")) {
                                attraction.put("cost", detail.get("cost").asText());
                            }
                        }
                        
                        attractions.add(attraction);
                    }
                }
                
                result.put("attractions", attractions);
                return result;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 搜索酒店
     */
    public Map<String, Object> searchHotels(String city, String keyword, int pageSize) {
        try {
            String url = UriComponentsBuilder.fromHttpUrl(placeSearchUrl)
                .queryParam("query", keyword)
                .queryParam("region", city)
                .queryParam("tag", "酒店")
                .queryParam("output", "json")
                .queryParam("ak", ak)
                .queryParam("page_size", pageSize)
                .build()
                .toUriString();

            String response = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(response);

            if (root.has("status") && root.get("status").asInt() == 0) {
                Map<String, Object> result = new LinkedHashMap<>();
                result.put("total", root.get("total").asInt());
                
                java.util.List<Map<String, Object>> hotels = new java.util.ArrayList<>();
                JsonNode results = root.get("results");
                if (results.isArray()) {
                    for (JsonNode node : results) {
                        Map<String, Object> hotel = new LinkedHashMap<>();
                        hotel.put("name", node.get("name").asText());
                        hotel.put("address", node.get("address").asText());
                        hotel.put("city", node.has("city") ? node.get("city").asText() : "");
                        
                        if (node.has("detail_info")) {
                            JsonNode detail = node.get("detail_info");
                            if (detail.has("score")) {
                                hotel.put("score", detail.get("score").asDouble());
                            }
                            if (detail.has("cost")) {
                                hotel.put("cost", detail.get("cost").asText());
                            }
                            if (detail.has("level")) {
                                hotel.put("level", detail.get("level").asText());
                            }
                        }
                        
                        hotels.add(hotel);
                    }
                }
                
                result.put("hotels", hotels);
                return result;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 搜索美食
     */
    public Map<String, Object> searchRestaurants(String city, String keyword, int pageSize) {
        try {
            String url = UriComponentsBuilder.fromHttpUrl(placeSearchUrl)
                .queryParam("query", keyword)
                .queryParam("region", city)
                .queryParam("tag", "美食")
                .queryParam("output", "json")
                .queryParam("ak", ak)
                .queryParam("page_size", pageSize)
                .build()
                .toUriString();

            String response = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(response);

            if (root.has("status") && root.get("status").asInt() == 0) {
                Map<String, Object> result = new LinkedHashMap<>();
                result.put("total", root.get("total").asInt());
                
                java.util.List<Map<String, Object>> restaurants = new java.util.ArrayList<>();
                JsonNode results = root.get("results");
                if (results.isArray()) {
                    for (JsonNode node : results) {
                        Map<String, Object> restaurant = new LinkedHashMap<>();
                        restaurant.put("name", node.get("name").asText());
                        restaurant.put("address", node.get("address").asText());
                        restaurant.put("city", node.has("city") ? node.get("city").asText() : "");
                        restaurant.put("type", node.get("type").asText());
                        
                        if (node.has("detail_info")) {
                            JsonNode detail = node.get("detail_info");
                            if (detail.has("score")) {
                                restaurant.put("score", detail.get("score").asDouble());
                            }
                            if (detail.has("cost")) {
                                restaurant.put("cost", detail.get("cost").asText());
                            }
                        }
                        
                        restaurants.add(restaurant);
                    }
                }
                
                result.put("restaurants", restaurants);
                return result;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}