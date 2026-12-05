# God-Eye (Fabric, client-only, Minecraft 1.21.11, Mojang mappings)

Modules: KillAura, AutoMace, Speed, Strafe, ESP (glow), SuperBow. Menu: Right Shift or Insert in-game (no screen open), or the chat command /godeye. Config: config/godeye.json.

Build:
1. Fill loom_version, loader_version, fabric_version in gradle.properties from https://fabricmc.net/develop (1.21.11).
2. Generate the wrapper once: `gradle wrapper` (or copy gradlew + gradle/ from the official Fabric template).
3. `./gradlew build` (Windows: `gradlew.bat build`) -> build/libs/god-eye-1.0.0.jar
Put the jar and Fabric API into mods/.

Build on GitHub without installing anything: upload this folder to a new repository (the .github/workflows/build.yml file must be included),
open the Actions tab, run "build", then download the "god-eye-jar" artifact. gradle-version "current" is not verified against Loom for 1.21.11;
if the build fails on a Gradle version error, use the Gradle version from the official Fabric template for 1.21.11.
