package pl.salon.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.salon.model.Player;

public interface PlayerRepository extends JpaRepository<Player, Long> {
}
