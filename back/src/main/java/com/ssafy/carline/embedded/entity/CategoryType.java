package com.ssafy.carline.embedded.entity;

public enum CategoryType {
    CONTINUOUS("continuous", "연속(실선)"),
    DASHED("dashed", "점선"),
    ZEBRA("zebra", "횡단보도"),
    TEXT("text", "노면 문자");

    private final String code;
    private final String display;

    CategoryType(String code, String display) {
        this.code = code;
        this.display = display;
    }

    public String getCode() {
        return code;
    }

    public String getDisplay() {
        return display;
    }
}
