package tv.own.owntv.mobile.playback

import tv.own.owntv.player.PlaybackEngine

/**
 * Which engine lost its picture because the app went off screen, so coming back can return it.
 *
 * One for the whole process, not a field of the activity. The engines outlive the activity: the system
 * destroys a stopped window hours later and keeps the process for the playback service. A note kept in
 * the activity died with it, the new window found nothing to undo, and the engine stayed in sound only:
 * every channel after that opened black until the app was closed.
 *
 * A sound-only mode the user chose is never noted here, so returning leaves it as it was.
 */
class BackgroundPicture {

    private var dropped: PlaybackEngine? = null

    /** Off screen: keep the sound of [engine], let go of its video decoder. */
    fun drop(engine: PlaybackEngine) {
        if (engine.audioOnly.value) return
        dropped = engine
        engine.enterAudioOnly()
    }

    /**
     * Back on screen. The engine that lost the picture gets it back even when [current] is another one
     * by now: a stream stopped from the notification, or handed to the other engine, in the meantime.
     */
    fun restore(current: PlaybackEngine) {
        val from = dropped ?: return
        dropped = null
        from.exitAudioOnly()
        if (current !== from) current.exitAudioOnly()
    }
}
