# Splitty modpack

Farming, food, animals and biomes for two players on one PC. Minecraft 26.3, Fabric.

## Install (Fedora, Prism Launcher Flatpak)

Download `splitty-modpack.zip` from the [Releases page](https://github.com/iSaluki/splitty/releases) to
`~/Downloads`, close Prism, then run:

```sh
unzip -o ~/Downloads/splitty-modpack.zip -d ~ && ~/splitty-modpack/scripts/setup-fedora.sh --modpack
```

Start **Splitty Modpack** from the app menu. The script creates its own two instances (`SplittyPack-P1` and
`SplittyPack-P2`), so existing Splitty instances and worlds are left alone.

- `--seasons` also installs Homeostatic Seasons: biome colours and weather follow a 36-day year. Crops grow all
  year. Deserts, savannas, jungles and swamps stay green.
- `--shaders` also installs Iris. No shader pack is included and shaders start off.
- `--memory MB` sets the memory per game (default 6144).

Delightful and Hearth and Harvest can only be downloaded from CurseForge. The script uses the copies in any
Prism instance or `~/Downloads` (including inside a zip). If it can't find them, it shows the links and waits.

### Update

Close Prism and both games, then run this. Worlds, settings and mods you added yourself are kept.

```sh
curl -fL -o ~/Downloads/splitty-modpack.zip https://github.com/iSaluki/splitty/releases/latest/download/splitty-modpack.zip && unzip -qo ~/Downloads/splitty-modpack.zip -d ~ && ~/splitty-modpack/scripts/setup-fedora.sh --modpack --skip-system
```

If you use `--seasons` or `--shaders`, add them here too. Leaving one out removes its mod.

From a clone, run `./gradlew build` (JDK 25) first, then `scripts/setup-fedora.sh --modpack`.

## What's in it

Exact versions are pinned in [`mods.json`](mods.json).

| Wanted | In the pack |
|---|---|
| Farmer's Delight | Farmer's Delight Refabricated |
| Biomes O' Plenty | Biomes O' Plenty |
| Farmer's Delight x Biomes O' Plenty | Delightful, Chopper's Delight and `compat/` |
| Alex's Animals | Alex's Mobs Continued |
| Rustic Delight | Rustic Delight |
| Hearth and Harvest | Hearth and Harvest (Fabric port) |
| Brewin' and Chewin' | Brewin' and Chewin' (Fly) |
| Veggies Delight | ported here: `veggies-delight/` |
| Corn Delight | ported here: `corn-delight/` |
| Crabber's Delight | ported here: `crabbers-delight/`, without its coconuts |
| End's Delight | ported here: `ends-delight/` |
| Ocean's Delight | Ocean's Delight: Expanded |
| Nearby Delight, Easter's Delight | Nearby Delight, Easter's Delight |
| Aquaculture 2, Aquaculture Delight | Fish of Thieves and `compat/`. The originals are All Rights Reserved, so they can't be ported. |
| Fruits Delight | Fruitful Fun, and the berries and grapes in Hearth and Harvest. The original has about 150 classes and needs a library that isn't on Fabric 26.3. |

Also included:

- **Food:** Cultural Delights, Ube's Delight, More Delight, Storage Delight, My Nether's Delight Refabricated,
  Chef's Delight, Display Delight
- **World and events:** Towns and Towers, Dungeons and Taverns, Enhanced Celestials 2
- **Co-op:** Hardcore Revival
- **Interface:** Roughly Enough Items, AppleSkin, Jade, Mod Menu, Mouse Tweaks
- **Performance:** Sodium, Sodium Extra, Lithium, FerriteCore, EntityCulling, ImmediatelyFast
- **Player 2 only:** Controlify

## What `compat/` does

- **Delightful with Brewin' and Chewin'.** Delightful's keg recipes use an old format. Minecraft 26.3 treats
  an unreadable recipe as fatal, so New World hung on "Preparing for world creation". They're replaced with
  corrected ones.
- **Biomes O' Plenty wood.** Cabinets for all 14 woods, log and wood stripping on the cutting board (with tree
  bark), and salvaging of doors, signs and similar.
