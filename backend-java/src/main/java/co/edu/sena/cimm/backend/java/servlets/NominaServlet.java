package co.edu.sena.cimm.backend.java.servlets;

import co.edu.sena.cimm.backend.java.servicio.FemService;
import co.edu.sena.cimm.backend.java.util.JsonUtil;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.Map;

@WebServlet("/api/nomina/*")
public class NominaServlet extends HttpServlet {
    private final FemService service = new FemService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String path = req.getPathInfo();
            if ("/reporte-prestamos".equals(path)) {
                JsonUtil.responderJson(resp, 200, service.reportePrestamos());
                return;
            }
            if ("/whatsapp-logs".equals(path)) {
                JsonUtil.responderJson(resp, 200, service.listarLogsWhatsApp());
                return;
            }
            String periodo = req.getParameter("periodo");
            JsonUtil.responderJson(resp, 200, service.reporteNomina(periodo));
        } catch (Exception e) {
            JsonUtil.responderError(resp, 500, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Map<?, ?> body = JsonUtil.leerJson(req, Map.class);
            String periodo = body != null && body.get("periodo") != null ? String.valueOf(body.get("periodo")) : "";
            int generados = service.generarDescuentosNomina(periodo);
            JsonUtil.responderJson(resp, 201, Map.of("generados", generados));
        } catch (IllegalArgumentException e) {
            JsonUtil.responderError(resp, 400, e.getMessage());
        } catch (Exception e) {
            JsonUtil.responderError(resp, 500, e.getMessage());
        }
    }
}
