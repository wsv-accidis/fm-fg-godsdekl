package se.accidis.fmfg.app.model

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

    /**
     * Keys used for persistence.
     */
    object Keys {
        const val AMOUNT: String = "Amount"
        const val IS_FREE_TEXT: String = "IsFreeText"
        const val IS_VOLUME: String = "IsVolume"
        const val NUMBER_OF_PKGS: String = "NumberOfPkgs"
        const val TYPE_OF_PKGS: String = "TypeOfPkgs"
        const val WEIGHT_VOLUME: String = "WeightVolume"
    }
}
