package com.routineflow.app.timer

import java.util.Locale

fun formatSeconds(total: Int): String =
    String.format(Locale.ROOT, "%d:%02d", total / 60, total % 60)
