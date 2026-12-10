package co.edu.sena.cimm.backend.java.servlets;

import co.edu.sena.cimm.backend.java.servicio.FemService;
import co.edu.sena.cimm.backend.java.util.JsonUtil;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.Map;

@WebServlet("/api/firmas/*")
public class FirmaServlet extends HttpServlet {
    private final FemService service = new FemService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String path = req.getPathInfo();
            int idFirma = Integer.parseInt(path.split("/")[1]);
            if (path.endsWith("/validar")) {
                Map<?, ?> body = JsonUtil.leerJson(req, Map.class);
                String codigo = body != null && body.get("codigo") != null ? String.valueOf(body.get("codigo")) : "";
                JsonUtil.responderJson(resp, 200, service.verificarYFirmarOTP(idFirma, codigo));
            } else if (path.endsWith("/reenviar")) {
                JsonUtil.responderJson(resp, 200, service.reenviarOtp(idFirma));
            }
        } catch (IllegalArgumentException e) {
            JsonUtil.responderError(resp, 400, e.getMessage());
        } catch (Exception e) {
            JsonUtil.responderError(resp, 500, e.getMessage());
        }
    }
}
