# Pane

The shared look of the Skynet mods and Parley: `Theme` tokens, flat panels, `FlatButton`, `IconButton`, `FlatField`,
popup menus, dialogs, `PixelIcon`, `Fmt`, players' faces. Fabric, Minecraft 1.20.1, Mojang mappings,
Kotlin (ktlint_official). Depends on nothing but Fabric.

Brand and design system: https://claude.ai/artifact/6RqCf1CHdVzaHbAKCY2mgw

## Components

Use these rather than drawing a control by hand in a screen; a control two screens need belongs here.

- `Theme`: colors, `panel`/`card` (flat, an owner's 2px stripe), `heading`, `box`, `button`, `fit`, `big`.
- `Hits`: a hand-drawn screen's click regions for this frame (last added on top), and the controls that add their
  own: `button`, `icon` (a `PixelIcon` as a square button or toggle). Clear it each frame,
  `click` it from `mouseClicked`.
- `ScrollBar`: a column's scroll and the thin bar on its right edge, dragged or clicked; `place` it each frame.
- `FlatField`: a text field that draws its own box and focus line; `place` it each frame; `clearable` for a cross.
- `FlatArea`: the many-line kin, as tall as its text from `minLines` to `maxLines`; its width is fixed when made.
- `FlatButton`, `IconButton`: as widgets, for screens built of widgets.
- `PopupMenu`: the right-click menu, one open at a time; `Item(checked = ...)` toggles, `PopupMenu.sub` a menu to the side.
- `Ask` (a dialog), `Confirm` (a second click for what can't be undone), `PixelIcon`, `Slots.face`.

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
