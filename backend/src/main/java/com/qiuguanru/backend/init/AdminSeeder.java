package com.qiuguanru.backend.init;

import com.qiuguanru.backend.account.Account;
import com.qiuguanru.backend.account.AccountRepository;
import com.qiuguanru.backend.account.Role;
import com.qiuguanru.backend.config.AppProperties;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class AdminSeeder implements CommandLineRunner {
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties appProperties;

    public AdminSeeder(AccountRepository accountRepository, PasswordEncoder passwordEncoder, AppProperties appProperties) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.appProperties = appProperties;
    }

    @Override
    public void run(String... args) {
        String username = appProperties.getAdmin().getUsername();
        String password = appProperties.getAdmin().getPassword();

        accountRepository.findByUsername(username).ifPresentOrElse(
                existing -> {
                    if (existing.getRole() != Role.ADMIN) {
                        existing.setRole(Role.ADMIN);
                        existing.setPasswordHash(passwordEncoder.encode(password));
                        accountRepository.save(existing);
                    }
                },
                () -> {
                    Account admin = new Account();
                    admin.setUsername(username);
                    admin.setPasswordHash(passwordEncoder.encode(password));
                    admin.setRole(Role.ADMIN);
                    admin.setCreatedAt(Instant.now());
                    accountRepository.save(admin);
                }
        );
    }
}

