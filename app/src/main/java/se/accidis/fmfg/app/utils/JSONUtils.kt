package se.accidis.fmfg.app.utils

import org.joda.time.DateTime
import org.joda.time.format.ISODateTimeFormat
import org.json.JSONObject

/**
 * Utility methods for working with JSON.
 */
object JSONUtils {
    private const val BOOLEAN_TRUE = 1

    private val isoDateTimeFormatter = ISODateTimeFormat.dateTimeNoMillis()

    fun optDateTime(json: JSONObject, key: String): DateTime? =
        parseDateTime(json.optString(key))

    fun parseDateTime(str: String?): DateTime? =
        if (!str.isNullOrEmpty()) isoDateTimeFormatter.parseDateTime(str) else null

    fun putDateTime(json: JSONObject, key: String, dateTime: DateTime?) {
        if (null != dateTime) {
            json.put(key, dateTime.toString(isoDateTimeFormatter))
        } else {
            json.put(key, null)
        }
    }

    fun optBoolean(json: JSONObject, key: String?): Boolean {
        if (key == null || !json.has(key) || json.isNull(key)) {
            return false
        }
        return when (val value = json.opt(key) ?: return false) {
            is Boolean -> value
            is Number -> value.toInt() == BOOLEAN_TRUE
            else -> false
        }
    }

    fun putBooleanIfTrue(json: JSONObject, key: String, value: Boolean) {
        if (value) {
            json.put(key, BOOLEAN_TRUE)
        }
    }

    fun putOptString(json: JSONObject, key: String, value: String) {
        if (value.isNotEmpty()) {
            json.put(key, value)
        }
    }
}
