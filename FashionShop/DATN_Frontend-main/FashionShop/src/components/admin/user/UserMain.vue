<template>
  <AdminPageLayout
    title="Quản lý người dùng"
    description="Quản lý tài khoản, phân quyền, khóa mở khóa và cập nhật thông tin người dùng."
    table-title="Danh sách tài khoản"
    search-placeholder="Nhập họ tên hoặc email..."
    :columns="tableColumns"
    :data="users"
    :loading="isLoading"
    :current-page="currentPage"
    :total-pages="totalPages"
    :total="totalElements"
    :search="keyword"
    :page-size="pageSize"
    item-name="người dùng"
    @update:search="handleSearch"
    @page-change="changePage"
    @refresh="fetchUsers(currentPage)"
  >
    <!-- Header Actions -->
    <template #header-actions>
      <button class="admin-btn admin-btn-ghost" @click="resetFilters">
        <i class="bi bi-arrow-clockwise"></i>
        <span>Làm mới</span>
      </button>
      <button class="admin-btn admin-btn-primary" @click="openCreateModal">
        <i class="bi bi-person-plus"></i>
        <span>Thêm người dùng</span>
      </button>
    </template>

    <!-- Filters -->
    <template #filters>
      <select class="filter-select" v-model="roleFilter" @change="fetchUsers(0)">
        <option value="">Tất cả role</option>
        <option v-for="role in availableRoleFilters" :key="role" :value="role">
          {{ formatRole(role) }}
        </option>
      </select>

      <select class="filter-select" v-model="statusFilter" @change="fetchUsers(0)">
        <option value="">Tất cả trạng thái</option>
        <option value="true">Hoạt động</option>
        <option value="false">Bị khóa</option>
      </select>

      <select class="filter-select" v-model="sortBy" @change="fetchUsers(0)">
        <option value="createdAt">Ngày tạo</option>
        <option value="name">Họ tên</option>
        <option value="email">Email</option>
        <option value="phoneNumber">Số điện thoại</option>
        <option value="role">Role</option>
        <option value="status">Trạng thái</option>
      </select>

      <select class="filter-select" v-model="sortDir" @change="fetchUsers(0)">
        <option value="desc">Mới nhất</option>
        <option value="asc">Cũ nhất</option>
      </select>
    </template>

    <!-- ID Column -->
    <template #cell-id="{ row }">
      #{{ row.id }}
    </template>

    <!-- Avatar Column -->
    <template #cell-avatar="{ row }">
      <img :src="row.avatar || fallbackAvatar" alt="Avatar" class="user-avatar" />
    </template>

    <!-- Name Column -->
    <template #cell-name="{ row }">
      <div class="user-name">{{ row.name }}</div>
    </template>

    <!-- Phone Column -->
    <template #cell-phoneNumber="{ row }">
      {{ row.phoneNumber || '--' }}
    </template>

    <!-- Role Column -->
    <template #cell-role="{ row }">
      <span class="role-badge" :class="`role-${row.role.toLowerCase()}`">
        {{ formatRole(row.role) }}
      </span>
    </template>

    <!-- Status Column -->
    <template #cell-status="{ row }">
      <StatusBadge
        :type="row.status ? 'active' : 'cancelled'"
        :label="row.status ? 'Hoạt động' : 'Bị khóa'"
      />
    </template>

    <!-- Created At Column -->
    <template #cell-createdAt="{ row }">
      {{ formatDate(row.createdAt) }}
    </template>

    <!-- Actions Column -->
    <template #cell-actions="{ row }">
      <div class="action-buttons-group">
        <button class="action-btn action-btn-info" @click="goToUserOrders(row.id)" title="Đơn hàng">
          <i class="bi bi-bag"></i>
        </button>
        <button class="action-btn action-btn-info" @click="goToUserAddresses(row.id, row.name)" title="Địa chỉ">
          <i class="bi bi-geo-alt"></i>
        </button>
        <AdminActionButtons
          :show-view="false"
          :show-edit="canEditUser(row)"
          :show-delete="canDeleteUser(row)"
          @edit="openEditModal(row)"
          @delete="openDeleteDialog(row)"
        >
          <button
            v-if="canToggleStatus(row)"
            class="action-btn action-btn-warning"
            @click="toggleStatus(row)"
            :title="row.status ? 'Khóa tài khoản' : 'Mở khóa tài khoản'"
          >
            <i :class="row.status ? 'bi bi-lock' : 'bi bi-unlock'"></i>
          </button>
        </AdminActionButtons>
      </div>
    </template>

    <!-- Modals -->
    <template #modals>
      <!-- Create/Edit Modal -->
      <AdminModal
        v-model="isModalOpen"
        :title="modalMode === 'create' ? 'Thêm người dùng' : 'Chỉnh sửa người dùng'"
        :loading="isSubmitting"
        width="700px"
        @confirm="submitForm"
      >
        <form class="user-form" @submit.prevent="submitForm">
          <AdminFormInput
            v-model="form.fullName"
            label="Họ tên"
            placeholder="Nhập họ tên"
            :error="formError"
            required
          />

          <AdminFormInput
            v-model="form.email"
            type="email"
            label="Email"
            placeholder="Nhập email"
            :disabled="isProtectedUser"
            required
          />

          <AdminFormInput
            v-model="form.phoneNumber"
            label="Số điện thoại"
            placeholder="Nhập số điện thoại"
            required
          />

          <AdminFormInput
            v-model="form.password"
            type="password"
            :label="modalMode === 'create' ? 'Mật khẩu' : 'Mật khẩu mới'"
            :placeholder="modalMode === 'create' ? 'Nhập mật khẩu' : 'Để trống nếu không đổi'"
            :required="modalMode === 'create'"
          />

          <AdminFormInput
            v-model="form.role"
            type="select"
            label="Role"
            :disabled="isProtectedUser"
            required
          >
            <option v-for="role in availableFormRoles" :key="role" :value="role">
              {{ formatRole(role) }}
            </option>
          </AdminFormInput>

          <AdminFormInput
            v-model="form.status"
            type="select"
            label="Trạng thái"
            required
          >
            <option :value="true">Hoạt động</option>
            <option :value="false">Bị khóa</option>
          </AdminFormInput>

          <div class="form-group">
            <label class="form-label">Avatar</label>
            <input ref="avatarInput" type="file" accept="image/*" class="form-file" @change="handleAvatarChange" />
          </div>
        </form>
      </AdminModal>

      <!-- Delete Confirmation Modal -->
      <AdminModal
        v-model="deleteDialogOpen"
        title="Xác nhận xóa người dùng"
        :loading="isDeleting"
        confirm-text="Xóa người dùng"
        width="500px"
        @confirm="deleteUser"
      >
        <p class="confirm-text">
          Bạn có chắc chắn muốn xóa tài khoản <strong>{{ deleteTarget?.name }}</strong> không?
        </p>
      </AdminModal>
    </template>
  </AdminPageLayout>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { debounce } from 'lodash'
