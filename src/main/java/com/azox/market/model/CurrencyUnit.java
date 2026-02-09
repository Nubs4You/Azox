package com.azox.market.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;

@RequiredArgsConstructor
@Getter
public enum CurrencyUnit {
    IRON_INGOT(Material.IRON_INGOT, 1L),
    GOLD_INGOT(Material.GOLD_INGOT, 2L),
    EMERALD(Material.EMERALD, 20L),
    AMETHYST_SHARD(Material.AMETHYST_SHARD, 40L),
    DIAMOND(Material.DIAMOND, 2000L),
    NETHERITE_SCRAP(Material.NETHERITE_SCRAP, 20000L),
    NETHERITE_INGOT(Material.NETHERITE_INGOT, 100000L);

    private final Material material;
    private final long ironValue;

    public static CurrencyUnit fromMaterial(final Material material) {
        for (final CurrencyUnit currencyUnit : values()) {
            if (currencyUnit.getMaterial() == material) {
                return currencyUnit;
            }
        }
        return null;
    }
}
