package habib.diao.testm;




import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users") // "user" est un mot réservé en SQL, on utilise "users"
public class User {
    @Id @GeneratedValue
    private Long id;
    private String name;
    private boolean premium;
    private int points;

    public User() {}

    public User(String name, boolean premium) {
        this.name = name;
        this.premium = premium;
        this.points = 0;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public boolean isPremium() { return premium; }
    public int getPoints() { return points; }

    public void addPoints(int pts) {
        this.points += pts;
    }

    public boolean canJoinPremium() {
        return premium;
    }
}