package se.accidis.fmfg.app.model

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.DecodeSequenceMode
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeToSequence
import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import se.accidis.fmfg.legacy.v1.Document as LegacyDocument
import se.accidis.fmfg.legacy.v1.DocumentRow as LegacyDocumentRow
import se.accidis.fmfg.legacy.v1.Material as LegacyMaterial
import java.io.ByteArrayOutputStream
import java.io.File
import java.math.BigDecimal
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit
import java.util.UUID
import kotlin.random.Random

/**
 * Shared configuration, AmKat catalog loader, and random document generators for serialization tests.
 */
internal object DocumentTestFixtures {

	/** Number of randomized documents tested per round-trip suite. */
	const val DEFAULT_ROUNDS: Int = 200

	/** Fixed RNG seed so any discovered failure is 100% reproducible. */
	const val DEFAULT_SEED: Long = 20260247L

	const val MIN_ROWS: Int = 0
	const val MAX_ROWS: Int = 20

	val amkatMaterials: List<Material> by lazy { loadAmkatMaterials() }

	private val vehicleTypes = listOf(
		"Bv 206", "Bv 309", "Bv 410", "Lastbil", "Lätt lastbil",
		"MB GW", "MB Sprinter", "Ptgb 360", "Släpkärra", "Släpvagn",
		"Stridsbåt 90H", "Tgb 11", "Tgb 13", "Tgb 16", "Tgb 20", "Tgb 30", "Tgb 40"
	)

	private val packageTypes = listOf(
		"", "ask", "askar", "burk", "burkar", "dunk", "dunkar", "fat",
		"flaska", "flaskor", "kartong", "kartonger", "kolli", "kollin",
		"kärl", "låda", "lådor", "pall", "pallar", "påse", "säck", "tunna"
	)

	private val customRowTexts = listOf(
		"TÖMD FÖRPACKNING, SENASTE INNEHÅLL 3",
		"TÖMD IBC-BEHÅLLARE, SENASTE INNEHÅLL 8",
		"TÖMD KÄRL, EJ RENGJORD",
		"TÖMD STORFÖRPACKNING (\"övningsmateriel\")",
		"Specialmärkning med åäö ÅÄÖ och \\ backslash",
		"Tomma hylsor\nKontrollerade och godkända"
	)

	private val labelCodes = listOf(
		"1", "1.1B", "1.1D", "1.2C", "1.3C", "1.4B", "1.4C", "1.4D", "1.4G", "1.4S",
		"1.5D", "1.6N", "2.1", "2.2", "2.3", "3", "4.1", "4.2", "4.3",
		"5.1", "5.2", "6.1", "6.2", "7", "7E", "8", "9", "9A"
	)

	private val sampleNames = listOf(
		"Övning Syd - Fordon 1",
		"Skjutfält Kvarn (släp)",
		"Leverans ÅÄÖ \"special\" \\ 01",
		"Pluton 2 – Am-transport",
		"Drivmedel & gasol",
		"Blandlast förråd → övningsfält"
	)

	private val sampleAddresses = listOf(
		"Förrådsavdelningen\nP 4 Skövde\n541 26 Skövde",
		"Livgardet\nGranhammarsvägen 1\n196 92 Kungsängen",
		"I 19 Boden\nLogistikkompaniet, tel 070-123 45 67",
		"Amf 1 Berga\n\"Kaj 4\" \\ Skeppsbron",
		"Kn Anna Andersson\nLogistikavdelningen"
	)

	private val jodaZones = listOf(
		DateTimeZone.UTC,
		DateTimeZone.forOffsetHours(1),
		DateTimeZone.forOffsetHours(2),
		DateTimeZone.forOffsetHours(-5),
		DateTimeZone.forOffsetHoursMinutes(5, 30)
	)

	private val javaOffsets = listOf(
		ZoneOffset.UTC,
		ZoneOffset.ofHours(1),
		ZoneOffset.ofHours(2),
		ZoneOffset.ofHours(-5),
		ZoneOffset.ofHoursMinutes(5, 30)
	)

	private val decimalWeights = listOf(
		"0.1", "0.25", "0.5", "1", "2.5", "5", "10", "12.75", "25",
		"42.125", "100", "250.5", "500", "999.99", "1250"
	)

	private val nemAmounts = listOf(
		"1", "2", "5", "10", "20", "30", "50", "100", "250", "500", "1000", "2400"
	)

	fun toLegacyMaterial(
		material: Material,
		nullifyEmptyFields: Boolean = false
	): LegacyMaterial = LegacyMaterial.create(
		material.fbet.takeIf { !nullifyEmptyFields || it.isNotEmpty() },
		material.fben.takeIf { !nullifyEmptyFields || it.isNotEmpty() },
		material.UNnr.takeIf { !nullifyEmptyFields || it.isNotEmpty() },
		material.namn,
		material.klassKod,
		material.NEMmg,
		material.tpKat,
		material.frpGrp.takeIf { !nullifyEmptyFields || it.isNotEmpty() },
		material.tunnelKod.takeIf { !nullifyEmptyFields || it.isNotEmpty() },
		material.miljo
	)

