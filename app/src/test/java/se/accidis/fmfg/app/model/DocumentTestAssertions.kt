package se.accidis.fmfg.app.model

import org.joda.time.DateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import se.accidis.fmfg.legacy.v1.Document as LegacyDocument
import se.accidis.fmfg.legacy.v1.DocumentRow as LegacyDocumentRow
import se.accidis.fmfg.legacy.v1.Material as LegacyMaterial
import java.math.BigDecimal
import java.time.Instant
import java.time.OffsetDateTime
import java.time.temporal.ChronoUnit

/**
 * Field-by-field and calculation assertions for v1.7 -> v2.0 and v2.0 <-> v2.0 round-trip tests.
 */
internal object DocumentTestAssertions {

	fun assertV1DocumentMatchesV2(
		expected: LegacyDocument,
		actual: Document,
		rawJson: String,
		context: String
	) {
		val msg = "$context\nJSON: $rawJson"

		assertEquals("Id mismatch ($msg)", expected.id, actual.id)
		assertTimestampMatches(expected.timestamp, actual.timestamp, msg)
		assertEquals("Name mismatch ($msg)", expected.name.orEmpty(), actual.name)
		assertEquals("Sender mismatch ($msg)", expected.sender.orEmpty(), actual.sender)
		assertEquals("Recipient mismatch ($msg)", expected.recipient.orEmpty(), actual.recipient)
		assertEquals("Author mismatch ($msg)", expected.author.orEmpty(), actual.author)
		assertEquals(
			"ProtectedTransport mismatch ($msg)",
			expected.isProtectedTransport,
			actual.isProtectedTransport
		)
		assertEquals("VehicleReg mismatch ($msg)", expected.vehicleReg.orEmpty(), actual.vehicleReg)
		assertEquals("VehicleType mismatch ($msg)", expected.vehicleType.orEmpty(), actual.vehicleType)

		assertEquals("Row count mismatch ($msg)", expected.rows.size, actual.rows.size)
		expected.rows.forEachIndexed { index, expectedRow ->
			assertV1RowMatchesV2(expectedRow, actual.rows[index], index, msg)
		}

		// Derived document calculations
		assertBigDecimalEquals("totalNEMkg ($msg)", expected.totalNEMkg, actual.totalNEMkg)
		assertBigDecimalEquals(
			"calculatedTotalValue ($msg)",
			expected.calculatedTotalValue,
			actual.calculatedTotalValue
		)
		for (tpKat in LegacyMaterial.TPKAT_MIN..LegacyMaterial.TPKAT_MAX) {
			assertBigDecimalEquals(
				"calculatedValueByTpKat($tpKat) ($msg)",
				expected.getCalculatedValueByTpKat(tpKat),
				actual.calculatedValueByTpKat(tpKat)
			)
		}
	}

	fun assertV2DocumentsEqual(
		expected: Document,
		actual: Document,
		rawJson: String,
		context: String
	) {
		val msg = "$context\nJSON: $rawJson"

		assertEquals("Id mismatch ($msg)", expected.id, actual.id)
		assertOffsetDateTimeMatches(expected.timestamp, actual.timestamp, msg)
		assertEquals("Name mismatch ($msg)", expected.name, actual.name)
		assertEquals("Sender mismatch ($msg)", expected.sender, actual.sender)
		assertEquals("Recipient mismatch ($msg)", expected.recipient, actual.recipient)
		assertEquals("Author mismatch ($msg)", expected.author, actual.author)
		assertEquals(
			"ProtectedTransport mismatch ($msg)",
			expected.isProtectedTransport,
			actual.isProtectedTransport
		)
		assertEquals("VehicleReg mismatch ($msg)", expected.vehicleReg, actual.vehicleReg)
		assertEquals("VehicleType mismatch ($msg)", expected.vehicleType, actual.vehicleType)

		assertEquals("Row count mismatch ($msg)", expected.rows.size, actual.rows.size)
		expected.rows.forEachIndexed { index, expectedRow ->
			val actualRow = actual.rows[index]
			val rowMsg = "Row[$index] ($msg)"
			assertEquals("Material mismatch in $rowMsg", expectedRow.material, actualRow.material)
			assertBigDecimalEquals("Amount in $rowMsg", expectedRow.amount, actualRow.amount)
			assertEquals(
				"NumberOfPackages in $rowMsg",
				expectedRow.numberOfPackages,
				actualRow.numberOfPackages
			)
			assertEquals(
				"TypeOfPackages in $rowMsg",
				expectedRow.typeOfPackages,
				actualRow.typeOfPackages
			)
			assertEquals("IsVolume in $rowMsg", expectedRow.isVolume, actualRow.isVolume)
			assertBigDecimalEquals(
				"WeightVolume in $rowMsg",
				expectedRow.weightVolume,
				actualRow.weightVolume
			)
			assertEquals("IsFreeText in $rowMsg", expectedRow.isFreeText, actualRow.isFreeText)
			assertBigDecimalEquals("NEMkg in $rowMsg", expectedRow.NEMkg, actualRow.NEMkg)
			assertBigDecimalEquals(
				"calculatedValue in $rowMsg",
				expectedRow.calculatedValue,
				actualRow.calculatedValue
			)
		}

		assertBigDecimalEquals("totalNEMkg ($msg)", expected.totalNEMkg, actual.totalNEMkg)
		assertBigDecimalEquals(
			"calculatedTotalValue ($msg)",
			expected.calculatedTotalValue,
			actual.calculatedTotalValue
		)
		for (tpKat in Material.TPKAT_MIN..Material.TPKAT_MAX) {
			assertBigDecimalEquals(
				"calculatedValueByTpKat($tpKat) ($msg)",
				expected.calculatedValueByTpKat(tpKat),
				actual.calculatedValueByTpKat(tpKat)
			)
		}
	}

