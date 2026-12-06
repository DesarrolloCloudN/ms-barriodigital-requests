package cl.duoc.barriodigital.requests.config;

// Nombres de tópicos y tipos de evento Kafka de BarrioDigital (EP3).
// Centralizados aquí por el mismo motivo que RabbitMQNames: ningún otro archivo escribe
// estos literales a mano.
public final class KafkaNames {

	private KafkaNames() {
	}

	public static final String TOPIC_EVENTOS = "tramites-eventos";
	public static final String TOPIC_AUDITORIA = "tramites-auditoria";

	// Valores mandatorios de la guía EP3 para ambos tópicos.
	public static final int PARTITIONS = 3;
	public static final short REPLICATION_FACTOR = 3;

	// Eventos de negocio publicados en TOPIC_EVENTOS (uno por cada estado de EstadoTramite).
	public static final String EVENTO_TRAMITE_INGRESADO = "TRAMITE_INGRESADO";
	public static final String EVENTO_TRAMITE_ADMITIDO = "TRAMITE_ADMITIDO";
	public static final String EVENTO_TRAMITE_EN_GESTION = "TRAMITE_EN_GESTION";
	public static final String EVENTO_TRAMITE_EN_TERRENO = "TRAMITE_EN_TERRENO";
	public static final String EVENTO_TRAMITE_RESUELTO = "TRAMITE_RESUELTO";
	public static final String EVENTO_TRAMITE_RECHAZADO = "TRAMITE_RECHAZADO";

	// Eventos de auditoría/trazabilidad publicados en TOPIC_AUDITORIA.
	public static final String AUDITORIA_CREACION = "CREACION_TRAMITE";
	public static final String AUDITORIA_CAMBIO_ESTADO = "CAMBIO_ESTADO";

	// Si la descripción del trámite contiene esta marca, KafkaEventPublisher publica a propósito
	// un eventType inválido (no reconocido por ms-barriodigital-kafkaconsumer) en vez del real,
	// para demostrar en vivo el camino de dato realmente inválido -> EventoInvalidoException ->
	// directo a tramites-eventos.DLT sin reintentos. No altera el trámite ni su estado real en BD,
	// solo lo que se publica en Kafka. Mismo mecanismo que MARCA_ERROR_FORZADO en
	// ms-barriodigital-kafkaconsumer, pero para el camino no-reintentable en vez del transitorio.
	public static final String MARCA_EVENTO_INVALIDO_DEMO = "FORZAR_EVENTO_INVALIDO_DEMO";
	public static final String EVENTO_INVALIDO_DEMO = "TIPO_QUE_NO_EXISTE_DEMO";

}
