package com.chandrashekhar.clothingstore.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.chandrashekhar.clothingstore.model.User;
import com.chandrashekhar.clothingstore.repository.UserRepository;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final UserRepository userRepository;

    public ProfileController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public String profile(Authentication auth, Model model) {
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }

        User user = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new IllegalStateException(
                        "No user found for the signed-in email"));

        model.addAttribute("user", user);
        return "profile";
    }

    @PostMapping("/update")
    public String updateProfile(
            @ModelAttribute User formUser,
            Authentication auth,
            RedirectAttributes redirectAttributes) {

        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }

        User user = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new IllegalStateException(
                        "No user found for the signed-in email"));

        user.setMobileNumber(formUser.getMobileNumber());
        user.setAddressLine1(formUser.getAddressLine1());
        user.setAddressLine2(formUser.getAddressLine2());
        user.setCity(formUser.getCity());
        user.setState(formUser.getState());
        user.setPincode(formUser.getPincode());

        userRepository.save(user);

        redirectAttributes.addAttribute("updated", "true");
        return "redirect:/profile";
    }
}