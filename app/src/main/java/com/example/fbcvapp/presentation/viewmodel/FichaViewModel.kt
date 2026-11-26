package com.example.fbcvapp.presentation.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.fbcvapp.data.dao.FichaDao
import com.example.fbcvapp.data.model.Ficha
import com.example.fbcvapp.presentation.common.Carga
import com.example.fbcvapp.presentation.common.cargar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.max

private const val LADO_MAX_FOTO = 512

// resultado del ultimo intento de guardar la ficha
data class FichaUiState(val guardando: Boolean = false, val error: String? = null, val guardada: Boolean = false)

// ficha del usuario con sesion
class FichaViewModel(application: Application) : AndroidViewModel(application) {

    // Creo instancia del DAO
    private val fichaDao = FichaDao(application)

    // Ficha cargada que observa la pantalla
    private val _estado = MutableLiveData<Carga<Ficha>>(Carga.Cargando)
    val estado: LiveData<Carga<Ficha>> = _estado

    // Foto del usuario (null si no ha elegido ninguna)
    private val _foto = MutableLiveData<Bitmap?>(null)
    val foto: LiveData<Bitmap?> = _foto

    // Resultado de guardar
    private val _guardado = MutableLiveData(FichaUiState())
    val guardado: LiveData<FichaUiState> = _guardado

    private var usuario: String? = null

    // Carga la ficha del usuario (vacía si aún no tiene); no recarga si ya está cargada
    fun cargar(usuario: String) {
        if (this.usuario == usuario && _estado.value is Carga.Datos) return
        this.usuario = usuario
        recargar(usuario)
    }

    fun reintentar() {
        usuario?.let(::recargar)
    }

    private fun recargar(usuario: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _estado.cargar { fichaDao.obtenerPorId(usuario) ?: Ficha(usuario) }
            _foto.postValue(fichaDao.obtenerFoto(usuario))
        }
    }

    // Reduce la imagen elegida, la guarda en el directorio privado y la publica
    fun cambiarFoto(uri: Uri) {
        val usuario = usuario ?: return
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { decodificar(uri).also { fichaDao.guardarFoto(usuario, it) } }
                .onSuccess { _foto.postValue(it) }
                .onFailure { _guardado.postValue(FichaUiState(error = "No se pudo guardar la foto")) }
        }
    }

    // Decodifica con muestreo, respeta la orientación EXIF y deja el lado mayor en LADO_MAX_FOTO como mucho
    private fun decodificar(uri: Uri): Bitmap {
        val resolver = getApplication<Application>().contentResolver
        fun abrir() = checkNotNull(resolver.openInputStream(uri)) { "No se pudo abrir la imagen" }

        val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        abrir().use { BitmapFactory.decodeStream(it, null, limites) }
        var muestra = 1
        while (max(limites.outWidth, limites.outHeight) / (muestra * 2) >= LADO_MAX_FOTO) muestra *= 2

        val original = abrir().use { BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = muestra }) }
            ?: error("No se pudo leer la imagen")
        val grados = when (abrir().use { ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, 1) }) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        val escala = minOf(1f, LADO_MAX_FOTO.toFloat() / max(original.width, original.height))
        val matriz = Matrix().apply { postRotate(grados); postScale(escala, escala) }
        return Bitmap.createBitmap(original, 0, 0, original.width, original.height, matriz, true)
    }

    // Valida y guarda (crea la ficha si no existe, si no la actualiza)
    fun guardar(ficha: Ficha) {
        if (_guardado.value?.guardando == true) return
        val limpia = ficha.copy(
            nombre = ficha.nombre.trim(),
            apellidos = ficha.apellidos.trim(),
            email = ficha.email.trim(),
            telefono = ficha.telefono.trim(),
        )
        val errorLocal = when {
            limpia.email.isNotEmpty() && !Patterns.EMAIL_ADDRESS.matcher(limpia.email).matches() ->
                "El email no es válido"
            limpia.telefono.isNotEmpty() && !Regex("^[0-9+ ]{9,15}$").matches(limpia.telefono) ->
                "El teléfono debe tener entre 9 y 15 dígitos"
            else -> null
        }
        if (errorLocal != null) {
            _guardado.value = FichaUiState(error = errorLocal)
            return
        }
        _guardado.value = FichaUiState(guardando = true)
        viewModelScope.launch(Dispatchers.IO) {
            val resultado = runCatching {
                if (fichaDao.existe(limpia.usuario) == 1) fichaDao.actualizar(limpia) else fichaDao.agregar(limpia)
            }
            if (resultado.isSuccess) _estado.postValue(Carga.Datos(limpia))
            _guardado.postValue(
                FichaUiState(error = resultado.exceptionOrNull()?.message, guardada = resultado.isSuccess)
            )
        }
    }

    // Oculta el error o el "guardada" cuando el usuario vuelve a editar
    fun limpiarMensaje() {
        val actual = _guardado.value ?: return
        if (actual.error != null || actual.guardada) _guardado.value = FichaUiState()
    }
}
