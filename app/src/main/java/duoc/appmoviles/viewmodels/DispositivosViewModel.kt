package duoc.appmoviles.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import duoc.appmoviles.model.Dispositivo
import duoc.appmoviles.model.DispositivoFormState
import duoc.appmoviles.repository.DispositivoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DispositivosViewModel(
    private val repository: DispositivoRepository = DispositivoRepository()
) : ViewModel() {

    private val _dispositivos = MutableStateFlow<List<Dispositivo>>(emptyList())
    val dispositivos: StateFlow<List<Dispositivo>> = _dispositivos.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _formDispositivo = MutableStateFlow(DispositivoFormState())
    val formDispositivo: StateFlow<DispositivoFormState> = _formDispositivo.asStateFlow()

    // Variable para saber qué dispositivo estamos editando (si es null, estamos creando)
    private var dispositivoEditando: Dispositivo? = null

    init {
        cargarDispositivos()
    }

    fun cargarDispositivos() {
        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            try {
                _dispositivos.value = repository.listar()
            } catch (e: Exception) {
                _error.value = "Error al conectar con el microservicio."
            } finally {
                _cargando.value = false
            }
        }
    }

    fun onNombreDispositivoChange(valor: String) {
        _formDispositivo.update { it.copy(nombre = valor, errorNombre = null) }
    }

    fun onSistemaDispositivoChange(valor: String) {
        _formDispositivo.update { it.copy(sistema = valor, errorSistema = null) }
    }

    // Prepara el formulario para editar un dispositivo
    fun prepararEdicion(dispositivo: Dispositivo) {
        dispositivoEditando = dispositivo
        _formDispositivo.value = DispositivoFormState(nombre = dispositivo.nombre, sistema = dispositivo.sistema)
    }

    fun guardarDispositivo(): Boolean {
        val form = _formDispositivo.value
        val errorNombre = if (form.nombre.isBlank()) "Campo obligatorio" else null
        val errorSistema = if (form.sistema.isBlank()) "Campo obligatorio" else null
        _formDispositivo.update { it.copy(errorNombre = errorNombre, errorSistema = errorSistema) }
        if (errorNombre != null || errorSistema != null) return false

        viewModelScope.launch {
            try {
                if (dispositivoEditando == null) {
                    // MODO CREAR
                    val creado = repository.crear(form.nombre.trim(), form.sistema.trim())
                    _dispositivos.value = listOf(creado) + _dispositivos.value
                } else {
                    // MODO EDITAR
                    val editado = dispositivoEditando!!.copy(nombre = form.nombre.trim(), sistema = form.sistema.trim())
                    repository.actualizar(editado)
                    cargarDispositivos()
                    dispositivoEditando = null // Limpiamos el modo edición
                }
                _formDispositivo.value = DispositivoFormState()
                _error.value = null
            } catch (e: Exception) {
                _error.value = "Error al guardar el dispositivo"
            }
        }
        return true
    }

    fun eliminarDispositivo(dispositivo: Dispositivo) {
        val id = dispositivo.id ?: return
        viewModelScope.launch {
            try {
                if (repository.eliminar(id)) {
                    _dispositivos.value = _dispositivos.value.filter { it.id != id }
                } else {
                    _error.value = "No se pudo eliminar el dispositivo"
                }
            } catch (e: Exception) {
                _error.value = "No se pudo eliminar el dispositivo"
            }
        }
    }
}