# AzoxMarket Development Plan

## 1. Project Foundation
- Initialize a Maven Java 21 plugin project for Paper/Purpur `1.21.11`.
- Add dependencies for Paper API and Lombok.
- Create `plugin.yml` with plugin name `AzoxMarket`, core permissions, and commands.
- Build a central `AzoxMarketPlugin` main class with a static instance accessor.

## 2. Domain Model and Services
- Implement strong domain models for:
  - Currency values and conversion utilities.
  - Market listings (buy/sell records).
  - Auctions (24-hour lifetime, bids, status tracking).
  - Trades (participants, offered items, XP offers, acceptance state, countdown state).
- Add service classes for market, auction, and trade orchestration.
- Enforce null safety, error checking, and clear player-facing feedback.

## 3. Currency Conversion Rules
- Add conversion table exactly as requested:
  - 1 Netherite Ingot = 5 Netherite Scraps
  - 1 Netherite Scrap = 10 Diamonds
  - 1 Diamond = 50 Amethyst Shard = 100 Emeralds
  - 1 Amethyst Shard = 2 Emeralds
  - 1 Emerald = 20 Iron Ingot = 10 Gold Ingot
  - 1 Gold Ingot = 2 Iron Ingot
- Restrict buying/bidding items to this chart only.
- Provide conversion checks for affordability and normalized valuation.

## 4. Auction & Market Features
- Implement command-driven public market and auction flow:
  - Create sale listings.
  - Create auctions (permission `azox.auction`) with 24-hour expiration.
  - Bid and buy with conversion-aware currency checks.
  - Finalize purchases and transfer item/currency safely.
- Broadcast important updates and auction lifecycle events.

## 5. Trading GUI
- Implement `/trade <player>` invitation flow.
- Open synchronized trade GUIs for both players with:
  - Offer slots for items.
  - XP offer option.
  - Accept button with visual state.
- When both accept, run a 5-second countdown; cancel countdown on any modification.
- On completion, atomically exchange items/XP and report outcomes.

## 6. Logging and Administration
- Log all completed trades to:
  - Both involved players.
  - Console.
  - Online admins (e.g., permission `azox.admin`).
- Add robust logging for failed finalization/cancellation paths.

## 7. Validation & Delivery
- Run Maven build/tests (`mvn clean package`).
- Fix compile or style issues.
- Prepare commit with all implemented features and documentation.
