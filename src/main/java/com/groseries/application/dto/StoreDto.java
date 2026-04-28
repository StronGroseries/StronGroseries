package com.groseries.application.dto;

public class StoreDto {
    private Long id;
    private String name;
    private String color;

    public StoreDto() {}

    public StoreDto(Long id, String name, String color) {
        this.id = id;
        this.name = name;
        this.color = color;
    }

    public Long id() { return id; }
    public String name() { return name; }
    public String color() { return color; }
}