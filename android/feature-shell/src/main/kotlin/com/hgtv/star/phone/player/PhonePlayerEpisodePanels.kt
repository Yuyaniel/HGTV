// SPDX-License-Identifier: MIT
package com.hgtv.star.phone

import android.content.Context
import android.view.ViewGroup
import android.widget.LinearLayout
import com.hgtv.star.core.Detail
import com.hgtv.star.phone.ui.PhoneEpisodeGrid
import com.hgtv.star.phone.ui.PhoneSheet
import com.hgtv.star.shared.data.Library

internal object PhonePlayerEpisodePanels {
    /** 竖屏选集：底部整宽浮层。每行 5 个，一页行数跟着设置走。 */
    fun showPortrait(
        context: Context,
        sheet: PhoneSheet,
        detail: Detail,
        index: Int,
        library: Library?,
        onPlay: (Int) -> Unit,
        onShown: () -> Unit,
    ) {
        sheet.show(
            "选集 · 正在看第 ${index + 1} 集",
            landscape = false,
            notifyHostOnUserDismiss = false,
        ) { panel ->
            panel.addView(
                PhoneEpisodeGrid(
                    context, detail.episodes.size, index,
                    pageSize = library?.episodePageSize ?: 20,
                    compact = false,
                    columns = 5,
                    maxGridHeight = Int.MAX_VALUE,
                    edgeTurn = library?.episodeEdgeTurn ?: true,
                    swipePages = true,
                ) { i ->
                    sheet.dismiss()
                    if (i != index) onPlay(i)
                },
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
        }
        onShown()
    }

    /**
     * 横屏选集：右侧整高面板，从右滑入。
     *
     * 平板横屏底部整宽网格左右跨度太大（第 1 集在最左、第 10 集在最右），
     * 改成右侧限宽面板后所有集数都在右手边。每行 5 个，与竖屏一致。
     */
    fun showLandscape(
        context: Context,
        sheet: PhoneSheet,
        detail: Detail,
        index: Int,
        library: Library?,
        onPlay: (Int) -> Unit,
        onShown: () -> Unit,
    ) {
        sheet.show(
            "选集 · 正在看第 ${index + 1} 集",
            landscape = true,
            sidePanel = true,
            notifyHostOnUserDismiss = false,
        ) { panel ->
            panel.addView(
                PhoneEpisodeGrid(
                    context, detail.episodes.size, index,
                    pageSize = library?.episodePageSize ?: 20,
                    compact = false,
                    columns = 5,
                    maxGridHeight = Int.MAX_VALUE,
                    edgeTurn = library?.episodeEdgeTurn ?: true,
                    swipePages = true,
                ) { i ->
                    sheet.dismiss()
                    if (i != index) onPlay(i)
                },
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
        }
        onShown()
    }
}
