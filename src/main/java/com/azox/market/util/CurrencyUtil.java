package com.azox.market.util;

import com.azox.market.model.CurrencyUnit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.EnumMap;
import java.util.Map;

public final class CurrencyUtil {

    private CurrencyUtil() {
    }

    public static boolean isAllowedCurrency(final Material material) {
        return CurrencyUnit.fromMaterial(material) != null;
    }

    public static long toIronValue(final CurrencyUnit currencyUnit, final int amount) {
        return currencyUnit.getIronValue() * amount;
    }

    public static boolean hasEnoughCurrency(final Player player, final CurrencyUnit currencyUnit, final int amount) {
        if (player == null || currencyUnit == null || amount <= 0) {
            return false;
        }
        final int available = countMaterial(player, currencyUnit.getMaterial());
        return available >= amount;
    }

    public static int countMaterial(final Player player, final Material material) {
        if (player == null || material == null) {
            return 0;
        }
        int amount = 0;
        for (final ItemStack itemStack : player.getInventory().getContents()) {
            if (itemStack == null) {
                continue;
            }
            if (itemStack.getType() == material) {
                amount += itemStack.getAmount();
            }
        }
        return amount;
    }

    public static void removeCurrency(final Player player, final CurrencyUnit currencyUnit, final int amount) {
        if (player == null || currencyUnit == null || amount <= 0) {
            return;
        }
        final Map<Integer, ? extends ItemStack> matchingStacks = player.getInventory().all(currencyUnit.getMaterial());
        int remainingAmount = amount;
        for (final Map.Entry<Integer, ? extends ItemStack> entry : matchingStacks.entrySet()) {
            if (remainingAmount <= 0) {
                break;
            }
            final ItemStack stack = entry.getValue();
            if (stack == null) {
                continue;
            }
            final int removable = Math.min(stack.getAmount(), remainingAmount);
            stack.setAmount(stack.getAmount() - removable);
            remainingAmount -= removable;
            player.getInventory().setItem(entry.getKey(), stack.getAmount() <= 0 ? null : stack);
        }
        player.updateInventory();
    }

    public static String describeCurrencyTable() {
        final Map<CurrencyUnit, Long> values = new EnumMap<>(CurrencyUnit.class);
        for (final CurrencyUnit currencyUnit : CurrencyUnit.values()) {
            values.put(currencyUnit, currencyUnit.getIronValue());
        }
        return "Allowed currency: NETHERITE_INGOT, NETHERITE_SCRAP, DIAMOND, AMETHYST_SHARD, EMERALD, GOLD_INGOT, IRON_INGOT.";
    }
}
