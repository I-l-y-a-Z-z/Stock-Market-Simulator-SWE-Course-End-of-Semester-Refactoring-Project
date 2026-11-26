package com.stockmarketsimulator.application;

import com.stockmarketsimulator.domain.AssetId;
import com.stockmarketsimulator.domain.Money;

/** Authoritative credited amount, shared by account settlement and presentation. */
public record DividendPayment(AssetId id, String name, Money amount, long tick) {}
