package com.azox.market.service;

import com.azox.market.AzoxMarketPlugin;
import com.azox.market.model.TradeSession;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Getter
public class TradeService {

    public static final int[] FIRST_PLAYER_OFFER_SLOTS = new int[]{0, 1, 2, 9, 10, 11, 18, 19, 20};
    public static final int[] SECOND_PLAYER_OFFER_SLOTS = new int[]{6, 7, 8, 15, 16, 17, 24, 25, 26};
    public static final int FIRST_ACCEPT_SLOT = 45;
    public static final int SECOND_ACCEPT_SLOT = 53;
    public static final int FIRST_XP_SLOT = 47;
    public static final int SECOND_XP_SLOT = 51;

    private final Map<UUID, TradeSession> activeSessions;
    private final Map<UUID, UUID> pendingRequests;

    public TradeService() {
        this.activeSessions = new ConcurrentHashMap<>();
        this.pendingRequests = new ConcurrentHashMap<>();
    }

    public void sendTradeRequest(final Player requesterPlayer, final Player targetPlayer) {
        if (requesterPlayer == null || targetPlayer == null) {
            return;
        }
        if (this.activeSessions.containsKey(requesterPlayer.getUniqueId()) || this.activeSessions.containsKey(targetPlayer.getUniqueId())) {
            requesterPlayer.sendMessage("§cOne of the players is already in a trade.");
            return;
        }
        this.pendingRequests.put(targetPlayer.getUniqueId(), requesterPlayer.getUniqueId());
        requesterPlayer.sendMessage("§aTrade request sent to " + targetPlayer.getName());
        targetPlayer.sendMessage("§e" + requesterPlayer.getName() + " sent you a trade request. Use /trade " + requesterPlayer.getName() + " to accept.");
    }

    public void handleTradeCommand(final Player callerPlayer, final Player otherPlayer) {
        if (callerPlayer == null || otherPlayer == null) {
            return;
        }
        final UUID requesterId = this.pendingRequests.get(callerPlayer.getUniqueId());
        if (requesterId != null && requesterId.equals(otherPlayer.getUniqueId())) {
            this.pendingRequests.remove(callerPlayer.getUniqueId());
            this.startTrade(callerPlayer, otherPlayer);
            return;
        }
        this.sendTradeRequest(callerPlayer, otherPlayer);
    }

    public void startTrade(final Player firstPlayer, final Player secondPlayer) {
        final TradeSession tradeSession = new TradeSession(firstPlayer.getUniqueId(), secondPlayer.getUniqueId());
        this.prepareGui(tradeSession);
        this.activeSessions.put(firstPlayer.getUniqueId(), tradeSession);
        this.activeSessions.put(secondPlayer.getUniqueId(), tradeSession);
        firstPlayer.openInventory(tradeSession.getSharedInventory());
        secondPlayer.openInventory(tradeSession.getSharedInventory());
        firstPlayer.sendMessage("§aTrade started with " + secondPlayer.getName());
        secondPlayer.sendMessage("§aTrade started with " + firstPlayer.getName());
    }

    private void prepareGui(final TradeSession tradeSession) {
        for (int slotIndex = 0; slotIndex < tradeSession.getSharedInventory().getSize(); slotIndex++) {
            tradeSession.getSharedInventory().setItem(slotIndex, createPane());
        }
        for (final int slotIndex : FIRST_PLAYER_OFFER_SLOTS) {
            tradeSession.getSharedInventory().setItem(slotIndex, null);
        }
        for (final int slotIndex : SECOND_PLAYER_OFFER_SLOTS) {
            tradeSession.getSharedInventory().setItem(slotIndex, null);
        }
        tradeSession.getSharedInventory().setItem(FIRST_ACCEPT_SLOT, createButton(Material.GREEN_WOOL, "§aAccept Trade"));
        tradeSession.getSharedInventory().setItem(SECOND_ACCEPT_SLOT, createButton(Material.GREEN_WOOL, "§aAccept Trade"));
        tradeSession.getSharedInventory().setItem(FIRST_XP_SLOT, createButton(Material.EXPERIENCE_BOTTLE, "§bAdd 5 XP"));
        tradeSession.getSharedInventory().setItem(SECOND_XP_SLOT, createButton(Material.EXPERIENCE_BOTTLE, "§bAdd 5 XP"));
    }

    private ItemStack createPane() {
        return createButton(Material.GRAY_STAINED_GLASS_PANE, " ");
    }

