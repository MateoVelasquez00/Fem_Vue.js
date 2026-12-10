package co.edu.sena.cimm.backend.java.servlets;

import co.edu.sena.cimm.backend.java.modelo.Empleado;
import co.edu.sena.cimm.backend.java.servicio.FemService;
import co.edu.sena.cimm.backend.java.util.JsonUtil;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.Map;

@WebServlet("/api/empleados/*")
public class EmpleadoServlet extends HttpServlet {
    private final FemService service = new FemService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String path = req.getPathInfo();
            if ("/actualizaciones".equals(path)) {
                JsonUtil.responderJson(resp, 200, service.listarActualizaciones());
                return;
            }
            String q = req.getParameter("q");
            JsonUtil.responderJson(resp, 200, service.listarEmpleados(q));
        } catch (Exception e) {
            JsonUtil.responderError(resp, 500, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String path = req.getPathInfo();
            if (path != null && path.endsWith("/actualizaciones")) {
                int idEmp = Integer.parseInt(path.split("/")[1]);
                Empleado nuevos = JsonUtil.leerJson(req, Empleado.class);
                JsonUtil.responderJson(resp, 201, service.solicitarActualizacionDatos(idEmp, nuevos));
                return;
            }
            Empleado nuevo = JsonUtil.leerJson(req, Empleado.class);
            JsonUtil.responderJson(resp, 201, service.registrarEmpleado(nuevo));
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
            if (path != null && path.endsWith("/estado")) {
                int idEmp = Integer.parseInt(path.split("/")[1]);
                Empleado body = JsonUtil.leerJson(req, Empleado.class);
                service.cambiarEstadoEmpleado(idEmp, body.isActivo());
                JsonUtil.responderJson(resp, 200, Map.of("ok", true));
            }
        } catch (IllegalArgumentException e) {
            JsonUtil.responderError(resp, 400, e.getMessage());
        } catch (Exception e) {
            JsonUtil.responderError(resp, 500, e.getMessage());
        }
    }
}
