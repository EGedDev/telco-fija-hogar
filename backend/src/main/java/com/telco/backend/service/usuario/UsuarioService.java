package com.telco.backend.service.usuario;

import com.telco.backend.entity.Usuario;
import com.telco.backend.enums.Rol;
import com.telco.backend.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public Usuario obtenerPorUsername(String username) {

        return usuarioRepository.findByUsername(username)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Usuario no encontrado"
                        )
                );
    }

    @Transactional(readOnly = true)
    public Usuario obtenerAgenteActivo(String username) {

        Usuario usuario = obtenerPorUsername(username);

        if (!usuario.isActivo()) {
            throw new IllegalStateException(
                    "El usuario está inactivo"
            );
        }

        if (usuario.getRol() != Rol.AGENTE) {
            throw new IllegalStateException(
                    "El usuario no tiene rol AGENTE"
            );
        }

        return usuario;
    }

    @Transactional(readOnly = true)
    public Usuario obtenerSupervisorActivo(String username) {

        Usuario usuario = obtenerPorUsername(username);

        if (!usuario.isActivo()) {
            throw new IllegalStateException(
                    "El usuario está inactivo"
            );
        }

        if (usuario.getRol() != Rol.SUPERVISOR) {
            throw new IllegalStateException(
                    "El usuario no tiene rol SUPERVISOR"
            );
        }

        return usuario;
    }
}