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
    public Holding buy(Quote quote, int quantity) {
        if(quantity<=0) throw new IllegalArgumentException("Quantity must be positive");
        Money cost=quote.cost(quantity);
        if(cost.compareTo(Money.ZERO)==0) throw new IllegalArgumentException("Trade value must be at least 0.01");
        if(balance.compareTo(cost)<0) throw new IllegalArgumentException("Insufficient funds");
        Money remaining=balance.minus(cost);
        Holding holding=portfolio.purchase(quote.id(),quantity,cost);
        balance=remaining;
        return holding;
    }
    public Holding sell(Quote quote) {
        Holding holding=portfolio.holding(quote.id());
        Money credited=balance.plus(quote.proceeds(holding.quantity()));
        portfolio.remove(quote.id());
        balance=credited;
        return holding;
    }
}
