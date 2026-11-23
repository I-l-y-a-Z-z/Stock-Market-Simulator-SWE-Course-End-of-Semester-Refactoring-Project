package com.stockmarketsimulator.domain;

public enum AssetCategory {
    STOCK("Company stocks", 2), COMMODITY("Commodities", 2),
    CURRENCY("Currency pairs", 4), ETF("ETF index funds", 2),
    DIVIDEND_STOCK("Dividend stocks", 2), CRYPTO("Cryptocurrency", 2);

    private final String label;
    private final int quoteScale;
    AssetCategory(String label, int quoteScale) {
        this.label = label;
        this.quoteScale = quoteScale;
    }
    public String label() { return label; }
    public int quoteScale() { return quoteScale; }
}
