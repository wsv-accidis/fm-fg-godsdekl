package se.accidis.fmfg.app.services

import androidx.annotation.DrawableRes
import se.accidis.fmfg.app.R
import se.accidis.fmfg.app.model.Document
import se.accidis.fmfg.app.model.Label
import java.util.TreeSet

/**
 * Repository for labels. Static class, holds all data in memory.
 */
object LabelsRepository {
    private val labels: MutableMap<String, Label> = LinkedHashMap()
    private val miljoLabel: Label = Label("MILJÖFARLIGT", R.drawable.label_miljo)

    val allLabels: List<Label> by lazy { labels.values.toList() }

    fun getLabelsByDocument(document: Document): List<Int> {
        var hasMiljo = false
        val klassKodSet = TreeSet<String>() // TreeSet ensures sorting
        for (material in document.materialsSet) {
            if (material.miljo) {
                hasMiljo = true
            }
            klassKodSet.addAll(material.klassKod)
        }

        val labelDrawables = ArrayList<Int>()
        for (klassKod in klassKodSet) {
            val label = getLabelByKlassKod(klassKod)
            if (null != label && !labelDrawables.contains(label.drawable)) {
                labelDrawables.add(label.drawable)
            }
        }

        if (hasMiljo) {
            labelDrawables.add(miljoLabel.drawable)
        }

        return labelDrawables
    }

    fun getLabelByKlassKod(klassKod: String): Label? {
        if (labels.containsKey(klassKod)) {
            return labels[klassKod]
        }

        // Fallback label in case we don't have an exact match (this shouldn't happen)
        var fallback = klassKod.dropLast(1)
        while ("" != fallback) {
            if (labels.containsKey(fallback)) {
                return labels[fallback]
            }
            fallback = fallback.dropLast(1)
        }

        return null
    }

    private fun putLabel(
        klassKod: String,
        @DrawableRes drawable: Int
    ) {
        labels[klassKod] = Label(klassKod, drawable)
    }

    init {
        putLabel("1", R.drawable.label_1)

        putLabel("1.1A", R.drawable.label_11a)
        putLabel("1.1B", R.drawable.label_11b)
        putLabel("1.1C", R.drawable.label_11c)
        putLabel("1.1D", R.drawable.label_11d)
        putLabel("1.1E", R.drawable.label_11e)
        putLabel("1.1F", R.drawable.label_11f)
        putLabel("1.1G", R.drawable.label_11g)
        putLabel("1.1J", R.drawable.label_11j)
        putLabel("1.1L", R.drawable.label_11l)

        putLabel("1.2B", R.drawable.label_12b)
        putLabel("1.2C", R.drawable.label_12c)
        putLabel("1.2D", R.drawable.label_12d)
        putLabel("1.2E", R.drawable.label_12e)
        putLabel("1.2F", R.drawable.label_12f)
        putLabel("1.2G", R.drawable.label_12g)
        putLabel("1.2H", R.drawable.label_12h)
        putLabel("1.2J", R.drawable.label_12j)
        putLabel("1.2K", R.drawable.label_12k)
        putLabel("1.2L", R.drawable.label_12l)

        putLabel("1.3C", R.drawable.label_13c)
        putLabel("1.3G", R.drawable.label_13g)
        putLabel("1.3H", R.drawable.label_13h)
        putLabel("1.3J", R.drawable.label_13j)
        putLabel("1.3K", R.drawable.label_13k)
        putLabel("1.3L", R.drawable.label_13l)

        putLabel("1.4", R.drawable.label_14)
        putLabel("1.4B", R.drawable.label_14b)
        putLabel("1.4C", R.drawable.label_14c)
        putLabel("1.4D", R.drawable.label_14d)
        putLabel("1.4E", R.drawable.label_14e)
        putLabel("1.4F", R.drawable.label_14f)
        putLabel("1.4G", R.drawable.label_14g)
        putLabel("1.4S", R.drawable.label_14s)

        putLabel("1.5", R.drawable.label_15)
        putLabel("1.5D", R.drawable.label_15d)

        putLabel("1.6", R.drawable.label_16)
        putLabel("1.6N", R.drawable.label_16n)

        putLabel("2.1", R.drawable.label_21)
        putLabel("2.2", R.drawable.label_22)
        putLabel("2.3", R.drawable.label_23)

        putLabel("3", R.drawable.label_3)

        putLabel("4.1", R.drawable.label_41)
        putLabel("4.2", R.drawable.label_42)
        putLabel("4.3", R.drawable.label_43)

        putLabel("5.1", R.drawable.label_51)
        putLabel("5.2", R.drawable.label_52)

        putLabel("6.1", R.drawable.label_61)
        putLabel("6.2", R.drawable.label_62)

        putLabel("7", R.drawable.label_7)
        putLabel("7E", R.drawable.label_7e)

        putLabel("8", R.drawable.label_8)

        putLabel("9", R.drawable.label_9)
        putLabel("9A", R.drawable.label_9a)
    }
}
