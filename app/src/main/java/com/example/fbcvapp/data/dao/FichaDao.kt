package com.example.fbcvapp.data.dao

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.example.fbcvapp.data.model.Ficha
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

// Ficha de usuario guardada en el contexto
class FichaDao(context: Context) : GeneralDAO<Ficha, String> {
    private val directorio: File = context.applicationContext.getDir("fichas", Context.MODE_PRIVATE)

    private fun fichero(id: String): File {
        require(id.isNotEmpty() && id.none { it == '/' || it == '\\' || it == '\u0000' }) { "Usuario no válido" }
        return File(directorio, "$id$EXTENSION")
    }

    private fun leer(f: File): Ficha? {
        val l = f.takeIf { it.isFile }?.readLines() ?: return null
        fun linea(i: Int) = l.getOrElse(i) { "" }
        return Ficha(f.name.removeSuffix(EXTENSION), linea(0), linea(1), linea(2), linea(3))
    }

    private fun escribir(f: File, ficha: Ficha) =
        f.writeText(listOf(ficha.nombre, ficha.apellidos, ficha.email, ficha.telefono).joinToString("\n"))

    override suspend fun obtenerTodos(): List<Ficha> = withContext(Dispatchers.IO) {
        directorio.listFiles { f -> f.name.endsWith(EXTENSION) }.orEmpty().mapNotNull(::leer)
    }

    override suspend fun existe(id: String): Int = withContext(Dispatchers.IO) {
        if (fichero(id).isFile) 1 else 0
    }

    override suspend fun obtenerPorId(id: String): Ficha? = withContext(Dispatchers.IO) {
        leer(fichero(id))
    }

    // Si ya existe, lanza excepcion
    override suspend fun agregar(entidad: Ficha): Long = withContext(Dispatchers.IO) {
        val f = fichero(entidad.usuario)
        check(f.createNewFile()) { "Ya existe una ficha de ese usuario" }
        escribir(f, entidad)
        1L
    }

    override suspend fun actualizar(entidad: Ficha): Int = withContext(Dispatchers.IO) {
        val f = fichero(entidad.usuario)
        if (!f.isFile) return@withContext 0
        escribir(f, entidad)
        1
    }

    override suspend fun eliminar(entidad: Ficha): Int = withContext(Dispatchers.IO) {
        fotoFichero(entidad.usuario).delete()
        if (fichero(entidad.usuario).delete()) 1 else 0
    }

    // gestión de la foto del usuario
    suspend fun guardarFoto(id: String, foto: Bitmap) = withContext(Dispatchers.IO) {
        val destino = fotoFichero(id)
        val temporal = File(directorio, "$id$EXTENSION_FOTO.tmp")
        temporal.outputStream().use { check(foto.compress(Bitmap.CompressFormat.JPEG, 90, it)) { "No se pudo codificar la foto" } }
        check(temporal.renameTo(destino)) { "No se pudo guardar la foto" }   // el reemplazo no deja una foto a medias
    }

    // foto o null
    suspend fun obtenerFoto(id: String): Bitmap? = withContext(Dispatchers.IO) {
        fotoFichero(id).takeIf { it.isFile }?.let { BitmapFactory.decodeFile(it.path) }
    }

    private fun fotoFichero(id: String): File = File(fichero(id).path.removeSuffix(EXTENSION) + EXTENSION_FOTO)

    private companion object {
        const val EXTENSION = ".ficha"
        const val EXTENSION_FOTO = ".jpg"
    }
}
