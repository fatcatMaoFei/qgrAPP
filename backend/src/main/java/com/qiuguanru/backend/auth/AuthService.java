package com.qiuguanru.backend.auth;

import com.qiuguanru.backend.account.Account;
import com.qiuguanru.backend.account.AccountRepository;
import com.qiuguanru.backend.account.Role;
import com.qiuguanru.backend.auth.dto.AuthRequest;
import com.qiuguanru.backend.auth.dto.AuthResponse;
import com.qiuguanru.backend.auth.dto.UserInfoDto;
import com.qiuguanru.backend.common.error.ApiException;
import com.qiuguanru.backend.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class AuthService {
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(AccountRepository accountRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse register(AuthRequest request) {
        if (accountRepository.existsByUsername(request.username())) {
            throw new ApiException(HttpStatus.CONFLICT, "USERNAME_EXISTS", "用户名已存在");
        }

        Account account = new Account();
        account.setUsername(request.username());
        account.setPasswordHash(passwordEncoder.encode(request.password()));
        account.setRole(Role.USER);
        account.setCreatedAt(Instant.now());
        accountRepository.save(account);

        String token = jwtService.generate(account);
        return new AuthResponse(token, new UserInfoDto(account.getId(), account.getUsername(), account.getRole()));
    }

    public AuthResponse login(AuthRequest request) {
        Account account = accountRepository.findByUsername(request.username())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "用户名或密码错误"));

        if (!passwordEncoder.matches(request.password(), account.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "用户名或密码错误");
        }

        String token = jwtService.generate(account);
        return new AuthResponse(token, new UserInfoDto(account.getId(), account.getUsername(), account.getRole()));
    }

    public AuthResponse adminLogin(AuthRequest request) {
        Account account = accountRepository.findByUsername(request.username())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "用户名或密码错误"));

        if (account.getRole() != Role.ADMIN) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "用户名或密码错误");
        }

        if (!passwordEncoder.matches(request.password(), account.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "用户名或密码错误");
        }

        String token = jwtService.generate(account);
        return new AuthResponse(token, new UserInfoDto(account.getId(), account.getUsername(), account.getRole()));
    }
}

