package dev.werkstatt.leistung;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeistungRepository extends JpaRepository<Leistung, Long> {

    List<Leistung> findAllByOrderByNameAsc();

    List<Leistung> findByAktivOrderByNameAsc(boolean aktiv);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
