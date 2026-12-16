# Star Realms Replica

A two-player, networked desktop version of the Star Realms deck-building card game, written in Java with Swing. One player hosts and the other joins over TCP, and both play on a shared game board with in-game chat.

## Highlights

- **Host and join:** the host starts a server from the console; the other player connects through a join window with an IP address, port and username.
- **Full turn loop:** play cards one at a time or all at once, buy from the trade row or the Explorer stack, attack the opponent's bases and outposts or the opponent directly, then end the turn.
- **Game setup:** 50 authority per player, a starting deck of 8 Scouts and 2 Vipers, an 80-card shuffled trade deck, and a five-card trade row that refills after each purchase.
- **Card system:** ships and bases across the four factions (Trade Federation, Star Empire, Blob, Machine) with main, ally, scrap and either-or abilities defined in `CardRegistry`.
- **Game board:** card images for your hand, face-down cards for the opponent, deck counts, an active-player indicator and a chat panel.
- The game ends when a player's authority reaches 0.

## Overview

`Server` runs the authoritative `GameState` and the host's board (`ServerBoardFrame`). `Client` connects with `JoinGameFrame` and shows `GameBoardFrame`. The two exchange serialized `Message` and `GameAction` objects over Java sockets. The card data and abilities live in `CardRegistry`, `CardAbilityMapper`, `CardFactory` and the `Ability*` classes. Card art is in `StarRealms/public/SRCards/`.

The Markdown files in the repository root (`START_HERE.md`, `GAME_SETUP.md`, `CARD_SYSTEM_README.md` and others) are development notes on the game setup and the card and ability system.

## Usage

1. Start the server and enter a username and port (default 5000) in the console. The host's game board opens.
2. Start the client on the same or another machine, then enter the host's IP address, the port and a different username.
3. The game starts when the second player joins.

## Installation

Requirements: a recent JDK (the IntelliJ project is set to OpenJDK 26). There are no external libraries.

Card image paths are relative to the repository root, so compile and run from there:

```sh
git clone https://github.com/swordrakhi/Star-Realms-Replica.git
cd Star-Realms-Replica
javac -d out StarRealms/src/*.java
java -cp out Server      # host
java -cp out Client      # second player
```

You can also open `StarRealms/` in IntelliJ IDEA and run `Server` and `Client`, with the working directory set to the repository root.

## Tech stack

- Java
- Swing (desktop UI)
- Java sockets and object serialization
- IntelliJ IDEA project

## Author

Built by [swordrakhi](https://github.com/swordrakhi).
