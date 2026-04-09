package habib.diao.testm;


import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TripController.class) // Charge uniquement la couche Web
class TripControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TripService tripService; // On simule le service

    @Test
    @DisplayName("POST /api/users - Doit créer un utilisateur")
    void testCreateUser() throws Exception {
        User mockUser = new User("Alice", true);
        when(tripService.createUser("Alice", true)).thenReturn(mockUser);

        Map<String, Object> request = Map.of("name", "Alice", "premium", true);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alice"))
                .andExpect(jsonPath("$.premium").value(true));
    }

    @Test
    @DisplayName("POST /api/trips - Doit créer un trajet")
    void testCreateTrip() throws Exception {
        Trip mockTrip = new Trip("Corse", 5, true);
        when(tripService.createTrip("Corse", 5, true)).thenReturn(mockTrip);

        Map<String, Object> request = Map.of("name", "Corse", "maxParticipants", 5, "premiumOnly", true);

        mockMvc.perform(post("/api/trips")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Corse"))
                .andExpect(jsonPath("$.maxParticipants").value(5));
    }

    @Test
    @DisplayName("GET /api/trips - Doit lister les trajets")
    void testGetAllTrips() throws Exception {
        when(tripService.allTrips()).thenReturn(List.of(new Trip("Corse", 5, true)));

        mockMvc.perform(get("/api/trips"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Corse"));
    }
}