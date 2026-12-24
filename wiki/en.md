# FoxyFriends wiki
English | [Русский](ru.md)

## Contents
- [Installation](#installation)
- [Taming](#taming)
- [Commands](#commands)
- [Sleep](#sleep)
- [Defense](#defense)
- [Health and healing](#health-and-healing)
- [Petting](#petting)
- [Mouth item](#mouth-item)
- [Fox inventory](#fox-inventory)
- [Breeding](#breeding)
- [Species](#species)
- [Collar](#collar)
- [Armor](#armor)
- [Saddlebags](#saddlebags)
- [Advancements](#advancements)
- [Config](#config)
- [Chat commands](#chat-commands)
- [Data pack tags](#data-pack-tags)
- [Compatibility](#compatibility)

## Installation
| minecraft | fabric loader | fabric api | java |
|-|-|-|-|
| 26.4–26.4.1 | 0.20.1+ | 0.170.1+ | 25+ |
| 26.3 | 0.20.1+ | 0.165.0+ | 25+ |
| 26.2 | 0.20.1+ | 0.161.1+ | 25+ |
| 26.1–26.1.2 | 0.20.1+ | 0.155.4+ | 25+ |

The mod and Fabric API are needed on both server and client, if the mod versions don't match, the server won't let you in and tells which version it needs  
Mod Menu and YACL are optional, client only, needed for the config screen  
The built-in resource pack "FoxyFriends: He's a Fox" renames the vanilla Russian «лисица» to «лис», enabled by default, can be turned off on the resource packs screen  
Building from source `./gradlew build collectJars` on JDK 25, the jar appears in `build/libs/`

## Taming
Food - raw chicken, rabbit, cod, salmon, tropical fish (`#foxyfriends:fox_taming_food`), 1 item per feeding  
Chance - 100% if the fox trusts the player otherwise 10% (`wild_tame_chance`), hearts on success, smoke on failure  
A fox trusts the player who bred it, as in vanilla

| stats\fox | wild | tamed |
|-|-|-|
| health | 10 | 25 (`tamed_max_health`) |
| attack damage | 2 | 3 (`tamed_attack_damage`) |

On taming the fox heals to full, trusts its owner and gets a [collar](#collar)  
Death of a tamed fox - message to the owner, like with wolves, depends on the `showDeathMessages` game rule, with `wounded_instead_of_death` on the fox is [wounded](#wounded) instead  
Only the owner can name a tamed fox with a name tag, a wild one - any player

## Commands
Command - right-click own fox with an empty hand without sneaking, order *Follow* --> *Sit* --> *Wander*, the new command shows above the hotbar, after taming - *Follow*

| action\command | Follow | Sit | Wander |
|-|-|-|-|
| movement | after the owner | stays put | within 16 blocks of "home" |
| hunting | no | no | yes (`wander_hunting`) |
| sleep | by the owner at night | dozes | like vanilla, by the owner at night, on a bed by day |
| defends owner | yes | no | yes |
| strikes back | yes | yes | yes |

### Follow
- starts following beyond 10 blocks, stops at 2 blocks
- teleports to the owner when 12 or more blocks behind
- doesn't follow while leashed, riding, fighting or when the owner is in another dimension
- doesn't sleep or seek shelter by day, sleeps at the owner's feet at night

### Sit
- dozes by day without a thunderstorm, under a roof, with no threats within 12 blocks and not in powder snow, wakes up when any condition breaks
- gets up in water, on fire, when freezing and under attack, steps away from danger or strikes back then sits down at the new spot

### Wander
- home - the spot where the fox started wandering, moves when the leash is removed and when the fox changes dimension
- behaves like a vanilla fox: sleeps by day, seeks shelter
- naps on a nearby bed by day, sleeps at the owner's feet at night
- returns when it strays beyond the radius

## Sleep
### By the owner at night
Owner lies down in a bed --> their fox on *Follow* or *Wander* within 10 blocks walks to the foot of the bed and falls asleep
- one fox per bed
- doesn't go while leashed or riding
- wakes up 1–3 seconds after the owner, right away when in danger
- sits at the foot without falling asleep during a thunderstorm

### On a bed by day
A fox on *Wander* naps on a free bed within 6 blocks, same conditions as dozing on *Sit*: daytime without a thunderstorm, a roof overhead, no threats within 12 blocks  
A fox asleep on the floor gets up and goes to the bed

## Defense
In *Follow* and *Wander*:
- attacks whoever hurt the owner
- attacks the owner's target
- chases a target up to 16 blocks
- with a mace in its mouth pounces on an enemy more than 6 blocks away and hits once while falling, then bites as usual. Damage, knockback and enchantments work like the mace's, but the owner, tamed foxes, tamed animals and tamed horses aren't knocked back

Always strikes back at whoever hurt it

Never attacks:
- its owner
- tamed foxes, tamed animals (wolves, cats, parrots) and tamed horses
- mobs in `#foxyfriends:fox_wont_attack`

Runs from attacks by tamed animals and mobs in `#foxyfriends:fox_wont_attack`, in *Follow* drops a fight when more than 24 blocks from the owner  
Doesn't run from players, panics only from environmental damage: fire, lava, freezing and the like

## Health and healing
### Healing
Food - raw and cooked meat and fish, sweet and glow berries (`#foxyfriends:fox_healing_food`), any player can heal  
Restores as much health as the food's hunger value: cooked beef - 8, sweet berries - 2  
Food isn't used up at full health

### Regeneration
1 health every 30 seconds if the fox took no damage for 10 seconds (`regen_amount`, `regen_interval_ticks`, `regen_calm_ticks`)

### Indicator
Health of own fox shows above the hotbar when looking at it and when it gets hurt within 32 blocks, visible to the owner only, turned off in the client config (`health_actionbar`)

### Wounded
Instead of dying a tamed fox goes down wounded with 1 health, turned off in the server config (`wounded_instead_of_death`)  
A totem of undying in the mouth saves the fox first  
Only damage that bypasses invulnerability kills a wounded fox: `/kill`, the void  
A wounded fox lies with its eyes closed and whimpers, takes no damage, mobs ignore it, keeps its mouth item, ignores commands and healing food, can be petted and pulled on a lead  
The owner gets a chat message with coordinates, depends on the `showDeathMessages` game rule  
Revive - golden apple or enchanted golden apple (`#foxyfriends:fox_revive_food`), any player can revive, one is enough  
A revived fox gets 1 health plus the food's hunger value (golden apple - 5), the food's effects, Weakness and Slowness for 60 seconds, and goes back to its command

## Petting
Sneak + right-click any fox with an empty hand, effect - hearts, a sound, the fox "squashes"  
Petting by the owner calms the fox for 5 seconds: clears its target, interrupts crouching and pouncing, disables owner defense, striking back and running from attackers

## Mouth item
Tamed foxes pick up items like vanilla ones, sneak + right-click own fox with an empty hand takes the item from its mouth, with an empty mouth - petting  
Never picks up fox armor or saddlebags  
An item the owner put in the mouth through the fox inventory stays there, the fox doesn't swap it for what it finds, food still gets eaten

## Fox inventory
Look at own fox up close and press the inventory key, only the owner can open it, closes when the fox is farther than 8 blocks or dies

| slot | what goes in |
|-|-|
| mouth | one item, anything except fox armor and saddlebags |
| armor | fox armor, adults only |
| saddlebags | saddlebags, adults only |
| storage | 5 slots, shown while saddlebags are on |

- a baby has only the mouth slot
- shift-click from the player inventory: armor goes to the armor slot, saddlebags to the saddlebags slot, everything else to the storage, the mouth slot is filled only by hand

## Breeding
With berries as in vanilla

| parents | baby |
|-|-|
| both tamed | tamed to the player who fed the first parent |
| one tamed | tamed to the same player with a 50% chance |
| both wild | wild |

Tamed foxes can only be bred at full health, otherwise healing  
A tamed baby follows adult foxes only in *Wander*

## Species
| species | where it spawns |
|-|-|
| red | as in vanilla |
| snow | as in vanilla |
| dune | desert (weight 1) and savannas (weight 2), groups of 1–2 |
| bubblegum | cherry grove (weight 2), groups of 1–2 |
| spice | sparse jungle (weight 2), groups of 1–2 |
| silver fox | taigas, 5% of foxes that appear there |

- the species is picked by biome when a fox appears: natural spawn, spawn egg, `/summon` without NBT
- every species is built on the vanilla red or snow fox, dune, bubblegum, spice and silver foxes are built on red; resource packs that change vanilla textures by variant see that base
- biomes - `#foxyfriends:spawns_corsac_foxes`, `#foxyfriends:spawns_cherry_foxes`, `#foxyfriends:spawns_bengal_foxes`, `#foxyfriends:spawns_silver_foxes`; in the desert foxes spawn on sand, which the mod adds to `minecraft:foxes_spawnable_on`
- a kit gets the species of a random parent
- an albino is a white fox with red eyes, a fox of any species can be one: 0.5% of any fox that appears and 1% of kits, two albinos always have an albino kit; the species under the white fur is kept and passed on to kits
- summon: `/summon fox ~ ~ ~ {"fabric:attachments":{"foxyfriends:species":"corsac"}}`, species `corsac`, `cherry`, `bengal`, `silver`; an albino - `{"fabric:attachments":{"foxyfriends:albino":true}}`
- turned off with the `new_species` key: new species don't spawn and aren't picked by biome, albinos don't appear, existing foxes and their kits keep their species
- textures - `foxyfriends:textures/entity/fox/<species>/` and `foxyfriends:textures/entity/fox/albino/`, can be changed with a resource pack

## Collar
All tamed foxes have one, babies included, default color - red, the owner recolors it with any dye  
A glow ink sac makes the collar glow in the dark, an ink sac removes the glow

## Armor
| armor | protection | durability |
|-|-|-|
| leather | 3 | 80 |
| copper | 4 | 176 |
| iron | 5 | 240 |
| golden | 7 | 112 |
| diamond | 11 | 528 |
| netherite | 19 | 592 |

- put on by the owner with a click on an adult tamed fox, in the fox inventory or by a dispenser
- taken off by the owner with shears
- wears down with every hit on the fox, like player armor, disappears when broken
- drops on the fox's death
- not available for babies
- leather is dyed at a crafting table, washed in a cauldron, protects from freezing in powder snow
- netherite doesn't burn in lava
- piglins love golden
- in chests: copper, iron, golden or diamond horse armor turns into fox armor of the same material with a 20% chance

### Repair
- at an anvil with the material: leather, copper, iron or gold ingot, diamond, netherite ingot
- by combining two in a crafting grid or grindstone
- with Mending: experience the owner picks up also repairs the armor of their foxes within 16 blocks, the orb picks a random item with Mending among the owner's items and these foxes' armor

### Enchantments
Enchanted at an enchanting table and an anvil, the glint shows on the fox

Vanilla: Protection, Fire Protection, Blast Protection, Projectile Protection, Thorns, Unbreaking, Mending, Curse of Binding, Curse of Vanishing
- Curse of Binding - the armor can't be taken off with shears or in the fox inventory, creative mode takes it off
- Curse of Vanishing - the armor disappears on the fox's death

Fox armor only:

| enchantment | effect | max level | incompatible with |
|-|-|-|-|
| Fast and Furry-ous | +10% speed per level | III | Just Keep Swimming |
| Mousing | +10% jump strength and +1 block of safe fall per level | III | - |
| Just Keep Swimming | +⅓ water speed and +1 oxygen per level | III | Fast and Furry-ous |
| Thick Fur | +4 health per level | II | Healing Factor |
| Healing Factor | 1 health every 10 / 7 / 5 seconds | III | Thick Fur |

Found at an enchanting table, from librarians (at double price) and in books from chests

### Recipe
| | | |
|-|-|-|
| `M` | `M` | · |
| · | `M` | `L` |
| `M` | · | `M` |

`M` - leather, copper ingot, iron ingot, gold ingot or diamond, `L` - leather

Netherite - diamond upgrade at a smithing table: upgrade template + diamond fox armor + netherite ingot  
Recipes unlock in the recipe book on getting the material

## Saddlebags
5 storage slots on an adult tamed fox, seen on its sides, armor is drawn over them

- hung by the owner with a click or in the fox inventory, a dispenser doesn't hang them
- taken off by the owner with shears or in the fox inventory
- items stay inside the saddlebags when taken off, they drop with everything inside on death
- hold anything except other saddlebags, shulker boxes and bundles included
- saddlebags themselves don't fit into shulker boxes or bundles, so nothing nests endlessly
- work together with armor

### Recipe
| | | |
|-|-|-|
| · | `S` | · |
| `B` | `L` | `B` |
| · | · | · |

`S` - string, `B` - empty bundle of any color, `L` - leather  
A bundle with items inside doesn't fit the recipe, the recipe unlocks on getting a bundle

## Advancements
### Husbandry
| advancement | condition |
|-|-|
| Who's a Good Fox? | pet any fox |
| So Fluffin' Cute | pet a baby fox |
| Firefox and Iceweasel | pet a red fox and a snow fox, in any order |
| It's Called a Hustle, Sweetheart | a fox picks up an item thrown by the player |
| You May Now Kiss the Fox | breed foxes |
| An Act Too Often Neglected | tame a fox, grants vanilla "Best Friends Forever" along with it |
| [Love at First Bite](#spoiler) | tame a wild fox that didn't trust the player on the first feeding |

### FoxyFriends
Own tab from the built-in data pack "FoxyFriends: Advancement Tab", enabled by default, turned off with `/datapack disable "foxyfriends:advancement_tab"`  
The tab appears after the first petting or taming of a fox

| advancement | condition |
|-|-|
| Sneak 100 | pet a sleeping wild fox |
| Employee of the Month | pet foxes 999 times, counted in the "Foxes Patted" statistic |
| What Does the Fox Say? | look at a fox through a spyglass |
| Alolan Form | tame a red fox and a snow fox, in any order |
| Five Nights at Foxy's | 5 own foxes within 16 blocks at the moment of taming or birth of a tamed kit |
| [Never Gonna Give You Up](#spoiler) | tame a wild fox that didn't trust the player on the player's 22nd feeding or later |
| I Am Your Father | a tamed kit is born to the player |
| They Grow Up So Fast | own kit grows up while the owner is online |
| Dress to Impress | dye the collar of own fox |
| Shine Bright Like a Fox | make the collar of own fox glow with a glow ink sac |
| Sixteen Shades of Fox | all 16 colors on collars of own foxes, red counts on taming |
| Say My Name | name own fox with a name tag |
| Drip Check | put fox armor on own fox |
| Berserker Armor | put netherite fox armor on own fox |
| Pack Animal | own fox wears saddlebags with at least one item inside |
| Your Wish Is My Command | give own fox a command |
| Home Alone | come within 16 blocks of own fox on *Sit* or *Wander* after being away for a game day or longer |
| Fantastic Mr. Fox | own fox on *Wander* kills a chicken, a rabbit or a fish, not reachable with `wander_hunting` off |
| Whatever Floats Your Fox | sit in one boat with own fox, in any order |
| To Hell and Back | own fox enters the Nether while the owner is online |
| One Small Step for a Fox | own fox enters the End while the owner is online |
| [Nap Time](#spoiler) | own fox on *Sit* dozes off with the owner within 8 blocks |
| I Need Your Clothes, Your Boots… | take an item from the mouth of own fox |
| [The Fox's Share](#spoiler) | take a treasure from the mouth of own fox: emerald, diamond, gold, netherite, amethyst shard, rabbit's foot or their blocks, also any rare or epic item, enchanted ones included |
| Need a Medic! | feed own fox with 20% health or less |
| Clear! | revive own wounded fox |
| Chill Guy | pet own fox while it fights or was just hurt |
| Outfoxed | own fox kills the mob that last hurt the owner or that the owner last hurt |
| [Armed and Fluffy](#spoiler) | like Outfoxed, with a weapon in the fox's mouth: sword, spear, axe or mace (`#minecraft:enchantable/weapon`) |
| [Saved by the Tail](#spoiler) | own fox kills the mob that last hurt the owner while the owner has 3 hearts or less |
| [Nine Lives?](#spoiler) | a totem of undying in the mouth of own fox saves its life while the owner is online |
| Toss a Coin to Your Fox | own foxes kill 50 hostile mobs, counted in the Hostiles Defeated by Foxes statistic |
| Helm's Deep | win a raid with a living own fox not on *Sit* within 32 blocks |

### Statistics
Rows in the vanilla statistics menu, counted since the mod was installed

| statistic | when it grows |
|-|-|
| Foxes Patted | a counted petting of any fox |
| Foxes Tamed | taming by feeding |
| Taming Attempts | any taming feeding |
| Kits Born | a tamed kit is born to the player |
| Kits Raised | own kit grows up while the owner is online |
| Hostiles Defeated by Foxes | own fox kills a hostile mob while the owner is online |

## Config
### Server
`config/foxyfriends.json`, applied to all loaded foxes with `/foxyfriends reload`

| key | default | range | description |
|-|-|-|-|
| `wander_hunting` | `true` | bool | tamed foxes hunt in *Wander*, wild ones always hunt |
| `wild_tame_chance` | `0.1` | 0–1 | chance to tame a wild fox per feeding |
| `tamed_max_health` | `25.0` | 1–1024 | health of a tamed fox |
| `tamed_attack_damage` | `3.0` | 0–2048 | attack damage of a tamed fox |
| `wounded_instead_of_death` | `true` | bool | a tamed fox is wounded instead of dying |
| `regen_amount` | `1.0` | 0–1024 | health per regeneration |
| `regen_interval_ticks` | `600` | 1–72000 | ticks between regenerations |
| `regen_calm_ticks` | `200` | 0–72000 | ticks without damage before regeneration starts |
| `new_species` | `true` | bool | new fox species and albinos, spawning changes after rejoining the world |

### Client
`config/foxyfriends-client.json`

| key | default | description |
|-|-|-|
| `health_actionbar` | `true` | own fox's health above the hotbar |

### Config screen
Mod Menu --> FoxyFriends, needs Mod Menu and YACL, in singleplayer changes apply right away, on a dedicated server only the local file changes

## Chat commands
| command | access | description |
|-|-|-|
| `/foxyfriends reload` | operators level 2+ | reloads `config/foxyfriends.json` |

The fox's owner is available to vanilla commands via `on owner`, for example `/execute as @e[type=fox] on owner run ...`

## Data pack tags
| tag | purpose | default |
|-|-|-|
| `#foxyfriends:fox_taming_food` | taming food | raw chicken, rabbit, cod, salmon, tropical fish |
| `#foxyfriends:fox_healing_food` | healing food | raw and cooked meat and fish, sweet and glow berries |
| `#foxyfriends:fox_revive_food` | food that revives a wounded fox | golden apple, enchanted golden apple |
| `#foxyfriends:fox_wont_attack` | mobs tamed foxes never attack | creeper, ghast, happy ghast, armor stand, iron golem, warden, ravager, wither, ender dragon, elder guardian |
| `#foxyfriends:spawns_corsac_foxes` | biomes where an appearing fox becomes a dune fox | desert, `#minecraft:is_savanna` |
| `#foxyfriends:spawns_cherry_foxes` | biomes where an appearing fox becomes a bubblegum fox | cherry grove |
| `#foxyfriends:spawns_bengal_foxes` | biomes where an appearing fox becomes a spice fox | sparse jungle |
| `#foxyfriends:spawns_silver_foxes` | biomes where an appearing fox becomes a silver fox with a 5% chance | `#minecraft:is_taiga` |
| `#foxyfriends:fox_prey` | fox prey for Fantastic Mr. Fox | chicken, rabbit, cod, salmon, tropical fish, pufferfish |
| `#foxyfriends:fox_treasures` | treasures from the fox's mouth for a hidden advancement | emerald, diamond, gold ingot, netherite ingot and scrap, amethyst shard, rabbit's foot, emerald, diamond, gold and netherite blocks |
| `#foxyfriends:fox_armor` (items) | fox armor | all 6 materials |
| `#foxyfriends:fox_armor` (enchantments) | enchantments only for fox armor | Fast and Furry-ous, Mousing, Just Keep Swimming, Thick Fur, Healing Factor |

The mod adds to vanilla tags

| tag | what is added |
|-|-|
| `minecraft:piglin_loved` | golden fox armor |
| `minecraft:cauldron_can_remove_dye` | leather fox armor |
| `minecraft:freeze_immune_wearables` | leather fox armor |
| `minecraft:foxes_spawnable_on` | sand |
| `minecraft:enchantable/chest_armor`, `enchantable/durability`, `enchantable/equippable` | `#foxyfriends:fox_armor` |
| `minecraft:non_treasure`, `minecraft:double_trade_price` (enchantments) | `#foxyfriends:fox_armor` |

## Compatibility
Jade and other mods showing a pet's owner - tamed foxes implement vanilla `OwnableEntity`

PatPat - takes over sneak + right-click, petting and taking the mouth item don't work, fix - add foxes to PatPat's ignore list or give it another key

Mod Menu, YACL - config screen
