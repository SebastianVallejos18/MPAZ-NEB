package cl.duoc.mpazneb.usuarios.service;

import cl.duoc.mpazneb.usuarios.dto.PerfilRequest;
import cl.duoc.mpazneb.usuarios.dto.RecuperarRequest;
import cl.duoc.mpazneb.usuarios.dto.RegistroRequest;
import cl.duoc.mpazneb.usuarios.dto.UsuarioRequest;
import cl.duoc.mpazneb.usuarios.exception.CuentaInactivaException;
import cl.duoc.mpazneb.usuarios.exception.NoAutorizadoException;
import cl.duoc.mpazneb.usuarios.exception.RecursoNoEncontradoException;
import cl.duoc.mpazneb.usuarios.exception.ReglaNegocioException;
import cl.duoc.mpazneb.usuarios.model.Perfil;
import cl.duoc.mpazneb.usuarios.model.Usuario;
import cl.duoc.mpazneb.usuarios.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;

// Aquí vive la lógica de negocio; el controlador solo recibe y responde
@Service
public class UsuarioService {

    private final UsuarioRepository repositorio;

    public UsuarioService(UsuarioRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<Usuario> listar(Perfil perfil) {
        return perfil == null ? repositorio.findAllByOrderByPerfilAscAliasAsc() : repositorio.findByPerfilOrderByAliasAsc(perfil);
    }

    public Usuario buscarPorId(Long id) {
        // findById devuelve un Optional (una "caja" que puede venir vacía); orElse(null) la abre
        Usuario usuario = repositorio.findById(id).orElse(null);
        if (usuario == null) {
            throw new RecursoNoEncontradoException("No existe el usuario " + id);
        }
        return usuario;
    }

    // Devuelve el usuario si el alias y la clave coinciden; si no, null (401).
    // Si los datos son correctos pero la cuenta no está activa, lanza CuentaInactivaException (403).
    public Usuario login(String alias, String clave) {
        Usuario usuario = repositorio.findByAlias(alias);
        // Se compara el hash de la clave escrita con el hash guardado
        if (usuario == null || !usuario.getClaveHash().equals(HashUtil.sha256(clave))) {
            return null;
        }
        if (!usuario.isActivo()) {
            throw new CuentaInactivaException("Tu cuenta está pendiente de aprobación o fue desactivada");
        }
        return marcarAcceso(usuario);
    }

    public Usuario registrarAcceso(Long id) {
        return marcarAcceso(buscarPorId(id));
    }

    // Registro desde la app: solo docentes y asistentes, y la cuenta queda pendiente de aprobación
    public Usuario registrar(RegistroRequest datos) {
        if (datos.perfil() != Perfil.DOCENTE && datos.perfil() != Perfil.ASISTENTE) {
            throw new ReglaNegocioException("Solo puedes registrarte como docente o asistente");
        }
        validarAliasLibre(datos.alias());
        Usuario usuario = new Usuario();
        usuario.setAlias(datos.alias());
        usuario.setPerfil(datos.perfil());
        usuario.setClaveHash(HashUtil.sha256(datos.clave()));
        usuario.setPalabraClaveHash(HashUtil.sha256(normalizar(datos.palabraClave())));
        usuario.setActivo(false);
        return repositorio.save(usuario);
    }

    // Recuperación de contraseña: el alias y la palabra clave deben coincidir
    public void recuperarClave(RecuperarRequest datos) {
        Usuario usuario = repositorio.findByAlias(datos.alias());
        boolean coincide = usuario != null
                && usuario.getPalabraClaveHash() != null
                && usuario.getPalabraClaveHash().equals(HashUtil.sha256(normalizar(datos.palabraClave())));
        if (!coincide) {
            throw new NoAutorizadoException("El alias o la palabra clave no coinciden");
        }
        usuario.setClaveHash(HashUtil.sha256(datos.nuevaClave()));
        repositorio.save(usuario);
    }

    // Modificación del propio perfil: se confirma con la contraseña actual
    public Usuario actualizarPerfil(Long id, PerfilRequest datos) {
        Usuario usuario = buscarPorId(id);
        if (!usuario.getClaveHash().equals(HashUtil.sha256(datos.claveActual()))) {
            throw new NoAutorizadoException("La contraseña actual no es correcta");
        }
        if (!usuario.getAlias().equals(datos.alias())) {
            validarAliasLibre(datos.alias());
            usuario.setAlias(datos.alias());
        }
        if (tieneTexto(datos.nuevaClave())) {
            if (datos.nuevaClave().length() < 6) {
                throw new ReglaNegocioException("La nueva contraseña debe tener al menos 6 caracteres");
            }
            usuario.setClaveHash(HashUtil.sha256(datos.nuevaClave()));
        }
        if (tieneTexto(datos.nuevaPalabraClave())) {
            if (datos.nuevaPalabraClave().trim().length() < 4) {
                throw new ReglaNegocioException("La palabra clave debe tener al menos 4 caracteres");
            }
            usuario.setPalabraClaveHash(HashUtil.sha256(normalizar(datos.nuevaPalabraClave())));
        }
        return repositorio.save(usuario);
    }

    // El administrador aprueba o desactiva cuentas (no puede desactivar a otro administrador)
    public Usuario cambiarEstado(Long id, boolean activo) {
        Usuario usuario = buscarPorId(id);
        if (usuario.getPerfil() == Perfil.ADMINISTRADOR && !activo) {
            throw new ReglaNegocioException("No se puede desactivar una cuenta de administrador");
        }
        usuario.setActivo(activo);
        return repositorio.save(usuario);
    }

    public Usuario crear(UsuarioRequest datos) {
        validarAliasLibre(datos.alias());
        // Los estudiantes no tienen clave: entran con el código temporal
        boolean necesitaClave = datos.perfil() != Perfil.ESTUDIANTE;
        if (necesitaClave && (datos.clave() == null || datos.clave().length() < 6)) {
            throw new ReglaNegocioException("La contraseña debe tener al menos 6 caracteres");
        }
        Usuario usuario = new Usuario();
        usuario.setAlias(datos.alias());
        usuario.setPerfil(datos.perfil());
        usuario.setActivo(datos.activo() == null || datos.activo());
        usuario.setClaveHash(necesitaClave ? HashUtil.sha256(datos.clave()) : "");
        return repositorio.save(usuario);
    }

    public Usuario actualizar(Long id, UsuarioRequest datos) {
        Usuario usuario = buscarPorId(id);
        if (!usuario.getAlias().equals(datos.alias())) {
            validarAliasLibre(datos.alias());
        }
        usuario.setAlias(datos.alias());
        usuario.setPerfil(datos.perfil());
        if (datos.activo() != null) {
            usuario.setActivo(datos.activo());
        }
        // Si no se envía clave, se mantiene la anterior
        if (tieneTexto(datos.clave())) {
            usuario.setClaveHash(HashUtil.sha256(datos.clave()));
        }
        return repositorio.save(usuario);
    }

    public void eliminar(Long id) {
        Usuario usuario = buscarPorId(id);
        if (usuario.getPerfil() == Perfil.ADMINISTRADOR) {
            throw new ReglaNegocioException("No se puede eliminar una cuenta de administrador");
        }
        repositorio.delete(usuario);
    }

    private void validarAliasLibre(String alias) {
        if (repositorio.existsByAlias(alias)) {
            throw new ReglaNegocioException("El alias " + alias + " ya está en uso");
        }
    }

    private boolean tieneTexto(String texto) {
        return texto != null && !texto.isBlank();
    }

    // La palabra clave no distingue mayúsculas ni espacios al inicio o al final
    private String normalizar(String palabraClave) {
        return palabraClave.trim().toLowerCase();
    }

    private Usuario marcarAcceso(Usuario usuario) {
        usuario.setUltimoAcceso(System.currentTimeMillis());
        return repositorio.save(usuario);
    }
}
