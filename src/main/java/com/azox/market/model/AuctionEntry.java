package com.azox.market.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.inventory.ItemStack;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
public class AuctionEntry {
    private UUID auctionId;
    private UUID creatorId;
    private String creatorName;
    private ItemStack itemStack;
    private Instant createdAt;
    private Instant expiresAt;
    private AuctionBid highestBid;
    private boolean closed;
}
