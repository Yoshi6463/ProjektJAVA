package pl.salon.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Player {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Login nie może być pusty")
    @Size(min = 3, max = 20, message = "Login musi mieć 3-20 znaków")
    private String login;

    @NotBlank(message = "Hasło nie może być puste")
    @Size(min = 6, message = "Hasło musi mieć min. 6 znaków")
    private String password;

    @Email(message = "Niepoprawny email")
    private String email;

    @Min(value = 13, message = "Musisz mieć co najmniej 13 lat")
    private int age;

    private int balance = 500;
}
