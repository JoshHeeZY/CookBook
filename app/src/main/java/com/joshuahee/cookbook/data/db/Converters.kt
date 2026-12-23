package com.joshuahee.cookbook.data.db

import androidx.room.TypeConverter
import com.joshuahee.cookbook.data.Category
import com.joshuahee.cookbook.data.Difficulty

class Converters {

    @TypeConverter
    fun fromList(list: List<String>): String = StringListCodec.encode(list)

    @TypeConverter
    fun toList(value: String): List<String> = StringListCodec.decode(value)

    @TypeConverter
    fun fromDifficulty(difficulty: Difficulty): String = difficulty.name

    @TypeConverter
    fun toDifficulty(value: String): Difficulty =
        Difficulty.entries.firstOrNull { it.name == value } ?: Difficulty.Medium

    @TypeConverter
    fun fromCategory(category: Category?): String? = category?.name

    @TypeConverter
    fun toCategory(value: String?): Category? = Category.entries.firstOrNull { it.name == value }
}

/**
 * Stores a list of strings in one column, one item per line.
 * Backslashes and newlines inside items are escaped so any text round-trips.
 */
object StringListCodec {

    fun encode(list: List<String>): String =
        list.joinToString("\n") { it.replace("\\", "\\\\").replace("\n", "\\n") }

    fun decode(value: String): List<String> {
        if (value.isEmpty()) return emptyList()
        return value.split("\n").map { unescape(it) }
    }

    private fun unescape(item: String): String {
        val out = StringBuilder(item.length)
        var i = 0
        while (i < item.length) {
            val c = item[i]
            if (c == '\\' && i + 1 < item.length) {
                out.append(if (item[i + 1] == 'n') '\n' else item[i + 1])
                i += 2
            } else {
                out.append(c)
                i++
            }
        }
        return out.toString()
    }
}
