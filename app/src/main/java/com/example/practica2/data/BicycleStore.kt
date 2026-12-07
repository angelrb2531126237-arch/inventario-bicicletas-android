package com.example.practica2.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class Bicycle(val id: Long, val name: String, val price: Double, val stock: Int, val note: String)

class BicycleStore(context: Context) : SQLiteOpenHelper(context, "bicycles.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE bicycles (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL CHECK(length(trim(name)) BETWEEN 1 AND 80),
                price REAL NOT NULL CHECK(price BETWEEN 0.01 AND 1000000),
                stock INTEGER NOT NULL CHECK(stock BETWEEN 0 AND 100000),
                note TEXT NOT NULL CHECK(length(note) <= 240)
            )"""
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        error("Migración pendiente de $oldVersion a $newVersion")
    }

    fun list(): List<Bicycle> = readableDatabase.query(
        "bicycles", arrayOf("id", "name", "price", "stock", "note"),
        null, null, null, null, "id DESC"
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) {
                add(Bicycle(cursor.getLong(0), cursor.getString(1), cursor.getDouble(2),
                    cursor.getInt(3), cursor.getString(4)))
            }
        }
    }

    fun save(place: Bicycle) {
        val values = ContentValues().apply {
            put("name", place.name)
            put("price", place.price)
            put("stock", place.stock)
            put("note", place.note)
        }
        if (place.id == 0L) {
            writableDatabase.insertOrThrow("bicycles", null, values)
        } else {
            check(writableDatabase.update("bicycles", values, "id = ?", arrayOf(place.id.toString())) == 1)
        }
    }

    fun delete(id: Long) {
        check(writableDatabase.delete("bicycles", "id = ?", arrayOf(id.toString())) == 1)
    }
}
