# Marvel Fusion SMP 1.2.0

Paper plugin source project targeting Java 25 and the configured Paper API dependency.

## Commands
- `/fusion powerballs <player>` — admin gives the five custom Powerballs.
- `/fusion book thunder 255` — admin gives the custom Thunder 255 enchanted book.
- `/heart create world <name>` — creates or loads a separate NORMAL world and teleports all online players there.

## Thunder 255
The book is a custom enchanted-book item. Apply it to a weapon in an anvil. On a successful player melee hit, the plugin calls Bukkit's normal `strikeLightning` at the target. It works in clear weather and uses vanilla lightning visuals. A short server-protection cooldown prevents rapid repeat strikes.

## Ritual prototype
Right-click a Beacon with a Powerball to place a floating marker, or right-click the center Diamond Block with the Warrior Powerball. This is a placement prototype only: it does not yet validate the complete five-position structure, consume/award a Fusion Heart, or unlock the dimension automatically. The Heart world command is currently a separate admin command.

## Build
Requires JDK 25 and Maven:
`mvn clean package`

Output: `target/MarvelFusionSMP-1.2.0.jar`

## Compatibility note
The Paper API coordinate `26.2.build.135` and `api-version: 26.2` are configured from the requested target but were not remotely resolved or compiled in this environment. Verify against the exact Paper 26.2 build before deploying. Back up your server before testing.
