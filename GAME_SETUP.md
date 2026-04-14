# Star Realms Game Setup Guide

## Overview
This implementation sets up Star Realms as a 2-player networked card game with proper deck management, player visibility, and active player indication.

## Game Initialization

### Deck Composition
- **Trade Deck**: 80 cards (main deck with ships and bases)
- **Explorers**: Unlimited availability (always buyable)
- **Starting Hand**: 10 cards per player (8 Scouts + 2 Vipers)
- **Draw Deck Per Player**: Personal deck for drawing cards

### Initial Setup
1. **Trade Row**: 5 cards dealt face-up from shuffled trade deck
2. **Explorers Stack**: Placed next to trade row for unlimited purchase
3. **Each Player's Authority**: Starts at 50 (health/defense points)
4. **Initial Hand Draw**:
   - Player 1 (Host): Draws 3 cards
   - Player 2 (Client): Draws 5 cards

## Game Board Layout

```
┌─────────────────────────────────────────────┐
│  OPPONENT (Red) - Authority  [ACTIVE]       │
│  Back of Card  Back of Card  Back of Card   │
├─────────────────────────────────────────────┤
│                                             │
│  TRADE ROW: [Card] [Card] [Card] [Card]... │
│                                             │
│  Explorer Deck | Your Deck | Opponent Deck │
│  (back image)  | # cards   | # cards       │
│                                             │
├─────────────────────────────────────────────┤
│  YOU (Green) - Authority                    │
│  [Card] [Card] [Card] [Card] [Card]...     │
└─────────────────────────────────────────────┘
```

## Key Features

### Player Card Visibility
- **Your Cards**: Displayed with full card images
- **Opponent's Cards**: Shown as face-down card backs
- **Trade Row**: Both players see the same 5 cards available for purchase

### Active Player Indicator
- When it's the **opponent's turn**, a yellow **(ACTIVE)** label appears next to their name
- This helps players track whose turn it is

### Randomized Trade Row
- Trade deck is shuffled at game start
- 5 cards are dealt face-up
- When a card is purchased, the next card from the deck is revealed
- Cards are displayed as actual ship/base images from the assets

### Deck Management
- **Trade Deck Count**: Shows remaining cards in main deck
- **Your Deck Count**: Shows your personal draw deck
- **Opponent Deck Count**: Shows opponent's remaining cards (hidden from you)
- **Explorer Deck**: Shows "∞ cards" (unlimited availability)

## Game Flow

### Game Start
1. Two players connect to server
2. Server initializes GameState with both players
3. Game state (trade row, hands) sent to both clients
4. Player 1 gets initial turn

### During Turn
1. Active player can:
   - View their hand (5-7 cards depending on turn)
   - Buy cards from trade row or explorers
   - Play cards for effects
2. Non-active player sees:
   - Their own hand
   - Opponent's cards as back-of-card images
   - Trade row (same as opponent)

### Turn End
1. Active player signals turn end
2. New hand is drawn (5 cards normally)
3. Active player switches
4. Authority is updated for both players

## Asset Files Used

### Card Images
- **Your Hand**: `public/Star Realms Cards/Scout/scout.png`, `public/Star Realms Cards/Viper/viper.png`
- **Trade Row**: Ships from `public/Star Realms Cards/Ships/`
- **Card Backs**: `public/Star Realms Cards/Back of Card/2026-03-19-09-46-0001.png`

### Trade Deck Ships
Ships are from the `/public/Star Realms Cards/Ships/` directory:
- Files: 2026-03-23-09-12-0001.png through 2026-03-23-09-12-0034.png
- Creates varied trading options through the game

## Network Communication

Messages between Server and Client:
- `PLAYER_JOINED`: Player entered game
- `GAME_START`: Game is beginning
- `GAME_STATE_UPDATE`: Current game state snapshot
- `PLAYER_ACTION`: Player made a move
- `TURN_END`: Current player finished turn
- `ACTIVE_PLAYER_CHANGED`: Turn switched to new player
- `CHAT`: Chat message between players

## Running the Game

### Server (Host)
```bash
javac *.java
java Server
# Enter username and port (default: 5000)
```

### Client 1 (Player 2)
```bash
java Client
# Enter: IP, Port, Username
```

### Client 2 (Player 3+)
```bash
java Client
# Enter: IP, Port, Username
# (Game will start when 2 players connected)
```

## Implementation Details

### Classes
- **GameState.java**: Manages game logic, decks, and player state
- **Message.java**: Enhanced with game-specific message types
- **GameBoardFrame.java**: UI for game display with dynamic updates
- **Server.java**: Game host and turn manager
- **Client.java**: Player interface with network sync

### Key Methods
- `GameState.initializeGame()`: Set up new game
- `GameState.refreshTradeRow()`: Update available cards
- `GameBoardFrame.updateGameState()`: Sync UI with server
- `GameBoardFrame.displayPlayerHand()`: Show player's cards
- `GameBoardFrame.updateActivePlayerIndicator()`: Show whose turn it is

## Status

✅ Explorers deck next to trade row  
✅ Draw deck with facedown card back display  
✅ Randomized trade row with actual card images  
✅ Player cards visible (own cards) / not visible (opponent cards)  
✅ Active player indicator  
✅ Proper deck initialization (80 trade cards, starting hands)  
✅ Authority tracking (50 per player)  
✅ Turn management and switching  

## Notes
- All card specifications follow official Star Realms rules
- Starting hands are randomized from scout/viper pool
- Trade deck shuffled for randomization
- Network latency may cause slight delays in updates
- Card images are asset-based for accurate representation
