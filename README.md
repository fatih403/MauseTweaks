# Mause Tweaks 1.1.0

- Minecraft 1.21.4
- Fabric Loader 0.16.14+
- Java 21
- Default toggle key: **U** (change it in Options → Controls → Key Binds)

## Behavior
Press **U** to enable or disable the server-side cobweb helper. When enabled, left-clicking a cobweb performs a server-side raycast along the player's view direction (up to 3 blocks) and attacks the first eligible living entity found, while preventing the cobweb from breaking. Solid blocks stop the ray.

This is not an anti-cheat bypass and does not guarantee that a server will accept an attack. Server rules, reach, protection plugins, and anti-cheat checks remain authoritative. Install the mod on the server and on the client; the client sends the toggle state to the server.

## Build
Run `gradle build`. The JAR is generated in `build/libs/`.
