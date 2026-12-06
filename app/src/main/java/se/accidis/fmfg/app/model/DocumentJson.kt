package se.accidis.fmfg.app.model

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.decodeFromStream
import kotlinx.serialization.json.encodeToStream
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import java.io.InputStream
import java.io.OutputStream
import java.math.BigDecimal
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.UUID

/**
 * Serializes and deserializes [Document] and [DocumentLink] instances using kotlinx.serialization.
 */
@OptIn(ExperimentalSerializationApi::class)
object DocumentJson {
    private const val LEGACY_BOOLEAN_TRUE = 1

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        encodeDefaults = false
    }

    fun readDocument(stream: InputStream): Document =
        json.decodeFromStream<DocumentDto>(stream).toDomain()

    fun writeDocument(document: Document, stream: OutputStream) {
        json.encodeToStream(DocumentDto.fromDomain(document), stream)
    }

    fun readDocumentLink(stream: InputStream): DocumentLink {
        val metadata = json.decodeFromStream<DocumentLinkDto>(stream)
        return DocumentLink(
            id = UUID.fromString(metadata.id),
            name = metadata.name,
            timestamp = parseTimestamp(metadata.timestamp)
        )
    }

    private fun parseTimestamp(str: String?): OffsetDateTime? =
        if (!str.isNullOrEmpty()) OffsetDateTime.parse(str) else null

    private fun formatTimestamp(timestamp: OffsetDateTime?): String? =
        timestamp?.truncatedTo(ChronoUnit.SECONDS)?.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)

    /**
     * Decodes both native JSON booleans and legacy integer flags (1/0) for backward compatibility.
     */
    private object FlexibleBooleanSerializer : KSerializer<Boolean> {
        override val descriptor: SerialDescriptor =
            PrimitiveSerialDescriptor("FlexibleBoolean", PrimitiveKind.BOOLEAN)

        override fun deserialize(decoder: Decoder): Boolean {
            val jsonDecoder = decoder as? JsonDecoder ?: return decoder.decodeBoolean()
            val primitive = jsonDecoder.decodeJsonElement().jsonPrimitive
            return primitive.booleanOrNull
                ?: primitive.intOrNull?.let { it == LEGACY_BOOLEAN_TRUE }
                ?: false
        }

        override fun serialize(encoder: Encoder, value: Boolean) {
            encoder.encodeBoolean(value)
        }
    }

    @Serializable
    private class DocumentLinkDto(
        @SerialName(Document.Keys.ID) val id: String,
        @SerialName(Document.Keys.NAME) val name: String = "",
        @SerialName(Document.Keys.TIMESTAMP) val timestamp: String? = null
    )

    @Serializable
    private class DocumentDto(
        @SerialName(Document.Keys.ID) val id: String,
        @SerialName(Document.Keys.TIMESTAMP) val timestamp: String? = null,
        @SerialName(Document.Keys.NAME) val name: String = "",
        @SerialName(Document.Keys.SENDER) val sender: String = "",
        @SerialName(Document.Keys.RECIPIENT) val recipient: String = "",
        @SerialName(Document.Keys.AUTHOR) val author: String = "",
        @SerialName(Document.Keys.PROTECTED_TRANSPORT)
        @Serializable(with = FlexibleBooleanSerializer::class)
        val isProtectedTransport: Boolean = false,
        @SerialName(Document.Keys.VEHICLE_REG) val vehicleReg: String = "",
        @SerialName(Document.Keys.VEHICLE_TYPE) val vehicleType: String = "",
        @EncodeDefault
        @SerialName(Document.Keys.ROWS)
        val rows: List<DocumentRowDto> = emptyList()
    ) {
        fun toDomain(): Document = Document(
            id = UUID.fromString(id),
            rows = rows.map { it.toDomain() },
            timestamp = parseTimestamp(timestamp),
            author = author,
            name = name,
            sender = sender,
            recipient = recipient,
            isProtectedTransport = isProtectedTransport,
            vehicleReg = vehicleReg,
            vehicleType = vehicleType
        )

        companion object {
            fun fromDomain(document: Document): DocumentDto = DocumentDto(
                id = document.id.toString(),
                timestamp = formatTimestamp(document.timestamp),
                name = document.name,
                sender = document.sender,
                recipient = document.recipient,
                author = document.author,
                isProtectedTransport = document.isProtectedTransport,
                vehicleReg = document.vehicleReg,
                vehicleType = document.vehicleType,
                rows = document.rows.map { DocumentRowDto.fromDomain(it) }
            )
        }
    }

    @Serializable
    private class DocumentRowDto(
        @SerialName(Material.Keys.FBET) val fbet: String = "",
        @SerialName(Material.Keys.FBEN) val fben: String = "",
        @SerialName(Material.Keys.UNNR) val unNr: String = "",
        @EncodeDefault
        @SerialName(Material.Keys.NAMN)
        val namn: String = "",
        @EncodeDefault
        @SerialName(Material.Keys.KLASSKOD)
        val klassKod: List<String> = emptyList(),
        @EncodeDefault
        @SerialName(Material.Keys.NEMMG)
        val nemMg: Int = 0,
        @EncodeDefault
        @SerialName(Material.Keys.TPKAT)
        val tpKat: Int = Material.TPKAT_MAX,
        @SerialName(Material.Keys.FRPGRP) val frpGrp: String = "",
        @SerialName(Material.Keys.TUNNELKOD) val tunnelKod: String = "",
        @SerialName(Material.Keys.MILJO)
        @Serializable(with = FlexibleBooleanSerializer::class)
        val miljo: Boolean = false,
        @EncodeDefault
        @SerialName(DocumentRow.Keys.AMOUNT)
        val amount: String = "0",
        @SerialName(DocumentRow.Keys.IS_FREE_TEXT)
        @Serializable(with = FlexibleBooleanSerializer::class)
        val isFreeText: Boolean = false,
        @SerialName(DocumentRow.Keys.IS_VOLUME)
        @Serializable(with = FlexibleBooleanSerializer::class)
        val isVolume: Boolean = false,
        @EncodeDefault
        @SerialName(DocumentRow.Keys.NUMBER_OF_PKGS)
        val numberOfPackages: Int = 0,
        @SerialName(DocumentRow.Keys.TYPE_OF_PKGS) val typeOfPackages: String = "",
        @EncodeDefault
        @SerialName(DocumentRow.Keys.WEIGHT_VOLUME)
        val weightVolume: String = "0"
    ) {
        fun toDomain(): DocumentRow {
            val parsedWeightVolume = BigDecimal(weightVolume)
            // Backcompat hack: treat legacy rows lacking packages and weight/volume as free-text
            // so they remain editable (MaterialLoadScreen cannot save them); can be removed later.
            val resolvedIsFreeText =
                isFreeText || (numberOfPackages == 0 && parsedWeightVolume.signum() == 0)

            return DocumentRow(
                material = Material(
                    fbet = fbet,
                    fben = fben,
                    UNnr = unNr,
                    namn = namn,
                    klassKod = klassKod,
                    NEMmg = nemMg,
                    tpKat = tpKat,
                    frpGrp = frpGrp,
                    tunnelKod = tunnelKod,
                    miljo = miljo,
                    source = MaterialSource.NONE
                ),
                amount = BigDecimal(amount),
                numberOfPackages = numberOfPackages,
                typeOfPackages = typeOfPackages,
                isVolume = isVolume,
                weightVolume = parsedWeightVolume,
                isFreeText = resolvedIsFreeText
            )
        }

        companion object {
            fun fromDomain(row: DocumentRow): DocumentRowDto = DocumentRowDto(
                fbet = row.material.fbet,
                fben = row.material.fben,
                unNr = row.material.UNnr,
                namn = row.material.namn,
                klassKod = row.material.klassKod,
                nemMg = row.material.NEMmg,
                tpKat = row.material.tpKat,
                frpGrp = row.material.frpGrp,
                tunnelKod = row.material.tunnelKod,
                miljo = row.material.miljo,
                amount = row.amount.toString(),
                isFreeText = row.isFreeText,
                isVolume = row.isVolume,
                numberOfPackages = row.numberOfPackages,
                typeOfPackages = row.typeOfPackages,
                weightVolume = row.weightVolume.toString()
            )
        }
    }
}
