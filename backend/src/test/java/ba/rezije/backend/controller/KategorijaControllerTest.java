package ba.rezije.backend.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
class KategorijaControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private MockMvc mockMvc() {
        return MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    private String obtainToken(MockMvc mockMvc, String email) throws Exception {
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

        return objectMapper.readTree(response).get("token").asText();
    }

    @Test
    void listWithoutTokenReturnsUnauthorized() throws Exception {
        mockMvc().perform(get("/api/kategorije"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void listWithValidTokenReturnsOk() throws Exception {
        MockMvc mockMvc = mockMvc();
        String token = obtainToken(mockMvc, "kategorije.test@rezije.ba");

        mockMvc.perform(get("/api/kategorije")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }
}
