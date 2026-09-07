package com.ecothread.service;

import com.ecothread.model.Supplier;
import com.ecothread.model.User;
import com.ecothread.repository.SupplierRepository;
import com.ecothread.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.DependsOn;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.List;

@Service
@DependsOn("dataLoader")
public class UserService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private SupplierRepository supplierRepository;

    @PostConstruct
    public void createDefaultUsers() {
        // Always delete and recreate users fresh
        userRepository.deleteAll();

        // Create manager account
        User manager = new User();
        manager.setUsername("manager");
        manager.setPassword(passwordEncoder.encode("manager123"));
        manager.setRole("MANAGER");
        manager.setSupplierId(null);
        userRepository.save(manager);

        // Create supplier accounts for first 10 suppliers
        List<Supplier> suppliers = supplierRepository.findAll()
                .stream()
                .filter(s -> s.getSupplierId() != null && !s.getSupplierId().isEmpty())
                .distinct()
                .limit(10)
                .toList();

        System.out.println("Found " + suppliers.size() + " suppliers to create users for");

        int i = 1;
        for (Supplier s : suppliers) {
            User u = new User();
            u.setUsername("supplier" + i);
            u.setPassword(passwordEncoder.encode("supplier" + i));
            u.setRole("SUPPLIER");
            u.setSupplierId(s.getSupplierId());
            userRepository.save(u);
            System.out.println("Created: supplier" + i + " → " + s.getSupplierId());
            i++;
        }

        System.out.println("Users created: " + userRepository.count());
        System.out.println("Login: manager / manager123");
        System.out.println("Login: supplier1 / supplier1");
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .roles(user.getRole())
                .build();
    }
}