package co.edu.sena.cimm.backend.java.servlets;

import co.edu.sena.cimm.backend.java.modelo.Afiliacion;
import co.edu.sena.cimm.backend.java.servicio.FemService;
import co.edu.sena.cimm.backend.java.util.JsonUtil;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.Map;

@WebServlet("/api/afiliaciones/*")
public class AfiliacionServlet extends HttpServlet {
    private final FemService service = new FemService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            JsonUtil.responderJson(resp, 200, service.listarAfiliaciones());
        } catch (Exception e) {
            JsonUtil.responderError(resp, 500, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String path = req.getPathInfo();
            if (path != null && path.endsWith("/aportes")) {
                int idAfi = Integer.parseInt(path.split("/")[1]);
                Map<?, ?> body = JsonUtil.leerJson(req, Map.class);
                double valor = body != null && body.get("valor") != null ? ((Number) body.get("valor")).doubleValue() : 0;
                service.registrarAporte(idAfi, valor);
                JsonUtil.responderJson(resp, 200, Map.of("ok", true));
                return;
            }
            Afiliacion a = JsonUtil.leerJson(req, Afiliacion.class);
            JsonUtil.responderJson(resp, 201, service.afiliarEmpleado(a));
        } catch (IllegalArgumentException e) {
            JsonUtil.responderError(resp, 400, e.getMessage());
        } catch (Exception e) {
            JsonUtil.responderError(resp, 500, e.getMessage());
        }
    }
}
