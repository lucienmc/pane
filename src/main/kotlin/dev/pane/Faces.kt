package dev.pane

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.mojang.authlib.GameProfile
import com.mojang.authlib.properties.Property
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.Minecraft
import net.minecraft.client.resources.DefaultPlayerSkin
import net.minecraft.core.UUIDUtil
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.block.entity.SkullBlockEntity
import org.slf4j.LoggerFactory
import java.nio.file.Files
import java.nio.file.Path
import java.util.UUID

/**
 * Players' skins, for their faces. Someone in the player list has theirs from the server; anyone else's is
 * looked up from Mojang once, and what it found is kept in skynet/faces.json, so the next session draws them at
 * once without asking again. The skin images themselves are in the game's own skin cache. A kept skin older
 * than three days is drawn, and looked up again behind it.
 */
object Faces {
    private class Saved(val id: String?, val value: String, val signature: String?, val at: Long)

    private const val STALE_MS = 3 * 24 * 60 * 60_000L
    private const val SAVE_MS = 30_000L
    private const val TEXTURES = "textures"

    private val locations = HashMap<String, ResourceLocation>()
    private val looking = HashSet<String>()
    private var saved: HashMap<String, Saved>? = null
    private var dirty = false
    private var savedAt = 0L

    fun skin(name: String): ResourceLocation {
        val key = name.lowercase()
        locations[key]?.let { return it }
        val mc = Minecraft.getInstance()
        // yourself: your own skin, however the server lists you
        val me = mc.player
        if (me != null && name.equals(mc.user.name, ignoreCase = true)) return me.skinTextureLocation
        // in the player list: the skin the server gave the game. Asked each time, never kept here: until it
        // has loaded the player list answers with the default skin
        val info = mc.connection?.onlinePlayers?.firstOrNull { it.profile.name.equals(name, ignoreCase = true) }
        if (info != null) {
            remember(key, info.profile)
            return info.skinLocation
        }
        val kept = saved()[key]
        if (kept != null) {
            val location = mc.skinManager.getInsecureSkinLocation(profile(name, kept))
            locations[key] = location
            if (System.currentTimeMillis() - kept.at > STALE_MS) lookUp(name)
            return location
        }
        lookUp(name)
        return DefaultPlayerSkin.getDefaultSkin(UUIDUtil.createOfflinePlayerUUID(name))
    }

    private fun lookUp(name: String) {
        val key = name.lowercase()
        if (!looking.add(key)) return
        SkullBlockEntity.updateGameprofile(GameProfile(null, name)) { profile ->
            val mc = Minecraft.getInstance()
            mc.execute {
                if (remember(key, profile)) locations[key] = mc.skinManager.getInsecureSkinLocation(profile)
            }
        }
    }

    private fun profile(name: String, s: Saved): GameProfile {
        val id = s.id?.let { runCatching { UUID.fromString(it) }.getOrNull() }
        return GameProfile(id, name).also { it.properties.put(TEXTURES, Property(TEXTURES, s.value, s.signature)) }
    }

    /** Keeps the profile's skin, if it has one. True if it had. */
    private fun remember(key: String, profile: GameProfile): Boolean {
        val textures = profile.properties[TEXTURES].firstOrNull() ?: return false
        val saved = saved()
        val now = System.currentTimeMillis()
        val old = saved[key]
        if (old != null && old.value == textures.value && now - old.at < STALE_MS / 2) return true
        saved[key] = Saved(profile.id?.toString(), textures.value, textures.signature, now)
        dirty = true
        if (now - savedAt > SAVE_MS) save()
        return true
    }

    private val LOG = LoggerFactory.getLogger("pane")

    /** In the game folder's pane/; taken over from uikit/ or skynet/, where it was kept before. */
    private fun path(): Path? = runCatching {
        val game = FabricLoader.getInstance().gameDir
        val path = game.resolve("pane").resolve("faces.json")
        val old = listOf("uikit", "skynet").map { game.resolve(it).resolve("faces.json") }.firstOrNull { Files.exists(it) }
        if (!Files.exists(path) && old != null) {
            Files.createDirectories(path.parent)
            Files.copy(old, path)
        }
        path
    }.getOrNull()

    private fun saved(): HashMap<String, Saved> {
        saved?.let { return it }
        val loaded = HashMap<String, Saved>()
        val path = path()
        if (path != null && Files.exists(path)) {
            try {
                val type = object : TypeToken<HashMap<String, Saved>>() {}.type
                Gson().fromJson<HashMap<String, Saved>>(Files.readString(path), type)?.let { loaded.putAll(it) }
            } catch (e: Exception) {
                LOG.warn("Could not read {}: {}", path, e.toString())
            }
        }
        saved = loaded
        return loaded
    }

    fun save() {
        if (!dirty) return
        val path = path() ?: return
        dirty = false
        savedAt = System.currentTimeMillis()
        try {
            Files.createDirectories(path.parent)
            Files.writeString(path, Gson().toJson(saved()))
        } catch (e: Exception) {
            LOG.warn("Could not save {}: {}", path, e.toString())
        }
    }
}
