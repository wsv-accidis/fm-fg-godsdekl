package se.accidis.fmfg.app.utils

import android.content.Context
import se.accidis.fmfg.app.R
import se.accidis.fmfg.app.model.Document
import se.accidis.fmfg.app.model.DocumentRow

/**
 * Formats document and row fields into localized display strings.
 */
object DocumentFormatHelper {
    fun formatPackages(row: DocumentRow, context: Context): String = when {
        row.numberOfPackages == 0 && row.typeOfPackages.isBlank() -> ""
        row.typeOfPackages.isBlank() -> {
            val resId = if (row.numberOfPackages == 1) {
                R.string.document_unspecified_package
            } else {
                R.string.document_unspecified_packages
            }
            "${row.numberOfPackages} ${context.getString(resId)}"
        }

        else -> "${row.numberOfPackages} ${row.typeOfPackages.trim()}"
    }

    fun formatWeightVolume(row: DocumentRow, context: Context): String {
        if (row.weightVolume.signum() <= 0) {
            return ""
        }
        val resId = if (row.isVolume) R.string.unit_liter_format else R.string.unit_kg_format
        return context.getString(resId, ValueHelper.formatValue(row.weightVolume))
    }

    fun formatWeightVolumeByTpKat(document: Document, tpKat: Int, context: Context): String {
        val (totalWeight, totalVolume) = document.weightAndVolumeByTpKat(tpKat)

        val hasWeight = totalWeight.signum() != 0
        val hasVolume = totalVolume.signum() != 0
        if (!hasWeight && !hasVolume) {
            return ""
        }

        return buildString {
            if (hasWeight) {
                append(context.getString(R.string.unit_kg_format, ValueHelper.formatValue(totalWeight)))
                if (hasVolume) {
                    append(", ")
                }
            }
            if (hasVolume) {
                append(context.getString(R.string.unit_liter_format, ValueHelper.formatValue(totalVolume)))
            }
        }
    }
}
