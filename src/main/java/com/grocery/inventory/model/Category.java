package com.grocery.inventory.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;
import java.util.stream.Collectors;

public enum Category {
    DAL("Dal"),
    OIL("Oil"),
    SPICES("Spices"),
    DAIRY("Dairy"),
    VEGETABLES("Vegetables"),
    OTHERS("Others");

    private final String label;

    Category(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static Category fromLabel(String value) {
        if (value == null) {
            return null;
        }
        String v = value.trim();
        for (Category c : values()) {
            if (c.label.equalsIgnoreCase(v) || c.name().equalsIgnoreCase(v)) {
                return c;
            }
        }
        throw new IllegalArgumentException("Invalid category '" + value + "'. Allowed: " +
                Arrays.stream(values()).map(Category::getLabel).collect(Collectors.joining(", ")));
    }
}
