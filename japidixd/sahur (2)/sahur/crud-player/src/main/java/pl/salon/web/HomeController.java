package pl.salon.web;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class HomeController {

    // 1. Strona główna
    @GetMapping("/")
    public String startPage() {
        return "index";
    }

    // 2. Strona logowania
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    // 3. Widok panelu gościa (z saldem 500 na start)
    @GetMapping("/guest")
    public String guestPage(HttpSession session) {
        // Gość klika przycisk, dostaje pustą sesję i leci do wspólnego panelu
        return "redirect:/games";
    }

    // 4. Przykładowa akcja w grze (tylko dla gościa) - brak zapisu do bazy!
    @PostMapping("/guest/play")
    public String playAsGuest(HttpSession session) {
        Integer balance = (Integer) session.getAttribute("guestBalance");

        if (balance != null) {
            // Symulacja prostej gry: losujemy wynik
            // 50% szans na wygraną (+50), 50% szans na przegraną (-20)
            if (Math.random() > 0.5) {
                balance += 50;
            } else {
                balance -= 20;
            }
            // Aktualizujemy wynik w sesji (zniknie po zamknięciu przeglądarki)
            session.setAttribute("guestBalance", balance);
        }

        // Przeładowujemy stronę gościa, żeby wyświetlić nowy wynik
        return "redirect:/guest";
    }
}