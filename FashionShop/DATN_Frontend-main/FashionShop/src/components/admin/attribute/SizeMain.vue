<template>
  <AdminPageLayout
    title="Quản lý kích thước"
    description="Quản lý danh sách kích thước cho sản phẩm trong hệ thống."
    table-title="Danh sách kích thước"
    search-placeholder="Tìm kiếm kích thước..."
    :columns="tableColumns"
    :data="sizes"
    :loading="isLoading"
    :current-page="currentPage"
    :total-pages="totalPages"
    :total="totalItems"
    :search="searchKeyword"
    :page-size="pageSize"
    item-name="kích thước"
    @update:search="handleSearch"
    @page-change="changePage"
    @refresh="fetchSizes"
  >
    <!-- Header Actions -->
    <template #header-actions>
      <button class="admin-btn admin-btn-ghost" @click="fetchSizes">
        <i class="bi bi-arrow-clockwise"></i>
        <span>Làm mới</span>
      </button>
      <button class="admin-btn admin-btn-primary" @click="openCreateModal">
        <i class="bi bi-plus-lg"></i>
        <span>Thêm kích thước</span>
      </button>
    </template>

    <!-- STT Column -->
    <template #cell-stt="{ row }">
      {{ sizes.indexOf(row) + 1 + currentPage * pageSize }}
    </template>

    <!-- Actions Column -->
    <template #cell-actions="{ row }">
      <AdminActionButtons
        :show-view="false"
        show-edit
        show-delete
        @edit="openEditModal(row)"
        @delete="deleteSize(row.sizeId)"
      />
    </template>

    <!-- Modal -->
    <template #modals>
      <!-- Create Modal -->
      <div v-if="showCreateModal" class="modal-backdrop">
        <div class="modal-dialog">
          <div class="modal-content">
            <div class="modal-header">
              <h3>Thêm kích thước mới</h3>
              <button class="close-btn" @click="closeCreateModal">
                <i class="bi bi-x-lg"></i>
              </button>
            </div>
            <form @submit.prevent="createSize">
              <div class="modal-body">
                <div class="form-group">
                  <label class="form-label">Tên kích thước</label>
                  <input
                    v-model="newSize.sizeName"
                    type="text"
                    class="form-input"
                    :class="{ 'is-invalid': formErrors.name }"
                    placeholder="Nhập tên kích thước"
                    @input="formErrors.name = ''"
                  />
                  <span v-if="formErrors.name" class="error-text">{{ formErrors.name }}</span>
                </div>
              </div>
              <div class="modal-footer">
                <button type="button" class="admin-btn admin-btn-ghost" @click="closeCreateModal">
                  Hủy
                </button>
                <button type="submit" class="admin-btn admin-btn-primary">
                  Thêm mới
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>

      <!-- Edit Modal -->
      <div v-if="showEditModal" class="modal-backdrop">
        <div class="modal-dialog">
          <div class="modal-content">
            <div class="modal-header">
              <h3>Chỉnh sửa kích thước</h3>
              <button class="close-btn" @click="closeEditModal">
                <i class="bi bi-x-lg"></i>
              </button>
            </div>
            <form @submit.prevent="updateSize">
              <div class="modal-body">
                <div class="form-group">
                  <label class="form-label">Tên kích thước</label>
                  <input
                    v-model="editSize.sizeName"
                    type="text"
                    class="form-input"
                    :class="{ 'is-invalid': formErrors.name }"
                    placeholder="Nhập tên kích thước"
                    @input="formErrors.name = ''"
                  />
                  <span v-if="formErrors.name" class="error-text">{{ formErrors.name }}</span>
                </div>
              </div>
              <div class="modal-footer">
                <button type="button" class="admin-btn admin-btn-ghost" @click="closeEditModal">
                  Hủy
                </button>
                <button type="submit" class="admin-btn admin-btn-primary">
                  Cập nhật
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </template>
  </AdminPageLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import Swal from 'sweetalert2'
import iziToast from 'izitoast'
import 'izitoast/dist/css/iziToast.min.css'
import AdminPageLayout from '@/components/admin/shared/AdminPageLayout.vue'
import AdminActionButtons from '@/components/admin/shared/AdminActionButtons.vue'

const token = localStorage.getItem('token')

// Table columns configuration
const tableColumns = [
  { key: 'stt', label: 'STT', width: '80px' },
  { key: 'sizeName', label: 'Tên kích thước', minWidth: '200px', sortable: true },
  { key: 'actions', label: 'Hành động', width: '220px' }
]

// State
const sizes = ref([])
const isLoading = ref(false)
const searchKeyword = ref('')
const currentPage = ref(0)
const pageSize = ref(10)
const totalItems = ref(0)
const totalPages = ref(0)

// Modal state
const showCreateModal = ref(false)
const showEditModal = ref(false)
const newSize = ref({ sizeName: '' })
const editSize = ref({ sizeId: null, sizeName: '' })
const formErrors = ref({ name: '' })

// Fetch sizes with pagination and search
const fetchSizes = async () => {
  isLoading.value = true
  try {
    const res = await axios.get(
      `http://localhost:8080/api/admin/attributes/sizes?page=${currentPage.value}&size=${pageSize.value}&search=${searchKeyword.value}`,
      { headers: { Authorization: `Bearer ${token}` }, withCredentials: true }
    )

    sizes.value = res.data.content
    totalItems.value = res.data.totalElements
    totalPages.value = res.data.totalPages
    currentPage.value = res.data.number
  } catch (err) {
    iziToast.error({
      title: 'Lỗi',
      message: 'Không thể tải danh sách kích thước',
      position: 'topRight'
    })
  } finally {
    isLoading.value = false
  }
}

