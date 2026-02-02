package com.qiuguanru.backend.admin;

import com.qiuguanru.backend.account.AccountRepository;
import com.qiuguanru.backend.admin.dto.AdminUserDto;
import com.qiuguanru.backend.admin.dto.PageResponse;
import com.qiuguanru.backend.common.error.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUsersController {
    private final AdminQueryService adminQueryService;
    private final AccountRepository accountRepository;

    public AdminUsersController(AdminQueryService adminQueryService, AccountRepository accountRepository) {
        this.adminQueryService = adminQueryService;
        this.accountRepository = accountRepository;
    }

    @GetMapping
    public PageResponse<AdminUserDto> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return adminQueryService.users(page, size);
    }

    @DeleteMapping("/{userId}")
    public void delete(@PathVariable Long userId) {
        if (!accountRepository.existsById(userId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "用户不存在");
        }
        accountRepository.deleteById(userId);
    }
}

