package com.azox.market.service;

import com.azox.market.model.CurrencyUnit;
import com.azox.market.model.MarketListing;
import com.azox.market.util.CurrencyUtil;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

@Getter
public class MarketService {

    private final List<MarketListing> listingEntries;

    public MarketService() {
        this.listingEntries = new CopyOnWriteArrayList<>();
    }

    public MarketListing createListing(final Player sellerPlayer,
                                       final ItemStack listedItem,
                                       final CurrencyUnit currencyUnit,
                                       final int currencyAmount) {
        if (sellerPlayer == null || listedItem == null || currencyUnit == null || currencyAmount <= 0) {
            return null;
        }
        final MarketListing marketListing = new MarketListing(
                UUID.randomUUID(),
                sellerPlayer.getUniqueId(),
                sellerPlayer.getName(),
                listedItem.clone(),
                currencyUnit,
                currencyAmount
        );
        this.listingEntries.add(marketListing);
        return marketListing;
    }

    public Optional<MarketListing> getListing(final UUID listingId) {
        if (listingId == null) {
            return Optional.empty();
        }
        return this.listingEntries.stream().filter(listingEntry -> listingId.equals(listingEntry.getListingId())).findFirst();
    }

    public List<MarketListing> getSortedListings() {
        final List<MarketListing> result = new ArrayList<>(this.listingEntries);
        result.sort(Comparator.comparing(MarketListing::getSellerName));
        return result;
    }

    public boolean buyListing(final Player buyerPlayer, final UUID listingId) {
        final Optional<MarketListing> marketListingOptional = this.getListing(listingId);
        if (buyerPlayer == null || marketListingOptional.isEmpty()) {
            return false;
        }
        final MarketListing marketListing = marketListingOptional.get();
        if (!CurrencyUtil.hasEnoughCurrency(buyerPlayer, marketListing.getCurrencyUnit(), marketListing.getCurrencyAmount())) {
            return false;
        }
        CurrencyUtil.removeCurrency(buyerPlayer, marketListing.getCurrencyUnit(), marketListing.getCurrencyAmount());
        buyerPlayer.getInventory().addItem(marketListing.getListedItem().clone());
        this.listingEntries.remove(marketListing);
        return true;
    }
}
