package dev.pane

import net.fabricmc.loader.api.FabricLoader
import org.slf4j.LoggerFactory
import java.nio.file.Files

/** Keys renamed (key.<mod id>.<action>): their bindings in options.txt carried over, before the game reads them. */
object KeyNames {
    private val LOG = LoggerFactory.getLogger("pane")

    /** Old name to new: each binding moves once, unless the new name already has one. Call before registering. */
    fun rename(vararg names: Pair<String, String>) {
        runCatching {
            val options = FabricLoader.getInstance().gameDir.resolve("options.txt")
            if (!Files.exists(options)) return
            var lines = Files.readAllLines(options)
            var changed = false
            for ((old, new) in names) {
                val from = "key_$old:"
                val to = "key_$new:"
                if (lines.none { it.startsWith(from) } || lines.any { it.startsWith(to) }) continue
                lines = lines.map { if (it.startsWith(from)) to + it.removePrefix(from) else it }
                changed = true
            }
            if (changed) Files.write(options, lines)
        }.onFailure { LOG.warn("Could not carry key bindings over: {}", it.toString()) }
    }
}
