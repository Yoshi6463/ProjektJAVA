package pl.salon.web;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pl.salon.model.Player;
import pl.salon.repo.PlayerRepository;

import java.security.Principal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/games")
@RequiredArgsConstructor
public class GameController {

    private final PlayerRepository playerRepository;

    // ==========================================
    // 1. PANEL GŁÓWNY I PROSTE GRY
    // ==========================================

    @GetMapping
    public String dashboard(HttpSession session, Principal principal, Model model) {
        int balance = getBalance(session, principal);
        String username = (principal != null) ? principal.getName() : "Gość";
        boolean isGuest = (principal == null);

        model.addAttribute("balance", balance);
        model.addAttribute("username", username);
        model.addAttribute("isGuest", isGuest);

        return "games-dashboard";
    }

    @GetMapping("/rps")
    public String rpsGame(HttpSession session, Principal principal, Model model) {
        int balance = getBalance(session, principal);
        String username = (principal != null) ? principal.getName() : "Gość";

        model.addAttribute("balance", balance);
        model.addAttribute("username", username);
        model.addAttribute("isGuest", (principal == null));
        return "rock-paper-scissors";
    }

    @PostMapping("/rps/play")
    public String rpsPlay(@RequestParam String choice, @RequestParam int bet,
                          HttpSession session, Principal principal, Model model) {
        int balance = getBalance(session, principal);
        String username = (principal != null) ? principal.getName() : "Gość";
        boolean isGuest = (principal == null);

        if (bet > balance || bet <= 0) {
            model.addAttribute("error", "Nie masz wystarczająco dużo monet lub podałeś błędną stawkę!");
            model.addAttribute("balance", balance);
            model.addAttribute("username", username);
            model.addAttribute("isGuest", isGuest);
            return "rock-paper-scissors";
        }

        String[] choices = {"kamien", "papier", "nozyce"};
        String computerChoice = choices[(int) (Math.random() * 3)];

        String result;
        if (choice.equals(computerChoice)) {
            result = "draw";
        } else if ((choice.equals("kamien") && computerChoice.equals("nozyce")) ||
                (choice.equals("papier") && computerChoice.equals("kamien")) ||
                (choice.equals("nozyce") && computerChoice.equals("papier"))) {
            result = "win";
            balance += bet;
        } else {
            result = "lose";
            balance -= bet;
        }

        saveBalance(session, principal, balance);

        model.addAttribute("playerChoice", choice);
        model.addAttribute("computerChoice", computerChoice);
        model.addAttribute("result", result);
        model.addAttribute("bet", bet);
        model.addAttribute("balance", balance);
        model.addAttribute("username", username);
        model.addAttribute("isGuest", isGuest);

        return "rock-paper-scissors";
    }

    @GetMapping("/coinflip")
    public String coinFlipGame(HttpSession session, Principal principal, Model model) {
        int balance = getBalance(session, principal);
        String username = (principal != null) ? principal.getName() : "Gość";

        model.addAttribute("balance", balance);
        model.addAttribute("username", username);
        model.addAttribute("isGuest", (principal == null));
        return "coin-flip";
    }

    @PostMapping("/coinflip/play")
    public String coinFlipPlay(@RequestParam String prediction, @RequestParam int bet,
                               HttpSession session, Principal principal, Model model) {
        int balance = getBalance(session, principal);
        String username = (principal != null) ? principal.getName() : "Gość";
        boolean isGuest = (principal == null);

        if (bet > balance || bet <= 0) {
            model.addAttribute("error", "Nie masz wystarczająco dużo monet lub podałeś błędną stawkę!");
            model.addAttribute("balance", balance);
            model.addAttribute("username", username);
            model.addAttribute("isGuest", isGuest);
            return "coin-flip";
        }

        String coinResult = (Math.random() < 0.5) ? "orzel" : "reszka";

        String result;
        if (prediction.equals(coinResult)) {
            result = "win";
            balance += bet;
        } else {
            result = "lose";
            balance -= bet;
        }

        saveBalance(session, principal, balance);

        model.addAttribute("prediction", prediction);
        model.addAttribute("coinResult", coinResult);
        model.addAttribute("result", result);
        model.addAttribute("bet", bet);
        model.addAttribute("balance", balance);
        model.addAttribute("username", username);
        model.addAttribute("isGuest", isGuest);

        return "coin-flip";
    }

