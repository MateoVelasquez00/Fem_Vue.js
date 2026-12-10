package co.edu.sena.cimm.backend.java.servicio;

import co.edu.sena.cimm.backend.java.datos.*;
import co.edu.sena.cimm.backend.java.modelo.*;
import co.edu.sena.cimm.backend.java.util.JsonUtil;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.*;

public class FemService {
    private final CargoDAO cargoDAO = new CargoDAO();
    private final EmpleadoDAO empleadoDAO = new EmpleadoDAO();
    private final AfiliacionDAO afiliacionDAO = new AfiliacionDAO();
    private final TipoPrestamoDAO tipoDAO = new TipoPrestamoDAO();
    private final PrestamoDAO prestamoDAO = new PrestamoDAO();
    private final FirmaDAO firmaDAO = new FirmaDAO();
    private final ActualizacionDAO actualizacionDAO = new ActualizacionDAO();
    private final NominaDAO nominaDAO = new NominaDAO();
    private final SecureRandom random = new SecureRandom();

    private String generarOtp() {
        return String.valueOf(100000 + random.nextInt(900000));
    }

    private void enviarNotificacionWhatsAppOTP(String celular, String mensaje, String otp) throws SQLException {
        TwilioWhatsAppService.ResultadoEnvio res = TwilioWhatsAppService.enviarMensajeWhatsApp(celular, mensaje);
        String estadoEnvio = res.enviado ? "[TWILIO OK] " : "[" + res.detalle + "] ";
        nominaDAO.registrarLogWhatsApp(celular, estadoEnvio + mensaje, otp);
    }



    // --- CARGOS Y EMPLEADOS (RF-01 a RF-04, RN-01) ---
    public List<Cargo> listarCargos() throws SQLException {
        return cargoDAO.listar();
    }

    public Cargo crearCargo(Cargo c) throws SQLException {
        if (c.getNombre() == null || c.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del cargo es obligatorio.");
        }
        if (c.getSalario() <= 0) {
            throw new IllegalArgumentException("El salario debe ser mayor a cero.");
        }
        c.setNombre(c.getNombre().trim());
        return cargoDAO.insertar(c);
    }

    public List<Empleado> listarEmpleados(String filtro) throws SQLException {
        return empleadoDAO.listar(filtro);
    }

    public Empleado registrarEmpleado(Empleado e) throws SQLException {
        if (e.getDocumento() == null || e.getDocumento().trim().isEmpty()
                || e.getNombres() == null || e.getNombres().trim().isEmpty()
                || e.getApellidos() == null || e.getApellidos().trim().isEmpty()
                || e.getCelular() == null || e.getCelular().trim().isEmpty()
                || e.getFecha_nacimiento() == null || e.getFecha_nacimiento().trim().isEmpty()) {
            throw new IllegalArgumentException("Todos los campos obligatorios del empleado deben diligenciarse.");
        }
        // RN-01: Documento y celular únicos
        if (empleadoDAO.existeDocumento(e.getDocumento().trim(), null)) {
            throw new IllegalArgumentException("RN-01: Ya existe un empleado con el documento " + e.getDocumento());
        }
        if (empleadoDAO.existeCelular(e.getCelular().trim(), null)) {
            throw new IllegalArgumentException("RN-01: Ya existe un empleado con el celular " + e.getCelular());
        }
        Cargo cargo = cargoDAO.buscarPorId(e.getCargo_id());
        if (cargo == null) {
            throw new IllegalArgumentException("El cargo seleccionado no existe.");
        }
        if (e.getSalario() <= 0) {
            e.setSalario(cargo.getSalario());
        }
        e.setDocumento(e.getDocumento().trim());
        e.setNombres(e.getNombres().trim());
        e.setApellidos(e.getApellidos().trim());
        e.setCelular(e.getCelular().trim());
        return empleadoDAO.insertar(e);
    }

    public void cambiarEstadoEmpleado(int idEmpleado, boolean activo) throws SQLException {
        Empleado emp = empleadoDAO.buscarPorId(idEmpleado);
        if (emp == null) throw new IllegalArgumentException("Empleado no encontrado.");
        empleadoDAO.cambiarEstado(idEmpleado, activo);
    }