import axios from 'axios'
import iziToast from 'izitoast'
import 'izitoast/dist/css/iziToast.min.css'
import {
  ROLES,
  canCreateAdmin,
  canManageTargetRole,
  getStoredRole,
  isSuperAdmin,
} from '@/utils/auth'
import AdminPageLayout from '@/components/admin/shared/AdminPageLayout.vue'
import AdminActionButtons from '@/components/admin/shared/AdminActionButtons.vue'
import AdminModal from '@/components/admin/shared/AdminModal.vue'
import AdminFormInput from '@/components/admin/shared/AdminFormInput.vue'
import StatusBadge from '@/components/admin/shared/StatusBadge.vue'

const API_BASE = 'http://localhost:8080/api/admin/users'
const fallbackAvatar = 'https://via.placeholder.com/50'

const router = useRouter()
const token = localStorage.getItem('token')
const currentRole = ref(getStoredRole())

// Table columns
const tableColumns = [
  { key: 'id', label: 'ID', width: '100px' },
  { key: 'avatar', label: 'Avatar', width: '80px' },
  { key: 'name', label: 'Họ tên', minWidth: '200px' },
  { key: 'email', label: 'Email', minWidth: '200px' },
  { key: 'phoneNumber', label: 'Số điện thoại', width: '140px' },
  { key: 'role', label: 'Role', width: '120px' },
  { key: 'status', label: 'Trạng thái', width: '140px' },
  { key: 'createdAt', label: 'Ngày tạo', width: '140px' },
  { key: 'actions', label: 'Hành động', width: '280px' }
]

