package co.edu.sena.cimm.backend.java.servlets;

import co.edu.sena.cimm.backend.java.util.JsonUtil;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet("/api/auth")
public class AuthServlet extends HttpServlet {
    static class Credenciales {
        String usuario;
        String password;
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Credenciales c = JsonUtil.leerJson(req, Credenciales.class);
        if (c != null && "admin@fem.com".equalsIgnoreCase(c.usuario != null ? c.usuario.trim() : "")
                && "fem2026".equals(c.password)) {
            Map<String, Object> user = new LinkedHashMap<>();
            user.put("nombre", "Responsable Fondo FEM");
            user.put("rol", "ADMIN");
            user.put("correo", "admin@fem.com");
            JsonUtil.responderJson(resp, 200, user);
        } else {
            JsonUtil.responderError(resp, 401, "Usuario o contraseña incorrectos.");
        }
    }
}
