package duoc.appmoviles.viewmodels

import android.app.Application
import duoc.appmoviles.data.AccionDao
import duoc.appmoviles.data.AccionEntity
import duoc.appmoviles.data.AppDatabase
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class ChecklistViewModelTest : StringSpec({

    val app = mockk<Application>(relaxed = true)
    val dao = mockk<AccionDao>(relaxed = true)
    val db = mockk<AppDatabase>()

    beforeTest {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        mockkObject(AppDatabase)
        every { AppDatabase.obtener(app) } returns db
        every { db.accionDao() } returns dao
    }

    afterTest {
        Dispatchers.resetMain()
        unmockkObject(AppDatabase)
    }

    "si no hay acciones el checklist debe estar vacio" {
        runTest {
            every { dao.obtenerTodas() } returns flowOf(emptyList())

            val vm = ChecklistViewModel(app)
            val job = launch(UnconfinedTestDispatcher(testScheduler)) {
                vm.acciones.collect {}
            }

            vm.acciones.value.shouldBeEmpty()

            job.cancel()
        }
    }

    "si hay acciones guardadas las carga en la lista" {
        runTest {
            val fila = listOf(
                AccionEntity(
                    id = 1,
                    categoria = "RESPALDOS",
                    texto = "Hacer respaldo semanal",
                    completada = false
                )
            )
            every { dao.obtenerTodas() } returns flowOf(fila)

            val vm = ChecklistViewModel(app)
            val job = launch(UnconfinedTestDispatcher(testScheduler)) {
                vm.acciones.collect {}
            }

            vm.acciones.value.shouldNotBeEmpty()
            vm.acciones.value.size shouldBe 1

            job.cancel()
        }
    }

    "alternar llama al dao para cambiar el estado de la accion" {
        runTest {
            val fila = listOf(
                AccionEntity(
                    id = 1,
                    categoria = "RESPALDOS",
                    texto = "Hacer respaldo semanal",
                    completada = false
                )
            )
            every { dao.obtenerTodas() } returns flowOf(fila)

            val vm = ChecklistViewModel(app)
            val job = launch(UnconfinedTestDispatcher(testScheduler)) {
                vm.acciones.collect {}
            }

            vm.alternar(1)

            coVerify { dao.actualizarEstado(1, true) }

            job.cancel()
        }
    }
})