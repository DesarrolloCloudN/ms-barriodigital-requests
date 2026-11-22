package cl.duoc.barriodigital.requests.messaging;

// Datos de trazabilidad: qué acción se hizo sobre el trámite y qué cambió.
public record AuditoriaEventoData(
		Long tramiteId,
		String accion,
		String estadoAnterior,
		String estadoNuevo,
		String funcionarioAsignado,
		String observaciones
) {
}
