package com.example.demo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@CrossOrigin(origins = "${cors.allowed-origins}")
public class HelloController {

    private final GameRepository gameRepository;
    private final SteamService steamService;

    // 테스트용 스팀 인기 게임 ID 리스트 (팰월드, 헬다이버즈2, 하이파이 러시, 더 파이널스, 철권, 그레이브 키퍼)
    private static final String[] TARGET_APP_IDS = {"1623730", "553850", "1817230", "1966720", "1778820", "599140"};

    public HelloController(GameRepository gameRepository, SteamService steamService) {
        this.gameRepository = gameRepository;
        this.steamService = steamService;
    }

    @PostMapping("/api/admin/sync")
    public String syncSteam() {
        for (String appId : TARGET_APP_IDS) {
            steamService.fetchAndSaveGame(appId);
        }
        return "스팀 데이터 동기화 요청 완료!";
    }

    @GetMapping("/api/games")
    public List<GameResponseDto> getGames() {
        return gameRepository.findAll().stream()
                .map(GameResponseDto::from)
                .collect(Collectors.toList());
    }
}
