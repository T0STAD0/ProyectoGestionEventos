package com.eventos.service.impl;

import com.eventos.dao.UsuarioDAO;
import com.eventos.exception.NegocioException;
import com.eventos.model.Rol;
import com.eventos.model.Usuario;
import com.eventos.service.AuthService;
import com.eventos.util.PasswordUtil;
import java.util.Optional;
import java.util.regex.Pattern;

public class AuthServiceImpl implements AuthService {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final int LONGITUD_MINIMA_PASSWORD = 8;

    private final UsuarioDAO usuarioDAO;

    public AuthServiceImpl(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    @Override
    public Usuario autenticar(String email, String password) throws NegocioException {
        if (vacio(email) || vacio(password)) {
            throw new NegocioException("Ingresa tu correo y tu contraseña.");
        }
        Optional<Usuario> encontrado = usuarioDAO.buscarPorEmail(email.trim().toLowerCase());
        // Mensaje genérico: no revela si el correo existe.
        if (encontrado.isEmpty() || !PasswordUtil.verificar(password, encontrado.get().getPasswordHash())) {
            throw new NegocioException("Correo o contraseña incorrectos.");
        }
        Usuario usuario = encontrado.get();
        usuario.setPasswordHash(null); // el hash nunca viaja a la sesión
        return usuario;
    }

    @Override
    public Usuario registrarAsistente(String nombre, String email, String password) throws NegocioException {
        if (vacio(nombre) || nombre.trim().length() > 100) {
            throw new NegocioException("El nombre es obligatorio (máximo 100 caracteres).");
        }
        if (vacio(email) || !EMAIL.matcher(email.trim()).matches() || email.trim().length() > 120) {
            throw new NegocioException("Ingresa un correo electrónico válido.");
        }
        if (vacio(password) || password.length() < LONGITUD_MINIMA_PASSWORD) {
            throw new NegocioException("La contraseña debe tener al menos " + LONGITUD_MINIMA_PASSWORD + " caracteres.");
        }
        String emailNormalizado = email.trim().toLowerCase();
        if (usuarioDAO.buscarPorEmail(emailNormalizado).isPresent()) {
            throw new NegocioException("Ya existe una cuenta con ese correo.");
        }
        Usuario usuario = new Usuario(0, nombre.trim(), emailNormalizado, PasswordUtil.hash(password), Rol.ASISTENTE);
        usuario.setId(usuarioDAO.crear(usuario));
        usuario.setPasswordHash(null);
        return usuario;
    }

    private boolean vacio(String s) {
        return s == null || s.isBlank();
    }
}
