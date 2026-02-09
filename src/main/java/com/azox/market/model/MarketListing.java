package com.azox.market.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
public class MarketListing {
    private UUID listingId;
    private UUID sellerId;
    private String sellerName;
    private ItemStack listedItem;
    private CurrencyUnit currencyUnit;
    private int currencyAmount;
}
