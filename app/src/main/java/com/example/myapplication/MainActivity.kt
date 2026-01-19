package com.example.myapplication

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.LookaheadScope
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.work.WorkInfo
import com.example.myapplication.controller.WeatherApi
import com.example.myapplication.hilt.ProductViewModelFactoryEntryPoint
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.viewmodel.ImageViewModel
import com.example.myapplication.viewmodel.ProductViewModel
import com.example.myapplication.viewmodel.TaskViewModel
import com.example.myapplication.viewmodel.WeatherViewModel
import dagger.hilt.EntryPoints
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import okhttp3.Dispatcher

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val viewModel: WeatherViewModel by viewModels()
    private val ivm: ImageViewModel by viewModels()

    private val tvm : TaskViewModel by viewModels()

    private val pvm: ProductViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {

                val entryPoint = EntryPoints.get(
                    applicationContext,
                    ProductViewModelFactoryEntryPoint::class.java
                )

                return entryPoint
                    .productViewModelFactory()
                    .create("helloID") as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        viewModel.loadWeather("New York")

        lifecycleScope.launch {
            viewModel.weather.collect { weather ->
                weather?.let {
                    println(it.current?.temperature)
                }
            }
        }

        val job = CoroutineScope(Job()) // this dispather isn't mentioend it runs on dispather.Default -> internally CoroutineScope(Job() + Dispatchers.Default)
            .launch(start = CoroutineStart.LAZY){ // coroutine created but not started, untill we do job.start()

                //

            }

        job.start()
        // job.join() -> launch it inside a suspend fun since its async in nature.


        val jobx = CoroutineScope(Job())
            .launch(start = CoroutineStart.ATOMIC){ // starts immediately, cannot be cancelled before it starts -> done for some critical code setup

                //

            }
        jobx.cancel() // it will be ignored since its Dispatcher was atomic

        // launch(start = CoroutineStart.ATOMIC)


        val joby = CoroutineScope(Job())
            .launch(start = CoroutineStart.UNDISPATCHED){ // Starts immediately on the caller thread
                // After first suspension → resumes on dispatcher
                // almost never used
                // 1. performance
                // 2. Avoid dispatch overhead
                // 3. Used in internal libraries

            }




        val job1 = CoroutineScope(Job())
            .launch(start = CoroutineStart.LAZY){ // .launch(Dispatchers.Default, start = CoroutineStart.LAZY) -> overriding Dispatchers at launch.
                // here we dont need to define Dispather if we define it as Job() + Dispatchers

            }

        // more concrete example to override dispatchers at launch


        val job2 = CoroutineScope(Job() + Dispatchers.Main)
            .launch(Dispatchers.IO, start = CoroutineStart.LAZY){  // overring dispatchers at launch from MAin to IO.
                //
            }


        // Job() -> lifecycle of coroutine
        // Job is like a tree -

/*        Parent Job
        ├── Child Coroutine A
        ├── Child Coroutine B
        └── Child Coroutine C*/

/*
        Cancel parent → cancels all children
        Child fails → affects parent (important!)

        Parent failure → cancels all children

        This is not about threads.
        This is about control & guarantees.
*/

        // If we don't use jobs then
/*       Problems:
         No lifecycle
         Memory leaks
         No cancellation
         Crash propagation is unpredictable*/

     //  That’s why GlobalScope is considered dangerous.

        launchUIUpdate()
        uploadWorkFlow()
        launchDBUpdates()






    }

    private fun launchUIUpdate() {
        observeUIState()
        viewModel.changUIState()

        observeProductState()
        pvm.onQueryChanged("Hi How are you")


        // on a click listener of an button
        ivm.onUploadButtonClicked("my image path")
    }

    private fun observeProductState() {

        lifecycleScope.launch { //launched on main dispatchers, UI change

            repeatOnLifecycle(Lifecycle.State.STARTED) {

               pvm.searchQuery.collect { currentState ->
                  val text: String = currentState

                   // update it in some editText
                   // setText for this.

               }
            }
        }
    }


    private fun observeUIState() {
        lifecycleScope.launch {

            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.loadUI.collect { currentState ->
                    currentState?.isLoading

                }

                 // observe only single component in data class say only in isLoading
                // only add two lines map and distinctUntilChanged()
/*                viewModel.loadUI
                    .map { it.isLoading }
                    .distinctUntilChanged()
                    .collect { loadingState -> // now here loadingState is isLoading taken from map {it.isLoading}
                        Log.i("anshay-->", loadingState.toString())
                    }*/
            }
        }
    }



    // This is always 'listening'. When the Room Database inside WorkManager updates -> room has a liveData compatible column
    // which when updates (i.e when task completed, is running or failed it gets updated) we observe it here
    // this block triggers automatically.

    private fun uploadWorkFlow() {
        ivm.uploadWorkInfo.observe(this) { info ->
            when (info?.state) {
                WorkInfo.State.RUNNING -> { Log.i("anshay-->","Still running ") }
                WorkInfo.State.SUCCEEDED -> { Log.i("anshay-->","Suceess do something launch a dialog ") }
                WorkInfo.State.FAILED -> { Log.i("anshay-->","failed might be some problem (retry is handled inside the worker of workManager ") }
                else -> {}
            }
        }
    }


    private suspend fun compressWorkFlow() {
        ivm.compressWorkInfo.collect { infos -> // here infos is a list

            infos?.forEach { info ->
                when (info.state) {
                    WorkInfo.State.RUNNING -> { Log.i("anshay-->","Still running ") }
                    WorkInfo.State.SUCCEEDED -> { Log.i("anshay-->","Suceess do something launch a dialog ") }
                    WorkInfo.State.FAILED -> { Log.i("anshay-->","failed might be some problem (retry is handled inside the worker of workManager ") }
                    else -> {}
                }
            }


        }
    }

    private fun launchDBUpdates() {
        observeDbState()
        tvm.onAddTask("Hello")
    }


    private fun observeDbState() {
      lifecycleScope.launch {
          repeatOnLifecycle(Lifecycle.State.STARTED) {
              tvm.uiState.collect { cs ->
                  cs.forEach {
                      task ->
                      Log.i("anshay-->", task.title + " " + task.id + " " + task.isCompleted)
                  }

              }
          }
      }
    }

}














@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MyApplicationTheme {
        Greeting("Android")
    }
}