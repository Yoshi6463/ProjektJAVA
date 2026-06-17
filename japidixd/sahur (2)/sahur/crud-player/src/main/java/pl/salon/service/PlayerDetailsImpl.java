package pl.salon.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import pl.salon.model.Player;

import java.util.Collection;
import java.util.List;

public class PlayerDetailsImpl implements UserDetails {

    private final Player player;

    public PlayerDetailsImpl(Player player) {
        this.player = player;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Domyślnie przypisujemy każdemu graczowi rolę USER
        return List.of(new SimpleGrantedAuthority("ROLE_USER"));
    }

    @Override
    public String getPassword() {
        return player.getPassword();
    }

    @Override
    public String getUsername() {
        return player.getLogin(); // Spring w tle używa nazwy 'username', u nas to jest 'login'
    }

    // Poniższe metody muszą zwracać true, w przeciwnym razie konto będzie zablokowane
    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }
}