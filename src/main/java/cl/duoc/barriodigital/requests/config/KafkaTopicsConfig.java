package cl.duoc.barriodigital.requests.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

// Declara los 2 tópicos Kafka de BarrioDigital (EP3): Spring Boot los crea de forma idempotente
// al arrancar (vía KafkaAdmin autoconfigurado), igual que RabbitMQConfig hace con las colas.
@Configuration
public class KafkaTopicsConfig {

	@Bean
	public NewTopic tramitesEventosTopic() {
		return TopicBuilder.name(KafkaNames.TOPIC_EVENTOS)
				.partitions(KafkaNames.PARTITIONS)
				.replicas(KafkaNames.REPLICATION_FACTOR)
				.build();
	}

	@Bean
	public NewTopic tramitesAuditoriaTopic() {
		return TopicBuilder.name(KafkaNames.TOPIC_AUDITORIA)
				.partitions(KafkaNames.PARTITIONS)
				.replicas(KafkaNames.REPLICATION_FACTOR)
				.build();
	}

}