    // --- ACTUALIZACIÓN DE DATOS CON FIRMA OTP (RF-13 a RF-16, RN-06, RN-07) ---
    public Map<String, Object> solicitarActualizacionDatos(int idEmpleado, Empleado nuevosDatos) throws SQLException {
        Empleado emp = empleadoDAO.buscarPorId(idEmpleado);
        if (emp == null) throw new IllegalArgumentException("Empleado no encontrado.");

        if (nuevosDatos.getCelular() != null && empleadoDAO.existeCelular(nuevosDatos.getCelular().trim(), idEmpleado)) {
            throw new IllegalArgumentException("RN-01: El nuevo celular ya pertenece a otro empleado.");
        }

        ActualizacionDatos act = new ActualizacionDatos();
        act.setId_empleado(idEmpleado);
        act.setDatos_nuevos_json(JsonUtil.GSON.toJson(nuevosDatos));
        act = actualizacionDAO.insertar(act);

        String otp = generarOtp();
        Firma f = new Firma();
        f.setDoc_tipo("actualizacion_datos");
        f.setReferencia_id(act.getId_actualizacion());
        f.setFirmante("empleado");
        f.setFirmante_nombre(emp.getNombres() + " " + emp.getApellidos());
        f.setCelular_destino(emp.getCelular());
        f.setCodigo_otp(otp);
        f = firmaDAO.insertar(f);

        enviarNotificacionWhatsAppOTP(emp.getCelular(),
                "FEM: Autorice actualización de datos con el código OTP: " + otp + " (vigencia 10 min).", otp);

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("solicitud", act);
        resp.put("firma", f);
        return resp;
    }

    public List<ActualizacionDatos> listarActualizaciones() throws SQLException {
        return actualizacionDAO.listar();
    }

    // --- AFILIACIÓN Y AHORRO (RF-05 a RF-07) ---
    public List<Afiliacion> listarAfiliaciones() throws SQLException {
        List<Afiliacion> lista = afiliacionDAO.listar();
        List<Prestamo> todosPrestamos = prestamoDAO.listarTodos();
        for (Afiliacion af : lista) {
            List<Prestamo> vigentes = new ArrayList<>();
            for (Prestamo p : todosPrestamos) {
                if (p.getId_empleado() == af.getId_empleado()
                        && Arrays.asList("solicitado", "aprobado", "en_pago").contains(p.getEstado())) {
                    vigentes.add(p);
                }
            }
            af.setPrestamosVigentes(vigentes);
        }
        return lista;
    }

    public Afiliacion afiliarEmpleado(Afiliacion a) throws SQLException {
        Empleado emp = empleadoDAO.buscarPorId(a.getId_empleado());
        if (emp == null) throw new IllegalArgumentException("Empleado no encontrado.");
        if (!emp.isActivo()) throw new IllegalArgumentException("No se puede afiliar un empleado inactivo.");
        if (afiliacionDAO.buscarPorEmpleado(emp.getId_empleado()) != null) {
            throw new IllegalArgumentException("El empleado ya se encuentra afiliado al fondo FEM.");
        }
        if (a.getAporte_mensual() <= 0) {
            throw new IllegalArgumentException("El aporte mensual debe ser mayor a cero.");
        }
        a.setSaldo_ahorro(a.getAporte_mensual());
        return afiliacionDAO.insertar(a);
    }

    public void registrarAporte(int idAfiliacion, double valor) throws SQLException {
        for (Afiliacion af : afiliacionDAO.listar()) {
            if (af.getId_afiliacion() == idAfiliacion) {
                double monto = valor > 0 ? valor : af.getAporte_mensual();
                afiliacionDAO.abonarAhorro(idAfiliacion, monto);
                return;
            }
        }
        throw new IllegalArgumentException("Afiliación no encontrada.");
    }

    // --- PRÉSTAMOS, AMORTIZACIÓN Y DOBLE FIRMA (RF-08 a RF-20, RN-02 a RN-11) ---
    public List<TipoPrestamo> listarTiposPrestamo() throws SQLException {
        return tipoDAO.listar();
    }

    public void actualizarTipoPrestamo(TipoPrestamo t) throws SQLException {
        if (t.getMonto_max() <= 0 || t.getPlazo_max() <= 0 || t.getTasa() <= 0) {
            throw new IllegalArgumentException("Monto, plazo y tasa deben ser mayores a cero.");
        }
        tipoDAO.actualizar(t);
    }

