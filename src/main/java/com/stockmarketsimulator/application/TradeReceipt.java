package com.stockmarketsimulator.application;

import com.stockmarketsimulator.domain.AssetId;
import com.stockmarketsimulator.domain.Money;

public record TradeReceipt(AssetId id, int quantity, Money value) {}
