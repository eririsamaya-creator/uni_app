package com.waimai.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 服务端调用高德逆地理，供小程序走自有域名（避免未配置 restapi.amap.com 合法域名导致失败）。
 */
@Service
public class AmapGeoService {

    @Value("${waimai.amap.web-key:}")
    private String webKey;

    @Autowired
    private ObjectMapper objectMapper;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .build();

    public Map<String, Object> regeo(double longitude, double latitude, String extensions, int radius) throws Exception {
        if (webKey == null || webKey.isBlank()) {
            throw new RuntimeException("未配置 waimai.amap.web-key，无法解析位置");
        }
        String ext = extensions != null && !extensions.isBlank() ? extensions : "base";
        String loc = longitude + "," + latitude;
        StringBuilder url = new StringBuilder("https://restapi.amap.com/v3/geocode/regeo?key=")
                .append(URLEncoder.encode(webKey, StandardCharsets.UTF_8))
                .append("&location=").append(URLEncoder.encode(loc, StandardCharsets.UTF_8))
                .append("&extensions=").append(URLEncoder.encode(ext, StandardCharsets.UTF_8));
        if ("all".equalsIgnoreCase(ext)) {
            url.append("&radius=").append(Math.max(100, Math.min(radius, 3000)))
                    .append("&homeorcorp=0");
        }
        HttpRequest req = HttpRequest.newBuilder(URI.create(url.toString()))
                .timeout(Duration.ofSeconds(12))
                .GET()
                .build();
        HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (resp.statusCode() != 200) {
            throw new RuntimeException("高德 HTTP " + resp.statusCode());
        }
        JsonNode root = objectMapper.readTree(resp.body());
        if (!"1".equals(root.path("status").asText())) {
            String info = root.path("info").asText("逆地理失败");
            String infoCode = root.path("infocode").asText("");
            if ("USERKEY_PLAT_NOMATCH".equalsIgnoreCase(info) || "10009".equals(infoCode)) {
                throw new RuntimeException("高德 Key 与服务平台不匹配（需 Web 服务 Key）");
            }
            if ("INVALID_USER_KEY".equalsIgnoreCase(info) || "10001".equals(infoCode)) {
                throw new RuntimeException("高德 Key 无效或未开通 Web 服务");
            }
            throw new RuntimeException(info);
        }
        JsonNode rg = root.path("regeocode");
        if (rg.isMissingNode() || rg.isNull()) {
            throw new RuntimeException("高德无 regeocode 数据");
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("formattedAddress", rg.path("formatted_address").asText(""));
        Map<String, Object> comp = objectMapper.convertValue(rg.path("addressComponent"), new TypeReference<>() {});
        out.put("component", comp != null ? comp : Map.of());
        List<Map<String, Object>> pois = new ArrayList<>();
        JsonNode poisNode = rg.path("pois");
        if (poisNode.isArray()) {
            for (JsonNode p : poisNode) {
                Map<String, Object> row = objectMapper.convertValue(p, new TypeReference<>() {});
                if (row != null) {
                    pois.add(row);
                }
            }
        }
        out.put("pois", pois);
        return out;
    }
}
