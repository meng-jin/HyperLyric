package com.lidesheng.hyperlyric.root.island.sizing

import android.view.View

/**
 * Immutable geometry snapshot for the two injected Super Island slots.
 *
 * It contains only values derived from preferences and the visible album/rhythm components. The
 * runtime snapshot remains responsible for reading preferences; View-dependent conversions stay
 * here so content and lifecycle code do not need to know the raw left/right fields.
 */
internal data class IslandSlotGeometryConfig(
    val isDynamicWidth: Boolean,
    val showAlbum: Boolean,
    val showRhythm: Boolean,
    val leftPaddingLeftDp: Int,
    val leftPaddingRightDp: Int,
    val rightPaddingLeftDp: Int,
    val rightPaddingRightDp: Int,
    val leftMinWidthDp: Int,
    val rightMinWidthDp: Int,
    val leftMaxWidthDp: Int,
    val rightMaxWidthDp: Int,
    /** 忽视超级岛默认的中挖孔：内容宽度跟随 SystemUI 父级，不再用按中央挖孔标定的单侧 dp 上限截断。 */
    val ignoreCenterCutout: Boolean = false
) {
    fun isLeftParent(parentName: String): Boolean {
        return parentName.contains("1")
    }

    fun maxWidthDp(parentName: String): Int {
        return if (isLeftParent(parentName)) leftMaxWidthDp else rightMaxWidthDp
    }

    fun minWidthDp(parentName: String): Int {
        return if (isLeftParent(parentName)) leftMinWidthDp else rightMinWidthDp
    }

    fun paddingLeftDp(parentName: String): Int {
        return if (isLeftParent(parentName)) leftPaddingLeftDp else rightPaddingLeftDp
    }

    fun paddingRightDp(parentName: String): Int {
        return if (isLeftParent(parentName)) leftPaddingRightDp else rightPaddingRightDp
    }

    fun widthPx(rootView: View, parentName: String): Int? {
        if (ignoreCenterCutout) {
            // 左挖孔机型中间没有摄像头：不再按中央挖孔标定的单侧 dp 上限截断注入槽，
            // 让 MaxWidthFrameLayout 跟随 SystemUI 父容器吃满中间完整显示区域。
            // 必须返回「足够大的正数」而不是 null —— injectSlot 遇到 null 会直接跳过注入。
            return rootView.resources.displayMetrics.widthPixels.coerceAtLeast(1)
        }
        val maxWidthDp = maxWidthDp(parentName)
        if (maxWidthDp <= 0) return null
        return (maxWidthDp * rootView.resources.displayMetrics.density).toInt().coerceAtLeast(1)
    }

    fun paddingLeftPx(rootView: View, parentName: String): Int {
        return (paddingLeftDp(parentName) * rootView.resources.displayMetrics.density).toInt()
            .coerceAtLeast(0)
    }

    fun paddingRightPx(rootView: View, parentName: String): Int {
        return (paddingRightDp(parentName) * rootView.resources.displayMetrics.density).toInt()
            .coerceAtLeast(0)
    }
}
