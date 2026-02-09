package com.azox.market;

import com.azox.market.command.MarketCommand;
import com.azox.market.command.TradeCommand;
import com.azox.market.listener.TradeInventoryListener;
import com.azox.market.service.AuctionService;
import com.azox.market.service.MarketService;
import com.azox.market.service.TradeService;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public final class AzoxMarketPlugin extends JavaPlugin {

    @Getter
    private static AzoxMarketPlugin instance;

    private MarketService marketService;
    private AuctionService auctionService;
    private TradeService tradeService;

    @Override
    public void onEnable() {
        instance = this;
        this.marketService = new MarketService();
        this.auctionService = new AuctionService(this.marketService);
        this.tradeService = new TradeService();

        final PluginCommand marketCommand = this.getCommand("market");
        final PluginCommand tradeCommand = this.getCommand("trade");

        if (marketCommand != null) {
            final MarketCommand marketExecutor = new MarketCommand(this.marketService, this.auctionService);
            marketCommand.setExecutor(marketExecutor);
            marketCommand.setTabCompleter(marketExecutor);
        }

        if (tradeCommand != null) {
            final TradeCommand tradeExecutor = new TradeCommand(this.tradeService);
            tradeCommand.setExecutor(tradeExecutor);
            tradeCommand.setTabCompleter(tradeExecutor);
        }

        Bukkit.getPluginManager().registerEvents(new TradeInventoryListener(this.tradeService), this);
        this.getLogger().info("AzoxMarket enabled.");
    }

    @Override
    public void onDisable() {
        if (this.auctionService != null) {
            this.auctionService.shutdown();
        }
        if (this.tradeService != null) {
            this.tradeService.shutdown();
        }
        this.getLogger().info("AzoxMarket disabled.");
    }
}
