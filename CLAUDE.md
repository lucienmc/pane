# Pane

The shared look of the Skynet mods and Parley: `Theme` tokens, flat panels, `FlatButton`, `IconButton`, `FlatField`,
popup menus, dialogs, `PixelIcon`, `Fmt`, `KeyNames`, players' faces. Fabric, Minecraft 1.20.1, Mojang mappings,
Kotlin (ktlint_official). Depends on nothing but Fabric.

Brand and design system: https://claude.ai/artifact/6RqCf1CHdVzaHbAKCY2mgw

## Settings kit (`dev.pane.settings`)

Mods' settings screens, in place of Cloth Config: a mod describes its settings with the DSL (`settings(...) { page {
section { toggle(...); choice(...); slider(...); text(...); regex(...); number(...); swatches(...); action(...);
custom(...); lines(...); entries(...) } } }`), its rows bound to its config by property (`Config::field`), reset to a
defaults object. `SettingsScreen` shows one mod's or several (a hub): pages in a sidebar, search over every row
(typing anywhere searches), a changed row marked with the accent's 2px stripe and a reset. Changes apply at once
(`onChange`); `onSave` on closing. The model (`Setting.kt`, `Settings.kt`) is tested without the game.

Used from `../parley` and `../skyblocknet-economy`, which take this folder in as their `:pane` project. So
`build.gradle` names its plugins without versions (they are in `settings.gradle`, used only when Pane is the root),
and a change here is a change for both: build them too.

```sh
./gradlew build
```