    // ==========================================
    // 2. LOGIKA GRY BLACK JACK
    // ==========================================

    @GetMapping("/blackjack")
    public String blackjackGame(HttpSession session, Principal principal, Model model) {
        int balance = getBalance(session, principal);
        String username = (principal != null) ? principal.getName() : "Gość";

        String status = (String) session.getAttribute("bjStatus");
        if (status == null) status = "START";

        model.addAttribute("balance", balance);
        model.addAttribute("username", username);
        model.addAttribute("isGuest", (principal == null));
        model.addAttribute("status", status);

        if ("IN_PROGRESS".equals(status) || "FINISHED".equals(status)) {
            List<String> playerHand = (List<String>) session.getAttribute("bjPlayerHand");
            List<String> dealerHand = (List<String>) session.getAttribute("bjDealerHand");

            model.addAttribute("playerHand", playerHand);
            model.addAttribute("playerScore", calculateBlackjackScore(playerHand));
            model.addAttribute("bet", session.getAttribute("bjBet"));

            if ("IN_PROGRESS".equals(status)) {
                List<String> visibleDealerHand = new ArrayList<>();
                visibleDealerHand.add(dealerHand.get(0));
                visibleDealerHand.add("??");
                model.addAttribute("dealerHand", visibleDealerHand);
                model.addAttribute("dealerScore", calculateCardValue(dealerHand.get(0)));
            } else {
                model.addAttribute("dealerHand", dealerHand);
                model.addAttribute("dealerScore", calculateBlackjackScore(dealerHand));
                model.addAttribute("resultText", session.getAttribute("bjResultText"));
            }
        }
        return "blackjack";
    }

    @PostMapping("/blackjack/start")
    public String blackjackStart(@RequestParam int bet, HttpSession session, Principal principal, Model model) {
        int balance = getBalance(session, principal);
        if (bet > balance || bet <= 0) {
            model.addAttribute("error", "Nie masz wystarczająco dużo monet lub podałeś błędną stawkę!");
            return blackjackGame(session, principal, model);
        }

        List<String> playerHand = new ArrayList<>();
        List<String> dealerHand = new ArrayList<>();

        playerHand.add(drawCard());
        playerHand.add(drawCard());
        dealerHand.add(drawCard());
        dealerHand.add(drawCard());

        session.setAttribute("bjPlayerHand", playerHand);
        session.setAttribute("bjDealerHand", dealerHand);
        session.setAttribute("bjBet", bet);

        int playerScore = calculateBlackjackScore(playerHand);
        if (playerScore == 21) {
            session.setAttribute("bjStatus", "FINISHED");
            session.setAttribute("bjResultText", "🎉 NATURALNY BLACKJACK! Wygrywasz bonusowe 1.5x stawki!");
            balance += (int) (bet * 1.5);
            saveBalance(session, principal, balance);
        } else {
            session.setAttribute("bjStatus", "IN_PROGRESS");
            session.removeAttribute("bjResultText");
        }
        return "redirect:/games/blackjack";
    }

    @PostMapping("/blackjack/hit")
    public String blackjackHit(HttpSession session, Principal principal) {
        String status = (String) session.getAttribute("bjStatus");
        if (!"IN_PROGRESS".equals(status)) return "redirect:/games/blackjack";

        List<String> playerHand = (List<String>) session.getAttribute("bjPlayerHand");
        playerHand.add(drawCard());
        session.setAttribute("bjPlayerHand", playerHand);

        int playerScore = calculateBlackjackScore(playerHand);
        if (playerScore > 21) {
            session.setAttribute("bjStatus", "FINISHED");
            int bet = (Integer) session.getAttribute("bjBet");
            int balance = getBalance(session, principal) - bet;
            saveBalance(session, principal, balance);
            session.setAttribute("bjResultText", "😢 FURA (Bust)! Przekroczyłeś 21 punktów i przegrywasz zakład.");
        }
        return "redirect:/games/blackjack";
    }

