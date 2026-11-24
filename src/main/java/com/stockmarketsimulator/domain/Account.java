package com.stockmarketsimulator.domain;

import java.util.List;
import java.util.Objects;

/** Aggregate owns cash and portfolio; application operations synchronize on it. */
public final class Account {
    private final String name;
    private Money balance;
    private final Portfolio portfolio=new Portfolio();
    public Account(String name, Money balance) {
        if(name==null || name.isBlank()) throw new IllegalArgumentException("Username is required");
        this.name=name.trim(); this.balance=Objects.requireNonNull(balance);
    }
    public String name() { return name; }
    public Money balance() { return balance; }
    public List<Holding> holdings() { return portfolio.holdings(); }
    public void credit(Money amount) { balance=balance.plus(amount); }
}
