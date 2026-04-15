package com.example.demo;

import java.util.List;

public class GameResponseDto {
    private String id;
    private String title;
    private String genre;
    private List<String> tags;
    private String coverImageUrl;
    private double rating;
    private int popularity;
    private String priceLabel;
    private String shortDescription;
    private String purchaseUrl;

    private GameResponseDto() {}

    public static GameResponseDto from(Game game) {
        GameResponseDto dto = new GameResponseDto();
        dto.id = game.getId();
        dto.title = game.getTitle();
        dto.genre = game.getGenre();
        dto.tags = game.getTags();
        dto.coverImageUrl = game.getCoverImageUrl();
        dto.rating = game.getRating();
        dto.popularity = game.getPopularity();
        dto.priceLabel = game.getPriceLabel();
        dto.shortDescription = game.getShortDescription();
        dto.purchaseUrl = game.getPurchaseUrl();
        return dto;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getGenre() { return genre; }
    public List<String> getTags() { return tags; }
    public String getCoverImageUrl() { return coverImageUrl; }
    public double getRating() { return rating; }
    public int getPopularity() { return popularity; }
    public String getPriceLabel() { return priceLabel; }
    public String getShortDescription() { return shortDescription; }
    public String getPurchaseUrl() { return purchaseUrl; }
}
