package se.accidis.fmfg.app.model

import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import se.accidis.fmfg.legacy.v1.Document as LegacyDocument
import se.accidis.fmfg.legacy.v1.DocumentRow as LegacyDocumentRow
import se.accidis.fmfg.legacy.v1.Material as LegacyMaterial
import java.io.ByteArrayInputStream
import java.math.BigDecimal
import kotlin.random.Random

/**
 * Verifies backward compatibility when documents serialized by v1.7 are deserialized by v2.0.
 */
class DocumentV1CompatibilityTest {

	@Test
	fun roundTrip_randomV1Documents_parseIntactInV2() {
		val random = Random(DocumentTestFixtures.DEFAULT_SEED)

		for (round in 1..DocumentTestFixtures.DEFAULT_ROUNDS) {
			val v1Doc = DocumentTestFixtures.generateV1Document(random)
			val bytes = DocumentTestFixtures.serializeV1(v1Doc)
			val rawJson = bytes.toString(Charsets.UTF_8)

			val v2Doc = ByteArrayInputStream(bytes).use { DocumentJson.readDocument(it) }

			DocumentTestAssertions.assertV1DocumentMatchesV2(
				expected = v1Doc,
				actual = v2Doc,
				rawJson = rawJson,
				context = "v1.7 -> v2.0 round $round/${DocumentTestFixtures.DEFAULT_ROUNDS} (seed=${DocumentTestFixtures.DEFAULT_SEED})"
			)
		}
	}

	@Test
	fun edgeCase_emptyUnsavedV1Document() {
		val v1Doc = LegacyDocument()
		val bytes = DocumentTestFixtures.serializeV1(v1Doc)
		val rawJson = bytes.toString(Charsets.UTF_8)

		val v2Doc = ByteArrayInputStream(bytes).use { DocumentJson.readDocument(it) }

		DocumentTestAssertions.assertV1DocumentMatchesV2(
			expected = v1Doc,
			actual = v2Doc,
			rawJson = rawJson,
			context = "empty unsaved v1.7 document"
		)
		assertTrue("Deserialized empty v1.7 document should report isEmpty", v2Doc.isEmpty)
		assertFalse("Unsaved v1.7 document should not report isSaved", v2Doc.isSaved)
	}

	@Test
	fun edgeCase_protectedTransportTriStateEncoding() {
		val cases = listOf(
			null to false,
			false to false,
			true to true
		)

		for ((legacyFlag, expectedV2Flag) in cases) {
			val v1Doc = LegacyDocument().apply {
				name = "Protected=$legacyFlag"
				setIsProtectedTransport(legacyFlag)
			}
			val bytes = DocumentTestFixtures.serializeV1(v1Doc)
			val rawJson = bytes.toString(Charsets.UTF_8)

			// Verify v1.7 actually used legacy integer encoding (1 = true, 2 = false, omitted = null)
			when (legacyFlag) {
				true -> assertTrue("Expected legacy ProtectedTransport=1 in $rawJson", rawJson.contains("\"ProtectedTransport\":1"))
				false -> assertTrue("Expected legacy ProtectedTransport=2 in $rawJson", rawJson.contains("\"ProtectedTransport\":2"))
				null -> assertFalse("Expected no ProtectedTransport key in $rawJson", rawJson.contains("ProtectedTransport"))
			}

			val v2Doc = ByteArrayInputStream(bytes).use { DocumentJson.readDocument(it) }
			assertEquals("ProtectedTransport=$legacyFlag", expectedV2Flag, v2Doc.isProtectedTransport)
			DocumentTestAssertions.assertV1DocumentMatchesV2(
				expected = v1Doc,
				actual = v2Doc,
				rawJson = rawJson,
				context = "ProtectedTransport=$legacyFlag"
			)
		}
	}

	@Test
	fun edgeCase_unsavedChangesFlagIsIgnored() {
		val v1Doc = LegacyDocument().apply {
			name = "Osparad ändring"
			setHasUnsavedChanges(true)
		}
		val bytes = DocumentTestFixtures.serializeV1(v1Doc)
		val rawJson = bytes.toString(Charsets.UTF_8)
		assertTrue("Expected UnsavedChanges key in v1.7 JSON", rawJson.contains("\"UnsavedChanges\":true"))

		val v2Doc = ByteArrayInputStream(bytes).use { DocumentJson.readDocument(it) }
		DocumentTestAssertions.assertV1DocumentMatchesV2(
			expected = v1Doc,
			actual = v2Doc,
			rawJson = rawJson,
			context = "UnsavedChanges=true"
		)
	}

