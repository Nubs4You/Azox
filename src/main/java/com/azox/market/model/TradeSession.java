package com.azox.market.model;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class TradeSession implements InventoryHolder {

    private final UUID firstPlayerId;
    private final UUID secondPlayerId;
    private final Inventory sharedInventory;
    private final List<ItemStack> firstOffers;
    private final List<ItemStack> secondOffers;
    private int firstExperience;
    private int secondExperience;
    private boolean firstAccepted;
    private boolean secondAccepted;
    private int countdownTaskId;

    public TradeSession(final UUID firstPlayerId, final UUID secondPlayerId) {
        this.firstPlayerId = firstPlayerId;
        this.secondPlayerId = secondPlayerId;
        this.sharedInventory = Bukkit.createInventory(this, 54, "Azox Trade");
        this.firstOffers = new ArrayList<>();
        this.secondOffers = new ArrayList<>();
        this.countdownTaskId = -1;
    }

    @Override
    public Inventory getInventory() {
        return this.sharedInventory;
    }

    public boolean isParticipant(final UUID playerId) {
        return this.firstPlayerId.equals(playerId) || this.secondPlayerId.equals(playerId);
    }

    public boolean isFirst(final UUID playerId) {
        return this.firstPlayerId.equals(playerId);
    }

    public Player getFirstPlayer() {
        return Bukkit.getPlayer(this.firstPlayerId);
    }

    public Player getSecondPlayer() {
        return Bukkit.getPlayer(this.secondPlayerId);
    }
}
