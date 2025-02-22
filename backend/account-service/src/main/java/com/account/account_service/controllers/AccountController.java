package com.account.account_service.controllers;

import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.account.account_service.dtos.AccountDTO;
import com.account.account_service.exceptions.EntityNotFoundException;
import com.account.account_service.responses.ApiResponse;
import com.account.account_service.services.AccountService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/account")
public class AccountController {

    @Autowired
    private AccountService accountService;

    private final static Logger LOGGER = LoggerFactory.getLogger(AccountController.class);

    @PostMapping("add")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<ApiResponse<Object>> postAccount(@RequestBody AccountDTO accountDTO) {
        LOGGER.info("POST /add {}", accountDTO.username());
        AccountDTO account = accountService.save(accountDTO);
        return account != null ? ResponseEntity.ok(ApiResponse.success("Account created.", accountDTO))
                : ResponseEntity.ok(ApiResponse.error(503, "Account not created."));
    }

    @GetMapping("list")
    public ResponseEntity<ApiResponse<Object>> getAccounts() {
        LOGGER.info("GET /Accounts");
        List<AccountDTO> accounts = accountService.findAll();
        return accounts.isEmpty() ? ResponseEntity.ok(ApiResponse.empty("No accounts found."))
                : ResponseEntity.ok(ApiResponse.success("Accounts found.", accounts));
    }

    @GetMapping(params = "id")
    public ResponseEntity<ApiResponse<Object>> getAccountById(@RequestParam("id") String id) {
        LOGGER.info("GET /?id={}", id);
        AccountDTO account = accountService.findOneById(id);
        return account == null ? ResponseEntity.ok(ApiResponse.empty("No accounts found."))
                : ResponseEntity.ok(ApiResponse.success("Accounts found.", account));
    }

    @GetMapping(params = "username")
    public ResponseEntity<ApiResponse<Object>> getAccountByUserName(@RequestParam("username") String username) {
        LOGGER.info("GET /?username={}", username);
        AccountDTO account = accountService.findOneByUserName(username);
        return account == null ? ResponseEntity.ok(ApiResponse.empty("No accounts found."))
                : ResponseEntity.ok(ApiResponse.success("Accounts found.", account));
    }

    @GetMapping(params = "email")
    public ResponseEntity<ApiResponse<Object>> getAccountByEmail(@RequestParam("email") String email) {
        LOGGER.info("GET /?email={}", email);
        AccountDTO account = accountService.findOneByEmail(email);
        return account == null ? ResponseEntity.ok(ApiResponse.empty("No accounts found."))
                : ResponseEntity.ok(ApiResponse.success("Accounts found.", account));
    }

    @GetMapping(params = "keyword")
    public ResponseEntity<ApiResponse<Object>> getAccountsByKeyword(@RequestParam("keyword") String keyword) {
        LOGGER.info("GET /?keyword={}", keyword);
        List<AccountDTO> accounts = accountService.findManyByAliasContain(keyword);
        return accounts.isEmpty() ? ResponseEntity.ok(ApiResponse.empty("No accounts found."))
                : ResponseEntity.ok(ApiResponse.success("Accounts found.", accounts));
    }

    @DeleteMapping("delete/all")
    public long deleteAccounts() {
        LOGGER.info("DELETE /delete/all");
        return accountService.deleteAll();
    }

    @ExceptionHandler(EntityNotFoundException.class)
    @ResponseStatus(value = HttpStatus.NOT_FOUND, reason = "MongoDB didn't find any document.")
    public final void handleNotFoundExceptions(EntityNotFoundException e) {
        LOGGER.info("=> account not found: {}", e.toString());
    }

    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(value = HttpStatus.INTERNAL_SERVER_ERROR, reason = "Internal Server Error")
    public final void handleAllExceptions(RuntimeException e) {
        LOGGER.error("=> Internal server error.", e);
    }
}
