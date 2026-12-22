
package es.safareyes.swapclosetmarlo.servicios;

import es.safareyes.swapclosetmarlo.dtos.LoginUsuarioDTO;
import es.safareyes.swapclosetmarlo.dtos.RegistroUsuarioDTO;
import es.safareyes.swapclosetmarlo.dtos.TokenDTO;
import es.safareyes.swapclosetmarlo.dtos.UsuarioDTO;
import es.safareyes.swapclosetmarlo.errores.UsuarioNoEncontrado;
import es.safareyes.swapclosetmarlo.mappers.UsuarioMapper;
import es.safareyes.swapclosetmarlo.modelos.Perfil;
import es.safareyes.swapclosetmarlo.modelos.Rol;
import es.safareyes.swapclosetmarlo.modelos.Usuario;
import es.safareyes.swapclosetmarlo.repositorios.IPerfilRepository;
import es.safareyes.swapclosetmarlo.repositorios.IUsuarioRepository;

import es.safareyes.swapclosetmarlo.seguridad.JWTService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UsuarioServicio implements UserDetailsService {

    private final IUsuarioRepository usuarioRepository;
    private final IPerfilRepository perfilRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;
    private final JWTService jwtService;

    public UsuarioServicio(
            IUsuarioRepository usuarioRepository, IPerfilRepository perfilRepository,
            UsuarioMapper usuarioMapper, PasswordEncoder passwordEncoder, JWTService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.perfilRepository = perfilRepository;
        this.usuarioMapper = usuarioMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // Obtener todos los usuarios
    public List<UsuarioDTO> getAll() {
        return usuarioMapper.toDTOList(
                usuarioRepository.findAll()
        );
    }

    // Obtener un usuario por ID
    public UsuarioDTO getById(Integer id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNoEncontrado(
                        "No existe un usuario con ID: " + id
                ));

        return usuarioMapper.toDTO(usuario);
    }

    // Crear un usuario
    @Transactional
    public UsuarioDTO create(RegistroUsuarioDTO dto) {


        Usuario usuario = usuarioMapper.toEntity(dto);

        Usuario guardado = usuarioRepository.save(usuario);

        return usuarioMapper.toDTO(guardado);
    }

    // Actualizar un usuario
    @Transactional
    public UsuarioDTO update(Integer id, UsuarioDTO dto) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNoEncontrado(
                        "No existe un usuario con ID: " + id
                ));

        usuario.setNombre(dto.getNombre());
        usuario.setRol(dto.getRol());

        Usuario actualizado = usuarioRepository.save(usuario);

        return usuarioMapper.toDTO(actualizado);
    }

    // Eliminar un usuario
    @Transactional
    public void delete(Integer id) {
        if (!usuarioRepository.existsById(id)) {
            throw new UsuarioNoEncontrado(
                    "No existe un usuario con ID: " + id
            );
        }

        usuarioRepository.deleteById(id);
    }


    @Override
    public UserDetails loadUserByUsername(String nombre) throws UsernameNotFoundException {
        return usuarioRepository.findUsuarioRepositorioByNombreEqualsIgnoreCase(nombre);
    }


    public void registrarUsuario(RegistroUsuarioDTO dto){

        if(usuarioRepository.existsByNombreEqualsIgnoreCase(dto.getNombre())){
            throw new UsuarioNoEncontrado("Ya hay un usuario con ese email");
        }
        //Creamos el perfil vacio
        Perfil perfil = new Perfil();
        perfilRepository.save(perfil);


        Usuario nuevoUsuario = usuarioMapper.toEntity(dto);
        nuevoUsuario.setContraseña(passwordEncoder.encode(dto.getContraseña()));
        nuevoUsuario.setActivo(true);
        nuevoUsuario.setRol(Rol.Usuario);

        //Asociamos el perfil al usuario
        nuevoUsuario.setPerfil(perfil);
        usuarioRepository.save(nuevoUsuario);

    }


    public TokenDTO login(LoginUsuarioDTO dto){

        System.out.println("NOMBRE RECIBIDO: " + dto.getNombre());


        Usuario usuario = usuarioRepository.findUsuarioRepositorioByNombreEqualsIgnoreCase(dto.getNombre());

        System.out.println("USUARIO ENCONTRADO: " + (usuario != null));

        if(usuario != null){

            System.out.println("CONTRASEÑA CORRECTA: " +
                    passwordEncoder.matches(dto.getContraseña(), usuario.getPassword()));


            //Comprobar que las contraseñas coinciden
            if(passwordEncoder.matches(dto.getContraseña(), usuario.getPassword())){
                String token = jwtService.generar(usuario);

                return new TokenDTO(token);
            }


        }
        return new TokenDTO("No se ha podido generar el Token");

    }




}
