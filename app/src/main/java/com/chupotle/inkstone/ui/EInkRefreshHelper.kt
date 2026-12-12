package com.chupotle.inkstone.ui

import android.view.View

/**
 * Triggers a true hardware GC16 full-waveform refresh on Onyx Boox Qualcomm e-ink devices
 * (such as the Boox Go 7) via framework reflection, with graceful no-op fallback on other devices.
 */
internal object EInkRefreshHelper {
    private const val EINK_WAVEFORM_UPDATE_FULL = 32
    private const val EINK_WAVEFORM_MODE_WAIT = 64
    private const val EINK_WAVEFORM_MODE_GC16 = 2
    private const val FULL_GC16_MODE =
        EINK_WAVEFORM_UPDATE_FULL + EINK_WAVEFORM_MODE_WAIT + EINK_WAVEFORM_MODE_GC16

    private val onyxRefreshScreenMethod by lazy {
        runCatching {
            View::class.java.getMethod(
                "refreshScreen",
                Int::class.javaPrimitiveType,
                Int::class.javaPrimitiveType,
                Int::class.javaPrimitiveType,
                Int::class.javaPrimitiveType,
                Int::class.javaPrimitiveType,
            )
        }.getOrNull()
    }

    /**
     * Attempts a native hardware GC16 full-screen refresh on supported Onyx Boox devices.
     *
     * @return `true` if the hardware refresh API was found and invoked successfully;
     *         `false` on standard Android / non-Onyx devices where callers should fall back
     *         to a software inversion flush.
     */
    fun tryHardwareFullRefresh(view: View): Boolean {
        val method = onyxRefreshScreenMethod ?: return false
        val target = view.rootView ?: view
        val width = target.width
        val height = target.height
        if (width <= 0 || height <= 0) return false

        return runCatching {
            method.invoke(target, 0, 0, width, height, FULL_GC16_MODE)
            target.postInvalidate()
            true
        }.getOrDefault(false)
    }
}
