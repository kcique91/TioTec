package duoc.appmoviles.viewmodels

import duoc.appmoviles.model.Consejo
import duoc.appmoviles.network.RetrofitClient
import duoc.appmoviles.network.ApiService
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class ConsejosViewModelTest : StringSpec({

    val api = mockk<ApiService>()

    beforeTest {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        mockkObject(RetrofitClient)
        every { RetrofitClient.api } returns api
    }

    afterTest {
        Dispatchers.resetMain()
        unmockkObject(RetrofitClient)
    }

    "al iniciar carga los consejos exitosamente" {
        val consejos = listOf(
            Consejo(
                id = 1,
                categoria = "RESPALDOS",
                titulo = "Actualizaciones",
                texto = "Mantén tu software actualizado"
            )
        )
        coEvery { api.obtenerConsejos() } returns consejos

        val vm = ConsejosViewModel()

        vm.estado.value shouldBe ConsejosEstado.Exito(consejos)
    }

    "si la api falla muestra el estado de error" {
        coEvery { api.obtenerConsejos() } throws RuntimeException("Error red")

        val vm = ConsejosViewModel()

        (vm.estado.value is ConsejosEstado.Error) shouldBe true
    }
})
