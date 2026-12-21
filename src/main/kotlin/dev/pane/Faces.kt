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
import org.slf4j.LoggerFactory
import java.nio.file.Files
import java.nio.file.Path
import java.util.UUID
//? if <1.20.2 {
import net.minecraft.world.level.block.entity.SkullBlockEntity
//?} else if <1.21.9 {
/*import net.minecraft.world.level.block.entity.SkullBlockEntity
*///?} else {
/*import com.google.common.collect.ImmutableMultimap
import com.mojang.authlib.properties.PropertyMap
import net.minecraft.Util
import java.util.concurrent.CompletableFuture
*///?}

/**
 * Players' skins, for their faces. Someone in the player list has theirs from the server; anyone else's is
 * looked up from Mojang once, and what it found is kept in pane/faces.json, so the next session draws them at
 * once without asking again. The skin images themselves are in the game's own skin cache. A kept skin older
 * than three days is drawn, and looked up again behind it.
 */
object Faces {
    private class Saved(val id: String?, val value: String, val signature: String?, val at: Long)

    private const val STALE_MS = 3 * 24 * 60 * 60_000L
    private const val SAVE_MS = 30_000L
    private const val TEXTURES = "textures"

    /** Each kept skin's texture, asked each time it is drawn: the game gives the default one until it has loaded. */
    private val locations = HashMap<String, () -> ResourceLocation>()
    private val looking = HashSet<String>()
    private var saved: HashMap<String, Saved>? = null
    private var dirty = false
    private var savedAt = 0L

    fun skin(name: String): ResourceLocation {
        val key = name.lowercase()
        locations[key]?.let { return it() }
        val mc = Minecraft.getInstance()
        // yourself: your own skin, however the server lists you
        val me = mc.player
        if (me != null && name.equals(mc.user.name, ignoreCase = true)) return ownSkin(me)
        // in the player list: the skin the server gave the game. Asked each time, never kept here: until it
        // has loaded the player list answers with the default skin
        val info = mc.connection?.onlinePlayers?.firstOrNull { nameOf(it.profile).equals(name, ignoreCase = true) }
        if (info != null) {
            remember(key, info.profile)
            return listedSkin(info)
        }
        val kept = saved()[key]
        if (kept != null) {
            val location = skinOf(profile(name, kept))
            locations[key] = location
            if (System.currentTimeMillis() - kept.at > STALE_MS) lookUp(name)
            return location()
        }
        lookUp(name)
        return defaultSkin(UUIDUtil.createOfflinePlayerUUID(name))
    }

    private fun lookUp(name: String) {
        val key = name.lowercase()
        if (!looking.add(key)) return
        fetch(name) { profile ->
            val mc = Minecraft.getInstance()
            mc.execute {
                if (profile != null && remember(key, profile)) locations[key] = skinOf(profile)
            }
        }
    }

    // ---- the game's skins and profiles, which each game version asks differently

    //? if <1.20.2 {
    private fun ownSkin(me: net.minecraft.client.player.LocalPlayer): ResourceLocation = me.skinTextureLocation

    private fun listedSkin(info: net.minecraft.client.multiplayer.PlayerInfo): ResourceLocation = info.skinLocation

    private fun skinOf(profile: GameProfile): () -> ResourceLocation {
        val location = Minecraft.getInstance().skinManager.getInsecureSkinLocation(profile)
        return { location }
    }

    private fun defaultSkin(id: UUID): ResourceLocation = DefaultPlayerSkin.getDefaultSkin(id)

    private fun fetch(name: String, then: (GameProfile?) -> Unit) = SkullBlockEntity.updateGameprofile(GameProfile(null, name)) { then(it) }

    private fun nameOf(profile: GameProfile): String = profile.name

    private fun idOf(profile: GameProfile): UUID? = profile.id

    private fun textures(profile: GameProfile): Property? = profile.properties[TEXTURES].firstOrNull()

    private fun valueOf(p: Property): String = p.value

    private fun signatureOf(p: Property): String? = p.signature

