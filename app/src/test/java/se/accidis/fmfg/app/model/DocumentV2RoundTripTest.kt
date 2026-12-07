package se.accidis.fmfg.app.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.math.BigDecimal
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.UUID
import kotlin.random.Random

/**
 * Verifies v2.0 <-> v2.0 serialization stability, both for native v2.0 documents
 * and for v1.7 documents migrated and re-saved by v2.0.
 */
class DocumentV2RoundTripTest {

	@Test
	fun roundTrip_randomNativeV2Documents() {
		val random = Random(DocumentTestFixtures.DEFAULT_SEED + 1L)

		for (round in 1..DocumentTestFixtures.DEFAULT_ROUNDS) {
			val original = DocumentTestFixtures.generateV2Document(random)
			val bytes = DocumentTestFixtures.serializeV2(original)
			val rawJson = bytes.toString(Charsets.UTF_8)

			val decoded = ByteArrayInputStream(bytes).use { DocumentJson.readDocument(it) }

			DocumentTestAssertions.assertV2DocumentsEqual(
				expected = original,
				actual = decoded,
				rawJson = rawJson,
				context = "v2.0 -> v2.0 round $round/${DocumentTestFixtures.DEFAULT_ROUNDS} (seed=${DocumentTestFixtures.DEFAULT_SEED + 1L})"
			)
		}
	}

	@Test
	fun roundTrip_migratedV1DocumentsReSerializedInV2() {
		val random = Random(DocumentTestFixtures.DEFAULT_SEED + 2L)

		for (round in 1..DocumentTestFixtures.DEFAULT_ROUNDS) {
			val v1Doc = DocumentTestFixtures.generateV1Document(random)
			val v1Bytes = DocumentTestFixtures.serializeV1(v1Doc)
			val migratedV2 = ByteArrayInputStream(v1Bytes).use { DocumentJson.readDocument(it) }

			val v2Bytes = DocumentTestFixtures.serializeV2(migratedV2)
			val v2Json = v2Bytes.toString(Charsets.UTF_8)
			val reloadedV2 = ByteArrayInputStream(v2Bytes).use { DocumentJson.readDocument(it) }

			DocumentTestAssertions.assertV2DocumentsEqual(
				expected = migratedV2,
				actual = reloadedV2,
				rawJson = v2Json,
				context = "v1.7 -> v2.0 -> v2.0 round $round/${DocumentTestFixtures.DEFAULT_ROUNDS} (seed=${DocumentTestFixtures.DEFAULT_SEED + 2L})"
			)
			DocumentTestAssertions.assertV1DocumentMatchesV2(
				expected = v1Doc,
				actual = reloadedV2,
				rawJson = v2Json,
				context = "v1.7 original vs double-round-tripped v2.0 round $round"
			)
		}
	}

	@Test
	fun edgeCase_v2FreeTextRowPreservesIsFreeTextAndLabels() {
		val doc = Document(
			id = UUID.randomUUID(),
			rows = listOf(
				DocumentRow(
					material = Material(
						fbet = "",
						fben = "",
						UNnr = "",
						namn = "TÖMD FÖRPACKNING, SENASTE INNEHÅLL 3",
						klassKod = listOf("3", "8"),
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
			),
			timestamp = OffsetDateTime.of(2026, 12, 7, 17, 0, 0, 0, ZoneOffset.ofHours(1)),
			author = "Testförfattare",
			name = "v2.0 fritext",
			sender = "Avsändare",
			recipient = "Mottagare",
			isProtectedTransport = true,
			vehicleReg = "123456",
			vehicleType = "Tgb 30"
		)

		val bytes = DocumentTestFixtures.serializeV2(doc)
		val rawJson = bytes.toString(Charsets.UTF_8)
		assertTrue("Expected native boolean IsFreeText in v2.0 JSON", rawJson.contains("\"IsFreeText\":true"))
		assertTrue("Expected native boolean ProtectedTransport in v2.0 JSON", rawJson.contains("\"ProtectedTransport\":true"))

		val decoded = ByteArrayInputStream(bytes).use { DocumentJson.readDocument(it) }
		DocumentTestAssertions.assertV2DocumentsEqual(doc, decoded, rawJson, "v2.0 free-text row")
	}

	@Test
	fun edgeCase_v2TransportCategoryFourRoundTrips() {
		val base = DocumentTestFixtures.amkatMaterials.first().copy(
			tpKat = 4,
			source = MaterialSource.NONE
		)
		val doc = Document(
			id = UUID.randomUUID(),
			rows = listOf(
				DocumentRow(
					material = base,
					amount = BigDecimal.ZERO,
					numberOfPackages = 2,
					typeOfPackages = "lådor",
					isVolume = false,
					weightVolume = BigDecimal("15.5"),
					isFreeText = false
				)
			),
			timestamp = OffsetDateTime.of(2026, 6, 15, 9, 10, 11, 0, ZoneOffset.ofHours(2)),
			author = "",
			name = "TpKat 4",
			sender = "",
			recipient = "",
			isProtectedTransport = false,
			vehicleReg = "",
			vehicleType = ""
		)

		val bytes = DocumentTestFixtures.serializeV2(doc)
		val rawJson = bytes.toString(Charsets.UTF_8)
		val decoded = ByteArrayInputStream(bytes).use { DocumentJson.readDocument(it) }

		assertEquals(4, decoded.rows.single().material.tpKat)
		DocumentTestAssertions.assertV2DocumentsEqual(doc, decoded, rawJson, "v2.0 tpKat=4")
	}
}
