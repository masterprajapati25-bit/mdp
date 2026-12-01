# MasterWeapons 1.1.0 source project

Paper plugin source project (not a compiled JAR). Build with Maven and test on a staging server before production.

## Commands
- `/smpstart` — admin-only, one-time start.
- `/mw giveall` — admin receives all seven weapons.
- `/weaponsgui` — opens the weapon overview GUI.

## Elimination / revival-head source feature
- Death counter is tracked per player. On death 3, the player is banned by name and a marked player head is dropped.
- Placing that marked head pardons/unbans its owner and resets in-memory death tracking, allowing rejoin.
- Revival only reacts to a head carrying the plugin's persistent marker.

## Existing source features
- Base health set to 3 hearts after SMP starts.
- Seven weapon items and bundled resource-pack textures/models.
- Custom enchantment levels and held-item effects defined in source.
- Weapons are removed from ordinary death drops and returned after respawn until elimination.

## Verification notes
- Not compiled: Maven is not installed in this environment.
- Source/API calls have not been compile-tested or server-tested.
- `pom.xml` currently targets Paper 1.21.4, not the requested 26.x versions.
- Resource pack model mappings are experimental and not validated in a running client.
- Head placement revive flow needs server testing, particularly skull owner profile behavior and offline players.
