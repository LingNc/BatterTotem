# BatterTotem

English | [简体中文](README_zh.md)

A Paper plugin that lets Totem of Undying trigger from anywhere in a player's inventory, not just hands.

## Building

```
mvn clean package
```
The shaded jar will be generated as `target/BatterTotem-x.x.jar`.

## Commands & Permissions

- `/battertotem reload` — reloads configuration (permission: `battertotem.admin`).
- `battertotem.use` — allow inventory totems (default: true).
- `battertotem.admin` — allow admin actions (default: op).

## Configuration

See `src/main/resources/config.yml` for defaults. Toggle inventory scopes and effects to fit your server's balance.