    private ItemStack createButton(final Material material, final String name) {
        final ItemStack itemStack = new ItemStack(material);
        final ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.setDisplayName(name);
            itemStack.setItemMeta(itemMeta);
        }
        return itemStack;
    }

    public TradeSession getSession(final UUID playerId) {
        return this.activeSessions.get(playerId);
    }

    public void toggleAccept(final Player player, final TradeSession tradeSession) {
        if (player == null || tradeSession == null) {
            return;
        }
        if (tradeSession.isFirst(player.getUniqueId())) {
            tradeSession.setFirstAccepted(!tradeSession.isFirstAccepted());
        } else {
            tradeSession.setSecondAccepted(!tradeSession.isSecondAccepted());
        }
        this.updateAcceptButtons(tradeSession);
        if (tradeSession.isFirstAccepted() && tradeSession.isSecondAccepted()) {
            this.beginCountdown(tradeSession);
        } else {
            this.cancelCountdown(tradeSession);
        }
    }

    public void addExperienceOffer(final Player player, final TradeSession tradeSession) {
        if (player == null || tradeSession == null) {
            return;
        }
        if (tradeSession.isFirst(player.getUniqueId())) {
            tradeSession.setFirstExperience(Math.min(player.getTotalExperience(), tradeSession.getFirstExperience() + 5));
        } else {
            tradeSession.setSecondExperience(Math.min(player.getTotalExperience(), tradeSession.getSecondExperience() + 5));
        }
        this.resetAcceptance(tradeSession);
        player.sendMessage("§bUpdated XP offer.");
    }

    public void registerOfferItemChange(final TradeSession tradeSession) {
        this.resetAcceptance(tradeSession);
    }

    private void resetAcceptance(final TradeSession tradeSession) {
        tradeSession.setFirstAccepted(false);
        tradeSession.setSecondAccepted(false);
        this.updateAcceptButtons(tradeSession);
        this.cancelCountdown(tradeSession);
    }

    private void updateAcceptButtons(final TradeSession tradeSession) {
        tradeSession.getSharedInventory().setItem(FIRST_ACCEPT_SLOT, createButton(
                tradeSession.isFirstAccepted() ? Material.LIME_WOOL : Material.GREEN_WOOL,
                tradeSession.isFirstAccepted() ? "§aAccepted" : "§aAccept Trade"
        ));
        tradeSession.getSharedInventory().setItem(SECOND_ACCEPT_SLOT, createButton(
                tradeSession.isSecondAccepted() ? Material.LIME_WOOL : Material.GREEN_WOOL,
                tradeSession.isSecondAccepted() ? "§aAccepted" : "§aAccept Trade"
        ));
    }

    private void beginCountdown(final TradeSession tradeSession) {
        this.cancelCountdown(tradeSession);
        final int taskId = Bukkit.getScheduler().scheduleSyncRepeatingTask(AzoxMarketPlugin.getInstance(), new Runnable() {
            private int secondsLeft = 5;

            @Override
            public void run() {
                final Player firstPlayer = tradeSession.getFirstPlayer();
                final Player secondPlayer = tradeSession.getSecondPlayer();
                if (firstPlayer == null || secondPlayer == null) {
                    cancelTrade(tradeSession, "Trade cancelled because a player disconnected.");
                    return;
                }
                if (!tradeSession.isFirstAccepted() || !tradeSession.isSecondAccepted()) {
                    cancelCountdown(tradeSession);
                    return;
                }
                if (this.secondsLeft <= 0) {
                    finalizeTrade(tradeSession);
                    return;
                }
                firstPlayer.sendMessage("§eTrade completes in " + this.secondsLeft + " seconds.");
                secondPlayer.sendMessage("§eTrade completes in " + this.secondsLeft + " seconds.");
                this.secondsLeft--;
            }
        }, 0L, 20L);
        tradeSession.setCountdownTaskId(taskId);
    }

    private void finalizeTrade(final TradeSession tradeSession) {
        this.cancelCountdown(tradeSession);
        final Player firstPlayer = tradeSession.getFirstPlayer();
        final Player secondPlayer = tradeSession.getSecondPlayer();
        if (firstPlayer == null || secondPlayer == null) {
            this.cancelTrade(tradeSession, "Trade cancelled due to offline player.");
            return;
        }

        final List<ItemStack> firstOfferedItems = collectItems(tradeSession.getSharedInventory(), FIRST_PLAYER_OFFER_SLOTS);
        final List<ItemStack> secondOfferedItems = collectItems(tradeSession.getSharedInventory(), SECOND_PLAYER_OFFER_SLOTS);

        for (final ItemStack itemStack : firstOfferedItems) {
            secondPlayer.getInventory().addItem(itemStack.clone());
        }
        for (final ItemStack itemStack : secondOfferedItems) {
            firstPlayer.getInventory().addItem(itemStack.clone());
        }

        if (tradeSession.getFirstExperience() > 0 && firstPlayer.getTotalExperience() >= tradeSession.getFirstExperience()) {
            firstPlayer.giveExp(-tradeSession.getFirstExperience());
            secondPlayer.giveExp(tradeSession.getFirstExperience());
        }
        if (tradeSession.getSecondExperience() > 0 && secondPlayer.getTotalExperience() >= tradeSession.getSecondExperience()) {
            secondPlayer.giveExp(-tradeSession.getSecondExperience());
            firstPlayer.giveExp(tradeSession.getSecondExperience());
        }

        this.logTrade(firstPlayer, secondPlayer, firstOfferedItems, secondOfferedItems, tradeSession.getFirstExperience(), tradeSession.getSecondExperience());
        this.endSession(tradeSession);
    }

    private List<ItemStack> collectItems(final org.bukkit.inventory.Inventory inventory, final int[] slots) {
        final List<ItemStack> itemStacks = new ArrayList<>();
        for (final int slotIndex : slots) {
            final ItemStack itemStack = inventory.getItem(slotIndex);
            if (itemStack == null || itemStack.getType() == Material.AIR) {
                continue;
            }
            itemStacks.add(itemStack.clone());
        }
        return itemStacks;
    }

    public void cancelTrade(final TradeSession tradeSession, final String reason) {
        if (tradeSession == null) {
            return;
        }
        this.cancelCountdown(tradeSession);
        final Player firstPlayer = tradeSession.getFirstPlayer();
        final Player secondPlayer = tradeSession.getSecondPlayer();
        if (firstPlayer != null) {
            firstPlayer.sendMessage("§c" + reason);
            returnItems(firstPlayer, tradeSession.getSharedInventory(), FIRST_PLAYER_OFFER_SLOTS);
            firstPlayer.closeInventory();
        }
        if (secondPlayer != null) {
            secondPlayer.sendMessage("§c" + reason);
            returnItems(secondPlayer, tradeSession.getSharedInventory(), SECOND_PLAYER_OFFER_SLOTS);
            secondPlayer.closeInventory();
        }
        this.endSession(tradeSession);
    }

    private void returnItems(final Player player, final org.bukkit.inventory.Inventory inventory, final int[] slots) {
        for (final int slotIndex : slots) {
            final ItemStack itemStack = inventory.getItem(slotIndex);
            if (itemStack == null || itemStack.getType() == Material.AIR) {
                continue;
            }
            player.getInventory().addItem(itemStack);
            inventory.setItem(slotIndex, null);
        }
    }

    private void endSession(final TradeSession tradeSession) {
        this.activeSessions.remove(tradeSession.getFirstPlayerId());
        this.activeSessions.remove(tradeSession.getSecondPlayerId());
    }

    private void cancelCountdown(final TradeSession tradeSession) {
        if (tradeSession.getCountdownTaskId() != -1) {
            Bukkit.getScheduler().cancelTask(tradeSession.getCountdownTaskId());
            tradeSession.setCountdownTaskId(-1);
        }
    }

    private void logTrade(final Player firstPlayer,
                          final Player secondPlayer,
                          final List<ItemStack> firstOfferedItems,
                          final List<ItemStack> secondOfferedItems,
                          final int firstExperience,
                          final int secondExperience) {
        final String logLine = "[AzoxMarket Trade] " + firstPlayer.getName() + " traded " + describeItems(firstOfferedItems)
                + " + " + firstExperience + "xp with " + secondPlayer.getName() + " for " + describeItems(secondOfferedItems)
                + " + " + secondExperience + "xp";

        firstPlayer.sendMessage("§a" + logLine);
        secondPlayer.sendMessage("§a" + logLine);
        Bukkit.getConsoleSender().sendMessage(logLine);
        for (final Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            if (onlinePlayer.hasPermission("azox.admin") && !onlinePlayer.getUniqueId().equals(firstPlayer.getUniqueId()) && !onlinePlayer.getUniqueId().equals(secondPlayer.getUniqueId())) {
                onlinePlayer.sendMessage("§e" + logLine);
            }
        }
    }

    private String describeItems(final List<ItemStack> itemStacks) {
        if (itemStacks.isEmpty()) {
            return "no items";
        }
        final StringBuilder stringBuilder = new StringBuilder();
        for (final ItemStack itemStack : itemStacks) {
            stringBuilder.append(itemStack.getAmount()).append("x").append(itemStack.getType()).append(" ");
        }
        return stringBuilder.toString().trim();
    }

    public boolean isOfferSlot(final TradeSession tradeSession, final UUID playerId, final int slotIndex) {
        if (tradeSession.isFirst(playerId)) {
            return containsSlot(FIRST_PLAYER_OFFER_SLOTS, slotIndex);
        }
        return containsSlot(SECOND_PLAYER_OFFER_SLOTS, slotIndex);
    }

    private boolean containsSlot(final int[] slots, final int slotIndex) {
        for (final int allowedSlotIndex : slots) {
            if (allowedSlotIndex == slotIndex) {
                return true;
            }
        }
        return false;
    }

    public boolean isAcceptSlotForPlayer(final TradeSession tradeSession, final UUID playerId, final int slotIndex) {
        if (tradeSession.isFirst(playerId)) {
            return slotIndex == FIRST_ACCEPT_SLOT;
        }
        return slotIndex == SECOND_ACCEPT_SLOT;
    }

    public boolean isXpSlotForPlayer(final TradeSession tradeSession, final UUID playerId, final int slotIndex) {
        if (tradeSession.isFirst(playerId)) {
            return slotIndex == FIRST_XP_SLOT;
        }
        return slotIndex == SECOND_XP_SLOT;
    }

    public void shutdown() {
        for (final TradeSession tradeSession : new HashSet<>(this.activeSessions.values())) {
            this.cancelTrade(tradeSession, "Trade cancelled because plugin is disabling.");
        }
        this.pendingRequests.clear();
    }
}
