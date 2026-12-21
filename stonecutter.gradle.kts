plugins {
    id("dev.kikugie.stonecutter")
    id("org.jetbrains.kotlin.jvm") apply false
}

// The version src/ is written for. Switch back to 1.20.1 before committing: build.gradle builds src/ as it is.
stonecutter active "1.20.1"

stonecutter parameters {
    replacements {
        string(current.parsed >= "1.21.11") {
            replace("ResourceLocation", "Identifier")
        }
        regex(current.parsed >= "1.21.11") {
            replace("import net\\.minecraft\\.Util\\b", "import net.minecraft.util.Util", "import net\\.minecraft\\.util\\.Util\\b", "import net.minecraft.Util")
        }
        // Kotlin draws with 1.20.1's GuiGraphics; where the game's is not that, with Pane's (dev.pane.compat)
        regex(current.parsed < "1.20" || current.parsed >= "1.21.6") {
            include("**/*.kt")
            replace(
                "import net\\.minecraft\\.client\\.gui\\.GuiGraphics\\b", "import dev.pane.compat.GuiGraphics",
                "import dev\\.pane\\.compat\\.GuiGraphics\\b", "import net.minecraft.client.gui.GuiGraphics",
            )
        }
    }
}
