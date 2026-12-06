package cl.duoc.barriodigital.requests.messaging;

import cl.duoc.barriodigital.requests.config.KafkaNames;
import cl.duoc.barriodigital.requests.entity.EstadoTramite;
import cl.duoc.barriodigital.requests.entity.Tramite;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

// Único punto del microservicio que sabe de Kafka: el resto del dominio no conoce tópicos ni
// particiones, solo llama a estos métodos (ver TramiteService). Este es el único productor
// Kafka del caso BarrioDigital (EP3): publica tanto a tramites-eventos como a tramites-auditoria.
// Coexiste con NotificacionPublisher (RabbitMQ) sin reemplazarlo.
@Service
public class KafkaEventPublisher {

	private static final Logger log = LoggerFactory.getLogger(KafkaEventPublisher.class);

	private final KafkaTemplate<String, Object> kafkaTemplate;

	public KafkaEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
		this.kafkaTemplate = kafkaTemplate;
	}

	// Al ingresar un trámite: evento de negocio + evento de auditoría de su creación.
	public void publicarIngreso(Tramite tramite) {
		String tipoEvento = esDemoDeEventoInvalido(tramite)
				? KafkaNames.EVENTO_INVALIDO_DEMO
				: KafkaNames.EVENTO_TRAMITE_INGRESADO;
		publicarEvento(tipoEvento, tramite, null);
		publicarAuditoria(KafkaNames.AUDITORIA_CREACION, tramite, null);
	}

	private boolean esDemoDeEventoInvalido(Tramite tramite) {
		return tramite.getDescripcion() != null
				&& tramite.getDescripcion().contains(KafkaNames.MARCA_EVENTO_INVALIDO_DEMO);
	}

	// En cada cambio de estado: evento de negocio con el nuevo estado + evento de auditoría
	// con el before/after, para cualquier transición de la máquina de EstadoTramite.
	public void publicarCambioEstado(Tramite tramite, EstadoTramite estadoAnterior) {
		String tipoEvento = "TRAMITE_" + tramite.getEstado().name();
		publicarEvento(tipoEvento, tramite, estadoAnterior);
		publicarAuditoria(KafkaNames.AUDITORIA_CAMBIO_ESTADO, tramite, estadoAnterior);
	}

	private void publicarEvento(String tipoEvento, Tramite tramite, EstadoTramite estadoAnterior) {
		TramiteEventoData data = new TramiteEventoData(
				tramite.getId(),
				tramite.getVecinoId(),
				tramite.getVecinoNombre(),
				tramite.getEstado().name(),
				estadoAnterior == null ? null : estadoAnterior.name()
		);
		TramiteEvento evento = new TramiteEvento(UUID.randomUUID().toString(), tipoEvento, Instant.now(), data);
		enviar(KafkaNames.TOPIC_EVENTOS, String.valueOf(tramite.getId()), evento.eventId(), tipoEvento, evento);
	}

	private void publicarAuditoria(String accion, Tramite tramite, EstadoTramite estadoAnterior) {
		AuditoriaEventoData data = new AuditoriaEventoData(
				tramite.getId(),
				accion,
				estadoAnterior == null ? null : estadoAnterior.name(),
				tramite.getEstado().name(),
				tramite.getFuncionarioAsignado(),
				tramite.getObservaciones()
		);
		AuditoriaEvento evento = new AuditoriaEvento(UUID.randomUUID().toString(), accion, Instant.now(), data);
		enviar(KafkaNames.TOPIC_AUDITORIA, String.valueOf(tramite.getId()), evento.eventId(), accion, evento);
	}

	// Log antes de enviar (igual que NotificacionPublisher) y confirmación asíncrona con
	// partición/offset reales una vez que el broker hace ACK: así la trazabilidad del
	// productor queda completa incluso si nadie mira el callback (va igual al log).
	private void enviar(String topic, String key, String eventId, String eventType, Object evento) {
		log.info("Publicando evento Kafka / Topic: {} / Key: {} / eventType: {} / eventId: {}",
				topic, key, eventType, eventId);
		kafkaTemplate.send(topic, key, evento).whenComplete((resultado, error) -> {
			if (error != null) {
				// No se interrumpe el flujo de negocio por un problema de mensajería: solo se registra.
				log.error("No se pudo publicar eventId {} en {}: {}", eventId, topic, error.getMessage());
			} else {
				log.info("Evento confirmado / Topic: {} / Partition: {} / Offset: {} / eventId: {}",
						resultado.getRecordMetadata().topic(),
						resultado.getRecordMetadata().partition(),
						resultado.getRecordMetadata().offset(),
						eventId);
			}
		});
	}

}
