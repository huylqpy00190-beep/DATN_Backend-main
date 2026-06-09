package com.java.fashionshop.controller;

import java.io.File;
import java.util.List;
import java.util.Optional;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.java.fashionshop.bean.ProfileBean;
import com.java.fashionshop.dto.AddressDTO;
import com.java.fashionshop.dto.UserDTO;
import com.java.fashionshop.request.CreateUserRequest;
import com.java.fashionshop.request.UpdateUserRequest;
import com.java.fashionshop.request.UpdateUserStatusRequest;
import com.java.fashionshop.services.AddressService;
import com.java.fashionshop.services.AdminUserManagementService;
import com.java.fashionshop.services.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RequiredArgsConstructor
public class ManageUserController {
    private static final String UPLOAD_DIR = System.getProperty("user.dir") + "/images/";

    private final UserService userService;
    private final AddressService addressService;
    private final AdminUserManagementService adminUserManagementService;

    @GetMapping("/profile")
    public ResponseEntity<?> getCurrentAdminProfile() {
        Optional<UserDTO> currentUserProfile = userService.getCurrentUserProfile();
        if (currentUserProfile.isEmpty()) {
            return ResponseEntity.status(401).body("Chưa đăng nhập");
        }

        return ResponseEntity.ok(currentUserProfile.get());
    }

    @PutMapping(value = "/profile/update", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateCurrentAdminProfile(
            @Valid @ModelAttribute ProfileBean profileBean,
            BindingResult bindingResult,
            HttpServletRequest request
    ) {
        if (bindingResult.hasErrors()) {
            String errorMessage = bindingResult.getFieldError("fullName").getDefaultMessage();
            return ResponseEntity.badRequest().body(errorMessage);
        }

        try {
            Optional<com.java.fashionshop.entity.UserEntity> optUser = userService.getCurrentAuthenticatedUser();
            if (optUser.isEmpty()) {
                return ResponseEntity.status(401).body("Chưa đăng nhập");
            }

            com.java.fashionshop.entity.UserEntity user = optUser.get();
            user.setFullName(profileBean.getFullName());

            MultipartFile avatar = profileBean.getAvatar();
            if (avatar != null && !avatar.isEmpty()) {
                if (user.getAvatar() != null && user.getAvatar().contains("/images/")) {
                    String oldFileName = user.getAvatar().substring(user.getAvatar().lastIndexOf("/") + 1);
                    File oldFile = new File(UPLOAD_DIR + oldFileName);
                    if (oldFile.exists()) {
                        oldFile.delete();
                    }
                }

                File uploadDir = new File(UPLOAD_DIR);
                if (!uploadDir.exists()) {
                    uploadDir.mkdirs();
                }

                String fileName = System.currentTimeMillis() + "_" + StringUtils.cleanPath(avatar.getOriginalFilename());
                File destFile = new File(UPLOAD_DIR + fileName);
                avatar.transferTo(destFile);

                String baseUrl = getBaseUrl(request);
                user.setAvatar(baseUrl + "/images/" + fileName);
            }

            userService.save(user);
            return ResponseEntity.ok(userService.toUserDTO(user));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Cập nhật thất bại: " + e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<?> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Boolean status,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        return ResponseEntity.ok(adminUserManagementService.getUsers(page, size, keyword, role, status, sortBy, sortDir));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<?> getUserById(@PathVariable Integer userId) {
        return ResponseEntity.ok(adminUserManagementService.getUserById(userId));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> createUser(
            @Valid @ModelAttribute CreateUserRequest request,
            HttpServletRequest httpServletRequest
    ) {
        return ResponseEntity.ok(adminUserManagementService.createUser(request, getBaseUrl(httpServletRequest)));
    }

    @PutMapping(value = "/{userId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateUser(
            @PathVariable Integer userId,
            @Valid @ModelAttribute UpdateUserRequest request,
            HttpServletRequest httpServletRequest
    ) {
        return ResponseEntity.ok(adminUserManagementService.updateUser(userId, request, getBaseUrl(httpServletRequest)));
    }

    @PatchMapping("/{userId}/status")
    public ResponseEntity<?> updateUserStatus(
            @PathVariable Integer userId,
            @Valid @org.springframework.web.bind.annotation.RequestBody UpdateUserStatusRequest request
    ) {
        return ResponseEntity.ok(adminUserManagementService.updateUserStatus(userId, Boolean.TRUE.equals(request.getStatus())));
    }

    @PutMapping("/update-status/{id}")
    public ResponseEntity<?> updateUserStatusLegacy(
            @PathVariable("id") Integer userId,
            @Valid @org.springframework.web.bind.annotation.RequestBody UpdateUserStatusRequest request
    ) {
        return ResponseEntity.ok(adminUserManagementService.updateUserStatus(userId, Boolean.TRUE.equals(request.getStatus())));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<?> deleteUser(@PathVariable Integer userId) {
        adminUserManagementService.deleteUser(userId);
        return ResponseEntity.ok("Xóa người dùng thành công");
    }

    @GetMapping("/{userId}/addresses")
    public ResponseEntity<?> getUserAddresses(@PathVariable Integer userId) {
        List<AddressDTO> addresses = addressService.getAddressesByUserId(userId);
        return ResponseEntity.ok(addresses);
    }

    private String getBaseUrl(HttpServletRequest request) {
        return request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort();
    }
}
