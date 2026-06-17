package pl.salon.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import pl.salon.model.Player;
import pl.salon.repo.PlayerRepository;

@Service
@RequiredArgsConstructor
public class PlayerDetailsServiceImpl implements UserDetailsService {

    private final PlayerRepository playerRepository;

    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        // Szukamy gracza w bazie danych po loginie
        Player player = playerRepository.findByLogin(login)
                .orElseThrow(() -> new UsernameNotFoundException("Nie znaleziono gracza o loginie: " + login));

        // Jeśli znajdziemy, pakujemy go w naszą klasę PlayerDetailsImpl
        return new PlayerDetailsImpl(player);
    }
}