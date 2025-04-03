package com.account.account_service.controllers;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.ServletWebRequest;

import com.account.account_service.dtos.request.RoleRequestDTO;
import com.account.account_service.dtos.request.RoleUpdateReqDTO;
import com.account.account_service.dtos.response.RoleResponseDTO;
import com.account.account_service.responses.ApiResponse;
import com.account.account_service.services.RoleService;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@RestController
@RequestMapping("/api/v1/role")
@Tag(name = "Role Management", description = "API for managing Role")
public class RoleController {

        @Autowired
        private RoleService roleService;

        private final static Logger LOGGER = LoggerFactory.getLogger(RoleController.class);

        @PostMapping("/add")
        @ResponseStatus(HttpStatus.CREATED)
        public ResponseEntity<ApiResponse<Object>> save(
                        @Parameter(description = "Role details to create", required = true, schema = @Schema(implementation = RoleRequestDTO.class)) @Valid @RequestBody RoleRequestDTO roleDTO,
                        ServletWebRequest request) {
                LOGGER.info("POST /add {}", roleDTO);

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(ApiResponse.created(roleService.save(roleDTO, RoleResponseDTO.class),
                                                request.getRequest().getRequestURI()));
        }

        @PutMapping("/update")
        public ResponseEntity<ApiResponse<Object>> putRole(
                        @Parameter(description = "Role details to update", required = true, schema = @Schema(implementation = RoleUpdateReqDTO.class)) @Valid @RequestBody RoleUpdateReqDTO roleDTO,
                        ServletWebRequest request) {
                LOGGER.info("PUT /update {}", roleDTO);
                RoleResponseDTO role = roleService.update(roleDTO, RoleResponseDTO.class);
                return ResponseEntity.status(HttpStatus.OK)
                                .body(ApiResponse.success(role, request.getRequest().getRequestURI()));
        }

        @GetMapping("/list")
        public ResponseEntity<ApiResponse<Object>> getRoleList(ServletWebRequest request) {
                LOGGER.info("GET /list");
                List<RoleResponseDTO> roleList = roleService.findAll(RoleResponseDTO.class);
                return ResponseEntity.status(HttpStatus.OK)
                                .body(ApiResponse.success(roleList, request.getRequest().getRequestURI()));
        }

        @GetMapping(value = "/find")
        public ResponseEntity<ApiResponse<Object>> getRoleByRoleId(
                        @RequestParam(name = "roleId", required = false) @Size(min = 7, max = 7) String roleId,
                        @RequestParam(name = "roleName", required = false) String roleName,
                        ServletWebRequest request) {
                LOGGER.info("GET /find?roleId={}", roleId);
                RoleResponseDTO role = null;
                if (roleId != null && roleName == null) {
                        role = roleService.findOneByRoleId(roleId, RoleResponseDTO.class);
                } else if (roleId == null && roleName != null) {
                        role = roleService.findOneByRoleName(roleName, RoleResponseDTO.class);
                } else {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                        .body(ApiResponse.badRequest("Invalid query parameters",
                                                        request.getRequest().getRequestURI()));
                }
                return ResponseEntity.status(HttpStatus.OK)
                                .body(role == null ? ApiResponse.empty(request.getRequest().getRequestURI())
                                                : ApiResponse.success(role, request.getRequest().getRequestURI()));
        }

        @GetMapping(value = "/find/contain")
        public ResponseEntity<ApiResponse<Object>> getRoleByKeyword(
                        @RequestParam(name = "keyword", required = true) String keyword,
                        ServletWebRequest request) {
                LOGGER.info("GET /find?keyword={}", keyword);
                List<RoleResponseDTO> roleList = roleService.findManyByRoleNameContain(keyword, RoleResponseDTO.class);
                return ResponseEntity.status(HttpStatus.OK)
                                .body(roleList.isEmpty() ? ApiResponse.empty(request.getRequest().getRequestURI())
                                                : ApiResponse.success(roleList, request.getRequest().getRequestURI()));
        }

        @DeleteMapping(value = "/delete")
        public ResponseEntity<ApiResponse<Object>> deleteRole(
                        @RequestParam(name = "roleId", required = true) @NotNull @NotBlank String roleId,
                        ServletWebRequest request) {
                LOGGER.info("DELETE /delete?roleId={}", roleId);
                boolean isDeleted = roleService.deleteOneByRoleId(roleId);
                return ResponseEntity.status(HttpStatus.OK)
                                .body(isDeleted ? ApiResponse.success(null, request.getRequest().getRequestURI())
                                                : ApiResponse.badRequest("Role not found",
                                                                request.getRequest().getRequestURI()));
        }

        @DeleteMapping(value = "/delete/all")
        public ResponseEntity<ApiResponse<Object>> deleteAllRoles(ServletWebRequest request) {
                LOGGER.info("DELETE /delete?all");
                long count = roleService.deleteAll();
                return ResponseEntity.status(HttpStatus.OK)
                                .body(count > 0 ? ApiResponse.success(null, request.getRequest().getRequestURI())
                                                : ApiResponse.badRequest("No roles found",
                                                                request.getRequest().getRequestURI()));
        }
}