	fun serializeV1(document: LegacyDocument): ByteArray =
		document.toJson().toString().toByteArray(Charsets.UTF_8)

	fun serializeV2(document: Document): ByteArray =
		ByteArrayOutputStream().use { out ->
			DocumentJson.writeDocument(document, out)
			out.toByteArray()
		}

	fun generateV1Document(
		random: Random,
		rowCount: Int = random.nextInt(MIN_ROWS, MAX_ROWS + 1)
	): LegacyDocument {
		val doc = LegacyDocument(UUID.randomUUID())
		doc.name = randomNullableString(random, sampleNames)
		doc.sender = randomNullableString(random, sampleAddresses)
		doc.recipient = randomNullableString(random, sampleAddresses)
		doc.author = randomNullableString(random, sampleAddresses)
		doc.timestamp = if (random.nextInt(5) == 0) {
			null
		} else {
			randomJodaDateTime(random)
		}
		doc.setHasUnsavedChanges(random.nextBoolean())
		doc.setIsProtectedTransport(
			when (random.nextInt(3)) {
				0 -> null
				1 -> false
				else -> true
			}
		)
		doc.vehicleReg = when (random.nextInt(3)) {
			0 -> null
			1 -> ""
			else -> randomVehicleReg(random)
		}
		doc.vehicleType = when (random.nextInt(3)) {
			0 -> null
			1 -> ""
			else -> vehicleTypes[random.nextInt(vehicleTypes.size)]
		}

		// Pick distinct catalog materials so v1.7 addOrUpdateRow does not overwrite an earlier row.
		val catalogPool = amkatMaterials.shuffled(random).iterator()
		repeat(rowCount) {
			val isCustom = random.nextInt(6) == 0
			val row = if (isCustom || !catalogPool.hasNext()) {
				generateV1CustomRow(random)
			} else {
				generateV1CatalogRow(random, catalogPool.next())
			}
			doc.addOrUpdateRow(row)
		}

		return doc
	}

	fun generateV1CatalogRow(random: Random, catalogMaterial: Material): LegacyDocumentRow {
		val legacyMaterial = toLegacyMaterial(
			material = catalogMaterial,
			nullifyEmptyFields = random.nextBoolean()
		)
		return LegacyDocumentRow(legacyMaterial).apply {
			numberOfPackages = random.nextInt(1, 200)
			typeOfPackages = if (random.nextInt(10) == 0) {
				null
			} else {
				packageTypes[random.nextInt(packageTypes.size)]
			}
			setIsVolume(!legacyMaterial.hasNEM() && random.nextBoolean())
			weightVolume = BigDecimal(decimalWeights[random.nextInt(decimalWeights.size)])
			amount = if (legacyMaterial.hasNEM()) {
				BigDecimal(nemAmounts[random.nextInt(nemAmounts.size)])
			} else {
				BigDecimal.ZERO
			}
		}
	}

	fun generateV1CustomRow(random: Random): LegacyDocumentRow {
		val text = customRowTexts[random.nextInt(customRowTexts.size)]
		val labelCount = random.nextInt(0, 4)
		val labels = labelCodes.shuffled(random).take(labelCount).sorted()
		val material = LegacyMaterial.createCustom(text, labels, null)
		return LegacyDocumentRow(material)
	}

