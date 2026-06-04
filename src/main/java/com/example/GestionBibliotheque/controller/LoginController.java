package com.example.GestionBibliotheque.controller;

import com.example.GestionBibliotheque.model.Utilisateur;
import com.example.GestionBibliotheque.repository.UtilisateurRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class LoginController {

    @Autowired
    private UtilisateurRepository utilisateurRepository;
    
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @GetMapping("/login")
    public String showLogin() {
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          HttpSession session,
                          RedirectAttributes ra) {
        Optional<Utilisateur> utilisateurOpt = utilisateurRepository.findByUsername(username);
        if (utilisateurOpt.isPresent() && passwordEncoder.matches(password, utilisateurOpt.get().getPassword())) {
            session.setAttribute("user", utilisateurOpt.get());
            return "redirect:/";
        }
        ra.addAttribute("error", "Identifiants incorrects");
        return "redirect:/login";
    }

    @GetMapping("/register")
    public String showRegister() {
        return "register";
    }

    @PostMapping("/register")
    public String doRegister(@RequestParam String username,
                             @RequestParam String password,
                             @RequestParam String confirmPassword,
                             RedirectAttributes ra) {
        if (!password.equals(confirmPassword)) {
            ra.addAttribute("error", "Les mots de passe ne correspondent pas");
            return "redirect:/register";
        }
        if (utilisateurRepository.findByUsername(username).isPresent()) {
            ra.addAttribute("error", "Nom d'utilisateur déjà utilisé");
            return "redirect:/register";
        }
        Utilisateur newUser = new Utilisateur();
        newUser.setUsername(username);
        newUser.setPassword(passwordEncoder.encode(password));
        newUser.setRole("USER");
        utilisateurRepository.save(newUser);
        ra.addAttribute("success", "Compte créé, veuillez vous connecter");
        return "redirect:/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}