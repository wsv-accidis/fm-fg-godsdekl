package se.accidis.fmfg.app.model

import java.math.BigDecimal
import java.time.OffsetDateTime
import java.util.UUID

/**
 * Model object for transport documents.
 */
data class Document(
    val id: UUID,
    val rows: List<DocumentRow>,
    val timestamp: OffsetDateTime?,
    val author: String,
    val name: String,
    val sender: String,
    val recipient: String,
    val isProtectedTransport: Boolean,
    val vehicleReg: String,
    val vehicleType: String
) {
    val calculatedTotalValue: BigDecimal
        get() = rows.fold(BigDecimal.ZERO) { acc, row -> acc.add(row.calculatedValue) }

    fun calculatedValueByTpKat(tpKat: Int): BigDecimal = rows
        .filter { it.material.tpKat == tpKat }
        .fold(BigDecimal.ZERO) { acc, row -> acc.add(row.calculatedValue) }

    val hasOptionalFields: Boolean
        get() = isProtectedTransport || vehicleReg.isNotBlank() || vehicleType.isNotBlank()

    val isEmpty: Boolean
        get() = rows.isEmpty() && name.isBlank() && sender.isBlank() && recipient.isBlank() && !hasOptionalFields

    val isSaved: Boolean
        get() = timestamp != null

    val materialsSet: Set<Material>
        get() = rows.map { it.material }.toSet()

    val totalNEMkg: BigDecimal
        get() = rows
            .filter { it.hasNEM() }
            .fold(BigDecimal.ZERO) { acc, row -> acc.add(row.NEMkg) }

    fun weightAndVolumeByTpKat(tpKat: Int): Pair<BigDecimal, BigDecimal> {
        var totalWeight = BigDecimal.ZERO
        var totalVolume = BigDecimal.ZERO

        rows.filter { it.material.tpKat == tpKat }.forEach { row ->
            when {
                row.hasNEM() -> totalWeight = totalWeight.add(row.NEMkg)
                row.isVolume -> totalVolume = totalVolume.add(row.weightVolume)
                else -> totalWeight = totalWeight.add(row.weightVolume)
            }
        }

        return totalWeight to totalVolume
    }

    /**
     * Keys used for persistence.
     */
    object Keys {
        const val AUTHOR: String = "Author"
        const val ID: String = "Id"
        const val NAME: String = "Name"
        const val PROTECTED_TRANSPORT: String = "ProtectedTransport"
        const val RECIPIENT: String = "Recipient"
        const val ROWS: String = "Rows"
        const val SENDER: String = "Sender"
        const val TIMESTAMP: String = "Timestamp"
        const val VEHICLE_REG: String = "VehicleReg"
        const val VEHICLE_TYPE: String = "VehicleType"
    }
}
