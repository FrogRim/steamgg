package com.example.demo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Service
public class SteamService {

    private static final Logger log = LoggerFactory.getLogger(SteamService.class);

    private final GameRepository gameRepository;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public SteamService(GameRepository gameRepository, RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.gameRepository = gameRepository;
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    public void fetchAndSaveGame(String appId) {
        String url = "https://store.steampowered.com/api/appdetails?appids=" + appId + "&l=korean";

        try {
            String jsonString = restTemplate.getForObject(url, String.class);

            JsonNode response = objectMapper.readTree(jsonString);
            if (response == null || !response.has(appId)) {
                log.warn("Steam API 응답 없음 또는 잘못된 ID: {}", appId);
                return;
            }

            JsonNode root = response.get(appId);
            if (!root.get("success").asBoolean()) {
                log.warn("Steam API 조회 실패 (success=false), ID: {}", appId);
                return;
            }

            JsonNode data = root.get("data");
            if (data == null || !data.get("type").asText().equals("game")) {
                log.warn("게임 타입이 아닌 항목 스킵, ID: {}", appId);
                return;
            }

            String title = data.get("name").asText();
            String genre = data.get("genres").get(0).get("description").asText();
            String coverUrl = data.get("header_image").asText();
            String shortDesc = data.get("short_description").asText().replaceAll("<[^>]*>", "");
            String fullDesc = data.get("detailed_description").asText().replaceAll("<[^>]*>", "");
            String price = data.has("price_overview")
                    ? data.get("price_overview").get("final_formatted").asText()
                    : "Free";

            // Steam 메타크리틱 점수를 rating으로 변환 (없으면 기본값 0.0)
            double rating = 0.0;
            if (data.has("metacritic") && data.get("metacritic").has("score")) {
                rating = data.get("metacritic").get("score").asDouble() / 20.0; // 100점 → 5점 척도
            }

            // Steam recommendations(추천 수)를 popularity로 활용
            int popularity = 0;
            if (data.has("recommendations") && data.get("recommendations").has("total")) {
                long totalRecommendations = data.get("recommendations").get("total").asLong();
                // 추천 수를 0~100 척도로 정규화 (10만 기준)
                popularity = (int) Math.min(100, totalRecommendations / 1000);
            }

            List<String> tags = new ArrayList<>();
            if (data.has("categories")) {
                data.get("categories").forEach(cat -> tags.add(cat.get("description").asText()));
            }

            Game game = new Game(
                    appId, title, genre, tags, coverUrl,
                    rating, popularity, price, shortDesc, fullDesc,
                    "https://store.steampowered.com/app/" + appId
            );

            gameRepository.save(game);
            log.info("Steam 수집 완료: {} (ID: {})", title, appId);

        } catch (Exception e) {
            log.error("게임 수집 실패 (ID: {}): {}", appId, e.getMessage(), e);
        }
    }
}
