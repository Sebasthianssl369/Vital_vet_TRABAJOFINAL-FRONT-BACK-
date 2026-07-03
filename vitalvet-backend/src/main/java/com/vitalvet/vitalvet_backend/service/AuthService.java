package com.vitalvet.vitalvet_backend.service;

import com.vitalvet.vitalvet_backend.dto.LoginRequest;
import com.vitalvet.vitalvet_backend.dto.LoginResponse;
import com.vitalvet.vitalvet_backend.dto.RegistroRequest;
import com.vitalvet.vitalvet_backend.entity.Cliente;
import com.vitalvet.vitalvet_backend.entity.Usuario;
import com.vitalvet.vitalvet_backend.repository.ClienteRepository;
import com.vitalvet.vitalvet_backend.repository.UsuarioRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;

    public AuthService(UsuarioRepository usuarioRepository, ClienteRepository clienteRepository) {
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
    }

    @PostConstruct
    public void crearUsuariosDemo() {
        if (usuarioRepository.count() > 0) {
            return;
        }

        Usuario admin = Usuario.builder()
                .username("admin")
                .password("1234")
                .rol("administrador")
                .nombre("Administrador")
                .apellido("VitalVet")
                .email("admin@vitalvet.com")
                .activo(true)
                .build();

        usuarioRepository.save(admin);

        Cliente clienteDemo = Cliente.builder()
                .nombre("Cliente")
                .apellido("Demo")
                .dni("12345678")
                .telefono("987654321")
                .email("cliente@vitalvet.com")
                .estado("Activo")
                .build();

        Cliente clienteGuardado = clienteRepository.save(clienteDemo);

        Usuario cliente = Usuario.builder()
                .username("cliente")
                .password("1234")
                .rol("cliente")
                .nombre(clienteGuardado.getNombre())
                .apellido(clienteGuardado.getApellido())
                .email(clienteGuardado.getEmail())
                .dni(clienteGuardado.getDni())
                .telefono(clienteGuardado.getTelefono())
                .idCliente(clienteGuardado.getIdCliente())
                .activo(true)
                .build();

        usuarioRepository.save(cliente);
    }

    public LoginResponse login(LoginRequest request) {
        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            throw new RuntimeException("El usuario es obligatorio");
        }

        if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            throw new RuntimeException("La contraseña es obligatoria");
        }

        String username = request.getUsername().trim().toLowerCase();

        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (Boolean.FALSE.equals(usuario.getActivo())) {
            throw new RuntimeException("El usuario está inactivo");
        }

        if (!usuario.getPassword().equals(request.getPassword())) {
            throw new RuntimeException("Contraseña incorrecta");
        }

        return mapToLoginResponse(usuario);
    }

    public LoginResponse registrarCliente(RegistroRequest request) {
        if (request.getNombre() == null || request.getNombre().trim().isEmpty()) {
            throw new RuntimeException("El nombre es obligatorio");
        }

        if (request.getApellido() == null || request.getApellido().trim().isEmpty()) {
            throw new RuntimeException("El apellido es obligatorio");
        }

        if (request.getDni() == null || request.getDni().trim().isEmpty()) {
            throw new RuntimeException("El DNI es obligatorio");
        }

        if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
            throw new RuntimeException("El correo es obligatorio");
        }

        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            throw new RuntimeException("El nombre de usuario es obligatorio");
        }

        if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            throw new RuntimeException("La contraseña es obligatoria");
        }

        String username = request.getUsername().trim().toLowerCase();
        String email = request.getEmail().trim().toLowerCase();

        if (usuarioRepository.existsByUsername(username)) {
            throw new RuntimeException("El nombre de usuario ya existe");
        }

        if (usuarioRepository.existsByEmail(email)) {
            throw new RuntimeException("El correo ya está registrado");
        }

        if (usuarioRepository.existsByDni(request.getDni())) {
            throw new RuntimeException("El DNI ya está registrado");
        }

        Cliente cliente = Cliente.builder()
                .nombre(request.getNombre().trim())
                .apellido(request.getApellido().trim())
                .dni(request.getDni().trim())
                .telefono(request.getTelefono())
                .email(email)
                .estado("Activo")
                .build();

        Cliente clienteGuardado = clienteRepository.save(cliente);

        Usuario usuario = Usuario.builder()
                .username(username)
                .password(request.getPassword())
                .rol("cliente")
                .nombre(clienteGuardado.getNombre())
                .apellido(clienteGuardado.getApellido())
                .dni(clienteGuardado.getDni())
                .telefono(clienteGuardado.getTelefono())
                .email(clienteGuardado.getEmail())
                .idCliente(clienteGuardado.getIdCliente())
                .activo(true)
                .build();

        Usuario guardado = usuarioRepository.save(usuario);

        return mapToLoginResponse(guardado);
    }

    private LoginResponse mapToLoginResponse(Usuario usuario) {
        return LoginResponse.builder()
                .idUsuario(usuario.getIdUsuario())
                .idCliente(usuario.getIdCliente())
                .username(usuario.getUsername())
                .nombre(usuario.getNombre())
                .apellido(usuario.getApellido())
                .email(usuario.getEmail())
                .rol(usuario.getRol())
                .token("demo-token-" + usuario.getRol())
                .build();
    }
}
