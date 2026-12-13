package cl.duoc.mpazneb.model

// POO: Perfil es una clase base sellada (herencia) y cada rol es una subclase que
// sobrescribe sus propiedades (polimorfismo). Así la app pregunta "¿qué puede hacer
// este perfil?" sin llenar el código de if (perfil == ...).
sealed class Perfil(val clave: String) {

    // Nombre visible en pantalla
    abstract val etiqueta: String

    // Resumen de los privilegios del rol (se muestra en Gestión de usuarios y Mi perfil)
    abstract val descripcion: String

    // Solo docentes y asistentes pueden crear su cuenta desde la app
    open val seRegistraDesdeApp: Boolean = false

    // Los estudiantes no tienen contraseña: entran con el código de la asistente
    open val ingresaConClave: Boolean = true

    data object Administrador : Perfil("ADMINISTRADOR") {
        override val etiqueta = "Administrador"
        override val descripcion = "Aprueba cuentas y gestiona usuarios"
    }

    data object Docente : Perfil("DOCENTE") {
        override val etiqueta = "Docente"
        override val descripcion = "Crea y administra actividades y preguntas"
        override val seRegistraDesdeApp = true
    }

    data object Asistente : Perfil("ASISTENTE") {
        override val etiqueta = "Asistente"
        override val descripcion = "Asigna actividades y revisa resultados"
        override val seRegistraDesdeApp = true
    }

    data object Estudiante : Perfil("ESTUDIANTE") {
        override val etiqueta = "Estudiante"
        override val descripcion = "Responde actividades con su código"
        override val ingresaConClave = false
    }

    companion object {
        // Es función (y no una lista guardada) para evitar problemas de inicialización de los objetos
        fun todos(): List<Perfil> = listOf(Administrador, Docente, Asistente, Estudiante)

        fun desde(clave: String): Perfil = when (clave) {
            "ADMINISTRADOR" -> Administrador
            "DOCENTE" -> Docente
            "ASISTENTE" -> Asistente
            "ESTUDIANTE" -> Estudiante
            else -> throw IllegalArgumentException("Perfil desconocido: $clave")
        }
    }
}

sealed class Modulo(val clave: String) {
    data object Lectura : Modulo("LECTURA")
    data object Matematica : Modulo("MATEMATICA")

    companion object {
        fun desde(clave: String): Modulo = when (clave) {
            "LECTURA" -> Lectura
            "MATEMATICA" -> Matematica
            else -> throw IllegalArgumentException("Modulo desconocido: $clave")
        }
    }
}

sealed class Dificultad(val clave: String) {
    data object Facil : Dificultad("FACIL")
    data object Media : Dificultad("MEDIA")
    data object Dificil : Dificultad("DIFICIL")

    companion object {
        fun desde(clave: String): Dificultad = when (clave) {
            "FACIL" -> Facil
            "MEDIA" -> Media
            "DIFICIL" -> Dificil
            else -> throw IllegalArgumentException("Dificultad desconocida: $clave")
        }
    }
}

sealed class EstadoActividad(val clave: String) {
    data object Borrador : EstadoActividad("BORRADOR")
    data object Disponible : EstadoActividad("DISPONIBLE")
    data object Desactivada : EstadoActividad("DESACTIVADA")

    companion object {
        fun desde(clave: String): EstadoActividad = when (clave) {
            "BORRADOR" -> Borrador
            "DISPONIBLE" -> Disponible
            "DESACTIVADA" -> Desactivada
            else -> throw IllegalArgumentException("Estado desconocido: $clave")
        }
    }
}

sealed class EstadoAsignacion(val clave: String) {
    data object Pendiente : EstadoAsignacion("PENDIENTE")
    data object EnDesarrollo : EstadoAsignacion("EN_DESARROLLO")
    data object Finalizada : EstadoAsignacion("FINALIZADA")

    companion object {
        fun desde(clave: String): EstadoAsignacion = when (clave) {
            "PENDIENTE" -> Pendiente
            "EN_DESARROLLO" -> EnDesarrollo
            "FINALIZADA" -> Finalizada
            else -> throw IllegalArgumentException("Estado desconocido: $clave")
        }
    }
}