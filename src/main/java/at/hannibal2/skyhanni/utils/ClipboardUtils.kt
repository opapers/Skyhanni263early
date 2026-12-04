package at.hannibal2.skyhanni.utils

import at.hannibal2.skyhanni.SkyHanniMod.async
import at.hannibal2.skyhanni.test.command.ErrorManager
import at.hannibal2.skyhanni.utils.coroutines.CoroutineSettings
import net.minecraft.client.Minecraft
import kotlinx.coroutines.Deferred
//? if >= 26.3 {
/*import net.minecraft.util.StringDecomposer
import org.lwjgl.sdl.SDLClipboard
import org.lwjgl.sdl.SDLError
import java.util.concurrent.CompletableFuture
*///?} else {
import com.mojang.blaze3d.platform.ClipboardManager
//?}

object ClipboardUtils {

    private val clipboardCoroutineSettings = CoroutineSettings(
        "clipboardAccess",
        withIOContext = true,
    )

    @Deprecated("Use copyToClipboardAsync instead", ReplaceWith("copyToClipboardAsync(text).await()"))
    fun copyToClipboard(text: String, step: Int = 0) = copyToClipboardInternal(text, step)

    fun copyToClipboardAsync(text: String, step: Int = 0): Deferred<Boolean?> = clipboardCoroutineSettings.async {
        copyToClipboardInternal(text, step)
    }

    //? if >= 26.3 {
    /*// SDL clipboard functions must be called on the main thread.
    private fun <T> onMainThread(block: () -> T): T {
        val minecraft = Minecraft.getInstance()
        return if (minecraft.isSameThread) block() else CompletableFuture.supplyAsync(block, minecraft).join()
    }
    *///?}

    private fun copyToClipboardInternal(text: String, step: Int = 0): Boolean = runCatching {
        //? if >= 26.3 {
        /*if (!onMainThread { SDLClipboard.SDL_SetClipboardText(text) }) {
            error("Failed to set clipboard: ${SDLError.SDL_GetError()}")
        }
        *///?} else {
        ClipboardManager().setClipboard(Minecraft.getInstance().window, text)
        //?}
        true
    }.getOrElse {
        if (step == 3) {
            ErrorManager.logErrorWithData(it, "Error while trying to access the clipboard.")
            false
        } else copyToClipboardInternal(text, step + 1)
    }

    fun readFromClipboard(step: Int = 0): String? {
        //? if >= 26.3 {
        /*val rawClipboard = onMainThread { SDLClipboard.SDL_GetClipboardText() }
        val shouldRetry = rawClipboard == null
        val clipboard = rawClipboard?.let(StringDecomposer::filterBrokenSurrogates)
        *///?} else {
        var shouldRetry = false
        val clipboard = ClipboardManager().getClipboard(Minecraft.getInstance().window) { _, _ ->
            shouldRetry = true
        }
        //?}
        return if (!shouldRetry) clipboard
        else if (step == 3) {
            ErrorManager.logErrorStateWithData(
                "can not read clipboard",
                "clipboard can not be accessed after 3 retries",
            )
            null
        } else readFromClipboard(step + 1)
    }
}
