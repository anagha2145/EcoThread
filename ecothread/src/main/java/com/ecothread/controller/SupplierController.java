package com.ecothread.controller;

import com.ecothread.model.Supplier;
import com.ecothread.model.User;
import com.ecothread.repository.SupplierRepository;
import com.ecothread.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Optional;

@Controller
@RequestMapping("/supplier")
public class SupplierController {

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication auth) {

        String username = auth.getName();

        Optional<User> userOpt =
                userRepository.findByUsername(username);

        if (userOpt.isPresent()) {

            String supplierId =
                    userOpt.get().getSupplierId();

            Optional<Supplier> supplier =
                    supplierRepository.findAll()
                            .stream()
                            .filter(s -> supplierId.equals(s.getSupplierId()))
                            .findFirst();

            supplier.ifPresent(s ->
                    model.addAttribute("supplier", s));

            model.addAttribute("supplierId", supplierId);
        }

        model.addAttribute("username", username);

        return "supplier-dashboard";
    }
}