	fun assertV1LinkMatchesV2(
		expected: LegacyDocument,
		actual: DocumentLink,
		rawJson: String,
		context: String
	) {
		val msg = "$context\nJSON: $rawJson"
		assertEquals("DocumentLink.id ($msg)", expected.id, actual.id)
		assertEquals("DocumentLink.name ($msg)", expected.name.orEmpty(), actual.name)
		assertTimestampMatches(expected.timestamp, actual.timestamp, msg)
	}

	fun assertV2LinkMatches(
		expected: Document,
		actual: DocumentLink,
		rawJson: String,
		context: String
	) {
		val msg = "$context\nJSON: $rawJson"
		assertEquals("DocumentLink.id ($msg)", expected.id, actual.id)
		assertEquals("DocumentLink.name ($msg)", expected.name, actual.name)
		assertOffsetDateTimeMatches(expected.timestamp, actual.timestamp, msg)
	}

	private fun assertV1RowMatchesV2(
		expected: LegacyDocumentRow,
		actual: DocumentRow,
		index: Int,
		contextMsg: String
	) {
		val rowMsg = "Row[$index] ($contextMsg)"
		val expMat = expected.material
		val actMat = actual.material

		assertEquals("fbet in $rowMsg", expMat.fbet.orEmpty(), actMat.fbet)
		assertEquals("fben in $rowMsg", expMat.fben.orEmpty(), actMat.fben)
		assertEquals("UNnr in $rowMsg", expMat.uNnr.orEmpty(), actMat.UNnr)
		assertEquals("namn in $rowMsg", expMat.namn.orEmpty(), actMat.namn)
		assertEquals("klassKod in $rowMsg", expMat.klassKod, actMat.klassKod)
		assertEquals("NEMmg in $rowMsg", expMat.neMmg, actMat.NEMmg)
		assertEquals("tpKat in $rowMsg", expMat.tpKat, actMat.tpKat)
		assertEquals("frpGrp in $rowMsg", expMat.frpGrp.orEmpty(), actMat.frpGrp)
		assertEquals("tunnelKod in $rowMsg", expMat.tunnelkod.orEmpty(), actMat.tunnelKod)
		assertEquals("miljo in $rowMsg", expMat.miljo, actMat.miljo)
		assertEquals("source in $rowMsg", MaterialSource.NONE, actMat.source)

		assertBigDecimalEquals("amount in $rowMsg", expected.amount, actual.amount)
		assertEquals("numberOfPackages in $rowMsg", expected.numberOfPackages, actual.numberOfPackages)
		assertEquals(
			"typeOfPackages in $rowMsg",
			expected.typeOfPackages.orEmpty(),
			actual.typeOfPackages
		)
		assertEquals("isVolume in $rowMsg", expected.isVolume, actual.isVolume)
		assertBigDecimalEquals("weightVolume in $rowMsg", expected.weightVolume, actual.weightVolume)

		val expectedIsFreeText =
			expected.isFreeText || (expected.numberOfPackages == 0 && expected.weightVolume.signum() == 0)
		assertEquals("isFreeText in $rowMsg", expectedIsFreeText, actual.isFreeText)

		assertBigDecimalEquals("NEMkg in $rowMsg", expected.neMkg, actual.NEMkg)
		assertBigDecimalEquals(
			"calculatedValue in $rowMsg",
			expected.calculatedValue,
			actual.calculatedValue
		)
	}

	private fun assertTimestampMatches(
		expected: DateTime?,
		actual: OffsetDateTime?,
		msg: String
	) {
		if (expected == null) {
			assertNull("Expected null timestamp ($msg)", actual)
		} else {
			assertNotNull("Expected non-null timestamp ($msg)", actual)
			// v1.7 serializes with ISODateTimeFormat.dateTimeNoMillis() (whole-second precision)
			val expectedInstant = Instant.ofEpochMilli(expected.millis).truncatedTo(ChronoUnit.SECONDS)
			val actualInstant = actual!!.toInstant().truncatedTo(ChronoUnit.SECONDS)
			assertEquals("Timestamp instant mismatch ($msg)", expectedInstant, actualInstant)
			assertEquals(
				"Timestamp offset mismatch ($msg)",
				expected.zone.getOffset(expected.millis) / 1000,
				actual.offset.totalSeconds
			)
		}
	}

	private fun assertOffsetDateTimeMatches(
		expected: OffsetDateTime?,
		actual: OffsetDateTime?,
		msg: String
	) {
		if (expected == null) {
			assertNull("Expected null timestamp ($msg)", actual)
		} else {
			assertNotNull("Expected non-null timestamp ($msg)", actual)
			assertEquals(
				"Timestamp instant mismatch ($msg)",
				expected.toInstant().truncatedTo(ChronoUnit.SECONDS),
				actual!!.toInstant().truncatedTo(ChronoUnit.SECONDS)
			)
			assertEquals("Timestamp offset mismatch ($msg)", expected.offset, actual.offset)
		}
	}

	private fun assertBigDecimalEquals(
		label: String,
		expected: BigDecimal,
		actual: BigDecimal
	) {
		assertTrue(
			"$label expected <$expected> but was <$actual>",
			expected.compareTo(actual) == 0
		)
	}
}
