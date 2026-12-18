package duoc.appmoviles.viewmodels

import duoc.appmoviles.navigation.NavigationEvent
import duoc.appmoviles.navigation.Screen
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest : StringSpec({

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    "navegar a una pantalla emite el evento NavigateTo" {
        val vm = MainViewModel()
        var eventEmitted: NavigationEvent? = null

        val job = launch(UnconfinedTestDispatcher()) {
            eventEmitted = vm.navigationEvents.first()
        }

        vm.navigateTo(Screen.Evaluation)

        eventEmitted shouldBe NavigationEvent.NavigateTo(Screen.Evaluation)
        job.cancel()
    }

    "volver atras emite el evento PopBackStack" {
        val vm = MainViewModel()
        var eventEmitted: NavigationEvent? = null

        val job = launch(UnconfinedTestDispatcher()) {
            eventEmitted = vm.navigationEvents.first()
        }

        vm.navigateBack()

        eventEmitted shouldBe NavigationEvent.PopBackStack
        job.cancel()
    }
})
