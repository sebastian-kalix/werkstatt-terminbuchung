package dev.werkstatt.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dev.werkstatt.TestcontainersConfiguration;
import dev.werkstatt.leistung.Leistung;
import dev.werkstatt.leistung.LeistungDaten;
import dev.werkstatt.leistung.LeistungService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class LeistungApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LeistungService service;

    private Leistung neueLeistung(String name) {
        return service.anlegen(new LeistungDaten(name, 60, new BigDecimal("99.00"), true));
    }

    @Test
    void listeEnthaeltStartdaten() throws Exception {
        mockMvc.perform(get("/api/services"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[*].name", hasItem("Ölwechsel")))
                .andExpect(jsonPath("$[*].name", hasItem("Inspektion")))
                .andExpect(jsonPath("$[*].name", hasItem("Reifenwechsel")));
    }

    @Test
    void listeFiltertNachAktiv() throws Exception {
        Leistung leistung = neueLeistung("Batterietest");
        service.deaktivieren(leistung.getId());

        mockMvc.perform(get("/api/services").param("aktiv", "true"))
                .andExpect(jsonPath("$[*].name", not(hasItem("Batterietest"))));
        mockMvc.perform(get("/api/services").param("aktiv", "false"))
                .andExpect(jsonPath("$[*].name", hasItem("Batterietest")));
    }

    @Test
    void lesenLiefertLeistung() throws Exception {
        Leistung leistung = neueLeistung("Klimaservice");

        mockMvc.perform(get("/api/services/{id}", leistung.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(leistung.getId()))
                .andExpect(jsonPath("$.name").value("Klimaservice"))
                .andExpect(jsonPath("$.dauerMinuten").value(60))
                .andExpect(jsonPath("$.preis").value(99.0))
                .andExpect(jsonPath("$.aktiv").value(true));
    }

    @Test
    void lesenUnbekannteIdLiefert404AlsProblemDetail() throws Exception {
        mockMvc.perform(get("/api/services/{id}", 999_999))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void anlegenLiefert201MitLocation() throws Exception {
        mockMvc.perform(post("/api/services")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Bremsenservice", "dauerMinuten": 90, "preis": 159.90}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/api/services/\\d+")))
                .andExpect(jsonPath("$.name").value("Bremsenservice"))
                .andExpect(jsonPath("$.aktiv").value(true));

        assertThat(service.alle()).extracting(Leistung::getName).contains("Bremsenservice");
    }

    @Test
    void anlegenMitUngueltigenDatenLiefert400MitFeldfehlern() throws Exception {
        mockMvc.perform(post("/api/services")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "", "dauerMinuten": 20, "preis": -1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Validierungsfehler"))
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.dauerMinuten", containsString("15-Minuten-Schritten")))
                .andExpect(jsonPath("$.errors.preis").exists());
    }

    @Test
    void anlegenMitUnlesbaremJsonLiefert400() throws Exception {
        mockMvc.perform(post("/api/services")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{kaputt"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void anlegenMitVorhandenemNamenLiefert409() throws Exception {
        mockMvc.perform(post("/api/services")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Ölwechsel", "dauerMinuten": 30, "preis": 10}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors.name").exists());
    }

    @Test
    void aendernAktualisiertLeistung() throws Exception {
        Leistung leistung = neueLeistung("Klimaservice");

        mockMvc.perform(put("/api/services/{id}", leistung.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Klimaservice Plus", "dauerMinuten": 75, "preis": 119.00, "aktiv": false}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Klimaservice Plus"))
                .andExpect(jsonPath("$.dauerMinuten").value(75))
                .andExpect(jsonPath("$.aktiv").value(false));
    }

    @Test
    void aendernUnbekannteIdLiefert404() throws Exception {
        mockMvc.perform(put("/api/services/{id}", 999_999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "X", "dauerMinuten": 15, "preis": 1}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteDeaktiviertStattZuLoeschen() throws Exception {
        Leistung leistung = neueLeistung("Batterietest");

        mockMvc.perform(delete("/api/services/{id}", leistung.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/services/{id}", leistung.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aktiv").value(false));
    }

    @Test
    void apiIstInOpenApiDokumentiert() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/services']").exists())
                .andExpect(jsonPath("$.paths['/api/services/{id}']").exists());
    }
}
