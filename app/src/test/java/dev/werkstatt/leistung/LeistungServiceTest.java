package dev.werkstatt.leistung;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.werkstatt.TestcontainersConfiguration;
import jakarta.validation.ConstraintViolationException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class LeistungServiceTest {

    @Autowired
    private LeistungService service;

    @Autowired
    private LeistungRepository repository;

    @Test
    void startdatenSindVorhanden() {
        assertThat(service.alle())
                .extracting(Leistung::getName, Leistung::getDauerMinuten)
                .contains(
                        org.assertj.core.groups.Tuple.tuple("Inspektion", 120),
                        org.assertj.core.groups.Tuple.tuple("Ölwechsel", 30),
                        org.assertj.core.groups.Tuple.tuple("Reifenwechsel", 45));
    }

    @Test
    void alleSindNachDeutscherSortierungGeordnet() {
        assertThat(service.alle()).extracting(Leistung::getName)
                .containsExactly("Inspektion", "Ölwechsel", "Reifenwechsel");
    }

    @Test
    void anlegenSpeichertLeistungMitGetrimmtemNamen() {
        Leistung leistung = service.anlegen(
                new LeistungDaten("  Bremsenservice  ", 90, new BigDecimal("159.90"), null));

        Leistung geladen = repository.findById(leistung.getId()).orElseThrow();
        assertThat(geladen.getName()).isEqualTo("Bremsenservice");
        assertThat(geladen.getDauerMinuten()).isEqualTo(90);
        assertThat(geladen.getPreis()).isEqualByComparingTo("159.90");
        assertThat(geladen.isAktiv()).isTrue();
    }

    @Test
    void anlegenMitVorhandenemNamenWirdAbgelehntUnabhaengigVonGrossKleinschreibung() {
        assertThatThrownBy(() -> service.anlegen(
                new LeistungDaten("ölwechsel", 30, BigDecimal.TEN, true)))
                .isInstanceOf(NameBereitsVergebenException.class);
    }

    @Test
    void anlegenMitUngueltigenDatenWirdAbgelehnt() {
        assertThatThrownBy(() -> service.anlegen(
                new LeistungDaten("Klimaservice", 20, BigDecimal.TEN, true)))
                .isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void aendernAktualisiertFelder() {
        Leistung leistung = service.anlegen(
                new LeistungDaten("Achsvermessung", 60, new BigDecimal("79.00"), true));

        service.aendern(leistung.getId(),
                new LeistungDaten("Achsvermessung 3D", 75, new BigDecimal("99.00"), false));

        Leistung geladen = service.finde(leistung.getId());
        assertThat(geladen.getName()).isEqualTo("Achsvermessung 3D");
        assertThat(geladen.getDauerMinuten()).isEqualTo(75);
        assertThat(geladen.getPreis()).isEqualByComparingTo("99.00");
        assertThat(geladen.isAktiv()).isFalse();
    }

    @Test
    void aendernMitEigenemNamenIstErlaubt() {
        Leistung leistung = service.anlegen(
                new LeistungDaten("Lichttest", 15, BigDecimal.ZERO, true));

        service.aendern(leistung.getId(),
                new LeistungDaten("LICHTTEST", 15, BigDecimal.ONE, true));

        assertThat(service.finde(leistung.getId()).getName()).isEqualTo("LICHTTEST");
    }

    @Test
    void aendernAufNamenEinerAnderenLeistungWirdAbgelehnt() {
        Leistung leistung = service.anlegen(
                new LeistungDaten("Lichttest", 15, BigDecimal.ZERO, true));

        assertThatThrownBy(() -> service.aendern(leistung.getId(),
                new LeistungDaten("Inspektion", 15, BigDecimal.ZERO, true)))
                .isInstanceOf(NameBereitsVergebenException.class);
    }

    @Test
    void deaktivierenSetztAktivAufFalse() {
        Leistung leistung = service.anlegen(
                new LeistungDaten("Batterietest", 15, new BigDecimal("19.00"), true));

        service.deaktivieren(leistung.getId());

        assertThat(service.finde(leistung.getId()).isAktiv()).isFalse();
        assertThat(service.nachStatus(true)).extracting(Leistung::getName)
                .doesNotContain("Batterietest");
        assertThat(service.nachStatus(false)).extracting(Leistung::getName)
                .contains("Batterietest");
    }

    @Test
    void unbekannteIdWirftNichtGefunden() {
        assertThatThrownBy(() -> service.finde(999_999L))
                .isInstanceOf(LeistungNichtGefundenException.class);
    }
}
