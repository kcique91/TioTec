package duoc.appmoviles.viewmodels

import android.app.Application
import duoc.appmoviles.data.AppDatabase
import duoc.appmoviles.data.PerfilDao
import duoc.appmoviles.data.PerfilEntity
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import java.io.File
import kotlin.io.path.createTempDirectory

@OptIn(ExperimentalCoroutinesApi::class)
class PerfilViewModelTest : StringSpec({

    val app = mockk<Application>(relaxed = true)
    val dao = mockk<PerfilDao>(relaxed = true)
    val db = mockk<AppDatabase>()
    lateinit var tempDir: File

    beforeTest {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        tempDir = createTempDirectory("perfil_test_").toFile()
        mockkObject(AppDatabase)
        every { AppDatabase.obtener(app) } returns db
        every { db.perfilDao() } returns dao
        every { dao.obtener() } returns flowOf(null)
    }

    afterTest {
        Dispatchers.resetMain()
        unmockkObject(AppDatabase)
        tempDir.deleteRecursively()
    }

    "al validar perfil vacio muestra error" {
        runTest {
            val vm = PerfilViewModel(app, carpetaFotosOverride = tempDir)
            vm.onNombrePerfilChange("")

            vm.guardarPerfil() shouldBe false
            vm.formPerfil.value.errorNombre shouldBe "Campo obligatorio"
        }
    }

    "al guardar perfil valido se llama al dao" {
        runTest {
            val vm = PerfilViewModel(app, carpetaFotosOverride = tempDir)
            vm.onNombrePerfilChange("Cristopher")

            vm.guardarPerfil() shouldBe true
            coVerify { dao.guardar(any<PerfilEntity>()) }
        }
    }
})