    public List<PlanPago> calcularTablaAmortizacion(double monto, double tasaMensualPct, int plazoMeses) {
        double i = tasaMensualPct / 100.0;
        double cuotaFija = Math.round(((monto * i) / (1.0 - Math.pow(1.0 + i, -plazoMeses))) * 100.0) / 100.0;
        double saldo = monto;
        List<PlanPago> plan = new ArrayList<>();

        for (int mes = 1; mes <= plazoMeses; mes++) {
            double interes = Math.round(saldo * i * 100.0) / 100.0;
            double abono = Math.round((cuotaFija - interes) * 100.0) / 100.0;
            double cuotaFila = cuotaFija;
            if (mes == plazoMeses) {
                abono = Math.round(saldo * 100.0) / 100.0;
                cuotaFila = Math.round((abono + interes) * 100.0) / 100.0;
                saldo = 0;
            } else {
                saldo = Math.max(0, Math.round((saldo - abono) * 100.0) / 100.0);
            }
            PlanPago pp = new PlanPago();
            pp.setNumero(mes);
            pp.setValor(cuotaFila);
            pp.setInteres(interes);
            pp.setAbono(abono);
            pp.setSaldo(saldo);
            plan.add(pp);
        }
        return plan;
    }

    public Prestamo solicitarPrestamo(Prestamo req) throws SQLException {
        Empleado emp = empleadoDAO.buscarPorId(req.getId_empleado());
        if (emp == null) throw new IllegalArgumentException("Empleado no encontrado.");

        // RN-02: Solo un empleado activo y afiliado al fondo puede solicitar un préstamo
        if (!emp.isActivo()) {
            throw new IllegalArgumentException("RN-02: El empleado está inactivo y no puede solicitar préstamos.");
        }
        Afiliacion afiliacion = afiliacionDAO.buscarPorEmpleado(emp.getId_empleado());
        if (afiliacion == null) {
            throw new IllegalArgumentException("RN-02: El empleado debe estar afiliado al fondo FEM.");
        }

        TipoPrestamo tipo = tipoDAO.buscarPorId(req.getId_tipo());
        if (tipo == null) throw new IllegalArgumentException("Tipo de préstamo inválido.");

        // RN-04: Monto y plazo no pueden superar parámetros
        if (req.getMonto() <= 0 || req.getMonto() > tipo.getMonto_max()) {
            throw new IllegalArgumentException("RN-04: El monto supera el máximo permitido para " + tipo.getNombre());
        }
        if (req.getPlazo_meses() <= 0 || req.getPlazo_meses() > tipo.getPlazo_max()) {
            throw new IllegalArgumentException("RN-04: El plazo supera el máximo permitido para " + tipo.getNombre());
        }

        // RN-03: Amortización de cuota fija
        List<PlanPago> plan = calcularTablaAmortizacion(req.getMonto(), tipo.getTasa(), req.getPlazo_meses());
        double cuotaMensual = plan.get(0).getValor();

        // RN-05: Capacidad de endeudamiento <= 50% salario
        double cuotasVigentes = prestamoDAO.sumarCuotasVigentesEmpleado(emp.getId_empleado());
        double compromisoTotal = afiliacion.getAporte_mensual() + cuotasVigentes + cuotaMensual;
        double limite = emp.getSalario() * 0.50;
        if (compromisoTotal > limite) {
            throw new IllegalArgumentException(
                    String.format("RN-05: Capacidad de endeudamiento excedida. Compromiso ($%.0f) supera el 50%% del salario ($%.0f).",
                            compromisoTotal, limite));
        }

        req.setTasa(tipo.getTasa());
        req.setCuota_mensual(cuotaMensual);
        Prestamo guardado = prestamoDAO.insertarConPlan(req, plan);

        // Generar OTP para Empleado (RF-18) y Gerente (RF-19)
        Empleado gerente = empleadoDAO.buscarGerenteActivo();
        String nombreGerente = gerente != null ? gerente.getNombres() + " " + gerente.getApellidos() : "Gerencia FEM";
        String celGerente = gerente != null ? gerente.getCelular() : "3209876543";

        String otpEmp = generarOtp();
        String otpGer = generarOtp();

        Firma fEmp = new Firma();
        fEmp.setDoc_tipo("prestamo");
        fEmp.setReferencia_id(guardado.getId_prestamo());
        fEmp.setFirmante("empleado");
        fEmp.setFirmante_nombre(emp.getNombres() + " " + emp.getApellidos());
        fEmp.setCelular_destino(emp.getCelular());
        fEmp.setCodigo_otp(otpEmp);
        firmaDAO.insertar(fEmp);

        Firma fGer = new Firma();
        fGer.setDoc_tipo("prestamo");
        fGer.setReferencia_id(guardado.getId_prestamo());
        fGer.setFirmante("gerente");
        fGer.setFirmante_nombre(nombreGerente);
        fGer.setCelular_destino(celGerente);
        fGer.setCodigo_otp(otpGer);
        firmaDAO.insertar(fGer);

        enviarNotificacionWhatsAppOTP(emp.getCelular(),
                "FEM Préstamo #" + guardado.getId_prestamo() + ": Su código OTP de solicitante es " + otpEmp, otpEmp);
        enviarNotificacionWhatsAppOTP(celGerente,
                "FEM Préstamo #" + guardado.getId_prestamo() + ": Su código OTP de aprobación Gerencia es " + otpGer, otpGer);

        return prestamoDAO.buscarPorId(guardado.getId_prestamo());
    }

