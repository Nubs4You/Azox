package com.azox.market.listener;

import com.azox.market.model.TradeSession;
import com.azox.market.service.TradeService;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerQuitEvent;

@RequiredArgsConstructor
public class TradeInventoryListener implements Listener {

    private final TradeService tradeService;

    @EventHandler
    public void onInventoryClick(final InventoryClickEvent inventoryClickEvent) {
        if (!(inventoryClickEvent.getWhoClicked() instanceof final Player player)) {
            return;
        }
        final TradeSession tradeSession = this.tradeService.getSession(player.getUniqueId());
        if (tradeSession == null || inventoryClickEvent.getInventory().getHolder() != tradeSession) {
            return;
        }

        final int slotIndex = inventoryClickEvent.getRawSlot();

        if (this.tradeService.isAcceptSlotForPlayer(tradeSession, player.getUniqueId(), slotIndex)) {
            inventoryClickEvent.setCancelled(true);
            this.tradeService.toggleAccept(player, tradeSession);
            return;
        }

        if (this.tradeService.isXpSlotForPlayer(tradeSession, player.getUniqueId(), slotIndex)) {
            inventoryClickEvent.setCancelled(true);
            this.tradeService.addExperienceOffer(player, tradeSession);
            return;
        }

        if (!this.tradeService.isOfferSlot(tradeSession, player.getUniqueId(), slotIndex)) {
            inventoryClickEvent.setCancelled(true);
            return;
        }
        this.tradeService.registerOfferItemChange(tradeSession);
    }

    @EventHandler
    public void onInventoryClose(final InventoryCloseEvent inventoryCloseEvent) {
        if (!(inventoryCloseEvent.getPlayer() instanceof final Player player)) {
            return;
        }
        final TradeSession tradeSession = this.tradeService.getSession(player.getUniqueId());
        if (tradeSession == null) {
            return;
        }
        this.tradeService.cancelTrade(tradeSession, "Trade cancelled because one player closed the trade.");
    }

    @EventHandler
    public void onPlayerQuit(final PlayerQuitEvent playerQuitEvent) {
        final TradeSession tradeSession = this.tradeService.getSession(playerQuitEvent.getPlayer().getUniqueId());
        if (tradeSession == null) {
            return;
        }
        this.tradeService.cancelTrade(tradeSession, "Trade cancelled because one player disconnected.");
    }
}
