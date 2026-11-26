package com.example.fbcvapp.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.fbcvapp.data.dao.UsuarioDao
import com.example.fbcvapp.data.model.Usuario
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.security.MessageDigest
import java.security.SecureRandom

// estado del loguin
data class LoginUiState(val cargando: Boolean = false, val error: String? = null)

// registro del login
class LoginViewModel(application: Application) : AndroidViewModel(application) {

    // Creo instancia del DAO
    private val usuarioDao = UsuarioDao(application)

    // Estado del formulario que observa la pantalla
    private val _estado = MutableLiveData(LoginUiState())
    val estado: LiveData<LoginUiState> = _estado

    // Usuario autenticado (normalizado); la pantalla lo consume con consumirLoginOk()
    private val _loginOk = MutableLiveData<String?>(null)
    val loginOk: LiveData<String?> = _loginOk

    // Valida y hace login o registro; [repetir] != null indica modo registro
    fun enviar(usuario: String, password: String, repetir: String?, mensajeNoCoinciden: String) {
        if (_estado.value?.cargando == true) return
        val errorLocal = validar(usuario, password)
            ?: if (repetir != null && password != repetir) mensajeNoCoinciden else null
        if (errorLocal != null) {
            _estado.value = LoginUiState(error = errorLocal)
            return
        }
        _estado.value = LoginUiState(cargando = true)
        viewModelScope.launch(Dispatchers.IO) {
            val resultado = if (repetir != null) registrar(usuario, password) else entrar(usuario, password)
            _estado.postValue(LoginUiState(error = resultado.exceptionOrNull()?.message))
            if (resultado.isSuccess) _loginOk.postValue(usuario.trim().lowercase())
        }
    }

    fun limpiarError() {
        if (_estado.value?.error != null) _estado.value = LoginUiState()
    }

    fun consumirLoginOk() {
        _loginOk.value = null
    }

    private fun validar(usuario: String, password: String): String? = when {
        !Regex("^[a-zA-Z0-9._-]{3,20}$").matches(usuario.trim()) ->
            "El usuario debe tener 3-20 caracteres: letras, números, punto, guion o guion bajo"
        password.length < 4 -> "La contraseña debe tener al menos 4 caracteres"
        else -> null
    }

    private suspend fun registrar(usuario: String, password: String): Result<Unit> = runCatching {
        val u = usuario.trim().lowercase()
        val sal = nuevaSal()
        usuarioDao.agregar(Usuario(u, hash(password, sal), sal))   // lanza si el usuario ya existe
        Unit
    }

    private suspend fun entrar(usuario: String, password: String): Result<Unit> = runCatching {
        val u = usuario.trim().lowercase()
        val guardado = usuarioDao.obtenerPorId(u) ?: error("Usuario o contraseña incorrectos")
        if (guardado.hash != hash(password, guardado.sal)) error("Usuario o contraseña incorrectos")
    }

    private fun nuevaSal(): String =
        ByteArray(16).also { SecureRandom().nextBytes(it) }.joinToString("") { "%02x".format(it) }

    private fun hash(password: String, sal: String): String =
        MessageDigest.getInstance("SHA-256").digest((sal + password).toByteArray())
            .joinToString("") { "%02x".format(it) }
}
