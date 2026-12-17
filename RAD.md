# ProGambler — Requirements Analysis Document

**Project snapshot | Version 2.0 | 17 December 2026**

## 1. Introduction

ProGambler is a single-player Texas Hold'em poker game in which one human player competes against computer-controlled opponents. It is built with Java and libGDX, with a desktop launcher based on LWJGL3.

The game manages the main parts of a poker hand: dealing cards, posting blinds, tracking bets and chips, progressing through community-card rounds, evaluating hands and awarding the pot. The interface provides the player's cards and betting controls, while bots take turns automatically.

This document updates the earlier project requirements using the current repository as its baseline. “Implemented” means that a corresponding feature is present in the code; it does not by itself mean that every edge case has passed acceptance testing.

## 2. Goals and scope

### 2.1 Goals

- Provide a playable poker experience without requiring other human players.
- Make the current hand and betting situation understandable to the player.
- Support the core poker actions and automatic hand progression.
- Offer selectable opponent count and bot difficulty.
- Help new players learn hand rankings through an in-game reference.

### 2.2 In scope

- A local, single-player Texas Hold'em game against bots.
- A main menu, poker table, and game-over screen.
- Betting, hand evaluation, pot payout, and player elimination.
- A desktop application using the project's libGDX/LWJGL3 setup.

### 2.3 Out of scope in the current implementation

- Online multiplayer, accounts, matchmaking, or chat.
- Saving and restoring games or player profiles.
- User-configurable stakes or starting chip stacks.
- A directly selectable Expert difficulty in the main menu.
- Mobile or browser releases.

## 3. Target audience

ProGambler is intended for people who want to play poker on their own, including beginners learning the rules and more experienced players looking for a game against bots. The hand-ranking reference supports new players; the selectable bot difficulty is intended to give players some control over the challenge.

## 4. System context and current interface

The application starts at a main menu. The player can start a game, choose 2–6 opponents, select Easy, Medium, or Hard difficulty, or exit the application. A new game uses a fixed starting stack of 1,000 chips per player and a big blind of 10 chips.

The poker table displays the human player's two cards, community cards, player chip counts, the pot, the current bet, blind markers, a current-turn indicator, and opponents' latest actions. The player can fold, call/check, raise using a slider, or go all-in. A Cheat Sheet button shows a hand-ranking reference.

When the human player is eliminated or only one player remains, the game displays a game-over screen with an option to return to the main menu.

The earlier low-fidelity sketches are not included in the repository as current interface specifications. The descriptions above are based on the implemented screens and controls.

## 5. High-level functional requirements

| ID | Requirement | Current status |
|---|---|---|
| FR-01 | As a player, I want to start a new game from the main menu so that I can begin playing against bots. | Implemented |
| FR-02 | As a player, I want to choose 2–6 opponents so that I can choose the number of bots at the table. | Implemented |
| FR-03 | As a player, I want to select Easy, Medium, or Hard so that I can adjust the general bot challenge. | Implemented; the selection maps to a pool of bot strategies. |
| FR-04 | As a player, I want to see my cards, community cards, chip counts, pot, current bet, blind positions, and whose turn it is so that I can follow the hand. | Implemented |
| FR-05 | As a player, I want to fold, call or check, raise, and go all-in so that I can choose how to play my turn. | Implemented; call/check is presented through the call control. |
| FR-06 | As a player, I want the game to deal and progress through the community-card rounds so that a complete hand can be played. | Implemented |
| FR-07 | As a player, I want the game to compare poker hands and award the pot so that the hand has a result. | Implemented |
| FR-08 | As a player, I want bots to take their turns automatically so that I can play without other human players. | Implemented |
| FR-09 | As a player, I want to view a hand-ranking reference during play so that I can understand how hands compare. | Implemented |
| FR-10 | As a player, I want to know when the game is over and return to the main menu so that I can start another game. | Implemented |

## 6. High-level non-functional requirements

The following requirements describe the intended qualities of the current application. They should be verified through acceptance testing; this document does not claim that formal performance or accessibility targets have already been measured.

| ID | Requirement |
|---|---|
| NFR-01 | The game shall run as a desktop application through the LWJGL3 launcher. |
| NFR-02 | The interface shall provide visible feedback for the active turn and the player's available betting actions. |
| NFR-03 | Poker rules, bot decisions, and presentation shall remain separated into maintainable application components. |
| NFR-04 | Core game behaviour shall be testable independently of the rendered interface. |

## 7. Business rules and assumptions

- A game contains one human player and the number of bot opponents selected in the menu.
- Each player starts with 1,000 chips, and the initial big blind is 10 chips.
- Each player receives two private cards; community cards are dealt during the hand.
- The game uses poker hand rankings to determine the winner at showdown.
- Players with fewer chips than the big blind are eliminated from subsequent hands.
- Bot behaviour is selected from Easy, Medium, Hard, or Expert strategies internally. The menu exposes only Easy, Medium, and Hard; those choices influence the difficulty mix of the bots.
- The source includes a method for increasing the blind, but automatic blind escalation is not part of the current game flow.

## 8. Constraints and dependencies

- The application is written in Java and uses libGDX.
- Gradle is used to manage the project and run builds and tests.
- The repository includes a `core` module for shared game logic and an `lwjgl3` desktop module.
- Game assets are loaded from the project assets directory.
- The current game is local and does not require a network connection or backend service.

## 9. Acceptance overview

A release candidate should be manually checked to confirm that:

1. The main menu starts a game with the selected opponent count and difficulty.
2. The table shows the relevant cards, chip and betting information, blind positions, and active turn.
3. Each player action is accepted only when it is that player's turn and the action is legal.
4. A hand progresses to a result, and the correct player or players receive the pot.
5. Eliminating the human player ends the game and allows a return to the main menu.
6. The Cheat Sheet can be opened and dismissed during play.

The repository contains automated tests for game logic, betting, hand evaluation, payouts, bot behaviour, and controllers. Automated tests should be run alongside the manual checks above.

## 10. Future considerations

Potential future work, not committed as requirements for the current implementation, includes configurable starting stacks and stakes, blind escalation, a directly selectable Expert setting, save/resume support, and additional platform targets. The team should confirm these priorities before adding them to the product scope.
