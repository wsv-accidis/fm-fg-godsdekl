package se.accidis.fmfg.app.model

import kotlinx.serialization.Serializable
import java.math.BigDecimal

/**
 * Model object for materials.
 */
@Serializable
data class Material(
    val fbet: String,
    val fben: String,
    val UNnr: String,
    val namn: String,
    val klassKod: List<String>,
    val NEMmg: Int,
    val tpKat: Int,
    val frpGrp: String,
    val tunnelKod: String,
    val miljo: Boolean,
    val source: MaterialSource = MaterialSource.NONE
) {
    val klassKodAsString: String by lazy(LazyThreadSafetyMode.PUBLICATION) { createLabels() }

    val fullText: String by lazy(LazyThreadSafetyMode.PUBLICATION) { createFullText() }

    val NEMkg: BigDecimal by lazy(LazyThreadSafetyMode.PUBLICATION) {
        BigDecimal.valueOf(NEMmg.toLong(), 6)
    }

    // Intentionally excludes source, NEMmg, and miljo; materials are uniquely identified by these fields.
    val uniqueKey: String by lazy(LazyThreadSafetyMode.PUBLICATION) {
        "$UNnr|$namn|$fben|$fbet|${klassKod.joinToString(",")}|$tpKat|$frpGrp|$tunnelKod"
    }

    fun hasNEM(): Boolean = NEMmg != 0

    fun matches(search: CharSequence): Boolean =
        namn.contains(search, ignoreCase = true) ||
            fbet.contains(search, ignoreCase = true) ||
            fben.contains(search, ignoreCase = true) ||
            UNnr.contains(search, ignoreCase = true)

    override fun toString(): String = fben.ifBlank { namn }

    private fun createFullText(): String = buildString {
        if (UNnr.isNotBlank()) {
            append("UN $UNnr")
        }
        if (source != MaterialSource.ADR_S) {
            if (isNotEmpty()) append(' ')
            append(namn)
        }
        val labels = klassKodAsString
        if (labels.isNotBlank()) {
            if (isNotEmpty()) append(", ")
            append(labels)
        }
        if (frpGrp.isNotBlank()) {
            if (isNotEmpty()) append(", ")
            append(frpGrp)
        }
        if (tunnelKod.isNotBlank()) {
            if (isNotEmpty()) append(' ')
            append("($tunnelKod)")
        }
    }

    private fun createLabels(): String {
        if (klassKod.isEmpty()) return ""
        if (klassKod.size == 1) return klassKod[0]
        val rest = klassKod.drop(1).joinToString(", ")
        return "${klassKod[0]} ($rest)"
    }

    /**
     * Keys used for persistence.
     */
    object Keys {
        const val FBEN: String = "Fben"
        const val FBET: String = "Fbet"
        const val FRPGRP: String = "FrpGrp"
        const val KLASSKOD: String = "KlassKod"
        const val MILJO: String = "Miljo"
        const val NAMN: String = "Namn"
        const val NEMMG: String = "NEMmg"
        const val TPKAT: String = "TpKat"
        const val TUNNELKOD: String = "TunnelKod"
        const val UNNR: String = "UNnr"
    }

    companion object {
        const val TPKAT_MAX: Int = 4
        const val TPKAT_MIN: Int = 1
    }
}
