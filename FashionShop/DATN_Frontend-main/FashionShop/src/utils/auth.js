export const ROLES = {
  SUPER_ADMIN: "SUPER_ADMIN",
  ADMIN: "ADMIN",
  USER: "USER",
};

export function getStoredRole() {
  try {
    const role = localStorage.getItem("role") ?? null;
    // Xử lý cả "ROLE_ADMIN" và "ADMIN"
    if (role && role.startsWith("ROLE_")) {
      return role.substring(5);
    }
    return role;
  } catch {
    return null;
  }
}

export function isSuperAdmin(role = getStoredRole()) {
  return role === ROLES.SUPER_ADMIN;
}

export function isAdmin(role = getStoredRole()) {
  return role === ROLES.ADMIN;
}

export function isAdminRole(role = getStoredRole()) {
  return isSuperAdmin(role) || isAdmin(role);
}

export function isUserRole(role = getStoredRole()) {
  return role === ROLES.USER;
}

export function canAccessAdmin(role = getStoredRole()) {
  return isAdminRole(role);
}

export function canCreateAdmin(role = getStoredRole()) {
  return isSuperAdmin(role);
}

export function canManageTargetRole(currentRole, targetRole) {
  // Không ai được quản lý SUPER_ADMIN
  if (targetRole === ROLES.SUPER_ADMIN) {
    return false;
  }

  if (currentRole === ROLES.SUPER_ADMIN) {
    return targetRole === ROLES.ADMIN || targetRole === ROLES.USER;
  }

  if (currentRole === ROLES.ADMIN) {
    return targetRole === ROLES.USER;
  }

  return false;
}

export function canCreateRole(currentRole, targetRole) {
  if (currentRole === ROLES.SUPER_ADMIN) {
    return targetRole === ROLES.ADMIN || targetRole === ROLES.USER;
  }

  if (currentRole === ROLES.ADMIN) {
    return targetRole === ROLES.USER;
  }

  return false;
}

export function canDeleteUser(currentRole, targetRole) {
  // Không được xóa SUPER_ADMIN
  if (targetRole === ROLES.SUPER_ADMIN) {
    return false;
  }

  return canManageTargetRole(currentRole, targetRole);
}

export function canLockUser(currentRole, targetRole) {
  // Không được khóa SUPER_ADMIN
  if (targetRole === ROLES.SUPER_ADMIN) {
    return false;
  }

  return canManageTargetRole(currentRole, targetRole);
}

export function canChangeRole(currentRole, targetRole, newRole) {
  // Không được đổi role của SUPER_ADMIN
  if (targetRole === ROLES.SUPER_ADMIN) {
    return false;
  }

  // Không được đổi thành SUPER_ADMIN
  if (newRole === ROLES.SUPER_ADMIN) {
    return false;
  }

  // Kiểm tra quyền tạo role mới
  if (!canCreateRole(currentRole, newRole)) {
    return false;
  }

  // Kiểm tra quyền quản lý user hiện tại
  return canManageTargetRole(currentRole, targetRole);
}

export function canManageReview(currentRole, reviewOwnerRole) {
  if (currentRole === ROLES.SUPER_ADMIN) {
    return true; // Quản lý tất cả review
  }

  if (currentRole === ROLES.ADMIN) {
    return reviewOwnerRole === ROLES.USER; // Chỉ quản lý review của USER
  }

  return false; // USER chỉ quản lý review của chính mình
}

export function getAdminHome(role = getStoredRole()) {
  return canAccessAdmin(role) ? "/admin/dashboard" : "/";
}

export function getAvailableRolesForCreate(currentRole) {
  if (currentRole === ROLES.SUPER_ADMIN) {
    return [ROLES.ADMIN, ROLES.USER];
  }

  if (currentRole === ROLES.ADMIN) {
    return [ROLES.USER];
  }

  return [];
}

export function getRoleDisplayName(role) {
  const roleMap = {
    [ROLES.SUPER_ADMIN]: "Super Admin",
    [ROLES.ADMIN]: "Admin",
    [ROLES.USER]: "User",
  };
  return roleMap[role] || role;
}

export function hasSystemSettingsAccess(role = getStoredRole()) {
  return isSuperAdmin(role);
}

export function canViewUserList(role = getStoredRole()) {
  return isAdminRole(role);
}

export function canManageProducts(role = getStoredRole()) {
  return isAdminRole(role);
}

export function canManageOrders(role = getStoredRole()) {
  return isAdminRole(role);
}

export function canManagePromotions(role = getStoredRole()) {
  return isAdminRole(role);
}

export function canManageInventory(role = getStoredRole()) {
  return isAdminRole(role);
}