// Search handler
let searchTimeout
const handleSearch = (keyword) => {
  searchKeyword.value = keyword
  clearTimeout(searchTimeout)
  searchTimeout = setTimeout(() => {
    currentPage.value = 0
    fetchSizes()
  }, 300)
}

// Pagination
const changePage = (page) => {
  if (page >= 0 && page < totalPages.value) {
    currentPage.value = page
    fetchSizes()
  }
}

// Validation
const validateSizeForm = (form) => {
  formErrors.value.name = ''
  if (!form.sizeName || form.sizeName.trim() === '') {
    formErrors.value.name = 'Tên kích thước không được để trống'
    return false
  }
  return true
}

// Create
const openCreateModal = () => {
  newSize.value = { sizeName: '' }
  formErrors.value.name = ''
  showCreateModal.value = true
}

const closeCreateModal = () => {
  showCreateModal.value = false
  newSize.value = { sizeName: '' }
  formErrors.value.name = ''
}

const createSize = async () => {
  if (!validateSizeForm(newSize.value)) return

  try {
    await axios.post(
      'http://localhost:8080/api/admin/attributes/sizes',
      newSize.value,
      { headers: { Authorization: `Bearer ${token}` }, withCredentials: true }
    )

    iziToast.success({
      title: 'Thành công',
      message: 'Thêm kích thước thành công',
      position: 'topRight'
    })

    closeCreateModal()
    await fetchSizes()
  } catch (err) {
    iziToast.error({
      title: 'Lỗi',
      message: err.response?.data || 'Không thể thêm kích thước',
      position: 'topRight'
    })
  }
}

// Edit
const openEditModal = (size) => {
  editSize.value = { ...size }
  formErrors.value.name = ''
  showEditModal.value = true
}

const closeEditModal = () => {
  showEditModal.value = false
  editSize.value = { sizeId: null, sizeName: '' }
  formErrors.value.name = ''
}

const updateSize = async () => {
  if (!validateSizeForm(editSize.value)) return

  try {
    await axios.put(
      `http://localhost:8080/api/admin/attributes/sizes/${editSize.value.sizeId}`,
      editSize.value,
      { headers: { Authorization: `Bearer ${token}` }, withCredentials: true }
    )

    iziToast.success({
      title: 'Thành công',
      message: 'Cập nhật kích thước thành công',
      position: 'topRight'
    })

    closeEditModal()
    await fetchSizes()
  } catch (err) {
    iziToast.error({
      title: 'Lỗi',
      message: err.response?.data || 'Không thể cập nhật kích thước',
      position: 'topRight'
    })
  }
}

// Delete
const deleteSize = async (id) => {
  const result = await Swal.fire({
    title: 'Xác nhận xóa',
    text: 'Bạn có chắc chắn muốn xóa kích thước này?',
    icon: 'warning',
    showCancelButton: true,
    confirmButtonText: 'Xóa',
    cancelButtonText: 'Hủy',
    confirmButtonColor: '#ef4444',
    cancelButtonColor: '#6b7280'
  })

  if (result.isConfirmed) {
    try {
      await axios.delete(`http://localhost:8080/api/admin/attributes/sizes/${id}`, {
        headers: { Authorization: `Bearer ${token}` },
        withCredentials: true
      })

      iziToast.success({
        title: 'Thành công',
        message: 'Xóa kích thước thành công',
        position: 'topRight'
      })

      await fetchSizes()

      if (currentPage.value >= totalPages.value && totalPages.value > 0) {
        currentPage.value = totalPages.value - 1
        await fetchSizes()
      }
    } catch (err) {
      iziToast.error({
        title: 'Lỗi',
        message: err.response?.data || 'Không thể xóa kích thước',
        position: 'topRight'
      })
    }
  }
}

onMounted(() => {
  fetchSizes()
})
</script>

<style scoped>
/* Admin Standard Buttons */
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

/* Modal Backdrop */
.modal-backdrop {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  z-index: 9999;
  backdrop-filter: blur(2px);
}

.modal-dialog {
  width: 100%;
  max-width: 500px;
}

.modal-content {
  background: #FFFFFF;
  border-radius: 12px;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #E2E8F0;
}

.modal-header h3 {
  margin: 0;
  font-size: 20px;
  font-weight: 700;
  color: #0F172A;
}

.close-btn {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #F1F5F9;
  border: none;
  border-radius: 6px;
  color: #64748B;
  cursor: pointer;
  transition: all 0.15s ease;
}

.close-btn:hover {
  background: #E2E8F0;
  color: #334155;
}

.modal-body {
  padding: 24px;
}

.form-group {
  margin-bottom: 16px;
}

.form-label {
  display: block;
  margin-bottom: 8px;
  font-size: 14px;
  font-weight: 600;
  color: #334155;
}

.form-input {
  width: 100%;
  padding: 10px 14px;
  background: #FFFFFF;
  border: 1px solid #E2E8F0;
  border-radius: 8px;
  color: #0F172A;
  font-size: 14px;
  transition: all 0.15s ease;
}

.form-input:focus {
  outline: none;
  border-color: #94A3B8;
  box-shadow: 0 0 0 3px rgba(148, 163, 184, 0.1);
}

.form-input.is-invalid {
  border-color: #ef4444;
}

.error-text {
  display: block;
  margin-top: 6px;
  font-size: 13px;
  color: #ef4444;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 16px 24px;
  border-top: 1px solid #E2E8F0;
}
</style>
