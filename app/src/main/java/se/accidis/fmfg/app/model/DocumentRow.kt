package se.accidis.fmfg.app.model

import android.content.Context
import org.json.JSONObject
import se.accidis.fmfg.app.R
import se.accidis.fmfg.app.utils.JSONUtils
import se.accidis.fmfg.app.utils.ValueHelper
import java.math.BigDecimal

/**
 * Model object for rows in a transport declaration.
 */
data class DocumentRow(
    val material: Material,
    val amount: BigDecimal,
    val numberOfPackages: Int,
    val typeOfPackages: String,
    val isVolume: Boolean,
    val weightVolume: BigDecimal,
    val isFreeText: Boolean = false
) {
    val NEMkg: BigDecimal = material.NEMkg.multiply(amount)

    val calculatedValue: BigDecimal = run {
        val multiplier =
            BigDecimal.valueOf(ValueHelper.getMultiplierByTpKat(material.tpKat).toLong())
        val baseValue = if (material.NEMmg != 0) NEMkg else weightVolume
        baseValue.multiply(multiplier)
    }

    fun hasNEM(): Boolean = material.hasNEM()

    fun packagesText(context: Context): String = when {
        numberOfPackages == 0 && typeOfPackages.isBlank() -> ""
        typeOfPackages.isBlank() -> {
            val resId =
                if (numberOfPackages == 1) R.string.document_unspecified_package else R.string.document_unspecified_packages
            "$numberOfPackages ${context.getString(resId)}"
        }

        else -> "$numberOfPackages ${typeOfPackages.trim()}"
    }

    fun weightVolumeText(context: Context): String {
        if (weightVolume.signum() <= 0) {
            return ""
        }
        val resId = if (isVolume) R.string.unit_liter_format else R.string.unit_kg_format
        return context.getString(resId, ValueHelper.formatValue(weightVolume))
    }

    fun toJson(): JSONObject = material.toJson().apply {
        put(Keys.AMOUNT, amount.toString())
        JSONUtils.putBooleanIfTrue(this, Keys.IS_FREE_TEXT, isFreeText)
        JSONUtils.putBooleanIfTrue(this, Keys.IS_VOLUME, isVolume)
        put(Keys.NUMBER_OF_PKGS, numberOfPackages)
        put(Keys.TYPE_OF_PKGS, typeOfPackages)
        put(Keys.WEIGHT_VOLUME, weightVolume.toString())
    }

    object Keys {
        const val AMOUNT: String = "Amount"
        const val IS_FREE_TEXT: String = "IsFreeText"
        const val IS_VOLUME: String = "IsVolume"
        const val NUMBER_OF_PKGS: String = "NumberOfPkgs"
        const val TYPE_OF_PKGS: String = "TypeOfPkgs"
        const val WEIGHT_VOLUME: String = "WeightVolume"
    }

    companion object {
        @JvmStatic
        fun fromJson(json: JSONObject): DocumentRow {
            val numberOfPackages = json.getInt(Keys.NUMBER_OF_PKGS)
            val weightVolume = BigDecimal(json.getString(Keys.WEIGHT_VOLUME))
            // Backcompat hack: treat legacy rows lacking packages and weight/volume as free-text
            // so they remain editable (MaterialLoadScreen cannot save them); can be removed later.
            val isFreeText = JSONUtils.optBoolean(json, Keys.IS_FREE_TEXT) ||
                (numberOfPackages == 0 && weightVolume.signum() == 0)

            return DocumentRow(
                material = Material.fromJSON(json, MaterialSource.NONE),
                amount = BigDecimal(json.getString(Keys.AMOUNT)),
                isVolume = JSONUtils.optBoolean(json, Keys.IS_VOLUME),
                numberOfPackages = numberOfPackages,
                typeOfPackages = json.optString(Keys.TYPE_OF_PKGS, ""),
                weightVolume = weightVolume,
                isFreeText = isFreeText
            )
        }
    }
}
