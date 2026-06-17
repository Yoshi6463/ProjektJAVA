package pl.salon.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import pl.salon.model.Player;
import pl.salon.repo.PlayerRepository;

@Controller
@RequiredArgsConstructor
@RequestMapping("/players")
public class PlayerController {

    private final PlayerRepository repo;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("players", repo.findAll());
        return "players-list";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("player", new Player());
        return "player-form";
    }

    @PostMapping("/add")
    public String add(@Valid @ModelAttribute Player player, BindingResult result) {
        if (result.hasErrors()) {
            return "player-form";
        }
        repo.save(player);
        return "redirect:/players";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("player", repo.findById(id).orElseThrow());
        return "player-form";
    }

    @PostMapping("/edit/{id}")
    public String edit(@PathVariable Long id,
                       @Valid @ModelAttribute Player player,
                       BindingResult result) {
        if (result.hasErrors()) {
            return "player-form";
        }
        player.setId(id);
        repo.save(player);
        return "redirect:/players";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        repo.deleteById(id);
        return "redirect:/players";
    }
}