	fun generateV2Document(
		random: Random,
		rowCount: Int = random.nextInt(MIN_ROWS, MAX_ROWS + 1)
	): Document {
		val catalogPool = amkatMaterials.shuffled(random).iterator()
		val rows = List(rowCount) {
			val isFreeText = random.nextInt(6) == 0
			if (isFreeText || !catalogPool.hasNext()) {
				val labelCount = random.nextInt(0, 4)
				val labels = labelCodes.shuffled(random).take(labelCount).sorted()
				DocumentRow(
					material = Material(
						fbet = "",
						fben = "",
						UNnr = "",
						namn = customRowTexts[random.nextInt(customRowTexts.size)],
						klassKod = labels,
						NEMmg = 0,
						tpKat = 0,
						frpGrp = "",
						tunnelKod = "",
						miljo = false,
						source = MaterialSource.NONE
					),
					amount = BigDecimal.ZERO,
					numberOfPackages = 0,
					typeOfPackages = "",
					isVolume = false,
					weightVolume = BigDecimal.ZERO,
					isFreeText = true
				)
			} else {
				val base = catalogPool.next().copy(source = MaterialSource.NONE)
				val material = if (random.nextInt(10) == 0) {
					base.copy(tpKat = random.nextInt(0, Material.TPKAT_MAX + 1))
				} else {
					base
				}
				DocumentRow(
					material = material,
					amount = if (material.hasNEM()) {
						BigDecimal(nemAmounts[random.nextInt(nemAmounts.size)])
					} else {
						BigDecimal.ZERO
					},
					numberOfPackages = random.nextInt(1, 200),
					typeOfPackages = packageTypes[random.nextInt(packageTypes.size)],
					isVolume = if (material.hasNEM()) false else random.nextBoolean(),
					weightVolume = BigDecimal(decimalWeights[random.nextInt(decimalWeights.size)]),
					isFreeText = false
				)
			}
		}

		return Document(
			id = UUID.randomUUID(),
			rows = rows,
			timestamp = if (random.nextInt(5) == 0) null else randomOffsetDateTime(random),
			author = randomNonNullString(random, sampleAddresses),
			name = randomNonNullString(random, sampleNames),
			sender = randomNonNullString(random, sampleAddresses),
			recipient = randomNonNullString(random, sampleAddresses),
			isProtectedTransport = random.nextBoolean(),
			vehicleReg = if (random.nextBoolean()) randomVehicleReg(random) else "",
			vehicleType = if (random.nextBoolean()) vehicleTypes[random.nextInt(vehicleTypes.size)] else ""
		)
	}

	private fun randomNullableString(random: Random, pool: List<String>): String? =
		when (random.nextInt(4)) {
			0 -> null
			1 -> ""
			else -> pool[random.nextInt(pool.size)]
		}

	private fun randomNonNullString(random: Random, pool: List<String>): String =
		if (random.nextInt(3) == 0) "" else pool[random.nextInt(pool.size)]

	private fun randomVehicleReg(random: Random): String {
		val digits = random.nextInt(100000, 999999)
		return if (random.nextBoolean()) {
			digits.toString()
		} else {
			val letters = (1..3).map { ('A' + random.nextInt(26)) }.joinToString("")
			"$letters ${random.nextInt(100, 999)}"
		}
	}

	private fun randomJodaDateTime(random: Random): DateTime {
		val epochSeconds = random.nextLong(1_451_606_400L, 1_893_456_000L) // 2016..2030
		val millisOffset = random.nextInt(1000)
		val zone = jodaZones[random.nextInt(jodaZones.size)]
		return DateTime(epochSeconds * 1000L + millisOffset, zone)
	}

	private fun randomOffsetDateTime(random: Random): OffsetDateTime {
		val epochSeconds = random.nextLong(1_451_606_400L, 1_893_456_000L)
		val offset = javaOffsets[random.nextInt(javaOffsets.size)]
		return OffsetDateTime.ofInstant(java.time.Instant.ofEpochSecond(epochSeconds), offset)
			.truncatedTo(ChronoUnit.SECONDS)
	}

	@OptIn(ExperimentalSerializationApi::class)
	private fun loadAmkatMaterials(): List<Material> {
		val candidates = listOf(
			File("src/main/assets/amkat.mini.json"),
			File("app/src/main/assets/amkat.mini.json")
		)
		val assetFile = candidates.firstOrNull { it.isFile }
			?: error("Could not locate amkat.mini.json from working dir ${File(".").absolutePath}")

		val json = Json {
			ignoreUnknownKeys = true
			coerceInputValues = true
		}

		return assetFile.inputStream().use { stream ->
			json.decodeToSequence<AmkatAssetDto>(stream, DecodeSequenceMode.ARRAY_WRAPPED)
				.map { it.toMaterial() }
				.toList()
		}.also { list ->
			require(list.isNotEmpty()) { "amkat.mini.json produced an empty material list" }
		}
	}

	@Serializable
	private class AmkatAssetDto(
		@SerialName(Material.Keys.FBET) val fbet: String = "",
		@SerialName(Material.Keys.FBEN) val fben: String = "",
		@SerialName(Material.Keys.UNNR) val unNr: String = "",
		@SerialName(Material.Keys.NAMN) val namn: String,
		@SerialName(Material.Keys.KLASSKOD) val klassKod: List<String> = emptyList(),
		@SerialName(Material.Keys.NEMMG) val nemMg: Int = 0,
		@SerialName(Material.Keys.TPKAT) val tpKat: Int,
		@SerialName(Material.Keys.FRPGRP) val frpGrp: String = "",
		@SerialName(Material.Keys.TUNNELKOD) val tunnelKod: String = "",
		@SerialName(Material.Keys.MILJO) val miljo: Boolean = false
	) {
		fun toMaterial(): Material = Material(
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
			source = MaterialSource.AMKAT
		)
	}
}
