package com.stockmarketsimulator.domain;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Internal account aggregate; callers receive immutable holdings. */
final class Portfolio {
    private final Map<AssetId,Holding> holdings=new LinkedHashMap<>();
    List<Holding> holdings() { return List.copyOf(holdings.values()); }
}