    @PostMapping("/blackjack/stand")
    public String blackjackStand(HttpSession session, Principal principal) {
        String status = (String) session.getAttribute("bjStatus");
        if (!"IN_PROGRESS".equals(status)) return "redirect:/games/blackjack";

        List<String> playerHand = (List<String>) session.getAttribute("bjPlayerHand");
        List<String> dealerHand = (List<String>) session.getAttribute("bjDealerHand");
        int bet = (Integer) session.getAttribute("bjBet");
        int balance = getBalance(session, principal);

        int playerScore = calculateBlackjackScore(playerHand);
        int dealerScore = calculateBlackjackScore(dealerHand);

        while (dealerScore < 17) {
            dealerHand.add(drawCard());
            dealerScore = calculateBlackjackScore(dealerHand);
        }

        session.setAttribute("bjDealerHand", dealerHand);
        session.setAttribute("bjStatus", "FINISHED");

        String resultText;
        if (dealerScore > 21) {
            resultText = "🎉 WYGRANA! Krupier przekroczył 21 punktów (Bust)!";
            balance += bet;
        } else if (playerScore > dealerScore) {
            resultText = "🎉 WYGRANA! Masz więcej punktów niż krupier (" + playerScore + " do " + dealerScore + ")!";
            balance += bet;
        } else if (playerScore < dealerScore) {
            resultText = "😢 PRZEGRANA! Krupier uzbierał więcej punktów (" + dealerScore + " do " + playerScore + ").";
            balance -= bet;
        } else {
            resultText = "🤝 REMIS (Push)! Oboje macie tyle samo punktów. Stawka wraca na Twoje konto.";
        }

        saveBalance(session, principal, balance);
        session.setAttribute("bjResultText", resultText);
        return "redirect:/games/blackjack";
    }

    @PostMapping("/blackjack/restart")
    public String blackjackRestart(HttpSession session) {
        session.setAttribute("bjStatus", "START");
        return "redirect:/games/blackjack";
    }

    // ==========================================
    // 3. LOGIKA GRY MEMORY
    // ==========================================

    @GetMapping("/memory")
    public String memoryGame(HttpSession session, Principal principal, Model model) {
        int balance = getBalance(session, principal);
        String username = (principal != null) ? principal.getName() : "Gość";

        String[] pool = {"🍎", "🍋", "🍒", "🍇", "🥑", "🍉", "🥦", "🥕"};

        List<String> cards = new ArrayList<>();
        for (String item : pool) {
            cards.add(item);
            cards.add(item);
        }

        Collections.shuffle(cards);

        model.addAttribute("balance", balance);
        model.addAttribute("username", username);
        model.addAttribute("isGuest", (principal == null));
        model.addAttribute("cards", cards);

        return "memory";
    }

    // ==========================================
    // 4. LOGIKA GRY WISIELEC (NOWOŚĆ)
    // ==========================================

    @GetMapping("/hangman")
    public String hangmanGame(HttpSession session, Principal principal, Model model) {
        int balance = getBalance(session, principal);
        String username = (principal != null) ? principal.getName() : "Gość";

        String status = (String) session.getAttribute("hmStatus");
        if (status == null) status = "START";

        model.addAttribute("balance", balance);
        model.addAttribute("username", username);
        model.addAttribute("isGuest", (principal == null));
        model.addAttribute("status", status);

        if ("IN_PROGRESS".equals(status) || "WON".equals(status) || "LOST".equals(status)) {
            String word = (String) session.getAttribute("hmWord");
            List<Character> guessed = (List<Character>) session.getAttribute("hmGuessed");
            int mistakes = (Integer) session.getAttribute("hmMistakes");

            // Tworzenie zamaskowanego słowa (np. P R O _ E _ T)
            StringBuilder maskedWord = new StringBuilder();
            for (char c : word.toCharArray()) {
                if (guessed.contains(c)) {
                    maskedWord.append(c).append(" ");
                } else {
                    maskedWord.append("_ ");
                }
            }

            model.addAttribute("maskedWord", maskedWord.toString().trim());
            model.addAttribute("mistakes", mistakes);
            model.addAttribute("guessed", guessed);
            model.addAttribute("word", word);
        }
        return "hangman";
    }

