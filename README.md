# GOD TRINITY MACE — Paper plugin

A cosmetic-only three-form relic for Paper 1.21.11. It does **not** deal damage,
apply combat buffs, summon damaging lightning, or alter normal combat.

## Features
- `/godtrinity give` — give yourself the relic.
- `/godtrinity give <player>` — give an online player the relic.
- Sneak + right-click the relic to cycle forms.
- Right-click to play the selected particle/sound effect.
- Four-second per-player cooldown.
- The relic is an Amethyst Shard, so it is a visual collectible rather than a usable mace.

## Build
Requirements: Java 21 and Maven.

From this folder, run:
```bash
mvn package
```
The plugin JAR will be created at:
`target/GodTrinityMace-1.0.0.jar`

## Install
1. Build the JAR with the command above.
2. Stop your Paper server.
3. Put the JAR in the server's `plugins` folder.
4. Start the server.
5. As an operator, run `/godtrinity give`.

If your Paper build does not resolve the `1.21.11-R0.1-SNAPSHOT` API, update the
Paper API version in `pom.xml` to the exact API version published for your server build.
