package dev.werkstatt.leistung;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.werkstatt.TestcontainersConfiguration;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class LeistungRepositoryTest {

    @Autowired
    private LeistungRepository repository;

    @Test
    void sortiertNachName() {
        assertThat(repository.findAllByOrderByNameAsc())
                .extracting(Leistung::getName)
                .isSortedAccordingTo(String.CASE_INSENSITIVE_ORDER);
    }

    @Test
    void existsByNameIgnoreCaseFindetVorhandeneLeistung() {
        assertThat(repository.existsByNameIgnoreCase("INSPEKTION")).isTrue();
        assertThat(repository.existsByNameIgnoreCase("Unbekannt")).isFalse();
    }

    @Test
    void datenbankVerhindertDoppeltenNamen() {
        assertThatThrownBy(() -> repository.saveAndFlush(
                new Leistung("reifenwechsel", 45, BigDecimal.TEN)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void datenbankVerhindertNegativenPreis() {
        assertThatThrownBy(() -> repository.saveAndFlush(
                new Leistung("Testleistung", 15, new BigDecimal("-1.00"))))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
