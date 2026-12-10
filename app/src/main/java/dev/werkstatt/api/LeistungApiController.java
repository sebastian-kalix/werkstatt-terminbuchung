package dev.werkstatt.api;

import dev.werkstatt.leistung.Leistung;
import dev.werkstatt.leistung.LeistungDaten;
import dev.werkstatt.leistung.LeistungService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/services")
@Tag(name = "Leistungen", description = "Leistungskatalog der Werkstatt")
public class LeistungApiController {

    private final LeistungService service;

    public LeistungApiController(LeistungService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Alle Leistungen auflisten, sortiert nach Name")
    public List<LeistungDto> liste(
            @Parameter(description = "Nur aktive (true) bzw. inaktive (false) Leistungen")
            @RequestParam(required = false) Boolean aktiv) {
        List<Leistung> leistungen = aktiv == null ? service.alle() : service.nachStatus(aktiv);
        return leistungen.stream().map(LeistungDto::von).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Eine Leistung lesen")
    @ApiResponse(responseCode = "200", description = "Leistung gefunden")
    @ApiResponse(responseCode = "404", description = "Leistung nicht gefunden")
    public LeistungDto lesen(@PathVariable Long id) {
        return LeistungDto.von(service.finde(id));
    }

    @PostMapping
    @Operation(summary = "Leistung anlegen")
    @ApiResponse(responseCode = "201", description = "Leistung angelegt")
    @ApiResponse(responseCode = "400", description = "Validierungsfehler")
    @ApiResponse(responseCode = "409", description = "Name bereits vergeben")
    public ResponseEntity<LeistungDto> anlegen(@Valid @RequestBody LeistungDaten daten) {
        Leistung leistung = service.anlegen(daten);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(leistung.getId()).toUri();
        return ResponseEntity.created(location).body(LeistungDto.von(leistung));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Leistung ändern")
    @ApiResponse(responseCode = "200", description = "Leistung geändert")
    @ApiResponse(responseCode = "400", description = "Validierungsfehler")
    @ApiResponse(responseCode = "404", description = "Leistung nicht gefunden")
    @ApiResponse(responseCode = "409", description = "Name bereits vergeben")
    public LeistungDto aendern(@PathVariable Long id, @Valid @RequestBody LeistungDaten daten) {
        return LeistungDto.von(service.aendern(id, daten));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Leistung deaktivieren",
            description = "Die Leistung wird nicht gelöscht, sondern als inaktiv markiert.")
    @ApiResponse(responseCode = "204", description = "Leistung deaktiviert")
    @ApiResponse(responseCode = "404", description = "Leistung nicht gefunden")
    public ResponseEntity<Void> deaktivieren(@PathVariable Long id) {
        service.deaktivieren(id);
        return ResponseEntity.noContent().build();
    }
}
