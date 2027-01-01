// SPDX-License-Identifier: MIT
package com.hgtv.star.phone

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import com.hgtv.star.phone.ui.PhoneStyle
import com.hgtv.star.phone.ui.dp

/**
 * 横屏底部细进度条：控制层收起后仍贴在画面最底边，能一眼看到播到哪。
 *
 * 视觉只有 3dp 高，触摸热区 16dp：点按或横拖松手即 seek（与控制层进度条同一落点）。
 * 控制层显示时整条隐藏——那时已有带时间的完整进度条，两条叠着只会互相打架。
 */
internal class PhoneBottomProgressView(context: Context) : View(context) {
    private val trackPaint = Paint().apply { color = 0x4DFFFFFF }
    private val bufferedPaint = Paint().apply { color = 0x80FFFFFF.toInt() }
    private val playedPaint = Paint()
    private var fraction = 0f
    private var bufferedFraction = 0f
    private var touching = false

    /** 松手时回调目标比例 0..1。 */
    var onSeek: ((Float) -> Unit)? = null

    fun setProgress(fraction: Float, bufferedFraction: Float) {
        if (touching) return
        this.fraction = fraction.coerceIn(0f, 1f)
        this.bufferedFraction = bufferedFraction.coerceIn(0f, 1f)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        val barHeight = dp(3).toFloat()
        val top = height - barHeight
        canvas.drawRect(0f, top, width.toFloat(), height.toFloat(), trackPaint)
        canvas.drawRect(0f, top, width * bufferedFraction, height.toFloat(), bufferedPaint)
        playedPaint.color = PhoneStyle.accent
        canvas.drawRect(0f, top, width * fraction, height.toFloat(), playedPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (width <= 0) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                touching = true
                fraction = (event.x / width).coerceIn(0f, 1f)
                invalidate()
                return true
            }
            MotionEvent.ACTION_UP -> {
                touching = false
                onSeek?.invoke((event.x / width).coerceIn(0f, 1f))
                performClick()
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                touching = false
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean = super.performClick()
}

internal fun PhonePlayerActivity.buildBottomProgressBar() {
    val bar = PhoneBottomProgressView(this).apply {
        visibility = View.GONE
        onSeek = { target ->
            if (!playerControlsLocked) {
                val duration = player?.duration ?: 0L
                if (duration > 0) player?.seekTo((duration * target).toLong())
            }
        }
    }
    root.addView(
        bar,
        FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, dp(16), Gravity.BOTTOM,
        ),
    )
    playerBottomProgressSlot = bar
}

/**
 * 自动切到下一集时，横屏在屏幕居中上方显示「第 N 集」两秒。
 *
 * 复用顶部中央的 hint（与倍速 / 弹幕提示同一位置同一底板），只在横屏显示；
 * 手动选集不走这里。token 递增作废旧的隐藏计时，连续切集不会被上一条提前关掉。
 */
internal fun PhonePlayerActivity.showAutoNextEpisodeHint(episodeIndex: Int) {
    if (!playerLandscapeMode) return
    hint.text = "第 ${episodeIndex + 1} 集"
    hint.visibility = View.VISIBLE
    hint.bringToFront()
    val token = ++chipHintToken
    root.postDelayed({
        if (chipHintToken == token && !playerHintSticky) hint.visibility = View.GONE
    }, 2000)
}
