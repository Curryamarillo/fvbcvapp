package com.example.fbcvapp.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

// Como lo pedía la práctica se persiste en fichero
class Sesion(context: Context) {
    private val fichero = File(
        context.applicationContext.getDir(DIRECTORIO, Context.MODE_PRIVATE),
        FICHERO,
    )

    // lectura del usuario actual
    suspend fun usuarioActual(): String? = withContext(Dispatchers.IO) {
        if (fichero.exists()) fichero.readText().trim().takeIf { it.isNotEmpty() } else null
    }

    suspend fun iniciar(usuario: String) = withContext(Dispatchers.IO) {
        fichero.writeText(usuario)
    }

    suspend fun cerrar() = withContext(Dispatchers.IO) {
        fichero.delete()
        Unit
    }

    private companion object {
        const val DIRECTORIO = "sesion"
        const val FICHERO = "usuario.txt"
    }
}
