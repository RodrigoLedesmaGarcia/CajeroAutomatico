package www.spring.com.cajeroautomatico.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import www.spring.com.cajeroautomatico.models.Cajero;

@Repository
public interface CajeroRepository extends JpaRepository<Cajero, Long> {
}