    private fun profile(name: String, s: Saved): GameProfile {
        val id = s.id?.let { runCatching { UUID.fromString(it) }.getOrNull() }
        return GameProfile(id, name).also { it.properties.put(TEXTURES, Property(TEXTURES, s.value, s.signature)) }
    }
    //?} else if <1.21.9 {
    /*private fun ownSkin(me: net.minecraft.client.player.LocalPlayer): ResourceLocation = me.skin.texture()

    private fun listedSkin(info: net.minecraft.client.multiplayer.PlayerInfo): ResourceLocation = info.skin.texture()

    private fun skinOf(profile: GameProfile): () -> ResourceLocation {
        val lookup = Minecraft.getInstance().skinManager.lookupInsecure(profile)
        return { lookup.get().texture() }
    }

    private fun defaultSkin(id: UUID): ResourceLocation = DefaultPlayerSkin.get(id).texture()

    private fun fetch(name: String, then: (GameProfile?) -> Unit) {
        SkullBlockEntity.fetchGameProfile(name).thenAccept { then(it.orElse(null)) }
    }

    private fun nameOf(profile: GameProfile): String = profile.name

    private fun idOf(profile: GameProfile): UUID? = profile.id

    private fun textures(profile: GameProfile): Property? = profile.properties[TEXTURES].firstOrNull()

    private fun valueOf(p: Property): String = p.value()

    private fun signatureOf(p: Property): String? = p.signature()

    private fun profile(name: String, s: Saved): GameProfile {
        val id = s.id?.let { runCatching { UUID.fromString(it) }.getOrNull() } ?: UUIDUtil.createOfflinePlayerUUID(name)
        return GameProfile(id, name).also { it.properties.put(TEXTURES, Property(TEXTURES, s.value, s.signature)) }
    }
    *///?} else {
    /*private fun ownSkin(me: net.minecraft.client.player.LocalPlayer): ResourceLocation = me.skin.body().texturePath()

    private fun listedSkin(info: net.minecraft.client.multiplayer.PlayerInfo): ResourceLocation = info.skin.body().texturePath()

    private fun skinOf(profile: GameProfile): () -> ResourceLocation {
        val lookup = Minecraft.getInstance().skinManager.createLookup(profile, false)
        return { lookup.get().body().texturePath() }
    }

    private fun defaultSkin(id: UUID): ResourceLocation = DefaultPlayerSkin.get(id).body().texturePath()

    private fun fetch(name: String, then: (GameProfile?) -> Unit) {
        val resolver = Minecraft.getInstance().services().profileResolver()
        CompletableFuture.supplyAsync({ resolver.fetchByName(name).orElse(null) }, Util.backgroundExecutor()).thenAccept(then)
    }

    private fun nameOf(profile: GameProfile): String = profile.name()

    private fun idOf(profile: GameProfile): UUID? = profile.id()

    private fun textures(profile: GameProfile): Property? = profile.properties()[TEXTURES].firstOrNull()

    private fun valueOf(p: Property): String = p.value()

    private fun signatureOf(p: Property): String? = p.signature()

    private fun profile(name: String, s: Saved): GameProfile {
        val id = s.id?.let { runCatching { UUID.fromString(it) }.getOrNull() } ?: UUIDUtil.createOfflinePlayerUUID(name)
        return GameProfile(id, name, PropertyMap(ImmutableMultimap.of(TEXTURES, Property(TEXTURES, s.value, s.signature))))
    }
    *///?}

    /** Keeps the profile's skin, if it has one. True if it had. */
    private fun remember(key: String, profile: GameProfile): Boolean {
        val textures = textures(profile) ?: return false
        val saved = saved()
        val now = System.currentTimeMillis()
        val old = saved[key]
        val value = valueOf(textures)
        if (old != null && old.value == value && now - old.at < STALE_MS / 2) return true
        saved[key] = Saved(idOf(profile)?.toString(), value, signatureOf(textures), now)
        dirty = true
        if (now - savedAt > SAVE_MS) save()
        return true
    }

    private val LOG = LoggerFactory.getLogger("pane")

    /** In the game folder's pane/. */
    private fun path(): Path? = runCatching { FabricLoader.getInstance().gameDir.resolve("pane").resolve("faces.json") }.getOrNull()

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
