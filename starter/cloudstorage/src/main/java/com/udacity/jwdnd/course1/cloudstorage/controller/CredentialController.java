package com.udacity.jwdnd.course1.cloudstorage.controller;

import com.udacity.jwdnd.course1.cloudstorage.model.User;
import com.udacity.jwdnd.course1.cloudstorage.model.Credential;
import com.udacity.jwdnd.course1.cloudstorage.service.UserService;
import com.udacity.jwdnd.course1.cloudstorage.service.CredentialService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/credentials")
public class CredentialController {
    private UserService userService;
    private CredentialService credentialService;

    public CredentialController(UserService userService, CredentialService credentialService) {
        this.userService = userService;
        this.credentialService = credentialService;
    }

    @PostMapping("/addcredential")

    public String addOrUpdateCredential(Authentication authentication, @ModelAttribute("newCredential") Credential credential, Model model)
    {
        String username = authentication.getName();
        User user = userService.getUser(username);
        
        if (credentialService.uploadCredential(credential, user.getUserId()) > 0) {
            model.addAttribute("success", true);
        } else {
            model.addAttribute("success", false);
            model.addAttribute("errorMsg", "There was an error saving the credential. Please try again.");
        }
        return "result";
    }
    @GetMapping("/delete/{credentialId}")
    public String deleteCredential(@PathVariable("credentialId") int credentialId, Model model) {
        //Source https://github.com/ploratran/SuperDuperDrive
        if (credentialService.deleteCredential(credentialId) > 0) {
            model.addAttribute("success", true);
        } else {
            model.addAttribute("success", false);
            model.addAttribute("errorMsg", "Error deleting the credential. Please try again.");
        }
        return "result";
    }
}