    public List<Prestamo> listarPrestamos() throws SQLException {
        return prestamoDAO.listarTodos();
    }

    public void alternarLibranza(int idPrestamo) throws SQLException {
        prestamoDAO.alternarLibranza(idPrestamo);
    }

    // --- VALIDACIÓN OTP Y DOBLE FIRMA (RN-06, RN-07, RN-08, RN-11) ---
    public Firma verificarYFirmarOTP(int idFirma, String codigoIngresado) throws SQLException {
        Firma f = firmaDAO.buscarPorId(idFirma);
        if (f == null) throw new IllegalArgumentException("Registro de firma no encontrado.");
        if ("firmado".equals(f.getEstado())) throw new IllegalArgumentException("Este documento ya fue firmado.");

        // RN-06: Vigencia 10 minutos
        int mins = firmaDAO.obtenerMinutosTranscurridos(idFirma);
        if (mins > 10) {
            firmaDAO.marcarVencido(idFirma);
            throw new IllegalArgumentException("RN-06 / RN-11: El código OTP expiró (superó 10 minutos). Solicite un reenvío.");
        }

        // RN-11: Código incorrecto -> tras 3 intentos fallidos reenvía nuevo código
        if (codigoIngresado == null || !codigoIngresado.trim().equals(f.getCodigo_otp())) {
            int intentos = f.getIntentos_fallidos() + 1;
            if (intentos >= 3) {
                String nuevoOtp = generarOtp();
                firmaDAO.renovarOtp(idFirma, nuevoOtp);
                enviarNotificacionWhatsAppOTP(f.getCelular_destino(),
                        "FEM Reenvío automático (3 intentos fallidos): Nuevo código OTP " + nuevoOtp, nuevoOtp);
                throw new IllegalArgumentException("RN-11: Código incorrecto (3 intentos fallidos). Se reenvió un nuevo código OTP por WhatsApp.");
            } else {
                firmaDAO.registrarIntentoFallido(idFirma, intentos);
                throw new IllegalArgumentException("RN-11: Código OTP incorrecto. Intento " + intentos + " de 3.");
            }
        }

        firmaDAO.marcarFirmado(idFirma);

        // RN-07: Aplicar actualización de datos al firmar empleado
        if ("actualizacion_datos".equals(f.getDoc_tipo())) {
            ActualizacionDatos act = actualizacionDAO.buscarPorId(f.getReferencia_id());
            if (act != null) {
                Empleado nuevos = JsonUtil.GSON.fromJson(act.getDatos_nuevos_json(), Empleado.class);
                nuevos.setId_empleado(act.getId_empleado());
                empleadoDAO.actualizarDatos(nuevos);
                actualizacionDAO.marcarAplicado(act.getId_actualizacion());
            }
        }

        // RN-08 / RF-20: Doble firma para aprobar préstamo
        if ("prestamo".equals(f.getDoc_tipo())) {
            List<Firma> firmas = firmaDAO.listarPorDocumento("prestamo", f.getReferencia_id());
            boolean empFirmo = firmas.stream().anyMatch(x -> "empleado".equals(x.getFirmante()) && "firmado".equals(x.getEstado()));
            boolean gerFirmo = firmas.stream().anyMatch(x -> "gerente".equals(x.getFirmante()) && "firmado".equals(x.getEstado()));
            if (empFirmo && gerFirmo) {
                prestamoDAO.actualizarEstado(f.getReferencia_id(), "aprobado");
            }
        }

        return firmaDAO.buscarPorId(idFirma);
    }