	@Test
	fun edgeCase_customFreeTextRowsWithZeroOneAndMultipleLabels() {
		val v1Doc = LegacyDocument().apply {
			name = "Fritextrader"
			addOrUpdateRow(LegacyDocumentRow(LegacyMaterial.createCustom("TÖMD FÖRPACKNING", emptyList(), null)))
			addOrUpdateRow(LegacyDocumentRow(LegacyMaterial.createCustom("TÖMD KÄRL, 3", listOf("3"), null)))
			addOrUpdateRow(
				LegacyDocumentRow(
					LegacyMaterial.createCustom("TÖMD IBC-BEHÅLLARE", listOf("1.4S", "3", "8"), null)
				)
			)
		}

		val bytes = DocumentTestFixtures.serializeV1(v1Doc)
		val rawJson = bytes.toString(Charsets.UTF_8)
		assertTrue("Expected v1.7 IsCustom key in JSON", rawJson.contains("\"IsCustom\":true"))

		val v2Doc = ByteArrayInputStream(bytes).use { DocumentJson.readDocument(it) }
		DocumentTestAssertions.assertV1DocumentMatchesV2(
			expected = v1Doc,
			actual = v2Doc,
			rawJson = rawJson,
			context = "custom free-text rows"
		)
		assertTrue("All custom rows must deserialize as isFreeText=true", v2Doc.rows.all { it.isFreeText })
	}

	@Test
	fun edgeCase_legacyNonCustomRowWithZeroPackagesAndZeroWeightPromotesToFreeText() {
		val catalogMaterial = DocumentTestFixtures.amkatMaterials.first()
		val v1Doc = LegacyDocument().apply {
			name = "Backcompat 0-kolli rad"
			// Non-custom row with 0 packages and 0 weight/volume
			addOrUpdateRow(LegacyDocumentRow(DocumentTestFixtures.toLegacyMaterial(catalogMaterial)))
		}

		val bytes = DocumentTestFixtures.serializeV1(v1Doc)
		val rawJson = bytes.toString(Charsets.UTF_8)
		val v2Doc = ByteArrayInputStream(bytes).use { DocumentJson.readDocument(it) }

		assertEquals(1, v2Doc.rows.size)
		assertTrue(
			"Backcompat check should promote 0-package/0-weight legacy row to isFreeText=true",
			v2Doc.rows.single().isFreeText
		)
		DocumentTestAssertions.assertV1DocumentMatchesV2(
			expected = v1Doc,
			actual = v2Doc,
			rawJson = rawJson,
			context = "legacy 0-pkg/0-weight backcompat row"
		)
	}

	@Test
	fun edgeCase_timestampsAcrossTimeZonesAndNull() {
		val timestamps = listOf(
			null,
			DateTime(2024, 1, 15, 8, 30, 45, DateTimeZone.forOffsetHours(1)),
			DateTime(2024, 7, 1, 14, 5, 0, DateTimeZone.forOffsetHours(2)),
			DateTime(2025, 11, 20, 23, 59, 59, DateTimeZone.UTC),
			DateTime(2023, 3, 10, 6, 15, 30, DateTimeZone.forOffsetHours(-5)),
			DateTime(2026, 5, 1, 12, 0, 1, DateTimeZone.forOffsetHoursMinutes(5, 30))
		)

		for (ts in timestamps) {
			val v1Doc = LegacyDocument().apply {
				name = "TS=$ts"
				timestamp = ts
			}
			val bytes = DocumentTestFixtures.serializeV1(v1Doc)
			val rawJson = bytes.toString(Charsets.UTF_8)
			val v2Doc = ByteArrayInputStream(bytes).use { DocumentJson.readDocument(it) }

			DocumentTestAssertions.assertV1DocumentMatchesV2(
				expected = v1Doc,
				actual = v2Doc,
				rawJson = rawJson,
				context = "timestamp=$ts"
			)
		}
	}

