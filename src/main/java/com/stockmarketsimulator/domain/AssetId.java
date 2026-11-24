package com.stockmarketsimulator.domain;

public record AssetId(String value) {
    public AssetId {
        if(value==null || !value.matches("[A-Z0-9][A-Z0-9._:-]*"))
            throw new IllegalArgumentException("Invalid asset id");
    }
    public String toString() { return value; }
}
