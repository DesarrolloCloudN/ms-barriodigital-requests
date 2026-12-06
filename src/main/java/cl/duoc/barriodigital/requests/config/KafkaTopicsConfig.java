package cl.duoc.barriodigital.requests.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

// Declara los 2 tópicos Kafka de BarrioDigital (EP3): Spring Boot los crea de forma idempotente
// al arrancar (vía KafkaAdmin autoconfigurado), igual que RabbitMQConfig hace con las colas.
@Configuration
public class KafkaTopicsConfig {

	// tramites-eventos son eventos de negocio de corta vida útil (el estado vigente del trámite
	// ya vive en Oracle vía ms-barriodigital-requests): 7 días de retención alcanzan para
	// reprocesar o auditar un incidente reciente sin acumular datos indefinidamente.
	private static final String RETENCION_EVENTOS_MS = "604800000"; // 7 días

	// tramites-auditoria es el registro histórico de trazabilidad del caso (creación y cada
	// cambio de estado): se retiene más tiempo que los eventos de negocio porque su valor es
	// justamente conservar el historial, no solo disparar una reacción inmediata.
	private static final String RETENCION_AUDITORIA_MS = "2592000000"; // 30 días

	@Bean
	public NewTopic tramitesEventosTopic() {
		return TopicBuilder.name(KafkaNames.TOPIC_EVENTOS)
				.partitions(KafkaNames.PARTITIONS)
				.replicas(KafkaNames.REPLICATION_FACTOR)
				.config("retention.ms", RETENCION_EVENTOS_MS)
				.config("cleanup.policy", "delete")
				.build();
	}

	@Bean
	public NewTopic tramitesAuditoriaTopic() {
		return TopicBuilder.name(KafkaNames.TOPIC_AUDITORIA)
				.partitions(KafkaNames.PARTITIONS)
				.replicas(KafkaNames.REPLICATION_FACTOR)
				.config("retention.ms", RETENCION_AUDITORIA_MS)
				.config("cleanup.policy", "delete")
				.build();
	}

}
