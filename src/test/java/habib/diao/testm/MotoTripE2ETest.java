package habib.diao.testm;




import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// On précise la classe principale car nos tests ne sont pas dans le même package
@SpringBootTest(classes = habib.diao.testm.TestApplication .class)
@AutoConfigureMockMvc
class MotoTripE2ETest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Scénario E2E : Créer User -> Créer Trip -> Join -> Start")
    void fullE2EScenario() throws Exception {

        // ==========================================
        // 1. CREATION DE L'UTILISATEUR
        // ==========================================
        Map<String, Object> userPayload = Map.of("name", "Habib", "premium", true);
        MvcResult userResult = mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userPayload)))
                .andExpect(status().isOk())
                .andReturn();

        // Extraction de l'ID généré par la BDD
        JsonNode userJson = objectMapper.readTree(userResult.getResponse().getContentAsString());
        Long userId = userJson.get("id").asLong();

        // ==========================================
        // 2. CREATION DU TRAJET
        // ==========================================
        Map<String, Object> tripPayload = Map.of("name", "Dakar-Bamako", "maxParticipants", 2, "premiumOnly", true);
        MvcResult tripResult = mockMvc.perform(post("/api/trips")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tripPayload)))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode tripJson = objectMapper.readTree(tripResult.getResponse().getContentAsString());
        Long tripId = tripJson.get("id").asLong();

        // ==========================================
        // 3. REJOINDRE LE TRAJET
        // ==========================================
        mockMvc.perform(post("/api/trips/" + tripId + "/join?userId=" + userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.participants[0].name").value("Habib"));

        // ==========================================
        // 4. DEMARRER LE TRAJET
        // ==========================================
        mockMvc.perform(post("/api/trips/" + tripId + "/start"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.started").value(true)); // Vérifie que l'état est "démarré"
    }
}