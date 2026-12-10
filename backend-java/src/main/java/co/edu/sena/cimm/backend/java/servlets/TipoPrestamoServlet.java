package co.edu.sena.cimm.backend.java.servlets;

import co.edu.sena.cimm.backend.java.modelo.TipoPrestamo;
import co.edu.sena.cimm.backend.java.servicio.FemService;
import co.edu.sena.cimm.backend.java.util.JsonUtil;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.Map;

@WebServlet("/api/tipos-prestamo/*")
public class TipoPrestamoServlet extends HttpServlet {
    private final FemService service = new FemService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            JsonUtil.responderJson(resp, 200, service.listarTiposPrestamo());
        } catch (Exception e) {
            JsonUtil.responderError(resp, 500, e.getMessage());
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            TipoPrestamo t = JsonUtil.leerJson(req, TipoPrestamo.class);
            service.actualizarTipoPrestamo(t);
            JsonUtil.responderJson(resp, 200, Map.of("ok", true));
        } catch (IllegalArgumentException e) {
            JsonUtil.responderError(resp, 400, e.getMessage());
        } catch (Exception e) {
            JsonUtil.responderError(resp, 500, e.getMessage());
        }
    }
}
