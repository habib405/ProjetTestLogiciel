package habib.diao.testm;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class TripServiceTestParam {

    @Mock
    private TripRepository tripRepo;

    @Mock
    private UserRepository userRepo;

    @InjectMocks
    private TripService tripService;

    // ==========================================
    // TECHNIQUE 1 : @ValueSource (Une seule variable)
    // ==========================================
    @org.junit.jupiter.params.ParameterizedTest(name = "La capacité {0} doit être rejetée")
    @ValueSource(ints = {0, -1, -10, -999}) // JUnit va lancer ce test 4 fois !
    @DisplayName("Doit refuser la création avec une capacité invalide")
    void shouldRejectCreateTripWithInvalidCapacities(int invalidCapacity) {

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> tripService.createTrip("Bad Trip", invalidCapacity, false));

        assertEquals("Invalid capacity", exception.getMessage());
    }

    // ==========================================
    // TECHNIQUE 2 : @CsvSource (Plusieurs variables)
    // ==========================================
    @org.junit.jupiter.params.ParameterizedTest(name = "Un utilisateur Premium={0} a un droit d'accès={1}")
    @CsvSource({
            "true, true",   // isPremium = true  -> expected = true
            "false, false"  // isPremium = false -> expected = false
    })
    @DisplayName("Vérifie les règles d'accès selon le statut Premium")
    void shouldCheckPremiumAccess(boolean isPremium, boolean expectedResult) {

        User user = new User("TestUser", isPremium);
        assertEquals(expectedResult, user.canJoinPremium());
    }

    // ==========================================
    // TECHNIQUE 3 : @MethodSource (Variables complexes/Objets)
    // ==========================================
    // 1. On crée une méthode statique qui fournit les données (un "Stream" d'Arguments)
    static Stream<Arguments> provideUsersForPointsTest() {
        return Stream.of(
                Arguments.of(new User("Alice", false), 10, 10), // User, points à ajouter, total attendu
                Arguments.of(new User("Bob", true), 50, 50),
                Arguments.of(new User("Charlie", false), 0, 0)
        );
    }

    // 2. On lie notre test à cette méthode
    @org.junit.jupiter.params.ParameterizedTest(name = "Ajout de {1} points à {0} -> Total: {2}")
    @MethodSource("provideUsersForPointsTest")
    @DisplayName("Vérifie le calcul des points avec des objets complets")
    void shouldAddPointsCorrectly(User user, int pointsToAdd, int expectedTotal) {

        user.addPoints(pointsToAdd);
        assertEquals(expectedTotal, user.getPoints());
    }
}