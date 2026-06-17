package pl.salon.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import pl.salon.model.Player;
import pl.salon.repo.PlayerRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

@Controller
@RequiredArgsConstructor
public class RegistrationController {

    private final PlayerRepository playerRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("player", new Player());
        return "registration";
    }

    @PostMapping("/register/process")
    public String processRegistration(@Valid @ModelAttribute Player player, BindingResult result, Model model) {
        if (playerRepository.findByLogin(player.getLogin()).isPresent()) {
            result.rejectValue("login", "error.player", "Login jest już zajęty");
        }

        if (result.hasErrors()) {
            return "registration";
        }

        player.setBalance(500);
        player.setPassword(passwordEncoder.encode(player.getPassword()));
        playerRepository.save(player);

        return "redirect:/login?registered";
    }
}