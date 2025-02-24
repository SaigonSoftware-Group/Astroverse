package com.account.account_service.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.account.account_service.dtos.RoleDTO;
import com.account.account_service.exceptions.EntityNotFoundException;
import com.account.account_service.responses.CustomResponse;
import com.account.account_service.services.RoleService;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/v1/role")
public class RoleController {

    @Autowired
    private RoleService roleService;

    private final static Logger LOGGER = LoggerFactory.getLogger(RoleController.class);

    @PostMapping("add")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<CustomResponse<Object>> postRole(@RequestBody RoleDTO roleDTO) {
        LOGGER.info("POST /add {}", roleDTO.name());
        if (roleDTO.name() == null
                || roleDTO.name().isEmpty()
                || roleDTO.description() == null
                || roleDTO.description().isEmpty()) {
            return ResponseEntity.ok(CustomResponse.validationError(400, "Role name is required."));
        }

        RoleDTO role = roleService.save(roleDTO);
        return role != null ? ResponseEntity.ok(CustomResponse.success("Role created.", roleDTO))
                : ResponseEntity.ok(CustomResponse.internalError("Role not created."));
    }

    @PutMapping("update")
    public ResponseEntity<CustomResponse<Object>> putRole(@RequestBody RoleDTO roleDTO) {
        LOGGER.info("PUT /update {}", roleDTO.name());
        if (roleDTO.name() == null
                || roleDTO.name().isEmpty()
                || roleDTO.description() == null
                || roleDTO.description().isEmpty()) {
            return ResponseEntity
                    .ok(CustomResponse.validationError(400, "Role name, and description are required."));
        }
        RoleDTO role = roleService.updateOneById(roleDTO.id(), roleDTO);
        return role != null ? ResponseEntity.ok(CustomResponse.success("Account updated.", roleDTO))
                : ResponseEntity.ok(CustomResponse.internalError("Account not updated."));
    }

    @GetMapping("list")
    public ResponseEntity<CustomResponse<Object>> getRoleList() {
        LOGGER.info("GET /list");
        List<RoleDTO> roleList = roleService.findAll();
        return roleList.isEmpty() ? ResponseEntity.ok(CustomResponse.empty("No role found."))
                : ResponseEntity.ok(CustomResponse.success("roles found.", roleList));
    }

    @GetMapping(params = "id")
    public ResponseEntity<CustomResponse<Object>> getRoleById(@RequestParam("id") String id) {
        LOGGER.info("GET /?id={}", id);
        RoleDTO role = roleService.findOneById(id);
        return role == null ? ResponseEntity.ok(CustomResponse.empty("No role found."))
                : ResponseEntity.ok(CustomResponse.success("role found.", role));
    }

    @GetMapping(params = "rolename")
    public ResponseEntity<CustomResponse<Object>> getRoleByRoleName(@RequestParam("rolename") String rolename) {
        LOGGER.info("GET /?rolename={}", rolename);
        RoleDTO role = roleService.findOneByRoleName(rolename);
        return role == null ? ResponseEntity.ok(CustomResponse.empty("No role found."))
                : ResponseEntity.ok(CustomResponse.success("role found.", role));
    }

    @GetMapping(params = "keyword")
    public ResponseEntity<CustomResponse<Object>> getRoleByKeyword(@RequestParam("keyword") String keyword) {
        LOGGER.info("GET ?keyword={}", keyword);
        List<RoleDTO> roleList = roleService.findManyByRoleNameContain(keyword);
        return roleList.isEmpty() ? ResponseEntity.ok(CustomResponse.empty("No role found."))
                : ResponseEntity.ok(CustomResponse.success("roles found.", roleList));
    }

    @DeleteMapping("delete/all")
    public long deleteRoleList() {
        LOGGER.info("DELETE /delete/all");
        return roleService.deleteAll();
    }

    @DeleteMapping("delete")
    public long deleteRoleById(@RequestParam("id") String id) {
        LOGGER.info("DELETE /delete?id={}", id);
        return roleService.deleteOneById(id);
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
