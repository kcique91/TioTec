package duoc.appmoviles.viewmodels

import android.app.Application
import duoc.appmoviles.data.AppDatabase
import duoc.appmoviles.data.EvaluacionDao
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class EvaluacionViewModelTest : StringSpec({

    val app = mockk<Application>(relaxed = true)
    val dao = mockk<EvaluacionDao>(relaxed = true)
    val db = mockk<AppDatabase>()

    beforeTest {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        mockkObject(AppDatabase)
        every { AppDatabase.obtener(app) } returns db
        every { db.evaluacionDao() } returns dao
    }

    afterTest {
        Dispatchers.resetMain()
    }

    "al iniciar el puntaje debe ser 0 y no haber terminado" {
        val vm = EvaluacionViewModel(app)
        vm.puntaje() shouldBe 0
        vm.estado.value.terminada shouldBe false
    }

    "responder SI a todas las preguntas da 100 puntos y 0 brechas" {
        val vm = EvaluacionViewModel(app)
        val totalPreguntas = vm.preguntas.size

        repeat(totalPreguntas) { vm.responder(true) }

        vm.puntaje() shouldBe 100
        vm.brechas().size shouldBe 0
        vm.estado.value.terminada shouldBe true
    }

    "responder NO a todas las preguntas da 0 puntos y máximo de brechas" {
        val vm = EvaluacionViewModel(app)
        val totalPreguntas = vm.preguntas.size

        repeat(totalPreguntas) { vm.responder(false) }

        vm.puntaje() shouldBe 0
        vm.brechas().size shouldBe totalPreguntas
        vm.estado.value.terminada shouldBe true
    }

    "reiniciar limpia las respuestas y vuelve a la primera pregunta" {
        val vm = EvaluacionViewModel(app)
        vm.responder(true)
        vm.reiniciar()

        vm.estado.value.indice shouldBe 0
        vm.estado.value.respuestas.size shouldBe 0
    }
})