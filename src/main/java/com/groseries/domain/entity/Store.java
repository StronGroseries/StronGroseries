package com.groseries.domain.entity;

import java.util.Objects;

public class Store extends BaseEntity {
    private String name;
    private String color;

    public Store() {}

    public Store(Long id, String name, String color) {
        super(id);
        this.name = name;
        this.color = color;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; markUpdated(); }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; markUpdated(); }
}