	@Test
	fun edgeCase_specialAndSwedishCharactersInMetadataAndRows() {
		val catalogMaterial = DocumentTestFixtures.amkatMaterials.first()
		val v1Doc = LegacyDocument().apply {
			name = "Övning \"Nord\" \\ ÅÄÖ åäö"
			sender = "Förband 1\n\"Kaj 2\" \\ Gränd\n123 45 Örebro"
			recipient = "Mottagare\tmed tab & radbrytning\nÅmål"
			author = "Mj Örjan Åström\n070-000 00 00"
			vehicleReg = "ÅÄÖ 123"
			vehicleType = "Släpvagn \"tung\""
			addOrUpdateRow(
				LegacyDocumentRow(DocumentTestFixtures.toLegacyMaterial(catalogMaterial)).apply {
					numberOfPackages = 3
					typeOfPackages = "trälådor \"M/90\""
					weightVolume = BigDecimal("12.345")
					amount = BigDecimal("10")
				}
			)
		}

		val bytes = DocumentTestFixtures.serializeV1(v1Doc)
		val rawJson = bytes.toString(Charsets.UTF_8)
		val v2Doc = ByteArrayInputStream(bytes).use { DocumentJson.readDocument(it) }

		DocumentTestAssertions.assertV1DocumentMatchesV2(
			expected = v1Doc,
			actual = v2Doc,
			rawJson = rawJson,
			context = "special & Swedish characters"
		)
	}

	@Test
	fun edgeCase_decimalWeightsAndNemPrecision() {
		val nemMaterial = DocumentTestFixtures.amkatMaterials.first { it.hasNEM() && it.tpKat in 1..3 }
		val nonNemMaterial = DocumentTestFixtures.amkatMaterials.first { !it.hasNEM() && it.tpKat in 1..3 }

		val v1Doc = LegacyDocument().apply {
			name = "Decimalprecision"
			addOrUpdateRow(
				LegacyDocumentRow(DocumentTestFixtures.toLegacyMaterial(nemMaterial)).apply {
					numberOfPackages = 4
					typeOfPackages = "lådor"
					setIsVolume(false)
					weightVolume = BigDecimal("48.75")
					amount = BigDecimal("1234")
				}
			)
			addOrUpdateRow(
				LegacyDocumentRow(DocumentTestFixtures.toLegacyMaterial(nonNemMaterial)).apply {
					numberOfPackages = 2
					typeOfPackages = "dunkar"
					setIsVolume(true)
					weightVolume = BigDecimal("0.125")
					amount = BigDecimal.ZERO
				}
			)
		}

		val bytes = DocumentTestFixtures.serializeV1(v1Doc)
		val rawJson = bytes.toString(Charsets.UTF_8)
		val v2Doc = ByteArrayInputStream(bytes).use { DocumentJson.readDocument(it) }

		DocumentTestAssertions.assertV1DocumentMatchesV2(
			expected = v1Doc,
			actual = v2Doc,
			rawJson = rawJson,
			context = "decimal weights & NEM precision"
		)
	}

	@Test
	fun edgeCase_omittedOptionalMaterialFieldsInV1Json() {
		val legacyMaterial = LegacyMaterial.create(
			null,
			null,
			null,
			"ÄMNE UTAN VALFRIA FÄLT",
			emptyList(),
			0,
			2,
			null,
			null,
			false
		)
		val v1Doc = LegacyDocument().apply {
			name = "Utelämnade fält"
			addOrUpdateRow(
				LegacyDocumentRow(legacyMaterial).apply {
					numberOfPackages = 1
					typeOfPackages = null
					setIsVolume(false)
					weightVolume = BigDecimal("5")
				}
			)
		}

		val bytes = DocumentTestFixtures.serializeV1(v1Doc)
		val rawJson = bytes.toString(Charsets.UTF_8)
		val v2Doc = ByteArrayInputStream(bytes).use { DocumentJson.readDocument(it) }

		DocumentTestAssertions.assertV1DocumentMatchesV2(
			expected = v1Doc,
			actual = v2Doc,
			rawJson = rawJson,
			context = "omitted optional material/row fields"
		)
	}
}
