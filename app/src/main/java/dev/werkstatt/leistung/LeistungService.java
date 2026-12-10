package dev.werkstatt.leistung;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
@Transactional(readOnly = true)
public class LeistungService {

    private final LeistungRepository repository;

    public LeistungService(LeistungRepository repository) {
        this.repository = repository;
    }

    public List<Leistung> alle() {
        return repository.findAllByOrderByNameAsc();
    }

    public List<Leistung> nachStatus(boolean aktiv) {
        return repository.findByAktivOrderByNameAsc(aktiv);
    }

    public Leistung finde(Long id) {
        return repository.findById(id).orElseThrow(() -> new LeistungNichtGefundenException(id));
    }

    @Transactional
    public Leistung anlegen(@Valid LeistungDaten daten) {
        String name = daten.getName().strip();
        if (repository.existsByNameIgnoreCase(name)) {
            throw new NameBereitsVergebenException(name);
        }
        Leistung leistung = new Leistung(name, daten.getDauerMinuten(), daten.getPreis());
        leistung.setAktiv(daten.getAktiv() == null || daten.getAktiv());
        return repository.save(leistung);
    }

    @Transactional
    public Leistung aendern(Long id, @Valid LeistungDaten daten) {
        Leistung leistung = finde(id);
        String name = daten.getName().strip();
        if (repository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new NameBereitsVergebenException(name);
        }
        leistung.setName(name);
        leistung.setDauerMinuten(daten.getDauerMinuten());
        leistung.setPreis(daten.getPreis());
        if (daten.getAktiv() != null) {
            leistung.setAktiv(daten.getAktiv());
        }
        return leistung;
    }

    @Transactional
    public Leistung deaktivieren(Long id) {
        Leistung leistung = finde(id);
        leistung.setAktiv(false);
        return leistung;
    }
}
