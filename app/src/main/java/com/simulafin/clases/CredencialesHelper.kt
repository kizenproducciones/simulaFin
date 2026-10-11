package com.simulafin.clases

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/** BD aislada para usuarios: no toca simulafin.db ni sus tablas antiguas. */
class CredencialesHelper(context: Context) :
    SQLiteOpenHelper(context, "simulafin_usuarios.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS Usuario (
                idUsuario INTEGER PRIMARY KEY AUTOINCREMENT,
                nombreUsuario TEXT NOT NULL COLLATE NOCASE UNIQUE,
                claveUsuario TEXT NOT NULL
            )
        """.trimIndent())
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Si en el futuro cambia el esquema, aquí se añaden las migraciones.
        // No borrar tablas ni contraseñas en una actualización.
    }

    fun existeNombreUsuario(nombre: String, excluirId: Long = 0L): Boolean {
        readableDatabase.rawQuery(
            "SELECT idUsuario FROM Usuario WHERE nombreUsuario = ? AND idUsuario != ? LIMIT 1",
            arrayOf(nombre, excluirId.toString())
        ).use { cursor -> return cursor.moveToFirst() }
    }

    fun registrarUsuario(nombre: String, clave: String): Boolean {
        val datos = ContentValues()
        datos.put("nombreUsuario", nombre)
        datos.put("claveUsuario", ClaveSegura.guardar(clave))
        return writableDatabase.insert("Usuario", null, datos) != -1L
    }

    fun iniciarSesion(nombre: String, clave: String): Long {
        readableDatabase.rawQuery(
            "SELECT idUsuario, claveUsuario FROM Usuario WHERE nombreUsuario = ? LIMIT 1",
            arrayOf(nombre)
        ).use { cursor ->
            if (!cursor.moveToFirst()) return 0L
            val id = cursor.getLong(0)
            val valorGuardado = cursor.getString(1)
            return if (ClaveSegura.verificar(clave, valorGuardado)) id else 0L
        }
    }

    fun nombreUsuario(id: Long): String? {
        readableDatabase.rawQuery(
            "SELECT nombreUsuario FROM Usuario WHERE idUsuario = ?",
            arrayOf(id.toString())
        ).use { cursor -> return if (cursor.moveToFirst()) cursor.getString(0) else null }
    }

    fun comprobarClaveActual(id: Long, clave: String): Boolean {
        readableDatabase.rawQuery(
            "SELECT claveUsuario FROM Usuario WHERE idUsuario = ?",
            arrayOf(id.toString())
        ).use { cursor ->
            return cursor.moveToFirst() && ClaveSegura.verificar(clave, cursor.getString(0))
        }
    }

    fun actualizarPerfil(id: Long, nombre: String, claveNueva: String?): Boolean {
        if (existeNombreUsuario(nombre, id)) return false
        val datos = ContentValues()
        datos.put("nombreUsuario", nombre)
        if (claveNueva != null) datos.put("claveUsuario", ClaveSegura.guardar(claveNueva))
        return writableDatabase.update("Usuario", datos, "idUsuario = ?", arrayOf(id.toString())) == 1
    }
}
