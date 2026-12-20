# StarMod — NeoForge Minecraft Mod

## Project Information

- Target Minecraft version: 1.21.0
- Mod Loader: NeoForge
- Language: Java 21
- IDE: IntelliJ IDEA
- Build System: Gradle
- Gradle Plugin: Use the existing project's ModDevGradle or NeoGradle configuration.
- Mod ID: dreamrecords
- Package: cn.liu__.Dream Records

## Core Development Rules

- This project uses NeoForge, NOT Fabric or Forge.
- Never use Fabric API, Fabric Loader, Fabric Loom, Fabric entrypoints, or Fabric-specific classes.
- Never mix Fabric, Forge, and NeoForge APIs.
- Always inspect the existing project structure before implementing features.
- Follow the Minecraft and NeoForge versions configured in the existing project.
- Do not silently upgrade Minecraft, NeoForge, Gradle, or Java versions.
- Use the mappings and dependency versions already configured in the project.
- Prefer documented NeoForge APIs and event systems.
- Use DeferredRegister and the appropriate NeoForge registration systems when registering items, blocks, entities, and other game content.
- Use the NeoForge event bus correctly.
- The main mod entrypoint must use the appropriate @Mod annotation.
- The mod ID in @Mod must match the ID in neoforge.mods.toml.
- Keep client-only code separate from common and server-side code.
- Do not reference client-only classes from dedicated server code.
- Follow the project's existing Java package structure and naming conventions.
- Preserve existing functionality when modifying code.

## Resources and Assets

- Use src/main/resources/META-INF/neoforge.mods.toml for mod metadata.
- Use assets/starmod for textures, models, and language files.
- Use data/starmod for recipes, loot tables, and other data resources.
- Keep resource identifiers and file paths consistent.
- Chinese translations should be provided where appropriate.

## Build and Testing

- After code changes, run gradlew.bat build.
- Read the actual compiler output and fix genuine errors.
- Use gradlew.bat runClient to test in-game functionality.
- Use runServer to verify dedicated server compatibility when appropriate.
- Never claim that a feature has been tested in-game unless it has actually been tested.
- Report which tests were completed and which still require manual verification.

## AI Workflow

- Before implementing a feature, inspect existing classes, resources, entrypoints, and dependencies.
- Consult the documentation and source code for the exact Minecraft and NeoForge versions.
- Use available MCP tools when they provide relevant version-specific information.
- Do not invent methods, classes, events, or registration APIs.
- Do not rewrite the entire project when a small targeted fix is sufficient.
- Explain important changes and list modified files.
- Reply to the user in Chinese.