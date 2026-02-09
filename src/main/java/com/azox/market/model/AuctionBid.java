package com.azox.market.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class AuctionBid {
    private UUID bidderId;
    private String bidderName;
    private CurrencyUnit currencyUnit;
    private int amount;
    private long ironValue;
}
