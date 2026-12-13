# Pane

The shared look of the Skynet mods and Parley: `Theme` tokens, flat panels, `FlatButton`, `IconButton`, `FlatField`,
popup menus, dialogs, `PixelIcon`, `Fmt`, `KeyNames`, players' faces. Fabric, Minecraft 1.20.1, Mojang mappings,
Kotlin (ktlint_official). Depends on nothing but Fabric.

Brand and design system: https://claude.ai/artifact/6RqCf1CHdVzaHbAKCY2mgw

Used from `../parley` and `../skyblocknet-economy`, which take this folder in as their `:pane` project. So
`build.gradle` names its plugins without versions (they are in `settings.gradle`, used only when Pane is the root),
and a change here is a change for both: build them too.

```sh
./gradlew build
```
