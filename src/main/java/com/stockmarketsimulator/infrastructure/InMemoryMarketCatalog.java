package com.stockmarketsimulator.infrastructure;

import com.stockmarketsimulator.application.port.MarketCatalog;
import com.stockmarketsimulator.domain.*;
import java.util.*;

public final class InMemoryMarketCatalog implements MarketCatalog {
    private final Map<AssetId,Asset> byId;
    private final List<Asset> assets;
    public InMemoryMarketCatalog(List<Asset> assets) {
        if(assets.isEmpty()) throw new IllegalArgumentException("Market cannot be empty");
        Map<AssetId,Asset> index=new LinkedHashMap<>();
        for(Asset asset:assets) if(index.putIfAbsent(asset.id(),asset)!=null)
            throw new IllegalArgumentException("Duplicate asset id: "+asset.id());
        this.byId=Map.copyOf(index); this.assets=List.copyOf(assets);
    }
    public List<Asset> assets() { return assets; }
    public Asset asset(AssetId id) {
        Asset asset=byId.get(id);
        if(asset==null) throw new IllegalArgumentException("Unknown asset: "+id);
        return asset;
    }
}
