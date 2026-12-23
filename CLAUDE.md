# Pane

The shared look of Parley (`../parley`) and the Skynet mods (`../skyblocknet-economy`): `Theme` tokens, flat
panels, hand-drawn controls, popup menus, dialogs, pixel icons, players' faces, and a settings kit that replaces
Cloth Config. Client library mod: Fabric, Minecraft 1.19.2, 1.20.1, 1.21.1, 1.21.11 and 26.4.1 from one source tree (Stonecutter),
Mojang names, Kotlin. Depends on nothing but Fabric.

Brand and design system: https://claude.ai/artifact/6RqCf1CHdVzaHbAKCY2mgw

## Build

```sh
./gradlew build                                   # Pane alone, every game version, with the settings kit's tests
./gradlew :26.4.1:build                           # one version: versions/26.4.1/build/libs/
cd ../parley && ./gradlew build                   # then both users: a change here is a change for them
cd ../skyblocknet-economy && ./gradlew build
```

- **Versions.** `stonecutter.properties.toml` lists them (Fabric API, the range the jar says it runs on);
  `build.mc.gradle.kts` builds each into `versions/<version>/`. `src/` is written for 1.20.1 (the `vcsVersion`, and
  `stonecutter active` in `stonecutter.gradle.kts`): keep it there when committing. Code another version needs sits
  in comment blocks, `//? if >=1.21.9 {` ... `/*...*///?} else {` ... `//?}`, its inactive side commented out.
- **The same API everywhere.** Pane's and its users' code is written against 1.20.1. Where the game differs:
  `compat/GuiGraphics` is 1.20.1's `GuiGraphics` on 1.19.2's `PoseStack`, on 1.21.11's and on 26's
  `GuiGraphicsExtractor` (Stonecutter points the import there, `stonecutter.gradle.kts`); `PaneScreen` is a `Screen`
  with 1.20.1's `render` and numeric mouse and key methods; `TextBox` the same for `FlatField` and `FlatArea`;
  `Input` the modifier keys, the held mouse button, the open screen and key bindings (`matches`); `Boxes` the
  game's own `EditBox` (`focus`, `press`, `type`); `FlatButton.tooltip`; `Ids.vanilla` a game resource id. A screen
  extends `PaneScreen`, never `Screen`. Version blocks stay in these and in the few places that need the game's own
  types; new code uses them rather than adding blocks.
- skyblocknet-economy takes this folder in as its `:pane` project with `build.gradle`: the 1.20.1 build of `src/`
  as it is. So `build.gradle` names its plugins without versions (they are in the build that takes it in), and
  nothing in it knows Stonecutter. Parley's own multi-version build uses each version's jar from `mavenLocal()`:
  `./gradlew publishToMavenLocal` here after a change (and see Parley's CLAUDE.md for Loom's cached copy).
- To see a change in the game, build and install from `../skyblocknet-economy` (`dev/reload.sh`); a new class or
  field needs the game restarted, hot swap only changes method bodies.
- Commit Pane before a user of what is new in it: Parley and the economy build against the checkout beside them.

## Rules

- **Nothing here knows a mod's features.** Pane draws; what a feature means stays in its mod. A control two screens
  need belongs here, so the mods draw none by hand.
- `Theme` tokens are the only colors: surfaces (`PANEL`, `CARD`, `RAISED`, `FIELD`, `HOVER`, `TRACK`), text (`TEXT`,
  `MUTED`, `FAINT`), `ACCENT` (Parley's), `DANGER` (under the mouse on what deletes), and hues named by color (`GOLD`, `RED`, `PURPLE`, `TEAL`, `GREEN`,
  `CYAN`, `YELLOW`, `ORANGE`, `AMBER`), each one's KDoc saying which mod or kind of stat it is for.
- `Theme.gameLook` (a hook a mod sets) turns the shared controls to the game's own look: text boxes black in a line,
  beveled buttons, menus as tooltips. A new control draws both: ask it, or go through `Theme.field`, `button`, `box`.
- `Theme.panel` is a panel on a screen; `Theme.card` the same look for something over the game (a HUD timer, a toast).
  Keep both names: callers say which they draw.
- What only one mod draws stays in that mod, not here: the HUD timer cards and rings, `HudAnchor` and the trader's
  face live in the economy's `core`, its stat rows in `bot`. `Fmt` (money, durations), `Vignette` and `Confirm` are
  here because two of the Skynet mods use each and they share nothing else; Parley uses none of the three.
- Data in `<game dir>/pane/` (only `faces.json`, the skins looked up for players not in the player list).
- Kotlin, ktlint_official style, `java`/`javax`/`kotlin` imports last; nothing runs ktlint yet and lines go to about
  160 columns. No migration code. No em dash in UI text, comments or commit messages. KDoc in the codebase's voice:
  what a thing is, as a phrase, and why when it isn't obvious.

## Components

Each is used the same way: a hand-drawn screen draws them each frame, at the place it computes that frame.

- `Theme`: colors, `panel`/`card` (flat, an owner's 2px stripe), `heading`, `box`, `button`, `fit` (cut text to a
  width with "…"), `big` (scaled text), `alpha`.
- `Hits`: a screen's click regions for this frame, the last added on top. `clear` it at the start of each frame,
  draw controls through it (`button`, `icon`: a `PixelIcon` as a square button or toggle) or `add` a region, and
  `click` it from `mouseClicked`.
- `ScrollBar`: a column's scroll offset and the thin bar on its right edge, dragged or clicked to jump. Each frame:
  `place(top, bottom, content)`, then `render`; `press` from `mouseClicked`, `by` from the wheel.
- `FlatField`: a text field that draws its own box and focus line; `place` it each frame; `clearable` for a cross.
- `FlatArea`: the many-line kin, as tall as its text from `minLines` to `maxLines`; its width is fixed when made.
- `FlatButton`: as a widget, for screens built of vanilla widgets; an `ItemStack` for an icon before its label,
  `primary`, `picked` (a tab in use).
- `Icon`: a 16px icon (`Icon.of(item)`), as toasts and HUD cards take one.
- `PopupMenu`: the right-click menu, one open at a time, drawn and clicked in screen coordinates; a title (what it is
  about) small at its top inside it, `Item(checked = ...)` toggles, `danger` items in red, `PopupMenu.sub` a menu to
  the side, `separator()`, the game's tooltip frame in `Theme.gameLook`. At most 220 wide: longer labels are cut.
- `Ask` (the game's yes/no screen, then back), `Confirm` (a second click within a few seconds).
- `PixelIcon`: 9×9 one-color icons drawn at whole scales; a game item stands for anything that is an item.
- `Slots`: vanilla-textured inventory slots, `face(name)` for a player's face (skin from the server, else `Faces`).

## Settings kit (`dev.pane.settings`)

Mods' settings screens, in place of Cloth Config. A mod describes its settings with the DSL
(`settings(title, color, model, defaults) { page { section { toggle(...); choice(...); slider(...); text(...);
regex(...); number(...); swatches(...); action(...); custom(...); lines(...); entries(...) } } }`), its rows bound to
its config by property (`Config::field`), reset to a defaults object. `SettingsScreen` shows one mod's or several (a
hub): pages in a sidebar that scrolls, a section's rows on a card, of a description only its first sentence (all of it on
hovering the row, so put what matters first), search over every row (typing anywhere searches), a changed row marked with the accent's
2px stripe and a reset, a row's `tag` a small colored word after its label (Parley marks what sends something with
it). Changes apply at once (`onChange`); `onSave` on closing. The model (`Setting.kt`,
`Settings.kt`) is tested without the game (`SettingsTest`); keep new logic testable the same way.
