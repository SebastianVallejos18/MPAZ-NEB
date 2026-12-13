package cl.duoc.mpazneb.model

// Tema elegido por el usuario. Sealed class como los demás tipos de la app.
sealed class TemaApp(val clave: String, val etiqueta: String) {
    data object Sistema : TemaApp("SISTEMA", "Sistema")
    data object Claro : TemaApp("CLARO", "Claro")
    data object Oscuro : TemaApp("OSCURO", "Oscuro")

    companion object {
        fun todos(): List<TemaApp> = listOf(Sistema, Claro, Oscuro)

        // Si no hay nada guardado (o el valor es desconocido) se sigue al sistema
        fun desde(clave: String?): TemaApp = when (clave) {
            "CLARO" -> Claro
            "OSCURO" -> Oscuro
            else -> Sistema
        }
    }
}