// State
const users = ref([])
const keyword = ref('')
const roleFilter = ref('')
const statusFilter = ref('')
const sortBy = ref('createdAt')
const sortDir = ref('desc')
const pageSize = ref(10)
const totalPages = ref(0)
const totalElements = ref(0)
const currentPage = ref(0)
const isLoading = ref(false)
const isSubmitting = ref(false)
const isDeleting = ref(false)
const isModalOpen = ref(false)
const modalMode = ref('create')
const editingUserId = ref(null)
const deleteDialogOpen = ref(false)
const deleteTarget = ref(null)
const formError = ref('')
const selectedAvatar = ref(null)
const avatarInput = ref(null)
const formKey = ref(0)

const form = reactive({
  fullName: '',
  email: '',
  phoneNumber: '',
  password: '',
  role: ROLES.USER,
  status: true,
})

const availableRoleFilters = computed(() =>
  isSuperAdmin(currentRole.value)
    ? [ROLES.SUPER_ADMIN, ROLES.ADMIN, ROLES.USER]
    : [ROLES.USER]
)

const availableFormRoles = computed(() =>
  canCreateAdmin(currentRole.value) ? [ROLES.ADMIN, ROLES.USER] : [ROLES.USER]
)

const isProtectedUser = computed(() => form.role === ROLES.SUPER_ADMIN)

function authHeaders(extraHeaders = {}) {
  return {
    Authorization: `Bearer ${token}`,
    ...extraHeaders,
  }
}

function getErrorMessage(error, fallback = 'Đã xảy ra lỗi') {
  if (typeof error?.response?.data === 'string') {
    return error.response.data
  }
  return error?.response?.data?.message || error?.message || fallback
}

function formatRole(role) {
  switch (role) {
    case ROLES.SUPER_ADMIN:
      return 'Super Admin'
    case ROLES.ADMIN:
      return 'Admin'
    default:
      return 'User'
  }
}

function formatDate(value) {
  if (!value) return '--'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return '--'
  return date.toLocaleDateString('vi-VN', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
  })
}

async function fetchUsers(page = currentPage.value) {
  isLoading.value = true
  try {
    const params = {
      page,
      size: pageSize.value,
      keyword: keyword.value || undefined,
      role: roleFilter.value || undefined,
      status: statusFilter.value === '' ? undefined : statusFilter.value,
      sortBy: sortBy.value,
      sortDir: sortDir.value,
    }

    const { data } = await axios.get(API_BASE, {
      params,
      headers: authHeaders(),
      withCredentials: true,
    })

    users.value = data.users ?? []
    totalPages.value = data.totalPages ?? 0
    totalElements.value = data.totalElements ?? 0
    currentPage.value = data.currentPage ?? 0
  } catch (error) {
    iziToast.error({
      title: 'Lỗi',
      message: getErrorMessage(error, 'Không thể tải danh sách người dùng'),
      position: 'topRight',
    })
  } finally {
    isLoading.value = false
  }
}

const fetchUsersDebounced = debounce(() => {
  fetchUsers(0)
}, 400)

function handleSearch(value) {
  keyword.value = value
  fetchUsersDebounced()
}

function changePage(page) {
  fetchUsers(page)
}

function resetForm() {
  Object.assign(form, {
    fullName: '',
    email: '',
    phoneNumber: '',
    password: '',
    role: availableFormRoles.value[0] ?? ROLES.USER,
    status: true,
  })
  selectedAvatar.value = null
  formError.value = ''
  editingUserId.value = null
  formKey.value++
  if (avatarInput.value) {
    avatarInput.value.value = ''
  }
}

function resetFilters() {
  keyword.value = ''
  roleFilter.value = ''
  statusFilter.value = ''
  sortBy.value = 'createdAt'
  sortDir.value = 'desc'
  fetchUsers(0)
}

