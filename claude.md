# Claude Instructions for Better Shield PvP

## Project Context
- **Type**: Minecraft Mod (Java Edition)
- **Mod Loader**: Fabric
- **Minecraft Version**: 1.21.11
- **Java Version**: 21
- **Mapping**: Yarn

## Coding Standards
- Prioritize Data Generation over manual JSON editing for items, blocks, and recipes.
- Use Data Components for item NBT handling (1.20.5+).
- Follow official Minecraft naming conventions.
- Keep mixins minimal; prefer events and delegation.

## Directory Structure
- `/src/main/java/beadu/mm/better-shield-pvp/` - Source code
- `/src/main/resources/assets/better-shield-pvp/` - Textures, models, lang
- `/src/client/java/beadu/mm/better-shield-pvp/` - Source code for client
- `/src/client/resources/assets/better-shield-pvp/` - Textures, models, lang for client

## Commands
- **Build**: `./gradlew build`
- **Run Client**: `./gradlew runClient`
- **Gen Data**: `./gradlew runData`

## Best Practices
- Always check if a mixin is necessary before creating one.
- Ensure all items have LANG entries in `en_us.json`.
- When in doubt, check the fabric documentation (https://docs.fabricmc.net/develop/)