// SPDX-License-Identifier: MIT
package com.hgtv.star.phone

import com.hgtv.star.shared.ui.UiText
import android.view.View
import com.hgtv.star.core.PlaybackSpeed
import com.hgtv.star.phone.ui.PhoneDialog

internal fun PhonePlayerActivity.syncChips() {
    syncLandscapeSettingsInfoForChips()
    chipSpeed.text = PlaybackSpeed.label(chipUserSpeed)
    chipQuality.text = "${library?.maxQuality ?: 1080}P"
    // **选集按钮永远显示**：之前按 `recommend` 把它藏了，而从推荐流进全屏正是最常见
    // 的路径（`PhoneFeedView` 一律带 `EXTRA_RECOMMEND=true`），结果就是「全屏里没有选集按钮」。
    // 文案只写「选集」不带集数（用户要求）：底栏已经很窄，集数由标题和进度条那边的
    // 集号承担，按钮再写一遍只是占宽度。
    chipEpisode.text = "选集"
    chipEpisode.visibility = View.VISIBLE
}

/**
 * 倍速选择：点倍速按钮弹出小列表，选哪档立刻切到哪档。
 *
 * 弹窗里只有 1.00 → 1.25 → 1.50 → 1.75 → 2.00 → 2.50 → 3.00 七个常用档位，
 * 当前档位高亮；点弹窗外面或返回键直接关掉，不改倍速。选中后写入书库，
 * 推荐页接手时读到的也是刚选好的这一档。
 *
 * 精确到 0.05× 的完整区间（0.50×–3.00×）仍在播放设置滑杆里，弹窗不承担连续调节；
 * 当前倍速不在七档里时（滑杆调出来的），列表里不高亮任何一项，选一项即覆盖。
 */
internal fun PhonePlayerActivity.showSpeedPicker() {
    if (playerControlsLocked) return
    val lib = library ?: return
    val options = PlaybackSpeed.quickOptions
    val selected = options.indexOfFirst { kotlin.math.abs(it - chipUserSpeed) < .001f }
    PhoneDialog(this, "倍速")
        .choices(options.map { PlaybackSpeed.label(it) }, selected) { index ->
            val next = options[index]
            endTempSpeedForChips()
            chipUserSpeed = next
            lib.playbackSpeed = next
            player?.setPlaybackSpeed(next)
            syncChips()
            hint.text = UiText.get(com.hgtv.star.shared.R.string.ui_0026, PlaybackSpeed.label(next))
            hint.visibility = View.VISIBLE
            hint.bringToFront()
            val token = chipHintToken
            root.postDelayed({ if (chipHintToken == token) hint.visibility = View.GONE }, 900)
        }
        .show()
}