function openCreateModal() {
  modalMode.value = 'create'
  isModalOpen.value = false
  resetForm()
  setTimeout(() => {
    isModalOpen.value = true
  }, 0)
}

async function openEditModal(user) {
  modalMode.value = 'edit'
  resetForm()
  editingUserId.value = user.id

  try {
    const { data } = await axios.get(`${API_BASE}/${user.id}`, {
      headers: authHeaders(),
      withCredentials: true,
    })

    form.fullName = data.name ?? ''
    form.email = data.email ?? ''
    form.phoneNumber = data.phoneNumber ?? ''
    form.password = ''
    form.role = data.role ?? ROLES.USER
    form.status = !!data.status
    isModalOpen.value = true
  } catch (error) {
    iziToast.error({
      title: 'Lỗi',
      message: getErrorMessage(error, 'Không thể tải thông tin người dùng'),
      position: 'topRight',
    })
  }
}

function handleAvatarChange(event) {
  const [file] = event.target.files || []
  selectedAvatar.value = file || null
}

function validateForm() {
  if (!form.fullName.trim()) return 'Họ tên không được để trống'
  if (!form.email.trim()) return 'Email không được để trống'
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)) return 'Email không hợp lệ'
  if (!form.phoneNumber.trim()) return 'Số điện thoại không được để trống'
  if (!/^(0|\+84)\d{9,10}$/.test(form.phoneNumber.trim())) return 'Số điện thoại không hợp lệ'

  if (modalMode.value === 'create' && !/^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[^A-Za-z\d]).{8,}$/.test(form.password)) {
    return 'Mật khẩu phải có ít nhất 8 ký tự, gồm chữ hoa, chữ thường, số và ký tự đặc biệt'
  }

  if (modalMode.value === 'edit' && form.password && !/^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[^A-Za-z\d]).{8,}$/.test(form.password)) {
    return 'Mật khẩu mới chưa đủ mạnh'
  }

  return ''
}

async function submitForm() {
  formError.value = validateForm()
  if (formError.value) return

  isSubmitting.value = true
  try {
    const payload = new FormData()
    payload.append('fullName', form.fullName.trim())
    payload.append('email', form.email.trim())
    payload.append('phoneNumber', form.phoneNumber.trim())
    payload.append('password', form.password ?? '')
    payload.append('role', form.role)
    payload.append('status', String(form.status))
    if (selectedAvatar.value) {
      payload.append('avatar', selectedAvatar.value)
    }

    if (modalMode.value === 'create') {
      await axios.post(API_BASE, payload, {
        headers: authHeaders({ 'Content-Type': 'multipart/form-data' }),
        withCredentials: true,
      })
      iziToast.success({
        title: 'Thành công',
        message: 'Đã tạo người dùng mới',
        position: 'topRight',
      })
    } else {
      await axios.put(`${API_BASE}/${editingUserId.value}`, payload, {
        headers: authHeaders({ 'Content-Type': 'multipart/form-data' }),
        withCredentials: true,
      })
      iziToast.success({
        title: 'Thành công',
        message: 'Đã cập nhật người dùng',
        position: 'topRight',
      })
    }

    isModalOpen.value = false
    await fetchUsers(currentPage.value)
  } catch (error) {
    formError.value = getErrorMessage(error, 'Không thể lưu người dùng')
  } finally {
    isSubmitting.value = false
  }
}

function canEditUser(user) {
  return canManageTargetRole(currentRole.value, user.role)
}

function canDeleteUser(user) {
  return canManageTargetRole(currentRole.value, user.role)
}

function canToggleStatus(user) {
  return canManageTargetRole(currentRole.value, user.role)
}

async function toggleStatus(user) {
  try {
    await axios.patch(
      `${API_BASE}/${user.id}/status`,
      { status: !user.status },
      {
        headers: authHeaders({ 'Content-Type': 'application/json' }),
        withCredentials: true,
      }
    )

    iziToast.success({
      title: 'Thành công',
      message: user.status ? 'Đã khóa tài khoản' : 'Đã mở khóa tài khoản',
      position: 'topRight',
    })
    await fetchUsers(currentPage.value)
  } catch (error) {
    iziToast.error({
      title: 'Lỗi',
      message: getErrorMessage(error, 'Không thể cập nhật trạng thái'),
      position: 'topRight',
    })
  }
}

