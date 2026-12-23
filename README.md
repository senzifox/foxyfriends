<img src="src/main/resources/assets/foxyfriends/icon.png" alt="FoxyFriends icon" width="128">

# FoxyFriends

Make foxes your friends  

English | [Русский](README.ru.md)

<a href="https://modrinth.com/mod/foxyfriends"><img src=".github/badges/modrinth-available.svg" alt="Available on Modrinth"></a> <a href="https://www.curseforge.com/minecraft/mc-mods/foxyfriends"><img src=".github/badges/curseforge-available.svg" alt="Available on CurseForge"></a><br>
<a href="https://modrinth.com/mod/foxyfriends"><img src="https://img.shields.io/modrinth/dt/foxyfriends?style=for-the-badge&color=00d845" alt="Downloads on Modrinth" width="164"></a> <a href="https://www.curseforge.com/minecraft/mc-mods/foxyfriends"><img src="https://img.shields.io/curseforge/dt/1775645?style=for-the-badge&color=f16436" alt="Downloads on CurseForge" width="171"></a>

> The mod is in early development, features and balance may change between versions

## Features
- **Taming** - feed a fox raw chicken, rabbit or fish, a fox that already trusts you is tamed right away, a wild one has a 10% chance
- **Commands** - right-click your fox with an empty hand to give it a command: *Follow* (wow), *Sit* (dozes off when calm and sheltered) or *Wander* (roams around its home point, behavior mostly like vanilla)
- **Defense** - defends you from anyone who hurts you, joins your fights and strikes back when attacked
- **Care** - 25 hp and 3 attack dmg, anyone can heal it with meat, fish or berries, and it slowly regenerates when left alone
- **Down, Not Out** - instead of dying your tamed fox goes down wounded and waits for anyone to revive it with a golden apple, only `/kill` and the void can kill it
- **Petting** - sneak and right-click any fox with an empty hand, your own fox calms down and stays out of fights for a few seconds
- **Drop it** - sneak and right-click your fox with an empty hand to take whatever it holds in its mouth
- **Inventory** - look at your fox up close and open your inventory to see its mouth, armor and saddlebags, an item you put in its mouth stays there
- **Health** - look at your fox to see its health above the hotbar
- **Sleep** - at night your fox curls up at the foot of your bed, while wandering it naps on a nearby bed by day
- **Breeding** - a baby of two tamed foxes is born tamed to whoever fed the first parent, with one tamed parent it's a coin flip
- **Species** - dune foxes in deserts and savannas, bubblegum foxes in cherry groves, spice foxes in sparse jungles, rare silver foxes in taigas and very rare albinos of any species, kits take after a random parent
- **Collar** - use any dye on your fox to recolor its collar, a glow ink sac makes it glow in the dark
- **Armor** - leather, copper, iron, golden, diamond or netherite, right-click an adult fox with it or put it in the fox inventory, shears to take it off, wears down and gets repaired, takes vanilla enchantments and 5 of its own, sometimes found in chests instead of horse armor
- **Saddlebags** - 5 slots on your adult fox, shulker boxes fit, hang them with a click or in the fox inventory, take them off with shears, everything stays inside
- **Advancements** - 41 advancements, statistics

More details in the [wiki](https://senzi.dev/foxyfriends/wiki/en)

<details>
<summary>Armor recipe</summary>

|&nbsp;|&nbsp;|&nbsp;|
|-|-|-|
|`M`|`M`|·|
|·|`M`|`L`|
|`M`|·|`M`|

`M` - leather, copper ingot, iron ingot, gold ingot or diamond  
`L` - leather

Netherite armor is upgraded from diamond at a smithing table  
Leather armor can be dyed and washed in a cauldron, it also keeps a fox warm in powder snow

</details>
<details>
<summary>Saddlebags recipe</summary>

|&nbsp;|&nbsp;|&nbsp;|
|-|-|-|
|·|`S`|·|
|`B`|`L`|`B`|
|·|·|·|


`S` - string  
`B` - empty bundle of any color  
`L` - leather

</details>
<details>
<summary>Data pack tags</summary>

| tag | purpose |
|-|-|
| `#foxyfriends:fox_taming_food` | items that tame foxes |
| `#foxyfriends:fox_healing_food` | items that heal tamed foxes |
| `#foxyfriends:fox_revive_food` | items that revive wounded foxes |
| `#foxyfriends:fox_wont_attack` | entities tamed foxes never attack |

</details>
<details>
<summary>Config</summary>

`config/foxyfriends.json` on the server - Wander hunting, wild taming chance, tamed fox health, damage and regeneration, wounding instead of death, new species, `/foxyfriends reload`  
`config/foxyfriends-client.json` on the client - fox health above the hotbar  
With [Mod Menu](https://modrinth.com/mod/modmenu) and [YACL](https://modrinth.com/mod/yacl) both can be edited in game

</details>

## Requirements

| minecraft   | fabric loader | fabric api | java |
|-|-|-|-|
| 26.4–26.4.1 | 0.20.1+       | 0.170.1+   | 25+  |
| 26.3        | 0.20.1+       | 0.165.0+   | 25+  |
| 26.2        | 0.20.1+       | 0.161.1+   | 25+  |
| 26.1–26.1.2 | 0.20.1+       | 0.155.4+   | 25+  |

The mod and [Fabric API](https://modrinth.com/mod/fabric-api) are needed on both server and client sides  
[Mod Menu](https://modrinth.com/mod/modmenu) and [YACL](https://modrinth.com/mod/yacl) are optional, client only, for the config screen  
Build with `./gradlew build collectJars`, jar in `build/libs/`

## Feedback
For bugs, ideas or any other questions, [open an issue](https://github.com/senzifox/foxyfriends/issues) or [dm me](https://senzi.dev)

## Credits
Thanks to Vortianski for [Foxes & Stuff](https://github.com/Vortianski/Foxes---Stuff), the mod that sparked this  
Copyright (c) 2026 senzifox, [GPL-3.0](LICENSE)