    public Firma reenviarOtp(int idFirma) throws SQLException {
        Firma f = firmaDAO.buscarPorId(idFirma);
        if (f == null) throw new IllegalArgumentException("Firma no encontrada.");
        if ("firmado".equals(f.getEstado())) throw new IllegalArgumentException("Esta firma ya fue completada.");
        String nuevoOtp = generarOtp();
        Firma renovada = firmaDAO.renovarOtp(idFirma, nuevoOtp);
        enviarNotificacionWhatsAppOTP(f.getCelular_destino(),
                "FEM Reenvío OTP: Su nuevo código de seguridad es " + nuevoOtp + " (vigencia 10 min).", nuevoOtp);
        return renovada;
    }

    // --- NÓMINA Y REPORTES (RF-21 a RF-23, RN-09) ---
    public int generarDescuentosNomina(String periodo) throws SQLException {
        if (periodo == null || periodo.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe indicar el período de nómina (ej. 2026-12).");
        }
        if (nominaDAO.existePeriodo(periodo.trim())) {
            throw new IllegalArgumentException("Ya se generaron los descuentos de nómina para el período " + periodo);
        }

        int generados = 0;
        List<Afiliacion> afiliaciones = afiliacionDAO.listar();
        List<Prestamo> prestamos = prestamoDAO.listarTodos();

        for (Afiliacion af : afiliaciones) {
            if (!af.getEmpleado().isActivo()) continue;

            // 1. Aporte mensual al fondo
            DescuentoNomina dAporte = new DescuentoNomina();
            dAporte.setId_empleado(af.getId_empleado());
            dAporte.setId_prestamo(null);
            dAporte.setPeriodo(periodo.trim());
            dAporte.setConcepto("Aporte mensual ahorro FEM");
            dAporte.setValor(af.getAporte_mensual());
            nominaDAO.insertar(dAporte);
            afiliacionDAO.abonarAhorro(af.getId_afiliacion(), af.getAporte_mensual());
            generados++;

            // 2. RN-09: Solo préstamos APROBADOS (con dos firmas) y marcados para libranza
            for (Prestamo p : prestamos) {
                if (p.getId_empleado() == af.getId_empleado()
                        && p.isDescuenta_nomina()
                        && ("aprobado".equals(p.getEstado()) || "en_pago".equals(p.getEstado()))) {
                    DescuentoNomina dCuota = new DescuentoNomina();
                    dCuota.setId_empleado(af.getId_empleado());
                    dCuota.setId_prestamo(p.getId_prestamo());
                    dCuota.setPeriodo(periodo.trim());
                    dCuota.setConcepto("Cuota Préstamo #" + p.getId_prestamo() + " (" + p.getTipo_nombre() + ")");
                    dCuota.setValor(p.getCuota_mensual());
                    nominaDAO.insertar(dCuota);

                    if ("aprobado".equals(p.getEstado())) {
                        prestamoDAO.actualizarEstado(p.getId_prestamo(), "en_pago");
                    }
                    generados++;
                }
            }
        }

        if (generados == 0) {
            throw new IllegalArgumentException("No hay empleados activos afiliados para liquidar nómina.");
        }
        return generados;
    }

    public Map<String, Object> reporteNomina(String periodo) throws SQLException {
        List<DescuentoNomina> items = nominaDAO.listar(periodo);
        double total = items.stream().mapToDouble(DescuentoNomina::getValor).sum();
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("items", items);
        res.put("totalRecaudado", total);
        return res;
    }

    public List<Map<String, Object>> reportePrestamos() throws SQLException {
        return nominaDAO.reportePrestamosPorTipoYEstado();
    }

    public List<Map<String, Object>> listarLogsWhatsApp() throws SQLException {
        return nominaDAO.listarLogsWhatsApp();
    }
}
