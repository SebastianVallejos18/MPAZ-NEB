package cl.duoc.mpazneb.usuarios.config;

import cl.duoc.mpazneb.usuarios.model.Perfil;
import cl.duoc.mpazneb.usuarios.model.Usuario;
import cl.duoc.mpazneb.usuarios.repository.UsuarioRepository;
import cl.duoc.mpazneb.usuarios.service.HashUtil;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// Carga los usuarios ficticios de prueba. Revisa uno por uno: crea los que faltan
// y completa la palabra clave de recuperación si una cuenta antigua no la tiene.
@Component
public class DatosIniciales implements CommandLineRunner {

    // Palabra clave de recuperación de las cuentas de prueba
    private static final String PALABRA_CLAVE_DEMO = "marcelapaz";

    private final UsuarioRepository repositorio;

    public DatosIniciales(UsuarioRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public void run(String... args) {
        // Se mantiene el orden original para que los id de los usuarios antiguos no cambien
        asegurar("admin", "admin123", Perfil.ADMINISTRADOR);
        asegurar("asistente1", "asist123", Perfil.ASISTENTE);
        // Estudiantes ficticios: sin clave, solo entran con el código temporal
        asegurar("estudiante1", null, Perfil.ESTUDIANTE);
        asegurar("estudiante2", null, Perfil.ESTUDIANTE);
        asegurar("estudiante3", null, Perfil.ESTUDIANTE);
        asegurar("docente1", "docente123", Perfil.DOCENTE);
    }

    private void asegurar(String alias, String clave, Perfil perfil) {
        Usuario existente = repositorio.findByAlias(alias);
        if (existente != null) {
            if (clave != null && existente.getPalabraClaveHash() == null) {
                existente.setPalabraClaveHash(HashUtil.sha256(PALABRA_CLAVE_DEMO));
                repositorio.save(existente);
            }
            return;
        }
        Usuario usuario = new Usuario();
        usuario.setAlias(alias);
        usuario.setClaveHash(clave == null ? "" : HashUtil.sha256(clave));
        usuario.setPalabraClaveHash(clave == null ? null : HashUtil.sha256(PALABRA_CLAVE_DEMO));
        usuario.setPerfil(perfil);
        usuario.setActivo(true);
        usuario.setUltimoAcceso(System.currentTimeMillis());
        repositorio.save(usuario);
    }
}
