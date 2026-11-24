package com.stockmarketsimulator.application.port;

import com.stockmarketsimulator.domain.*;
import java.util.List;

public interface MarketCatalog {
    List<Asset> assets();
    Asset asset(AssetId id);
}
