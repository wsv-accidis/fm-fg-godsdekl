package se.accidis.fmfg.app.model

import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import se.accidis.fmfg.legacy.v1.Document as LegacyDocument
import se.accidis.fmfg.legacy.v1.DocumentLink as LegacyDocumentLink
import java.io.ByteArrayInputStream
import kotlin.random.Random

/**
 * Verifies DocumentLink metadata parsing for both v1.7 and v2.0 serialized documents.
 */
class DocumentLinkCompatibilityTest {

	@Test
	fun parseLink_randomV1Documents() {
		val random = Random(DocumentTestFixtures.DEFAULT_SEED + 3L)

		for (round in 1..DocumentTestFixtures.DEFAULT_ROUNDS) {
			val v1Doc = DocumentTestFixtures.generateV1Document(random)
			val bytes = DocumentTestFixtures.serializeV1(v1Doc)
			val rawJson = bytes.toString(Charsets.UTF_8)

			val legacyLink = LegacyDocumentLink.fromJson(JSONObject(rawJson))
			val v2Link = ByteArrayInputStream(bytes).use { DocumentLink.fromStream(it) }

			DocumentTestAssertions.assertV1LinkMatchesV2(
				expected = v1Doc,
				actual = v2Link,
				rawJson = rawJson,
				context = "v1.7 -> v2.0 DocumentLink round $round/${DocumentTestFixtures.DEFAULT_ROUNDS}"
			)
			assertEquals("Legacy vs v2.0 link id", legacyLink.id, v2Link.id)
			assertEquals("Legacy vs v2.0 link name", legacyLink.name, v2Link.name)
		}
	}

	@Test
	fun parseLink_randomV2Documents() {
		val random = Random(DocumentTestFixtures.DEFAULT_SEED + 4L)

		for (round in 1..DocumentTestFixtures.DEFAULT_ROUNDS) {
			val v2Doc = DocumentTestFixtures.generateV2Document(random)
			val bytes = DocumentTestFixtures.serializeV2(v2Doc)
			val rawJson = bytes.toString(Charsets.UTF_8)

			val v2Link = ByteArrayInputStream(bytes).use { DocumentLink.fromStream(it) }

			DocumentTestAssertions.assertV2LinkMatches(
				expected = v2Doc,
				actual = v2Link,
				rawJson = rawJson,
				context = "v2.0 -> v2.0 DocumentLink round $round/${DocumentTestFixtures.DEFAULT_ROUNDS}"
			)
		}
	}

	@Test
	fun edgeCase_linkWithMissingNameAndNullTimestamp() {
		val v1Doc = LegacyDocument().apply {
			name = null
			timestamp = null
		}
		val bytes = DocumentTestFixtures.serializeV1(v1Doc)
		val v2Link = ByteArrayInputStream(bytes).use { DocumentLink.fromStream(it) }

		assertEquals(v1Doc.id, v2Link.id)
		assertEquals("", v2Link.name)
		assertNull(v2Link.timestamp)
	}

	@Test
	fun edgeCase_linkPreservesInstantAcrossTimeZones() {
		val zones = listOf(
			DateTimeZone.UTC,
			DateTimeZone.forOffsetHours(1),
			DateTimeZone.forOffsetHours(2),
			DateTimeZone.forOffsetHours(-4)
		)

		for (zone in zones) {
			val v1Doc = LegacyDocument().apply {
				name = "Zone $zone"
				timestamp = DateTime(2025, 8, 12, 16, 45, 30, zone)
			}
			val bytes = DocumentTestFixtures.serializeV1(v1Doc)
			val rawJson = bytes.toString(Charsets.UTF_8)
			val v2Link = ByteArrayInputStream(bytes).use { DocumentLink.fromStream(it) }

			DocumentTestAssertions.assertV1LinkMatchesV2(
				expected = v1Doc,
				actual = v2Link,
				rawJson = rawJson,
				context = "DocumentLink zone=$zone"
			)
		}
	}
}
