package com.example.tareasroom.ui.navigation

enum class NavScreens(val route: String) {
    LISTA("lista"),
    FORMULARIO("formulario/{taskId}"),
    DETALLE("detalle/{taskId}"),
    ETIQUETAS("etiquetas");

    fun crearRuta(taskId: Long = 0L): String {
        return when (this) {
            FORMULARIO -> "formulario/$taskId"
            DETALLE -> "detalle/$taskId"
            else -> route
        }
    }
}
