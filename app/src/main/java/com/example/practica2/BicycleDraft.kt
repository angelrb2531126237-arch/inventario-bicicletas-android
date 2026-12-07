package com.example.practica2

import com.example.practica2.data.Bicycle

data class BicycleDraft(val name: String, val price: String, val stock: String, val note: String) {
    fun errors(): Map<String, String> = buildMap {
        if (name.isBlank() || name.trim().length > 80) put("name", "Escribe un modelo de 1 a 80 caracteres.")
        if (decimal(price) !in 0.01..1000000.0 || !price.trim().matches(Regex("[0-9]+([.,][0-9]{1,2})?"))) put("price", "Usa un precio de 0.01 a 1000000 con hasta dos decimales.")
        if ((stock.trim().toIntOrNull() ?: -1) !in 0..100000) put("stock", "Usa un número entero entre 0 y 100000.")
        if (note.trim().length > 240) put("note", "Usa hasta 240 caracteres.")
    }

    fun toBicycle(id: Long) = Bicycle(id, name.trim(), decimal(price), stock.trim().toInt(), note.trim())

    private fun decimal(value: String): Double =
        value.trim().replace(',', '.').toDoubleOrNull() ?: Double.NaN
}
