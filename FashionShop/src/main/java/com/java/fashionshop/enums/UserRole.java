package com.java.fashionshop.enums;

public enum UserRole {
    SUPER_ADMIN,
    ADMIN,
    USER;
    
    /**
     * Check if this role has admin access (SUPER_ADMIN or ADMIN)
     * @return true if role is SUPER_ADMIN or ADMIN
     */
    public boolean hasAdminAccess() {
        return this == SUPER_ADMIN || this == ADMIN;
    }
    
    /**
     * Get Spring Security authority string
     * @return authority string with ROLE_ prefix
     */
    public String getAuthority() {
        return "ROLE_" + this.name();
    }
    
    /**
     * Check if this role can manage another role
     * SUPER_ADMIN can manage all roles except SUPER_ADMIN
     * ADMIN can only manage USER
     * USER cannot manage anyone
     */
    public boolean canManage(UserRole targetRole) {
        if (this == SUPER_ADMIN) {
            return targetRole != SUPER_ADMIN;
        }
        if (this == ADMIN) {
            return targetRole == USER;
        }
        return false;
    }
    
    /**
     * Check if this role can create a user with the target role
     * SUPER_ADMIN can create ADMIN and USER
     * ADMIN can only create USER
     * USER cannot create anyone
     */
    public boolean canCreateRole(UserRole targetRole) {
        if (this == SUPER_ADMIN) {
            return targetRole == ADMIN || targetRole == USER;
        }
        if (this == ADMIN) {
            return targetRole == USER;
        }
        return false;
    }
    
    /**
     * Check if this role can manage reviews of another role
     * SUPER_ADMIN can manage all reviews
     * ADMIN can manage USER reviews only
     * USER can only manage their own reviews
     */
    public boolean canManageReview(UserRole reviewOwnerRole) {
        if (this == SUPER_ADMIN) {
            return true;
        }
        if (this == ADMIN) {
            return reviewOwnerRole == USER;
        }
        return false;
    }
}
