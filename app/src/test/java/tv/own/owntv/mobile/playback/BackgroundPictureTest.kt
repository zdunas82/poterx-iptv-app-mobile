package tv.own.owntv.mobile.playback

import java.lang.reflect.Proxy
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import tv.own.owntv.player.PlaybackEngine

class BackgroundPictureTest {

    /** Only the sound-only switch of an engine; anything else this class touched would fail the test. */
    private class Engine {
        val soundOnly = MutableStateFlow(false)
        val engine = Proxy.newProxyInstance(
            PlaybackEngine::class.java.classLoader,
            arrayOf(PlaybackEngine::class.java),
        ) { _, method, _ ->
            when (method.name) {
                "getAudioOnly" -> soundOnly
                "enterAudioOnly" -> { soundOnly.value = true; null }
                "exitAudioOnly" -> { soundOnly.value = false; null }
                else -> error("unexpected call: ${method.name}")
            }
        } as PlaybackEngine
    }

    private val exo = Engine()
    private val mpv = Engine()
    private val picture = BackgroundPicture()

    @Test
    fun `the picture dropped off screen comes back on return`() {
        picture.drop(exo.engine)
        assertTrue(exo.soundOnly.value)
        picture.restore(exo.engine)
        assertFalse(exo.soundOnly.value)
    }

    @Test
    fun `sound only chosen by the user survives leaving and returning`() {
        exo.soundOnly.value = true
        picture.drop(exo.engine)
        picture.restore(exo.engine)
        assertTrue(exo.soundOnly.value)
    }

    @Test
    fun `the engine that lost the picture gets it back when another one is current by then`() {
        // Stopped from the notification while away: the tuner answers with mpv again on return.
        picture.drop(exo.engine)
        picture.restore(mpv.engine)
        assertFalse(exo.soundOnly.value)
    }

    @Test
    fun `a return is used up once`() {
        picture.drop(exo.engine)
        picture.restore(exo.engine)
        exo.soundOnly.value = true // the user's own choice, made after coming back
        picture.restore(exo.engine)
        assertTrue(exo.soundOnly.value)
    }
}
