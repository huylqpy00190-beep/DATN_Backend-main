package com.java.fashionshop.services;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.java.fashionshop.dto.UserDTO;
import com.java.fashionshop.dto.UserPageResponseDTO;
import com.java.fashionshop.entity.UserEntity;
import com.java.fashionshop.enums.UserRole;
import com.java.fashionshop.exception.ApiException;
import com.java.fashionshop.jpa.JpaUser;
import com.java.fashionshop.request.CreateUserRequest;
import com.java.fashionshop.request.UpdateUserRequest;

import jakarta.persistence.criteria.Predicate;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminUserManagementServiceImpl implements AdminUserManagementService {
    private static final String UPLOAD_DIR = System.getProperty("user.dir") + "/images/";

    private final JpaUser userRepository;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserPageResponseDTO getUsers(
            int page,
            int size,
            String keyword,
            String role,
            Boolean status,
            String sortBy,
            String sortDir
    ) {
        UserEntity currentUser = requireAdminUser();
        List<UserRole> visibleRoles = getVisibleRoles(currentUser);
        UserRole filterRole = role == null || role.isBlank() ? null : UserRole.valueOf(role.toUpperCase());

        if (filterRole != null && !visibleRoles.contains(filterRole)) {
            return new UserPageResponseDTO(List.of(), 0, 0, page, size);
        }

        Pageable pageable = PageRequest.of(page, size, buildSort(sortBy, sortDir));
        Specification<UserEntity> specification = buildUserSpecification(keyword, filterRole, status, visibleRoles);
        Page<UserEntity> userPage = userRepository.findAll(specification, pageable);

        List<UserDTO> users = userPage.getContent().stream()
                .map(user -> {
                    UserDTO dto = userService.toUserDTO(user);
                    dto.setCountOrder(userService.countOrdersByUserId(user.getUserId()));
                    return dto;
                })
                .toList();

        return new UserPageResponseDTO(
                users,
                userPage.getTotalPages(),
                userPage.getTotalElements(),
                userPage.getNumber(),
                userPage.getSize()
        );
    }

    @Override
    public UserDTO getUserById(Integer userId) {
        UserEntity currentUser = requireAdminUser();
        UserEntity targetUser = findManageableTargetUser(currentUser, userId, false);
        UserDTO dto = userService.toUserDTO(targetUser);
        dto.setCountOrder(userService.countOrdersByUserId(targetUser.getUserId()));
        return dto;
    }

    @Override
    @Transactional
    public UserDTO createUser(CreateUserRequest request, String baseUrl) {
        UserEntity currentUser = requireAdminUser();
        UserRole requestedRole = parseRole(request.getRole());
        validateCreatePermission(currentUser, requestedRole);

        if (userService.isEmailExists(request.getEmail())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Email đã tồn tại");
        }

        UserEntity user = new UserEntity();
        user.setFullName(request.getFullName().trim());
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhoneNumber(normalizePhoneNumber(request.getPhoneNumber()));
        user.setRole(requestedRole);
        user.setStatus(Boolean.TRUE.equals(request.getStatus()));
        user.setDateCreated(LocalDateTime.now());
        user.setAvatar(storeAvatar(request.getAvatar(), null, baseUrl));

        return userService.toUserDTO(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserDTO updateUser(Integer userId, UpdateUserRequest request, String baseUrl) {
        UserEntity currentUser = requireAdminUser();
        UserEntity targetUser = findManageableTargetUser(currentUser, userId, true);
        UserRole requestedRole = parseRole(request.getRole());
        validateUpdatePermission(currentUser, targetUser, requestedRole);

        if (userService.isEmailExistsForOtherUsers(request.getEmail().trim().toLowerCase(), userId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Email đã tồn tại");
        }

        targetUser.setFullName(request.getFullName().trim());
        targetUser.setEmail(request.getEmail().trim().toLowerCase());
        targetUser.setPhoneNumber(normalizePhoneNumber(request.getPhoneNumber()));
        targetUser.setRole(requestedRole);
        targetUser.setStatus(Boolean.TRUE.equals(request.getStatus()));

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            targetUser.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        String avatarUrl = storeAvatar(request.getAvatar(), targetUser.getAvatar(), baseUrl);
        if (avatarUrl != null) {
            targetUser.setAvatar(avatarUrl);
        }

        return userService.toUserDTO(userRepository.save(targetUser));
    }

    @Override
    @Transactional
    public UserDTO updateUserStatus(Integer userId, boolean status) {
        UserEntity currentUser = requireAdminUser();
        UserEntity targetUser = findManageableTargetUser(currentUser, userId, true);

        if (currentUser.getUserId().equals(targetUser.getUserId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Không thể tự khóa hoặc tự mở khóa chính mình");
        }

        if (targetUser.getRole() == UserRole.SUPER_ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Không được khóa SUPER_ADMIN");
        }

        targetUser.setStatus(status);
        return userService.toUserDTO(userRepository.save(targetUser));
    }

    @Override
    @Transactional
    public void deleteUser(Integer userId) {
        UserEntity currentUser = requireAdminUser();
        UserEntity targetUser = findManageableTargetUser(currentUser, userId, true);

        if (currentUser.getUserId().equals(targetUser.getUserId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Không thể tự xóa chính mình");
        }

        if (targetUser.getRole() == UserRole.SUPER_ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Không được xóa SUPER_ADMIN");
        }

        userRepository.delete(targetUser);
    }

    private UserEntity requireAdminUser() {
        UserEntity currentUser = userService.requireCurrentAuthenticatedUser();
        if (!userService.isAdminRole(currentUser)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Bạn không có quyền truy cập khu vực quản trị");
        }
        return currentUser;
    }

    private UserEntity findManageableTargetUser(UserEntity currentUser, Integer userId, boolean forWriteOperation) {
        UserEntity targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy người dùng"));

        if (!getVisibleRoles(currentUser).contains(targetUser.getRole())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Bạn không có quyền truy cập người dùng này");
        }

        if (forWriteOperation && targetUser.getRole() == UserRole.SUPER_ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Không được thao tác với SUPER_ADMIN");
        }

        return targetUser;
    }

    private void validateCreatePermission(UserEntity currentUser, UserRole requestedRole) {
        if (requestedRole == UserRole.SUPER_ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Không thể tạo SUPER_ADMIN từ giao diện quản trị");
        }

        if (currentUser.getRole() == UserRole.ADMIN && requestedRole != UserRole.USER) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ADMIN chỉ được tạo USER");
        }
    }

    private void validateUpdatePermission(UserEntity currentUser, UserEntity targetUser, UserRole requestedRole) {
        if (targetUser.getRole() == UserRole.SUPER_ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Không được sửa SUPER_ADMIN");
        }

        if (requestedRole == UserRole.SUPER_ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Không được gán role SUPER_ADMIN");
        }

        if (currentUser.getRole() == UserRole.ADMIN) {
            if (targetUser.getRole() != UserRole.USER || requestedRole != UserRole.USER) {
                throw new ApiException(HttpStatus.FORBIDDEN, "ADMIN chỉ được sửa USER");
            }
        }
    }

    private List<UserRole> getVisibleRoles(UserEntity currentUser) {
        if (currentUser.getRole() == UserRole.SUPER_ADMIN) {
            return List.of(UserRole.SUPER_ADMIN, UserRole.ADMIN, UserRole.USER);
        }

        return List.of(UserRole.USER);
    }

    private Specification<UserEntity> buildUserSpecification(
            String keyword,
            UserRole role,
            Boolean status,
            List<UserRole> visibleRoles
    ) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(root.get("role").in(visibleRoles));

            if (keyword != null && !keyword.isBlank()) {
                String normalizedKeyword = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("fullName")), normalizedKeyword),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("email")), normalizedKeyword)
                ));
            }

            if (role != null) {
                predicates.add(criteriaBuilder.equal(root.get("role"), role));
            }

            if (status != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Sort buildSort(String sortBy, String sortDir) {
        String property = switch (sortBy == null ? "createdAt" : sortBy) {
            case "id" -> "userId";
            case "name" -> "fullName";
            case "email" -> "email";
            case "phoneNumber" -> "phoneNumber";
            case "role" -> "role";
            case "status" -> "status";
            default -> "createdAt";
        };

        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        return Sort.by(direction, property);
    }

    private UserRole parseRole(String role) {
        try {
            return UserRole.valueOf(role.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid role: " + role);
        }
    }

    private String normalizePhoneNumber(String phoneNumber) {
        return phoneNumber == null ? null : phoneNumber.trim();
    }

    private String storeAvatar(MultipartFile avatar, String currentAvatar, String baseUrl) {
        if (avatar == null || avatar.isEmpty()) {
            return null;
        }

        try {
            if (currentAvatar != null && currentAvatar.contains("/images/")) {
                String oldFileName = currentAvatar.substring(currentAvatar.lastIndexOf("/") + 1);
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
            return baseUrl + "/images/" + fileName;
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Không thể lưu avatar");
        }
    }
}
