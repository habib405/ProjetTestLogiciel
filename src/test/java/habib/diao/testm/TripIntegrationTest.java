package habib.diao.testm;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest // Charge uniquement la couche Base de données (H2)
class TripIntegrationTest {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private TripRepository tripRepo;

    @Test
    @DisplayName("Doit persister un utilisateur, un trajet et leur relation en BDD")
    void shouldPersistUserAndTripRelation() {
        // 1. Sauvegarde du User
        User user = new User("Marwen", true);
        User savedUser = userRepo.save(user);
        assertNotNull(savedUser.getId(), "L'ID de l'utilisateur doit être généré");

        // 2. Sauvegarde du Trip
        Trip trip = new Trip("Alpes Tour", 10, true);
        Trip savedTrip = tripRepo.save(trip);
        assertNotNull(savedTrip.getId(), "L'ID du trajet doit être généré");

        // 3. Test de la relation (Join)
        savedTrip.join(savedUser);
        tripRepo.save(savedTrip);

        // 4. Vérification de la persistance de la relation
        Trip retrievedTrip = tripRepo.findById(savedTrip.getId()).orElseThrow();
        assertEquals(1, retrievedTrip.getParticipants().size());
        assertEquals("Marwen", retrievedTrip.getParticipants().get(0).getName());
        assertEquals(10, retrievedTrip.getParticipants().get(0).getPoints(), "Les points doivent être persistés");
    }
}