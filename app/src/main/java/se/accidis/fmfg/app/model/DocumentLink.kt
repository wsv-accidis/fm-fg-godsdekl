package se.accidis.fmfg.app.model

import java.io.InputStream
import java.time.OffsetDateTime
import java.util.UUID

/**
 * Model object for a document link.
 */
data class DocumentLink(val id: UUID, val name: String, val timestamp: OffsetDateTime?) :
    Comparable<DocumentLink> {

    override fun compareTo(other: DocumentLink): Int {
        val nameCmp = name.compareTo(other.name, ignoreCase = true)
        if (nameCmp != 0) return nameCmp

        val timeCmp = compareValues(other.timestamp, timestamp)
        if (timeCmp != 0) return timeCmp

        val caseCmp = name.compareTo(other.name)
        if (caseCmp != 0) return caseCmp

        return id.compareTo(other.id)
    }

    companion object {
        fun fromDocument(document: Document): DocumentLink = DocumentLink(
            id = document.id,
            name = document.name,
            timestamp = document.timestamp
        )

        fun fromStream(stream: InputStream): DocumentLink =
            DocumentJson.readDocumentLink(stream)
    }
}
