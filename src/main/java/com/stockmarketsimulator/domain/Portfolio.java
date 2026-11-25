package com.stockmarketsimulator.domain;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Internal account aggregate; callers receive immutable holdings. */
final class Portfolio {
    private final Map<AssetId,Holding> holdings=new LinkedHashMap<>();
    List<Holding> holdings() { return List.copyOf(holdings.values()); }
    Holding holding(AssetId id) {
        Holding holding=holdings.get(id);
        if(holding==null) throw new IllegalArgumentException("No holding for "+id);
        return holding;
    }
    void remove(AssetId id) { holdings.remove(id); }
    Holding purchase(AssetId id, int quantity, Money cost) {
        Holding previous=holdings.get(id);
        int total=quantity;
        Money totalCost=cost;
        if(previous!=null) {
            try { total=Math.addExact(previous.quantity(),quantity); }
            catch(ArithmeticException e) { throw new IllegalArgumentException("Quantity exceeds the supported limit",e); }
            totalCost=previous.totalCost().plus(cost);
        }
        Holding next=new Holding(id,total,totalCost);
        holdings.put(id,next);
        return next;
    }
}
