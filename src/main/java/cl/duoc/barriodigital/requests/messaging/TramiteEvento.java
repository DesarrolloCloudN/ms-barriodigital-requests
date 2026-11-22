package cl.duoc.barriodigital.requests.messaging;

import java.time.Instant;

// Evento de negocio publicado en el tópico tramites-eventos (ingreso y avance de un trámite).
// Debe reflejarse igual en el consumidor (ms-barriodigital-kafkaconsumer): el mensaje viaja
// como JSON plano, sin type headers, para no acoplar los dos microservicios a la misma clase.
public record TramiteEvento(
		String eventId,
		String eventType,
		Instant occurredAt,
		TramiteEventoData data
) {
}
