package co.edu.sena.cimm.backend.java.servlets;

import co.edu.sena.cimm.backend.java.modelo.Prestamo;
import co.edu.sena.cimm.backend.java.servicio.FemService;
import co.edu.sena.cimm.backend.java.util.JsonUtil;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.Map;

@WebServlet("/api/prestamos/*")
public class PrestamoServlet extends HttpServlet {
    private final FemService service = new FemService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            JsonUtil.responderJson(resp, 200, service.listarPrestamos());
        } catch (Exception e) {
            JsonUtil.responderError(resp, 500, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Prestamo p = JsonUtil.leerJson(req, Prestamo.class);
            JsonUtil.responderJson(resp, 201, service.solicitarPrestamo(p));
        } catch (IllegalArgumentException e) {
            JsonUtil.responderError(resp, 400, e.getMessage());
        } catch (Exception e) {
            JsonUtil.responderError(resp, 500, e.getMessage());
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String path = req.getPathInfo();
            if (path != null && path.endsWith("/libranza")) {
                int idPre = Integer.parseInt(path.split("/")[1]);
                service.alternarLibranza(idPre);
                JsonUtil.responderJson(resp, 200, Map.of("ok", true));
            }
        } catch (Exception e) {
            JsonUtil.responderError(resp, 500, e.getMessage());
        }
    }
}
