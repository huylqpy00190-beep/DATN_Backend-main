package com.java.fashionshop.services;

import com.java.fashionshop.entity.UserEntity;
import com.java.fashionshop.enums.UserRole;
import com.java.fashionshop.exception.ApiException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class PermissionService {

    @Autowired
    private UserService userService;

    /**
     * Kiểm tra quyền quản lý user (xem, sửa, xóa, khóa)
     */
    public void checkCanManageUser(Integer targetUserId) {
        UserEntity currentUser = userService.getCurrentAuthenticatedUser()
                .orElseThrow(() -> new ApiException("Unauthorized", HttpStatus.UNAUTHORIZED));
        
        UserEntity targetUser = userService.findById(targetUserId)
                .orElseThrow(() -> new ApiException("User không tồn tại", HttpStatus.NOT_FOUND));

        UserRole currentRole = currentUser.getRole();
        UserRole targetRole = targetUser.getRole();

        // Không ai được quản lý SUPER_ADMIN
        if (targetRole == UserRole.SUPER_ADMIN) {
            throw new ApiException("Không thể thao tác với SUPER_ADMIN", HttpStatus.FORBIDDEN);
        }

        // Kiểm tra quyền
        if (!currentRole.canManage(targetRole)) {
            throw new ApiException("Bạn không có quyền thao tác với user này", HttpStatus.FORBIDDEN);
        }
    }

    /**
     * Kiểm tra quyền tạo user với role cụ thể
     */
    public void checkCanCreateRole(UserRole targetRole) {
        UserEntity currentUser = userService.getCurrentAuthenticatedUser()
                .orElseThrow(() -> new ApiException("Unauthorized", HttpStatus.UNAUTHORIZED));

        if (!currentUser.getRole().canCreateRole(targetRole)) {
            throw new ApiException("Bạn không có quyền tạo user với role " + targetRole.name(), HttpStatus.FORBIDDEN);
        }
    }

    /**
     * Kiểm tra quyền xóa user
     */
    public void checkCanDeleteUser(Integer targetUserId) {
        UserEntity currentUser = userService.getCurrentAuthenticatedUser()
                .orElseThrow(() -> new ApiException("Unauthorized", HttpStatus.UNAUTHORIZED));
        
        UserEntity targetUser = userService.findById(targetUserId)
                .orElseThrow(() -> new ApiException("User không tồn tại", HttpStatus.NOT_FOUND));

        // Không được xóa SUPER_ADMIN
        if (targetUser.getRole() == UserRole.SUPER_ADMIN) {
            throw new ApiException("Không thể xóa SUPER_ADMIN", HttpStatus.FORBIDDEN);
        }

        // Không được xóa chính mình
        if (currentUser.getUserId().equals(targetUserId)) {
            throw new ApiException("Không thể xóa chính mình", HttpStatus.FORBIDDEN);
        }

        // Kiểm tra quyền
        if (!currentUser.getRole().canManage(targetUser.getRole())) {
            throw new ApiException("Bạn không có quyền xóa user này", HttpStatus.FORBIDDEN);
        }
    }

    /**
     * Kiểm tra quyền khóa/mở khóa user
     */
    public void checkCanLockUser(Integer targetUserId) {
        UserEntity currentUser = userService.getCurrentAuthenticatedUser()
                .orElseThrow(() -> new ApiException("Unauthorized", HttpStatus.UNAUTHORIZED));
        
        UserEntity targetUser = userService.findById(targetUserId)
                .orElseThrow(() -> new ApiException("User không tồn tại", HttpStatus.NOT_FOUND));

        // Không được khóa SUPER_ADMIN
        if (targetUser.getRole() == UserRole.SUPER_ADMIN) {
            throw new ApiException("Không thể khóa SUPER_ADMIN", HttpStatus.FORBIDDEN);
        }

        // Không được khóa chính mình
        if (currentUser.getUserId().equals(targetUserId)) {
            throw new ApiException("Không thể khóa chính mình", HttpStatus.FORBIDDEN);
        }

        // Kiểm tra quyền
        if (!currentUser.getRole().canManage(targetUser.getRole())) {
            throw new ApiException("Bạn không có quyền khóa user này", HttpStatus.FORBIDDEN);
        }
    }

    /**
     * Kiểm tra quyền đổi role
     */
    public void checkCanChangeRole(Integer targetUserId, UserRole newRole) {
        UserEntity currentUser = userService.getCurrentAuthenticatedUser()
                .orElseThrow(() -> new ApiException("Unauthorized", HttpStatus.UNAUTHORIZED));
        
        UserEntity targetUser = userService.findById(targetUserId)
                .orElseThrow(() -> new ApiException("User không tồn tại", HttpStatus.NOT_FOUND));

        // Không được đổi role của SUPER_ADMIN
        if (targetUser.getRole() == UserRole.SUPER_ADMIN) {
            throw new ApiException("Không thể đổi role của SUPER_ADMIN", HttpStatus.FORBIDDEN);
        }

        // Không được đổi thành SUPER_ADMIN
        if (newRole == UserRole.SUPER_ADMIN) {
            throw new ApiException("Không thể đổi role thành SUPER_ADMIN", HttpStatus.FORBIDDEN);
        }

        // Kiểm tra quyền tạo role mới
        if (!currentUser.getRole().canCreateRole(newRole)) {
            throw new ApiException("Bạn không có quyền đổi role thành " + newRole.name(), HttpStatus.FORBIDDEN);
        }

        // Kiểm tra quyền quản lý user hiện tại
        if (!currentUser.getRole().canManage(targetUser.getRole())) {
            throw new ApiException("Bạn không có quyền đổi role của user này", HttpStatus.FORBIDDEN);
        }
    }

    /**
     * Kiểm tra quyền quản lý review
     */
    public void checkCanManageReview(Integer reviewOwnerId) {
        UserEntity currentUser = userService.getCurrentAuthenticatedUser()
                .orElseThrow(() -> new ApiException("Unauthorized", HttpStatus.UNAUTHORIZED));
        
        UserEntity reviewOwner = userService.findById(reviewOwnerId)
                .orElseThrow(() -> new ApiException("User không tồn tại", HttpStatus.NOT_FOUND));

        // User chỉ quản lý review của chính mình
        if (currentUser.getRole() == UserRole.USER) {
            if (!currentUser.getUserId().equals(reviewOwnerId)) {
                throw new ApiException("Bạn chỉ có thể quản lý review của chính mình", HttpStatus.FORBIDDEN);
            }
            return;
        }

        // Admin không thể quản lý review của SUPER_ADMIN hoặc ADMIN khác
        if (currentUser.getRole() == UserRole.ADMIN) {
            if (!currentUser.getRole().canManageReview(reviewOwner.getRole())) {
                throw new ApiException("Bạn không có quyền quản lý review này", HttpStatus.FORBIDDEN);
            }
        }

        // SUPER_ADMIN có thể quản lý tất cả
    }

    /**
     * Kiểm tra có phải SUPER_ADMIN không
     */
    public boolean isSuperAdmin() {
        return userService.getCurrentAuthenticatedUser()
                .map(user -> user.getRole() == UserRole.SUPER_ADMIN)
                .orElse(false);
    }

    /**
     * Kiểm tra có phải ADMIN (bao gồm SUPER_ADMIN) không
     */
    public boolean isAdmin() {
        return userService.getCurrentAuthenticatedUser()
                .map(user -> user.getRole().hasAdminAccess())
                .orElse(false);
    }
}
