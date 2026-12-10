import { jsPDF } from 'jspdf'

export function exportarPrestamoPDF(prestamo) {
  const firmaEmpleado = prestamo.firmas.find(f => f.firmante === 'empleado')
  const firmaGerente = prestamo.firmas.find(f => f.firmante === 'gerente')

  if (firmaEmpleado?.estado !== 'firmado' || firmaGerente?.estado !== 'firmado') {
    throw new Error('RF-24: El documento solo puede exportarse cuando cuenta con las dos firmas (Empleado y Gerente).')
  }

  const doc = new jsPDF()
  const fmt = val => `$${Number(val).toLocaleString('es-CO')}`

  // Encabezado
  doc.setFillColor(15, 76, 129)
  doc.rect(0, 0, 210, 28, 'F')
  doc.setTextColor(255, 255, 255)
  doc.setFontSize(15)
  doc.text('FONDO DE EMPLEADOS FEM', 14, 13)
  doc.setFontSize(10)
  doc.text(`PAGARÉ Y CONTRATO DE CRÉDITO N° ${String(prestamo.id_prestamo).padStart(5, '0')}`, 14, 21)

  doc.setTextColor(30, 41, 59)
  doc.setFontSize(11)
  let y = 38

  doc.setFont(undefined, 'bold')
  doc.text('1. DATOS DEL DEUDOR Y CONDICIONES DEL CRÉDITO', 14, y)
  doc.setFont(undefined, 'normal')
  y += 8
  doc.setFontSize(10)
  doc.text(`Solicitante: ${prestamo.empleado.nombres} ${prestamo.empleado.apellidos}`, 14, y)
  doc.text(`Documento: ${prestamo.empleado.documento}`, 120, y)
  y += 6
  doc.text(`Cargo: ${prestamo.empleado.cargo_nombre}`, 14, y)
  doc.text(`Celular WhatsApp: ${prestamo.empleado.celular}`, 120, y)
  y += 6
  doc.text(`Línea de crédito: ${prestamo.tipo_nombre}`, 14, y)
  doc.text(`Fecha solicitud: ${prestamo.fecha_solicitud}`, 120, y)
  y += 6
  doc.text(`Monto aprobado: ${fmt(prestamo.monto)}`, 14, y)
  doc.text(`Plazo: ${prestamo.plazo_meses} meses`, 120, y)
  y += 6
  doc.text(`Tasa mensual: ${prestamo.tasa}%`, 14, y)
  doc.text(`Cuota fija mensual: ${fmt(prestamo.cuota_mensual)}`, 120, y)
  y += 6
  doc.text(`Descuento por nómina (Libranza): ${prestamo.descuenta_nomina ? 'SÍ' : 'NO'}`, 14, y)
  doc.text(`Estado actual: ${prestamo.estado.toUpperCase()}`, 120, y)

  // Bloque de firmas digitales OTP (RF-24)
  y += 14
  doc.setFontSize(11)
  doc.setFont(undefined, 'bold')
  doc.text('2. BLOQUE DE FIRMAS DIGITALES VÍA WHATSAPP (OTP)', 14, y)
  doc.setFont(undefined, 'normal')
  y += 6

  // Caja firma empleado
  doc.setDrawColor(15, 76, 129)
  doc.rect(14, y, 88, 34)
  doc.setFontSize(9)
  doc.setFont(undefined, 'bold')
  doc.text('FIRMA DEL EMPLEADO SOLICITANTE', 17, y + 6)
  doc.setFont(undefined, 'normal')
  doc.text(`Nombre: ${firmaEmpleado.firmante_nombre}`, 17, y + 13)
  doc.text(`Fecha/Hora: ${new Date(firmaEmpleado.firmado_el).toLocaleString('es-CO')}`, 17, y + 20)
  doc.text(`Código OTP verificado: ${firmaEmpleado.codigo_otp}`, 17, y + 27)

  // Caja firma gerente
  doc.rect(108, y, 88, 34)
  doc.setFont(undefined, 'bold')
  doc.text('FIRMA DE APROBACIÓN GERENCIA', 111, y + 6)
  doc.setFont(undefined, 'normal')
  doc.text(`Nombre: ${firmaGerente.firmante_nombre}`, 111, y + 13)
  doc.text(`Fecha/Hora: ${new Date(firmaGerente.firmado_el).toLocaleString('es-CO')}`, 111, y + 20)
  doc.text(`Código OTP verificado: ${firmaGerente.codigo_otp}`, 111, y + 27)

  // Plan de pagos (Tabla de amortización)
  y += 46
  doc.setFontSize(11)
  doc.setFont(undefined, 'bold')
  doc.text('3. PLAN DE PAGOS (TABLA DE AMORTIZACIÓN)', 14, y)
  y += 7
  doc.setFontSize(8.5)
  doc.setFillColor(241, 245, 249)
  doc.rect(14, y - 4, 182, 7, 'F')
  doc.text('Cuota #', 16, y)
  doc.text('Valor Cuota', 48, y)
  doc.text('Interés', 90, y)
  doc.text('Abono Capital', 130, y)
  doc.text('Saldo Restante', 168, y)
  doc.setFont(undefined, 'normal')
  y += 6

  prestamo.plan.forEach(row => {
    if (y > 278) {
      doc.addPage()
      y = 20
    }
    doc.text(String(row.numero), 18, y)
    doc.text(fmt(row.valor), 48, y)
    doc.text(fmt(row.interes), 90, y)
    doc.text(fmt(row.abono), 130, y)
    doc.text(fmt(row.saldo), 168, y)
    y += 5.5
  })

  doc.save(`Pagare_FEM_Prestamo_${prestamo.id_prestamo}.pdf`)
}
