package com.lidesheng.hyperlyric.common

object SuperIslandWidthPolicy {
    const val SIDE_COMPONENT_WIDTH_DP = 22
    const val MIN_ISLAND_WIDTH_DP = 22
    const val MAX_SIDE_WIDTH_DP = 170
    const val SYSTEM_LIMITED_MAX_SIDE_WIDTH_DP = 114

    /**
     * 中挖孔机型把超级岛分成左右两块，系统据此把单侧宽度限制在 [SYSTEM_LIMITED_MAX_SIDE_WIDTH_DP]
     * （即便解除限制也只有 [MAX_SIDE_WIDTH_DP]）。左挖孔机型中间没有摄像头，是一整块完整显示区域。
     * 开启「忽视默认中挖孔」后不再用这个按中央挖孔标定的单侧 dp 上限截断内容，
     * 改由注入容器跟随 SystemUI 父级宽度（见 IslandSlotGeometryConfig.widthPx），
     * 并配合 IslandWidthLimitHooker 放开原生岛宽度，从而吃满中间区域。
     * 只要取值足够大即可，实际会被父容器 / 屏幕宽度裁掉，不会溢出。
     */
    const val IGNORE_CENTER_CUTOUT_MAX_SIDE_WIDTH_DP = 2000

    fun minIslandWidth(showAlbum: Boolean, showRhythm: Boolean): Int =
        (componentWidth(showAlbum) - componentWidth(showRhythm))
            .coerceAtLeast(MIN_ISLAND_WIDTH_DP)

    fun maxIslandWidth(
        showRhythm: Boolean,
        disableWidthLimit: Boolean,
        ignoreCenterCutout: Boolean = false
    ): Int =
        (when {
            ignoreCenterCutout -> IGNORE_CENTER_CUTOUT_MAX_SIDE_WIDTH_DP
            disableWidthLimit -> MAX_SIDE_WIDTH_DP
            else -> SYSTEM_LIMITED_MAX_SIDE_WIDTH_DP
        }) - componentWidth(showRhythm)

    fun normalizeIslandWidth(
        islandWidth: Int,
        showAlbum: Boolean,
        showRhythm: Boolean,
        disableWidthLimit: Boolean = false,
        ignoreCenterCutout: Boolean = false
    ): Int = islandWidth.coerceIn(
        minIslandWidth(showAlbum, showRhythm),
        maxIslandWidth(showRhythm, disableWidthLimit, ignoreCenterCutout)
    )

    fun leftContentWidth(
        islandWidth: Int,
        showAlbum: Boolean,
        showRhythm: Boolean,
        disableWidthLimit: Boolean = false,
        ignoreCenterCutout: Boolean = false
    ): Int {
        val normalizedWidth = normalizeIslandWidth(
            islandWidth = islandWidth,
            showAlbum = showAlbum,
            showRhythm = showRhythm,
            disableWidthLimit = disableWidthLimit,
            ignoreCenterCutout = ignoreCenterCutout
        )
        return normalizedWidth + leftContentWidthOffsetDp(showAlbum, showRhythm)
    }

    fun leftContentWidthOffsetDp(showAlbum: Boolean, showRhythm: Boolean): Int =
        componentWidth(showRhythm) - componentWidth(showAlbum)

    fun baseWidthFromLeftContentWidth(
        leftContentWidthDp: Float,
        showAlbum: Boolean,
        showRhythm: Boolean
    ): Float = leftContentWidthDp - leftContentWidthOffsetDp(showAlbum, showRhythm)

    private fun componentWidth(visible: Boolean): Int =
        if (visible) SIDE_COMPONENT_WIDTH_DP else 0
}