function openDeleteDialog(user) {
  deleteTarget.value = user
  deleteDialogOpen.value = true
}

async function deleteUser() {
  if (!deleteTarget.value) return
  isDeleting.value = true
  try {
    await axios.delete(`${API_BASE}/${deleteTarget.value.id}`, {
      headers: authHeaders(),
      withCredentials: true,
    })

    iziToast.success({
      title: 'Thành công',
      message: 'Đã xóa người dùng',
      position: 'topRight',
    })
    deleteDialogOpen.value = false
    deleteTarget.value = null
    await fetchUsers(currentPage.value)
  } catch (error) {
    iziToast.error({
      title: 'Lỗi',
      message: getErrorMessage(error, 'Không thể xóa người dùng'),
      position: 'topRight',
    })
  } finally {
    isDeleting.value = false
  }
}

function goToUserAddresses(userId, userName) {
  router.push({
    path: `/admin/users/${userId}/addresses`,
    query: { name: userName },
  })
}

function goToUserOrders(userId) {
  router.push(`/admin/users/order/${userId}`)
}

onMounted(() => {
  fetchUsers(0)
})
</script>

<style scoped>
/* User Avatar */
.user-avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #E2E8F0;
}

.user-name {
  font-weight: 600;
  color: #0F172A;
}

/* Role Badge */
.role-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 6px 12px;
  border-radius: 6px;
  font-size: 13px;
  font-weight: 600;
  white-space: nowrap;
}

.role-super_admin {
  background: #0F172A;
  color: #FFFFFF;
}

.role-admin {
  background: #F1F5F9;
  color: #334155;
}

.role-user {
  background: #FFFFFF;
  color: #64748B;
  border: 1px solid #E2E8F0;
}

/* Action Buttons Group */
.action-buttons-group {
  display: flex;
  gap: 8px;
  align-items: center;
}

.action-btn {
  width: 36px;
  height: 36px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: #F8FAFC;
  border: 1px solid #E2E8F0;
  border-radius: 6px;
  color: #334155;
  cursor: pointer;
  transition: all 0.15s ease;
}

.action-btn:hover {
  background: #F1F5F9;
  border-color: #CBD5E1;
}

.action-btn-info:hover {
  background: #DBEAFE;
  border-color: #93C5FD;
  color: #1E40AF;
}

.action-btn-warning:hover {
  background: #FEF3C7;
  border-color: #FCD34D;
  color: #92400E;
}

/* Form */
.user-form {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.user-form .form-group:first-child {
  grid-column: 1 / -1;
}

.form-file {
  width: 100%;
  padding: 10px;
  border: 1px solid #E2E8F0;
  border-radius: 8px;
  font-size: 14px;
}

.confirm-text {
  margin: 0;
  font-size: 15px;
  color: #334155;
  line-height: 1.6;
}

.confirm-text strong {
  color: #0F172A;
  font-weight: 700;
}

/* Filter Select */
.filter-select {
  min-width: 180px;
  height: 44px;
  padding: 0 14px;
  background: #FFFFFF;
  border: 1px solid #E5E7EB !important;
  border-radius: 12px !important;
  color: #0F172A;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.15s ease;
  outline: none !important;
}

.filter-select:hover {
  border-color: #D1D5DB !important;
}

.filter-select:focus {
  outline: none !important;
  border-color: #9CA3AF !important;
  box-shadow: 0 0 0 3px rgba(156, 163, 175, 0.1) !important;
}

/* Admin Buttons */
.admin-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 18px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.15s ease;
  border: none;
}

.admin-btn-ghost {
  background: #FFFFFF;
  border: 1px solid #E2E8F0;
  color: #334155;
}

.admin-btn-ghost:hover {
  background: #F8FAFC;
  border-color: #CBD5E1;
}

.admin-btn-primary {
  background: #0F172A;
  color: #FFFFFF;
}

.admin-btn-primary:hover {
  background: #1E293B;
}
</style>
