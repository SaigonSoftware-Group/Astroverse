package com.account.account_service.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.account.account_service.dtos.AccountDTO;
import com.account.account_service.exceptions.EntityNotFoundException;
import com.account.account_service.responses.CustomResponse;
import com.account.account_service.services.AccountService;
import com.account.account_service.services.RoleService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/account")
public class AccountController {

    @Autowired
    private AccountService accountService;
    @Autowired
    private RoleService roleService;

    private final static Logger LOGGER = LoggerFactory.getLogger(AccountController.class);

    @PostMapping("add")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<CustomResponse<Object>> postAccount(@RequestBody AccountDTO accountDTO) {
        LOGGER.info("POST /add {}", accountDTO.username());
        if (!accountDTO.isValid())
            return ResponseEntity.ok(CustomResponse.validationError("Username and email are required."));

        for (String roleId : accountDTO.roleIdList()) {
            if (roleService.findOneById(roleId) == null) {
                return ResponseEntity.ok(CustomResponse.validationError("Role not found."));
            }
        }

        AccountDTO account = accountService.save(accountDTO);
        return account != null ? ResponseEntity.ok(CustomResponse.success("Account created.", account))
                : ResponseEntity.ok(CustomResponse.internalError("Role not created."));
    }

    @PutMapping("update")
    public ResponseEntity<CustomResponse<Object>> putAccount(@RequestBody AccountDTO accountDTO) {
        LOGGER.info("PUT /update {}", accountDTO.username());
        AccountDTO account = accountService.update(accountDTO.id(), accountDTO);
        return account != null ? ResponseEntity.ok(CustomResponse.success("Account updated.", accountDTO))
                : ResponseEntity.ok(CustomResponse.internalError("Account not updated."));
    }

    @GetMapping("list")
    public ResponseEntity<CustomResponse<Object>> getAccounts() {
        LOGGER.info("GET /list");
        List<AccountDTO> accounts = accountService.findAll();
        return accounts.isEmpty() ? ResponseEntity.ok(CustomResponse.empty("No accounts found."))
                : ResponseEntity.ok(CustomResponse.success("Accounts found.", accounts));
    }

    @GetMapping(params = "id")
    public ResponseEntity<CustomResponse<Object>> getAccountById(@RequestParam("id") String id) {
        LOGGER.info("GET /?id={}", id);
        AccountDTO account = accountService.findOneById(id);
        return account == null ? ResponseEntity.ok(CustomResponse.empty("No accounts found."))
                : ResponseEntity.ok(CustomResponse.success("Accounts found.", account));
    }

    @GetMapping(params = "username")
    public ResponseEntity<CustomResponse<Object>> getAccountByUserName(@RequestParam("username") String username) {
        LOGGER.info("GET /?username={}", username);
        AccountDTO account = accountService.findOneByUserName(username);
        return account == null ? ResponseEntity.ok(CustomResponse.empty("No accounts found."))
                : ResponseEntity.ok(CustomResponse.success("Accounts found.", account));
    }

    @GetMapping(params = "email")
    public ResponseEntity<CustomResponse<Object>> getAccountByEmail(@RequestParam("email") String email) {
        LOGGER.info("GET /?email={}", email);
        AccountDTO account = accountService.findOneByEmail(email);
        return account == null ? ResponseEntity.ok(CustomResponse.empty("No accounts found."))
                : ResponseEntity.ok(CustomResponse.success("Accounts found.", account));
    }

    @GetMapping(params = "keyword")
    public ResponseEntity<CustomResponse<Object>> getAccountsByKeyword(@RequestParam("keyword") String keyword) {
        LOGGER.info("GET /?keyword={}", keyword);
        List<AccountDTO> accounts = accountService.findManyByAliasContain(keyword);
        return accounts.isEmpty() ? ResponseEntity.ok(CustomResponse.empty("No accounts found."))
                : ResponseEntity.ok(CustomResponse.success("Accounts found.", accounts));
    }

    // @PostMapping("login")
    // public String login(@RequestParam String param) {
    // return new String();
    // }

    // @GetMapping("logout")
    // public String logout(@RequestParam String param) {
    // return new String();
    // }

    // @PostMapping("register")
    // public String register(@RequestBody String entity) {
    // return entity;
    // }

    @DeleteMapping("delete/all")
    public long deleteAccounts() {
        LOGGER.info("DELETE /delete/all");
        return accountService.deleteAll();
    }

    // @DeleteMapping("delete")
    // public long deleteAccountById(@RequestParam("id") String id) {
    // LOGGER.info("DELETE /delete?id={}", id);
    // return accountService.deleteOneById(id);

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
