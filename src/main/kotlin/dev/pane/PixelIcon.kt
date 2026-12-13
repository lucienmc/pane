package dev.pane

import net.minecraft.client.gui.GuiGraphics

/**
 * The Skynet mods' 9×9 pixel icons: one color (the feature's) plus white, drawn at a whole scale only (1× is 9px).
 * Items from the game stand for things that are items; these for the rest.
 */
enum class PixelIcon(val color: Int, private vararg val rows: String) {
    CROPPERS(Theme.MONEY, "....#....", "...###...", "..#.#.#..", "....#....", ".#..#..#.", "..#.#.#..", "...###...", "....#....", "..#####.."),
    ISLANDS(Theme.MONEY, ".........", "...ww....", "..wwww...", "...ww....", "#########", ".#######.", "..#####..", "...###...", "....#...."),
    MONEY(Theme.MONEY, "..#####..", ".#.....#.", "#..www..#", "#..w....#", "#..www..#", "#....w..#", "#..www..#", ".#.....#.", "..#####.."),
    ARENA(Theme.ARENA, "..#####..", ".#######.", "#########", "##w###w##", "#########", ".##.#.##.", "..#####..", "..#.#.#..", "........."),
    ALERTS(Theme.TIME, "....#....", "...###...", "..#####..", "..#####..", "..#####..", ".#######.", "#########", "...www...", "....w...."),
    DMS(Theme.DM, ".........", "#########", "##.....##", "#.#...#.#", "#..#.#..#", "#...#...#", "#.......#", "#########", "........."),
    CHAT(Theme.ACCENT, ".........", "#########", "#.......#", "#.wwww..#", "#.......#", "#.wwwww.#", "#########", ".##......", ".#......."),
    CHANNELS(Theme.INFO, "..#...#..", "..#...#..", "#########", "..#...#..", "..#...#..", "#########", "..#...#..", "..#...#..", "........."),
    FILTER(Theme.WARN, "#########", ".#######.", "..#####..", "...###...", "...###...", "...###...", "...###...", "....#....", "........."),
    TRANSLATE(Theme.BOT, "..###....", ".#...#...", ".#####...", ".#...#...", ".#...#...", ".....www.", "....w...w", "....w...w", ".....www."),
    LOOK(Theme.MUTED, "#########", "#wwwwwww#", "#########", "#.......#", "#.......#", "#.......#", "#.......#", "#########", "........."),
    SERVERS(Theme.MONEY, "#########", "#.......#", "#.ww..#.#", "#########", "#.......#", "#.ww..#.#", "#########", "....#....", "..#####.."),
    SETTINGS(Theme.MUTED, "...#.#...", ".#######.", "..#...#..", "##.www.##", ".#.w.w.#.", "##.www.##", "..#...#..", ".#######.", "...#.#..."),
    ;

    /** At [x], [y], [scale] pixels a dot; in [color] in place of its own, as for a picked or faded one. */
    fun draw(g: GuiGraphics, x: Int, y: Int, scale: Int = 1, color: Int = this.color) {
        for ((row, line) in rows.withIndex()) {
            for ((col, ch) in line.withIndex()) {
                val c = when (ch) {
                    '#' -> color
                    'w' -> Theme.TEXT
                    else -> continue
                }
                val px = x + col * scale
                val py = y + row * scale
                g.fill(px, py, px + scale, py + scale, c)
            }
        }
    }

    companion object {
        const val SIZE = 9
    }
}
