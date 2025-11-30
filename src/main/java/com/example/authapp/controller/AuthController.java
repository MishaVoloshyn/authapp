package com.example.authapp.controller;

import com.example.authapp.dto.AuthResponse;
import com.example.authapp.dto.RegisterRequest;
import com.example.authapp.entity.User;
import com.example.authapp.repository.UserRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:3000") // сюда будет ходить React
public class AuthController {

    private final UserRepository userRepository;

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody User request) {
        return userRepository.findByLogin(request.getLogin())
                .filter(u -> u.getPassword().equals(request.getPassword()))
                .map(u -> new AuthResponse(true, "TAK: успішний вхід"))
                .orElseGet(() -> new AuthResponse(false, "HI: неправильний логін або пароль"));
    }

    @PostMapping("/register")
    public AuthResponse register(@RequestBody RegisterRequest request) {

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            return new AuthResponse(false, "HI: паролі не співпадають");
        }

        if (userRepository.existsByLogin(request.getLogin())) {
            return new AuthResponse(false, "HI: такий користувач вже існує");
        }

        User user = new User(request.getLogin(), request.getPassword());
        userRepository.save(user);

        return new AuthResponse(true, "TAK: користувача зареєстровано");
    }
}
