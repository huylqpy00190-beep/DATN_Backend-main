package com.java.fashionshop.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.java.fashionshop.bean.RegisterBean;
import com.java.fashionshop.dto.UserDTO;
import com.java.fashionshop.entity.UserEntity;
import com.java.fashionshop.enums.UserRole;
import com.java.fashionshop.jpa.JpaUser;

@Service
public class UserService {

    @Autowired
    private JpaUser userJPA;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Đăng ký tài khoản mới
    public UserEntity registerUser(RegisterBean registerBean) {
        UserEntity user = new UserEntity();
        user.setEmail(registerBean.getEmail());

        // ✅ Mã hóa mật khẩu bằng BCrypt (dùng PasswordEncoder)
        String hashedPassword = passwordEncoder.encode(registerBean.getPassword());
        user.setPassword(hashedPassword);

        user.setFullName(registerBean.getFullName());
        user.setDateCreated(LocalDateTime.now());
        user.setStatus(true);
        user.setRole(UserRole.USER);
        user.setAvatar(null);
        user.setPhoneNumber(null);
        user.setOtp(null);
        user.setOtpExpiry(null);
        return userJPA.save(user);
    }

    // Kiểm tra email đã tồn tại
    public boolean isEmailExists(String email) {
        return userJPA.findByEmail(email).isPresent();
    }

    // Tìm user theo email
    public Optional<UserEntity> findByEmail(String email) {
        return userJPA.findByEmail(email);
    }

    public Optional<UserEntity> getCurrentAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }

        Object principal = authentication.getPrincipal();
        String email = null;

        if (principal instanceof UserDetails userDetails) {
            email = userDetails.getUsername();
        } else if (principal instanceof String principalName && !"anonymousUser".equals(principalName)) {
            email = principalName;
        }

        if (email == null || email.isBlank()) {
            return Optional.empty();
        }

        return userJPA.findByEmail(email);
    }

    public Optional<Integer> getCurrentAuthenticatedUserId() {
        return getCurrentAuthenticatedUser().map(UserEntity::getUserId);
    }

    public UserEntity requireCurrentAuthenticatedUser() {
        return getCurrentAuthenticatedUser()
                .orElseThrow(() -> new RuntimeException("Chưa đăng nhập"));
    }

    public UserRole getCurrentAuthenticatedRole() {
        return requireCurrentAuthenticatedUser().getRole();
    }

    public boolean isSuperAdmin(UserEntity user) {
        return user != null && user.getRole() == UserRole.SUPER_ADMIN;
    }

    public boolean isAdmin(UserEntity user) {
        return user != null && user.getRole() == UserRole.ADMIN;
    }

    public boolean isAdminRole(UserEntity user) {
        return user != null && user.getRole() != null && user.getRole().hasAdminAccess();
    }

    public Optional<UserDTO> getCurrentUserProfile() {
        return getCurrentAuthenticatedUser().map(this::toUserDTO);
    }

    public UserDTO toUserDTO(UserEntity user) {
        return new UserDTO(
                user.getUserId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getAvatar(),
                Boolean.TRUE.equals(user.getStatus()),
                user.getRole() != null ? user.getRole().name() : null,
                null,
                user.getDateCreated()
        );
    }

    public boolean isEmailExistsForOtherUsers(String email, Integer currentUserId) {
        Optional<UserEntity> userOpt = userJPA.findByEmail(email);
        return userOpt.isPresent() && !userOpt.get().getUserId().equals(currentUserId);
    }

    // Lưu user (update hoặc thêm mới)
    public UserEntity save(UserEntity user) {
        return userJPA.save(user);
    }

    // Tìm user theo ID
    public Optional<UserEntity> findById(Integer id) {
        return userJPA.findById(id);
    }

    public UserEntity findUserByEmail(String email) {
        Optional<UserEntity> userOpt = userJPA.findByEmail(email);
        return userOpt.orElse(null); // Trả về null nếu không có
    }
    // Xóa user theo ID
    public void deleteById(Integer id) {
        userJPA.deleteById(id);
        
    }

    // Lấy tất cả người dùng (trừ role = 0)
    public List<UserEntity> findAllUsers() {
        List<UserEntity> users = userJPA.findAll();
        return users.stream()
                    .filter(user -> user.getRole() != UserRole.SUPER_ADMIN)
                    .collect(Collectors.toList());
    }
    
    public Page<UserEntity> findUsersPaged(int page, int size, String name, String email, LocalDateTime fromDate, LocalDateTime toDate, Boolean status) {
        Pageable pageable = PageRequest.of(page, size);
        return userJPA.findAll(pageable);
    }

    public UserEntity updateUserStatus(Integer userId, boolean status) {
        Optional<UserEntity> userOpt = userJPA.findById(userId);
        if (userOpt.isPresent()) {
            UserEntity user = userOpt.get();
            user.setStatus(status);
            return userJPA.save(user);
        }
        return null;
    }
    
    public Integer countOrdersByUserId(Integer userId) {
        return userJPA.countOrdersByUserId(userId);
    }
}
