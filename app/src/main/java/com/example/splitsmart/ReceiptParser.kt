package com.example.splitsmart

object ReceiptParser {

    data class ParsedResult(
        val items: List<Item>,
        val total: Int
    )

    fun parse(text: String): ParsedResult {
        val lines = text.lines()
        val items = mutableListOf<Item>()
        var total = 0

        for (line in lines) {
            val parts = line.trim().split(" ")
            if (parts.size >= 2) {
                val last = parts.last().replace(",", "")
                val price = last.toIntOrNull()

                if (price != null) {
                    if (line.lowercase().contains("total")) {
                        total = price
                    } else {
                        val name = parts.dropLast(1).joinToString(" ")
                        items.add(Item(name, price.toString()))
                    }
                }
            }
        }
        return ParsedResult(items, total)
    }
}
