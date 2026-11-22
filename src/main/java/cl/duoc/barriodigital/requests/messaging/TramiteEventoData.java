package cl.duoc.barriodigital.requests.messaging;

// Datos de negocio del evento: qué trámite cambió, a qué estado quedó y desde cuál venía.
public record TramiteEventoData(
		Long tramiteId,
		String vecinoId,
		String vecinoNombre,
		String estado,
		String estadoAnterior
) {
}
