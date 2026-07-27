package ba.rezije.backend.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;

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
import ba.rezije.backend.repository.KategorijaRepository;

@SpringBootTest
class TrosakControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private KategorijaRepository kategorijaRepository;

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
}
