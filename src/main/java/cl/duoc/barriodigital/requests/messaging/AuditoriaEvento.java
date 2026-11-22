package cl.duoc.barriodigital.requests.messaging;

import java.time.Instant;

// Evento de auditoría/trazabilidad publicado en el tópico tramites-auditoria: quién hizo
// qué cambio sobre qué trámite y cuándo.
public record AuditoriaEvento(
		String eventId,
		String eventType,
		Instant occurredAt,
		AuditoriaEventoData data
) {
}
