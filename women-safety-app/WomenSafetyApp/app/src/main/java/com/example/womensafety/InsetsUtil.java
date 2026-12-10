package com.example.womensafety;

import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * InsetsUtil — a small helper used by every screen.
 *
 * Our app draws behind the status bar (top) and navigation bar (bottom).
 * This adds padding equal to the size of those bars, so no button or
 * text is hidden behind them. (Moved here in Week 2 so all screens can share it.)
 */
public final class InsetsUtil {

    private InsetsUtil() {
        // No objects needed: we only use the static method below.
    }

    public static void applySystemBarPadding(View rootView) {
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
    }
}
