# TC Wings 1.12.2

Forge 14.23.5.2860; Java 8 target.

TC Wings is a focused port/adaptation of the wing functionality. Other accessory
items/content from the source project are not included; this project retains the
wing items.

## Equipping wings

Craft one wing item together with one chestplate in a crafting grid to attach
the wings to that chestplate. The chestplate keeps its normal armor properties.
To remove the attachment, craft the winged chestplate with shears; the shears
take durability damage.

## Flight

Holding Jump while airborne consumes wing-specific powered-flight time.
Releasing Jump after powered flight is exhausted allows normal falling; holding
Jump after exhaustion enters a controlled glide. Landing refills the shared
flight fuel. Switching wing types in midair does not grant fresh fuel: remaining
fuel is retained and capped if the newly equipped wings have a shorter maximum
duration.

Only Betsy's Wings and Nebula Mantle can hover (Sneak + Jump), as in Terraria.
Flight duration values are in `WingFlightLogic.stats()` and are listed with
their seconds equivalents in `CREDITS_AND_MODIFICATIONS.txt` (20 game ticks =
1 second).

Flight uses explicit client key-state packets and server-side player tick
processing. Horizontal movement accelerates relative to player yaw and is
capped per wing tier. Inventory icons use the Terraria item sprites supplied
with the assets, rather than the 3D back-model texture.

## Build

Build with JDK 8: `gradlew.bat build`.

This source package has not been compiled or game-tested as part of preparing
this credits update.

## Configuration

`flight.loseFlightPowerOnHit` is read during mod startup. After changing it,
fully restart Minecraft. When disabled, TCWings will not deplete flight fuel
on damage; normal Minecraft damage knockback can still affect movement.

## Credits and asset licensing

See `CREDITS_AND_MODIFICATIONS.txt` and `ASSET_ATTRIBUTION.txt`.

- Westernat — Terra Curio.
- Deivisss — Wing Models.
