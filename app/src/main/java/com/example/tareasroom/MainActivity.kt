package com.example.tareasroom

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.tareasroom.ui.navigation.NavScreens
import com.example.tareasroom.ui.screens.TagManagementScreen
import com.example.tareasroom.ui.screens.TaskDetailScreen
import com.example.tareasroom.ui.screens.TaskFormScreen
import com.example.tareasroom.ui.screens.TaskListScreen
import com.example.tareasroom.ui.viewmodel.SortOrder
import com.example.tareasroom.ui.viewmodel.TaskViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: TaskViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val navController = rememberNavController()
                val state by viewModel.uiState.collectAsState()

                NavHost(
                    navController = navController,
                    startDestination = NavScreens.LISTA.route
                ) {
                    composable(NavScreens.LISTA.route) {
                        TaskListScreen(
                            state = state,
                            onSearchQueryChange = { viewModel.setSearchQuery(it) },
                            onFilterEstadoChange = { viewModel.setFilterEstado(it) },
                            onFilterPrioridadChange = { viewModel.setFilterPrioridad(it) },
                            onFilterTagChange = { viewModel.setFilterTag(it) },
                            onSortOrderChange = { viewModel.setSortOrder(it) },
                            onNuevaTarea = {
                                navController.navigate(NavScreens.FORMULARIO.crearRuta(0L))
                            },
                            onVerDetalle = { id ->
                                navController.navigate(NavScreens.DETALLE.crearRuta(id))
                            },
                            onEditar = { id ->
                                navController.navigate(NavScreens.FORMULARIO.crearRuta(id))
                            },
                            onCambiarEstado = { tarea ->
                                viewModel.cambiarEstado(tarea)
                            },
                            onEtiquetas = {
                                navController.navigate(NavScreens.ETIQUETAS.route)
                            }
                        )
                    }

                    composable(
                        route = NavScreens.FORMULARIO.route,
                        arguments = listOf(navArgument("taskId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val taskId = backStackEntry.arguments?.getLong("taskId") ?: 0L
                        TaskFormScreen(
                            taskId = taskId,
                            tareas = state.tareas,
                            etiquetas = state.etiquetas,
                            onGuardar = { tarea, etiquetasIds ->
                                viewModel.guardarTarea(tarea, etiquetasIds)
                            },
                            onVolver = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = NavScreens.DETALLE.route,
                        arguments = listOf(navArgument("taskId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val taskId = backStackEntry.arguments?.getLong("taskId") ?: 0L
                        TaskDetailScreen(
                            taskId = taskId,
                            tareas = state.tareas,
                            onEditar = { id ->
                                navController.navigate(NavScreens.FORMULARIO.crearRuta(id))
                            },
                            onEliminar = { tarea ->
                                viewModel.eliminarTarea(tarea)
                            },
                            onVolver = { navController.popBackStack() }
                        )
                    }

                    composable(NavScreens.ETIQUETAS.route) {
                        TagManagementScreen(
                            etiquetas = state.etiquetas,
                            onCrear = { nombre -> viewModel.crearEtiqueta(nombre) },
                            onEliminar = { etiqueta -> viewModel.eliminarEtiqueta(etiqueta) },
                            onVolver = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
