package se.accidis.fmfg.app.model

import androidx.annotation.DrawableRes

/**
 * Model object for a label.
 */
data class Label(
    val klassKod: String,
    @DrawableRes val drawable: Int
)
