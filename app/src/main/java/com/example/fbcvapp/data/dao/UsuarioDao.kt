package com.example.fbcvapp.data.dao

import android.content.Context
import com.example.fbcvapp.data.model.Usuario
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

// usuario de la app guardado en local como pedia la práctica
class UsuarioDao(context: Context) : GeneralDAO<Usuario, String> {
    private val directorio: File = context.applicationContext.getDir("usuarios", Context.MODE_PRIVATE)

    private fun fichero(id: String): File {
        require(id.isNotEmpty() && id.none { it == '/' || it == '\\' || it == '\u0000' }) { "Usuario no válido" }
        return File(directorio, "$id$EXTENSION")
    }

    private fun leer(f: File): Usuario? {
        val lineas = f.takeIf { it.isFile }?.readLines() ?: return null
        if (lineas.size < 2) return null
        return Usuario(f.name.removeSuffix(EXTENSION), hash = lineas[0], sal = lineas[1])
    }

    override suspend fun obtenerTodos(): List<Usuario> = withContext(Dispatchers.IO) {
        directorio.listFiles { f -> f.name.endsWith(EXTENSION) }.orEmpty().mapNotNull(::leer)
    }

    override suspend fun existe(id: String): Int = withContext(Dispatchers.IO) {
        if (fichero(id).isFile) 1 else 0
    }

    override suspend fun obtenerPorId(id: String): Usuario? = withContext(Dispatchers.IO) {
        leer(fichero(id))
    }

    // Si existe, lanza excepción
    override suspend fun agregar(entidad: Usuario): Long = withContext(Dispatchers.IO) {
        val f = fichero(entidad.usuario)
        check(f.createNewFile()) { "Ese usuario ya existe" }
        f.writeText("${entidad.hash}\n${entidad.sal}")
        1L
    }

    override suspend fun actualizar(entidad: Usuario): Int = withContext(Dispatchers.IO) {
        val f = fichero(entidad.usuario)
        if (!f.isFile) return@withContext 0
        f.writeText("${entidad.hash}\n${entidad.sal}")
        1
    }

    override suspend fun eliminar(entidad: Usuario): Int = withContext(Dispatchers.IO) {
        if (fichero(entidad.usuario).delete()) 1 else 0
    }

    private companion object { const val EXTENSION = ".usuario" }
}
