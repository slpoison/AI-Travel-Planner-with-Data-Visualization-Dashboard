package com.ai.tourism.service;

import com.ai.tourism.entity.TravelHistory;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;

@Service
public class ExportService {

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    public String exportAsText(TravelHistory history) {
        StringBuilder sb = new StringBuilder();

        sb.append("═══════════════════════════════════════════\n");
        sb.append("           AI智能旅游规划 - 行程单\n");
        sb.append("═══════════════════════════════════════════\n\n");

        sb.append("【行程信息】\n");
        sb.append("目的地：").append(history.getDestination()).append("\n");
        sb.append("行程天数：").append(history.getDays()).append("天\n");
        if (history.getBudget() != null) {
            sb.append("预算：¥").append(history.getBudget()).append("\n");
        }
        sb.append("创建时间：").append(dateFormat.format(history.getCreatedAt())).append("\n");
        sb.append("\n");

        sb.append("【行程详情】\n");
        sb.append("───────────────────────────────────────\n");

        try {
            ObjectMapper mapper = new ObjectMapper();
            if (history.getItinerary() != null && !history.getItinerary().isEmpty()) {
                if (history.getItinerary().startsWith("{")) {
                    Map<String, Object> itineraryMap = mapper.readValue(history.getItinerary(), Map.class);
                    for (Map.Entry<String, Object> entry : itineraryMap.entrySet()) {
                        sb.append("\n").append(entry.getKey()).append(":\n");
                        sb.append(entry.getValue()).append("\n");
                    }
                } else {
                    sb.append(history.getItinerary());
                }
            }
        } catch (Exception e) {
            sb.append(history.getItinerary());
        }

        sb.append("\n───────────────────────────────────────\n");
        sb.append("\n祝您旅途愉快！\n");
        sb.append("\n本行程由AI智能旅游规划平台生成\n");

        return sb.toString();
    }

    public byte[] exportAsHtml(TravelHistory history) {
        StringBuilder sb = new StringBuilder();

        sb.append("<!DOCTYPE html>\n");
        sb.append("<html>\n<head>\n");
        sb.append("<meta charset=\"UTF-8\">\n");
        sb.append("<title>行程单 - ").append(history.getDestination()).append("</title>\n");
        sb.append("<style>\n");
        sb.append("body { font-family: 'Microsoft YaHei', Arial, sans-serif; max-width: 800px; margin: 0 auto; padding: 20px; }\n");
        sb.append("h1 { color: #409EFF; text-align: center; border-bottom: 2px solid #409EFF; padding-bottom: 10px; }\n");
        sb.append(".info { background: #f5f7fa; padding: 15px; border-radius: 8px; margin: 20px 0; }\n");
        sb.append(".info-item { margin: 8px 0; }\n");
        sb.append(".label { font-weight: bold; color: #606266; }\n");
        sb.append(".content { color: #303133; }\n");
        sb.append(".itinerary { margin: 20px 0; }\n");
        sb.append(".day { background: #ecf5ff; padding: 15px; margin: 15px 0; border-radius: 8px; border-left: 4px solid #409EFF; }\n");
        sb.append(".day-title { font-size: 18px; font-weight: bold; color: #409EFF; margin-bottom: 10px; }\n");
        sb.append(".footer { text-align: center; margin-top: 30px; padding-top: 20px; border-top: 1px solid #dcdfe6; color: #909399; }\n");
        sb.append("</style>\n");
        sb.append("</head>\n<body>\n");

        sb.append("<h1>🧳 AI智能旅游规划 - 行程单</h1>\n");

        sb.append("<div class=\"info\">\n");
        sb.append("<div class=\"info-item\"><span class=\"label\">目的地：</span><span class=\"content\">").append(history.getDestination()).append("</span></div>\n");
        sb.append("<div class=\"info-item\"><span class=\"label\">行程天数：</span><span class=\"content\">").append(history.getDays()).append("天</span></div>\n");
        if (history.getBudget() != null) {
            sb.append("<div class=\"info-item\"><span class=\"label\">预算：</span><span class=\"content\">¥").append(history.getBudget()).append("</span></div>\n");
        }
        sb.append("<div class=\"info-item\"><span class=\"label\">创建时间：</span><span class=\"content\">").append(dateFormat.format(history.getCreatedAt())).append("</span></div>\n");
        sb.append("</div>\n");

        sb.append("<div class=\"itinerary\">\n");
        sb.append("<h2>📅 行程详情</h2>\n");

        try {
            ObjectMapper mapper = new ObjectMapper();
            if (history.getItinerary() != null && !history.getItinerary().isEmpty()) {
                if (history.getItinerary().startsWith("{")) {
                    Map<String, Object> itineraryMap = mapper.readValue(history.getItinerary(), Map.class);
                    for (Map.Entry<String, Object> entry : itineraryMap.entrySet()) {
                        sb.append("<div class=\"day\">\n");
                        sb.append("<div class=\"day-title\">").append(entry.getKey()).append("</div>\n");
                        sb.append("<div>").append(entry.getValue()).append("</div>\n");
                        sb.append("</div>\n");
                    }
                } else {
                    sb.append("<div class=\"day\">\n");
                    sb.append(history.getItinerary());
                    sb.append("</div>\n");
                }
            }
        } catch (Exception e) {
            sb.append("<div class=\"day\">\n");
            sb.append(history.getItinerary());
            sb.append("</div>\n");
        }

        sb.append("</div>\n");

        sb.append("<div class=\"footer\">\n");
        sb.append("<p>祝您旅途愉快！</p>\n");
        sb.append("<p>本行程由AI智能旅游规划平台生成</p>\n");
        sb.append("</div>\n");

        sb.append("</body>\n</html>");

        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    public Map<String, Object> exportAsJson(TravelHistory history) {
        Map<String, Object> result = new HashMap<>();
        result.put("destination", history.getDestination());
        result.put("days", history.getDays());
        result.put("budget", history.getBudget());
        result.put("preferences", history.getPreferences());
        result.put("createdAt", dateFormat.format(history.getCreatedAt()));

        try {
            ObjectMapper mapper = new ObjectMapper();
            if (history.getItinerary() != null && history.getItinerary().startsWith("{")) {
                result.put("itinerary", mapper.readValue(history.getItinerary(), Map.class));
            } else {
                result.put("itinerary", history.getItinerary());
            }
        } catch (Exception e) {
            result.put("itinerary", history.getItinerary());
        }

        return result;
    }
}