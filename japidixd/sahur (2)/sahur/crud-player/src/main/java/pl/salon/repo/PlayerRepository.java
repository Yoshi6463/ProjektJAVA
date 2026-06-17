package pl.salon.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.salon.model.Player;
import java.util.Optional;

public interface PlayerRepository extends JpaRepository<Player, Long> {

    // Spring Data JPA automatycznie napisze za nas zapytanie SQL do tej metody!
    Optional<Player> findByLogin(String login);
}