- **Fish of Thieves.** All ten fish can be cut into fillets, and work in every recipe that takes raw or cooked
  fish.
- **Alex's Mobs.** Catfish, flying fish, kangaroo meat and moose ribs can be cut, and count as fish or beef.
  Boiled emu egg counts as cooked egg.
- **Fruit.** Fruitful Fun, Fish of Thieves and Alex's Mobs fruit work in other mods' fruit recipes.
- **One keg.** Brewin' and Chewin's keg does everything Hearth and Harvest's did: wines, ciders, cheeses and
  pickles. Hearth and Harvest's can't be crafted any more, but ones you've already placed keep working, and one in
  your inventory can be crafted into the other.
- **Same food from different mods.** Butter, batter, cooking oil, tortillas, sausages, cherries, corn kernels,
  popcorn, salt, apple cider, jerky and boiled eggs work in each other's recipes.
- **One result per recipe.** A potato cuts into Rustic Delight slices, and a slice into More Delight cubes.
  Counters, cotton bales, corn crates, syrup cookies and tacos no longer share a recipe with something else.
- **Recipe lookup.** Kegs, casks, stomping, the vat, the oven and the baking mat have pages in Roughly Enough
  Items.
- **Recipe lookup with a controller.** Over the item list, each push of the right stick turns one page, and holding it
  repeats slowly. The default buttons are:

  | Button | In an inventory | On a recipe screen |
  |---|---|---|
  | Right stick | Turn the item list's page, with the cursor over it | Turn the page of whatever the cursor is over |
  | LB / RB | Previous or next page of the item list | Previous or next tab |
  | RT / LT | Recipes or uses of the item under the cursor | Next or previous page |
  | Y | Add or remove a favourite | Add or remove a favourite |
  | Start | Search with the on-screen keyboard | Search with the on-screen keyboard |
  | B | | Back |

- **Loot.** Lychee, which Fruitful Fun needs, kept every mod's additions to vanilla loot from loading: straw from
  grass, ham from pigs, tentacles from squid and so on. They work again.
- **Signs.** Placing Fruitful Fun's citrus and redlove signs on a wall or hanging them no longer fails.
- **Towns and Towers.** Keeps villages in Biomes O' Plenty's subtropics and tundra, which it would otherwise
  remove.
- **Homeostatic Seasons.** Snow doesn't cover crops or wild crops. The setup script also stops winter from freezing
  open water, which would dry out farms.
- **Item list and recipes with a controller.** Roughly Enough Items turned a page every frame while Player 2 held
  the right stick, and its recipe screen ignored the controller. Now each push turns one page and holding it
  repeats at a steady rate. The buttons, which can be changed in Controlify's settings:

  | Button | Over an item in the list | In a recipe screen |
  |---|---|---|
  | A / X | recipes / uses | the same, or click a button |
  | Y | add or remove favourite | the same |
  | Right stick | turn the list's pages | turn the recipes' pages |
  | LB / RB | turn the list's pages | previous / next tab |
  | LT / RT | uses / recipes (also over your own items) | previous / next page |
  | B | close | back |
  | Start | search with the on-screen keyboard | the same |
  | D-pad | jump to the next item or button | the same |

  With a recipe book open or in the creative inventory, LB and RB only turn the list's pages while the cursor is
  over the list. LT and RT keep working the recipe book's tabs.
- **Title screen.** Replaces the yellow splash texts with the pack's own, in `SplashManagerMixin.java`.

The mod licences apply to the mods. Veggies Delight is by mehdinoui, Corn Delight by KreloX and contributors,
Crabber's Delight by AlabasterLeking and End's Delight by FoggyHillside, all MIT; see each folder's `LICENSE`.
