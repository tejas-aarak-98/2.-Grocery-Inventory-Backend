package com.grocery.inventory.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;
import java.util.stream.Collectors;

public enum Unit {
    KG("kg"),
    G("g"),
    L("L"),
    ML("ml"),
    PCS("pcs"),
    PKT("pkt");

    private final String label;

    Unit(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static Unit fromLabel(String value) {
        if (value == null) {
            return null;
        }
        String v = value.trim();
        for (Unit u : values()) {
            if (u.label.equalsIgnoreCase(v) || u.name().equalsIgnoreCase(v)) {
                return u;
            }
        }
        throw new IllegalArgumentException("Invalid unit '" + value + "'. Allowed: " +
                Arrays.stream(values()).map(Unit::getLabel).collect(Collectors.joining(", ")));
    }
}
