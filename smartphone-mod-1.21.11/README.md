# Smartphone (Fabric, Minecraft 1.21.11)

Press **K** (rebindable in Controls) to open a client-side phone. No item needed.
Other players who also have the mod see the phone floating in front of you while it is open.
This is the 1.21.11 port of the 26.2 version.

## Build
- Easiest: push this folder to GitHub; the Actions tab builds it and gives you `smartphone-jar`.
  Use the jar that does NOT end in `-sources` or `-dev`.
- Locally: JDK 21 + Gradle 9.x, `gradle wrapper`, then `./gradlew build` or `./gradlew runClient`.
- Put the jar in `mods/` with Fabric API 0.141.x for 1.21.11. For others to see your phone, install it on the
  **server** too (it relays open/close). Without it on the server the phone works only for you.

## Differences from the 26.2 version
- Build: `net.fabricmc.fabric-loom-remap` + `mappings loom.officialMojangMappings()` + `modImplementation`
  (1.21.11 is still obfuscated; 26.1+ uses the no-remap plugin). Java 21 instead of 25.
- GUI: immediate-mode `GuiGraphics` (`render`, `renderBackground`, `drawString`) instead of `GuiGraphicsExtractor`.
- Networking: `PayloadTypeRegistry.playC2S()/playS2C()`. Keybind: `KeyBindingHelper` + `InputConstants.Type.KEYSYM`.
- Current screen is `mc.screen`.
- Same in both: `Identifier` (already renamed in 1.21.11), `Item.Properties.setId`, item model `items/phone.json`, the
  submit pipeline, mouse/key event objects.

## Not yet verified (written without the 1.21.11 jar - I could not compile here)
- Loom plugin version `1.14-SNAPSHOT` (plugin id itself is from Fabric's 1.21.11 docs).
- Drawing calls, all in `client/Ui.java`.
- Phone on other players: `client/PhoneWorldRender.java` + `mixin/LivingEntityRendererMixin.java` + `smartphone.mixins.json`
  (`state.id`, `state.bodyRot`, `state.lightCoords`, `CameraRenderState` package, `ItemStackRenderState.submit`).
  If these fail to compile, delete those two Java files, the `mixins` entry in fabric.mod.json and the mixin json;
  the keybind, phone, messaging and networking keep working, you just do not see others' phones.
- Floating-phone position: RIGHT/UP/FORWARD/SCALE at the top of PhoneWorldRender.
