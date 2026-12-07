package cl.duoc.barriodigital.requests.repository;

import cl.duoc.barriodigital.requests.entity.Tramite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TramiteRepository extends JpaRepository<Tramite, Long> {

	// Spring Data genera la consulta a partir del nombre del método; orden por fecha de ingreso
	// descendente para que el trámite más reciente aparezca primero en el listado.
	List<Tramite> findByVecinoIdOrderByFechaIngresoDesc(String vecinoId);

	List<Tramite> findAllByOrderByFechaIngresoDesc();

}
