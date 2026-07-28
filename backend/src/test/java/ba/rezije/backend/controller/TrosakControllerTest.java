package ba.rezije.backend.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.fasterxml.jackson.databind.ObjectMapper;

import ba.rezije.backend.model.Kategorija;
import ba.rezije.backend.model.Notifikacija;
import ba.rezije.backend.repository.KategorijaRepository;
import ba.rezije.backend.repository.NotifikacijaRepository;

@SpringBootTest
class TrosakControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private KategorijaRepository kategorijaRepository;

    @Autowired
    private NotifikacijaRepository notifikacijaRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private record TestKorisnik(Long id, String token) {
    }

    private MockMvc mockMvc() {
        return MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    private TestKorisnik registerKorisnik(MockMvc mockMvc, String email) throws Exception {
        String body = """
                {"email":"%s","lozinka":"lozinka123","ime":"Test","prezime":"Osoba","sprat":"Prizemlje"}
                """.formatted(email);

        String response = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        var json = objectMapper.readTree(response);
        return new TestKorisnik(json.get("korisnikId").asLong(), json.get("token").asText());
    }

    private Kategorija sacuvajKategoriju(String naziv) {
        Kategorija kategorija = new Kategorija();
        kategorija.setNaziv(naziv);
        kategorija.setCreatedAt(LocalDateTime.now());
        return kategorijaRepository.save(kategorija);
    }

    @Test
    void createTrosakReturnsCreatedResource() throws Exception {
        MockMvc mockMvc = mockMvc();
        TestKorisnik kreirao = registerKorisnik(mockMvc, "kreirao@rezije.ba");
        TestKorisnik duguje = registerKorisnik(mockMvc, "duguje@rezije.ba");
        Kategorija kategorija = sacuvajKategoriju("Test kategorija " + System.nanoTime());

        String body = """
                {"kategorijaId": %d, "iznos": 60.00, "mjesec": 6, "godina": 2026, "dugujeKorisnikId": %d}
                """.formatted(kategorija.getId(), duguje.id());

        mockMvc.perform(post("/api/troskovi")
                        .header("Authorization", "Bearer " + kreirao.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.kreiraoKorisnikId").value(kreirao.id()))
                .andExpect(jsonPath("$.dugujeKorisnikId").value(duguje.id()))
                .andExpect(jsonPath("$.placeno").value(false));
    }

    @Test
    void createTrosakForSelfReturnsBadRequest() throws Exception {
        MockMvc mockMvc = mockMvc();
        TestKorisnik korisnik = registerKorisnik(mockMvc, "sam.sebi@rezije.ba");
        Kategorija kategorija = sacuvajKategoriju("Test kategorija " + System.nanoTime());

        String body = """
                {"kategorijaId": %d, "iznos": 10.00, "mjesec": 6, "godina": 2026, "dugujeKorisnikId": %d}
                """.formatted(kategorija.getId(), korisnik.id());

        mockMvc.perform(post("/api/troskovi")
                        .header("Authorization", "Bearer " + korisnik.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createTrosakWithoutTokenReturnsUnauthorized() throws Exception {
        String body = """
                {"kategorijaId": 1, "iznos": 10.00, "mjesec": 6, "godina": 2026, "dugujeKorisnikId": 2}
                """;

        mockMvc().perform(post("/api/troskovi")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createTrosakStvaraNotifikaciju() throws Exception {
        MockMvc mockMvc = mockMvc();
        TestKorisnik kreirao = registerKorisnik(mockMvc, "posiljalac@rezije.ba");
        TestKorisnik duguje = registerKorisnik(mockMvc, "primalac@rezije.ba");
        Kategorija kategorija = sacuvajKategoriju("Test kategorija " + System.nanoTime());

        String body = """
                {"kategorijaId": %d, "iznos": 30.00, "mjesec": 6, "godina": 2026, "dugujeKorisnikId": %d, "poruka": "Molim uplati."}
                """.formatted(kategorija.getId(), duguje.id());

        mockMvc.perform(post("/api/troskovi")
                        .header("Authorization", "Bearer " + kreirao.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        List<Notifikacija> notifikacije = notifikacijaRepository.findByPrimalacIdOrderByCreatedAtDesc(duguje.id());
        assertThat(notifikacije).hasSize(1);
        assertThat(notifikacije.get(0).getPosiljalac().getId()).isEqualTo(kreirao.id());
        assertThat(notifikacije.get(0).getPoruka()).isEqualTo("Molim uplati.");
        assertThat(notifikacije.get(0).isProcitano()).isFalse();
    }

    @Test
    void listaVracaObjePerspektive() throws Exception {
        MockMvc mockMvc = mockMvc();
        TestKorisnik kreirao = registerKorisnik(mockMvc, "kreirao.lista@rezije.ba");
        TestKorisnik duguje = registerKorisnik(mockMvc, "duguje.lista@rezije.ba");
        Kategorija kategorija = sacuvajKategoriju("Test kategorija " + System.nanoTime());

        String body = """
                {"kategorijaId": %d, "iznos": 15.00, "mjesec": 6, "godina": 2026, "dugujeKorisnikId": %d}
                """.formatted(kategorija.getId(), duguje.id());

        mockMvc.perform(post("/api/troskovi")
                        .header("Authorization", "Bearer " + kreirao.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/troskovi")
                        .header("Authorization", "Bearer " + kreirao.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dugujuMi", org.hamcrest.Matchers.hasSize(1)))
                .andExpect(jsonPath("$.dugujem", org.hamcrest.Matchers.hasSize(0)));

        mockMvc.perform(get("/api/troskovi")
                        .header("Authorization", "Bearer " + duguje.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dugujem", org.hamcrest.Matchers.hasSize(1)))
                .andExpect(jsonPath("$.dugujuMi", org.hamcrest.Matchers.hasSize(0)));
    }

    @Test
    void listaWithoutTokenReturnsUnauthorized() throws Exception {
        mockMvc().perform(get("/api/troskovi"))
                .andExpect(status().isUnauthorized());
    }

    private Long kreirajTrosak(MockMvc mockMvc, String tokenKreirao, Long dugujeKorisnikId, Long kategorijaId) throws Exception {
        String body = """
                {"kategorijaId": %d, "iznos": 20.00, "mjesec": 6, "godina": 2026, "dugujeKorisnikId": %d}
                """.formatted(kategorijaId, dugujeKorisnikId);

        String response = mockMvc.perform(post("/api/troskovi")
                        .header("Authorization", "Bearer " + tokenKreirao)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readTree(response).get("id").asLong();
    }

    @Test
    void oznaciPlacenoOdStraneDuznikaVracaOk() throws Exception {
        MockMvc mockMvc = mockMvc();
        TestKorisnik kreirao = registerKorisnik(mockMvc, "kreirao.patch@rezije.ba");
        TestKorisnik duguje = registerKorisnik(mockMvc, "duguje.patch@rezije.ba");
        Kategorija kategorija = sacuvajKategoriju("Test kategorija " + System.nanoTime());

        Long trosakId = kreirajTrosak(mockMvc, kreirao.token(), duguje.id(), kategorija.getId());

        mockMvc.perform(patch("/api/troskovi/{id}", trosakId)
                        .header("Authorization", "Bearer " + duguje.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.placeno").value(true));
    }

    @Test
    void oznaciPlacenoOdStraneKreatoraVracaForbidden() throws Exception {
        MockMvc mockMvc = mockMvc();
        TestKorisnik kreirao = registerKorisnik(mockMvc, "kreirao.patch2@rezije.ba");
        TestKorisnik duguje = registerKorisnik(mockMvc, "duguje.patch2@rezije.ba");
        Kategorija kategorija = sacuvajKategoriju("Test kategorija " + System.nanoTime());

        Long trosakId = kreirajTrosak(mockMvc, kreirao.token(), duguje.id(), kategorija.getId());

        mockMvc.perform(patch("/api/troskovi/{id}", trosakId)
                        .header("Authorization", "Bearer " + kreirao.token()))
                .andExpect(status().isForbidden());
    }

    @Test
    void oznaciPlacenoWithoutTokenReturnsUnauthorized() throws Exception {
        mockMvc().perform(patch("/api/troskovi/{id}", 1))
                .andExpect(status().isUnauthorized());
    }
}
