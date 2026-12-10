package co.edu.sena.cimm.backend.java.servlets;

import co.edu.sena.cimm.backend.java.modelo.Cargo;
import co.edu.sena.cimm.backend.java.servicio.FemService;
import co.edu.sena.cimm.backend.java.util.JsonUtil;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/api/cargos")
public class CargoServlet extends HttpServlet {
    private final FemService service = new FemService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            JsonUtil.responderJson(resp, 200, service.listarCargos());
        } catch (Exception e) {
            JsonUtil.responderError(resp, 500, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Cargo c = JsonUtil.leerJson(req, Cargo.class);
            JsonUtil.responderJson(resp, 201, service.crearCargo(c));
        } catch (IllegalArgumentException e) {
            JsonUtil.responderError(resp, 400, e.getMessage());
        } catch (Exception e) {
            JsonUtil.responderError(resp, 500, e.getMessage());
        }
    }
}
