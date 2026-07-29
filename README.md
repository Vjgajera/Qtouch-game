# Qubit Touchdown (QTouch)

A Java-based multiplayer card game, inspired by [Qubit Touchdown](https://www.youtube.com/watch?v=_289qVBOvgM), built with a full client-server architecture.

## Overview

QTouch is a networked card game with a Swing GUI, built following the **MVC (Model-View-Controller)** design pattern. Players can connect to a game server, log in, and play in real time.

## Features

- **Client-server multiplayer** — dedicated server (`QTOUCHServer`) handles multiple client connections (`QTOUCHClientHandler`)
- **Login system** for player authentication
- **SQLite database** integration for persisting game/player data
- **Custom Swing GUI** with splash screen, game board, and card assets
- **Internationalization (i18n)** — supports English and French

## Architecture

| Package | Responsibility |
|---|---|
| `qtouch.model` | Game state, board, cards, players |
| `qtouch.view` | Swing-based GUI rendering |
| `qtouch.controller` | Game logic and coordination between model and view |
| `qtouch.net` | Client-server networking (server, client, login, connection handling) |

## Built with

- Java (Swing for GUI)
- SQLite (via JDBC)
- Custom networking (sockets)

## Team

Built as a team project by Vishva Gajera and Muna Abubaker.

## Inspiration

This project was inspired by the card game **Qubit Touchdown**: https://www.youtube.com/watch?v=_289qVBOvgM
