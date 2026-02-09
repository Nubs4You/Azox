package com.azox.market.service;

import com.azox.market.AzoxMarketPlugin;
import com.azox.market.model.AuctionBid;
import com.azox.market.model.AuctionEntry;
import com.azox.market.model.CurrencyUnit;
import com.azox.market.util.CurrencyUtil;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

@Getter
public class AuctionService {

    private final MarketService marketService;
    private final List<AuctionEntry> auctionEntries;
    private final BukkitTask cleanupTask;

    public AuctionService(final MarketService marketService) {
        this.marketService = marketService;
        this.auctionEntries = new CopyOnWriteArrayList<>();
        this.cleanupTask = Bukkit.getScheduler().runTaskTimer(AzoxMarketPlugin.getInstance(), this::closeExpiredAuctions, 20L, 20L * 30L);
    }

    public AuctionEntry createAuction(final Player creatorPlayer, final ItemStack itemStack) {
        if (creatorPlayer == null || itemStack == null) {
            return null;
        }
        final Instant createdAt = Instant.now();
        final AuctionEntry auctionEntry = new AuctionEntry(
                UUID.randomUUID(),
                creatorPlayer.getUniqueId(),
                creatorPlayer.getName(),
                itemStack.clone(),
                createdAt,
                createdAt.plus(Duration.ofHours(24)),
                null,
                false
        );
        this.auctionEntries.add(auctionEntry);
        return auctionEntry;
    }

    public List<AuctionEntry> getOpenAuctions() {
        final List<AuctionEntry> openAuctions = new ArrayList<>();
        for (final AuctionEntry auctionEntry : this.auctionEntries) {
            if (!auctionEntry.isClosed()) {
                openAuctions.add(auctionEntry);
            }
        }
        return openAuctions;
    }

    public Optional<AuctionEntry> findAuction(final UUID auctionId) {
        return this.auctionEntries.stream().filter(auctionEntry -> auctionEntry.getAuctionId().equals(auctionId)).findFirst();
    }

    public boolean placeBid(final Player bidderPlayer, final UUID auctionId, final CurrencyUnit currencyUnit, final int amount) {
        if (bidderPlayer == null || auctionId == null || currencyUnit == null || amount <= 0) {
            return false;
        }
        final Optional<AuctionEntry> auctionEntryOptional = this.findAuction(auctionId);
        if (auctionEntryOptional.isEmpty()) {
            return false;
        }
        final AuctionEntry auctionEntry = auctionEntryOptional.get();
        if (auctionEntry.isClosed() || Instant.now().isAfter(auctionEntry.getExpiresAt())) {
            return false;
        }
        if (!CurrencyUtil.hasEnoughCurrency(bidderPlayer, currencyUnit, amount)) {
            return false;
        }
        final long bidValue = CurrencyUtil.toIronValue(currencyUnit, amount);
        final AuctionBid highestBid = auctionEntry.getHighestBid();
        if (highestBid != null && bidValue <= highestBid.getIronValue()) {
            return false;
        }
        auctionEntry.setHighestBid(new AuctionBid(bidderPlayer.getUniqueId(), bidderPlayer.getName(), currencyUnit, amount, bidValue));
        return true;
    }

    public void closeExpiredAuctions() {
        for (final AuctionEntry auctionEntry : this.auctionEntries) {
            if (auctionEntry.isClosed()) {
                continue;
            }
            if (Instant.now().isBefore(auctionEntry.getExpiresAt())) {
                continue;
            }
            this.finalizeAuction(auctionEntry);
        }
    }

    private void finalizeAuction(final AuctionEntry auctionEntry) {
        auctionEntry.setClosed(true);
        final AuctionBid highestBid = auctionEntry.getHighestBid();
        if (highestBid == null) {
            return;
        }
        final Player bidderPlayer = Bukkit.getPlayer(highestBid.getBidderId());
        final Player sellerPlayer = Bukkit.getPlayer(auctionEntry.getCreatorId());
        if (bidderPlayer == null || sellerPlayer == null) {
            AzoxMarketPlugin.getInstance().getLogger().warning("Could not finalize auction " + auctionEntry.getAuctionId() + " because buyer or seller is offline.");
            return;
        }
        if (!CurrencyUtil.hasEnoughCurrency(bidderPlayer, highestBid.getCurrencyUnit(), highestBid.getAmount())) {
            bidderPlayer.sendMessage("§cYou no longer have enough currency for auction " + auctionEntry.getAuctionId());
            return;
        }
        CurrencyUtil.removeCurrency(bidderPlayer, highestBid.getCurrencyUnit(), highestBid.getAmount());
        sellerPlayer.getInventory().addItem(new ItemStack(highestBid.getCurrencyUnit().getMaterial(), highestBid.getAmount()));
        bidderPlayer.getInventory().addItem(auctionEntry.getItemStack().clone());
        bidderPlayer.sendMessage("§aYou won auction " + auctionEntry.getAuctionId());
        sellerPlayer.sendMessage("§aYour auction " + auctionEntry.getAuctionId() + " sold to " + bidderPlayer.getName());
    }

    public void shutdown() {
        this.cleanupTask.cancel();
    }
}
