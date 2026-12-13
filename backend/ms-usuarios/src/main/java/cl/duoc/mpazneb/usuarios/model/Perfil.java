package cl.duoc.mpazneb.usuarios.model;

// Cuatro roles con privilegios distintos:
// ADMINISTRADOR gestiona cuentas, DOCENTE gestiona actividades,
// ASISTENTE asigna y revisa resultados, ESTUDIANTE responde con su código.
public enum Perfil {
    ADMINISTRADOR,
    DOCENTE,
    ASISTENTE,
    ESTUDIANTE
}
