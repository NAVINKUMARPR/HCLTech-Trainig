package com.hcl.assessment9.monitoring.controller;

import com.hcl.assessment9.monitoring.dto.RegisterAccountRequest;
import com.hcl.assessment9.monitoring.dto.TokenRequest;
import com.hcl.assessment9.monitoring.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping("/accounts/register")
    public ResponseEntity<Map<String, Object>> register(@Valid @RequestBody RegisterAccountRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.registerAccount(request));
    }

    @PostMapping("/auth/token")
    public ResponseEntity<Map<String, Object>> issueToken(@Valid @RequestBody TokenRequest request) {
        return ResponseEntity.ok(accountService.issueTestToken(request));
    }
}
