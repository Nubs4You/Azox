package com.azox.market.command;

import com.azox.market.model.AuctionEntry;
import com.azox.market.model.CurrencyUnit;
import com.azox.market.model.MarketListing;
import com.azox.market.service.AuctionService;
import com.azox.market.service.MarketService;
import com.azox.market.util.CurrencyUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.time.Duration;
import java.time.Instant;
import java.util.*;

@RequiredArgsConstructor
public class MarketCommand implements CommandExecutor, TabCompleter {

    private final MarketService marketService;
    private final AuctionService auctionService;

    @Override
    public boolean onCommand(final CommandSender sender, final Command command, final String label, final String[] arguments) {
        if (!(sender instanceof final Player player)) {
            sender.sendMessage("Players only.");
            return true;
        }
        if (arguments.length == 0) {
            player.sendMessage("§eUsage: /market <sell|buy|list|auction|bid>");
            return true;
        }
        final String subCommand = arguments[0].toLowerCase(Locale.ROOT);
        switch (subCommand) {
            case "sell" -> this.handleSell(player, arguments);
            case "buy" -> this.handleBuy(player, arguments);
            case "list" -> this.handleList(player);
            case "auction" -> this.handleAuction(player);
            case "bid" -> this.handleBid(player, arguments);
            default -> player.sendMessage("§cUnknown command. " + CurrencyUtil.describeCurrencyTable());
        }
        return true;
    }

    private void handleSell(final Player player, final String[] arguments) {
        if (arguments.length < 3) {
            player.sendMessage("§eUsage: /market sell <currency> <amount>");
            return;
        }
        final ItemStack heldItem = player.getInventory().getItemInMainHand();
        if (heldItem == null || heldItem.getType().isAir()) {
            player.sendMessage("§cHold the item you want to list in your main hand.");
            return;
        }
        final CurrencyUnit currencyUnit = parseCurrency(arguments[1]);
        final Integer amount = parsePositiveInteger(arguments[2]);
        if (currencyUnit == null || amount == null) {
            player.sendMessage("§cInvalid currency or amount. " + CurrencyUtil.describeCurrencyTable());
            return;
        }
        final ItemStack listedItem = heldItem.clone();
        player.getInventory().setItemInMainHand(null);
        final MarketListing marketListing = this.marketService.createListing(player, listedItem, currencyUnit, amount);
        if (marketListing == null) {
            player.sendMessage("§cFailed to create listing.");
            player.getInventory().setItemInMainHand(listedItem);
            return;
        }
        player.sendMessage("§aCreated listing: " + marketListing.getListingId());
    }

    private void handleBuy(final Player player, final String[] arguments) {
        if (arguments.length < 2) {
            player.sendMessage("§eUsage: /market buy <listingId>");
            return;
        }
        final UUID listingId = parseUuid(arguments[1]);
        if (listingId == null) {
            player.sendMessage("§cInvalid listing id.");
            return;
        }
        final boolean success = this.marketService.buyListing(player, listingId);
        if (!success) {
            player.sendMessage("§cPurchase failed. Check listing and balance.");
            return;
        }
        player.sendMessage("§aPurchase completed.");
    }

    private void handleList(final Player player) {
        player.sendMessage("§6--- Market Listings ---");
        for (final MarketListing marketListing : this.marketService.getSortedListings()) {
            player.sendMessage("§e" + marketListing.getListingId() + " §7" + marketListing.getSellerName() + " §f"
                    + marketListing.getListedItem().getType() + " x" + marketListing.getListedItem().getAmount()
                    + " §aPrice: " + marketListing.getCurrencyAmount() + " " + marketListing.getCurrencyUnit().name());
        }
        player.sendMessage("§6--- Auctions ---");
        for (final AuctionEntry auctionEntry : this.auctionService.getOpenAuctions()) {
            final long secondsRemaining = Math.max(0L, Duration.between(Instant.now(), auctionEntry.getExpiresAt()).toSeconds());
            player.sendMessage("§e" + auctionEntry.getAuctionId() + " §7" + auctionEntry.getCreatorName() + " §f"
                    + auctionEntry.getItemStack().getType() + " x" + auctionEntry.getItemStack().getAmount()
                    + " §bends in " + secondsRemaining + "s");
        }
    }

    private void handleAuction(final Player player) {
        if (!player.hasPermission("azox.auction")) {
            player.sendMessage("§cMissing permission azox.auction");
            return;
        }
        final ItemStack heldItem = player.getInventory().getItemInMainHand();
        if (heldItem == null || heldItem.getType().isAir()) {
            player.sendMessage("§cHold an item in your main hand.");
            return;
        }
        final ItemStack auctionItem = heldItem.clone();
        player.getInventory().setItemInMainHand(null);
        final AuctionEntry auctionEntry = this.auctionService.createAuction(player, auctionItem);
        if (auctionEntry == null) {
            player.sendMessage("§cUnable to create auction.");
            player.getInventory().setItemInMainHand(auctionItem);
            return;
        }
        player.sendMessage("§aAuction created for 24 hours: " + auctionEntry.getAuctionId());
    }

    private void handleBid(final Player player, final String[] arguments) {
        if (arguments.length < 4) {
            player.sendMessage("§eUsage: /market bid <auctionId> <currency> <amount>");
            return;
        }
        final UUID auctionId = parseUuid(arguments[1]);
        final CurrencyUnit currencyUnit = parseCurrency(arguments[2]);
        final Integer amount = parsePositiveInteger(arguments[3]);
        if (auctionId == null || currencyUnit == null || amount == null) {
            player.sendMessage("§cInvalid input for bid command.");
            return;
        }
        final boolean success = this.auctionService.placeBid(player, auctionId, currencyUnit, amount);
        if (!success) {
            player.sendMessage("§cBid failed. Make sure your bid is higher and currency is available.");
            return;
        }
        player.sendMessage("§aBid placed.");
    }

    private CurrencyUnit parseCurrency(final String value) {
        try {
            return CurrencyUnit.valueOf(value.toUpperCase(Locale.ROOT));
        } catch (final IllegalArgumentException exception) {
            return null;
        }
    }

    private Integer parsePositiveInteger(final String value) {
        try {
            final int parsed = Integer.parseInt(value);
            if (parsed <= 0) {
                return null;
            }
            return parsed;
        } catch (final NumberFormatException exception) {
            return null;
        }
    }

    private UUID parseUuid(final String value) {
        try {
            return UUID.fromString(value);
        } catch (final IllegalArgumentException exception) {
            return null;
        }
    }

    @Override
    public List<String> onTabComplete(final CommandSender sender, final Command command, final String label, final String[] arguments) {
        if (arguments.length == 1) {
            return Arrays.asList("sell", "buy", "list", "auction", "bid");
        }
        if (arguments.length >= 2 && (arguments[0].equalsIgnoreCase("sell") || arguments[0].equalsIgnoreCase("bid"))) {
            final List<String> values = new ArrayList<>();
            for (final CurrencyUnit currencyUnit : CurrencyUnit.values()) {
                values.add(currencyUnit.name().toLowerCase(Locale.ROOT));
            }
            return values;
        }
        return Collections.emptyList();
    }
}