    @PostMapping("/hangman/start")
    public String hangmanStart(HttpSession session) {
        // Pula słów bez polskich znaków dla wygody klawiatury A-Z
        String[] words = {"PROGRAMOWANIE", "KOMPUTER", "PROJEKT", "SPRINGBOOT", "SERWER", "APLIKACJA", "INTERNET", "THYMELEAF"};
        String drawnWord = words[(int) (Math.random() * words.length)];

        session.setAttribute("hmWord", drawnWord);
        session.setAttribute("hmGuessed", new ArrayList<Character>());
        session.setAttribute("hmMistakes", 0);
        session.setAttribute("hmStatus", "IN_PROGRESS");

        return "redirect:/games/hangman";
    }

    @PostMapping("/hangman/guess")
    public String hangmanGuess(@RequestParam char letter, HttpSession session) {
        String status = (String) session.getAttribute("hmStatus");
        if (!"IN_PROGRESS".equals(status)) return "redirect:/games/hangman";

        String word = (String) session.getAttribute("hmWord");
        List<Character> guessed = (List<Character>) session.getAttribute("hmGuessed");
        int mistakes = (Integer) session.getAttribute("hmMistakes");

        letter = Character.toUpperCase(letter);

        // Dodanie litery do wybranych, jeśli jeszcze jej nie było
        if (!guessed.contains(letter)) {
            guessed.add(letter);
            session.setAttribute("hmGuessed", guessed);

            // Sprawdzenie czy litera znajduje się w słowie
            if (word.indexOf(letter) < 0) {
                mistakes++;
                session.setAttribute("hmMistakes", mistakes);
            }
        }

        // Warunki zakończenia gry (Limit: 6 błędów)
        if (mistakes >= 6) {
            session.setAttribute("hmStatus", "LOST");
        } else {
            boolean won = true;
            for (char c : word.toCharArray()) {
                if (!guessed.contains(c)) {
                    won = false;
                    break;
                }
            }
            if (won) {
                session.setAttribute("hmStatus", "WON");
            }
        }

        return "redirect:/games/hangman";
    }

    // ==========================================
    // 5. PRYWATNE METODY POMOCNICZE
    // ==========================================

    private String drawCard() {
        String[] ranks = {"2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K", "A"};
        String[] suits = {"♠", "♥", "♦", "♣"};
        String rank = ranks[(int) (Math.random() * ranks.length)];
        String suit = suits[(int) (Math.random() * suits.length)];
        return rank + suit;
    }

    private int calculateCardValue(String card) {
        if (card.equals("??")) return 0;
        String rank = card.substring(0, card.length() - 1);
        if (rank.equals("J") || rank.equals("Q") || rank.equals("K")) {
            return 10;
        } else if (rank.equals("A")) {
            return 11;
        } else {
            return Integer.parseInt(rank);
        }
    }

    private int calculateBlackjackScore(List<String> hand) {
        int score = 0;
        int aces = 0;
        for (String card : hand) {
            int val = calculateCardValue(card);
            score += val;
            if (card.startsWith("A")) aces++;
        }
        while (score > 21 && aces > 0) {
            score -= 10;
            aces--;
        }
        return score;
    }

    private int getBalance(HttpSession session, Principal principal) {
        if (principal != null) {
            return playerRepository.findByLogin(principal.getName())
                    .map(Player::getBalance)
                    .orElse(500);
        } else {
            Integer sessionBalance = (Integer) session.getAttribute("guestBalance");
            if (sessionBalance == null) {
                sessionBalance = 500;
                session.setAttribute("guestBalance", sessionBalance);
            }
            return sessionBalance;
        }
    }

    private void saveBalance(HttpSession session, Principal principal, int balance) {
        if (principal != null) {
            playerRepository.findByLogin(principal.getName()).ifPresent(player -> {
                player.setBalance(balance);
                playerRepository.save(player);
            });
        } else {
            session.setAttribute("guestBalance", balance);
        }
    }
}