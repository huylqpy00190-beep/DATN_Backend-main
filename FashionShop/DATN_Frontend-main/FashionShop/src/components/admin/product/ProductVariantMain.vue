<script setup>
import { ref, onMounted, computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import { getProductById } from "@/api/adminProductAPI";
import axios from "axios";
import Swal from "sweetalert2";
import iziToast from "izitoast";
import "izitoast/dist/css/iziToast.min.css";

const route = useRoute();
const router = useRouter();
const productId = route.params.id;
const token = localStorage.getItem("token") || "";

const variants = ref([]);
const colors = ref([]);
const sizes = ref([]);
const errorMessage = ref("");
const showModal = ref(false);
const isEdit = ref(false);
const currentVariantId = ref(null);
const productName = ref("");
const totalStock = ref(0);
const filterColorId = ref("");
const filterSizeId = ref("");

const filteredVariants = computed(() => {
  return variants.value.filter((v) => {
    const matchColor = filterColorId.value ? v.colorId === filterColorId.value : true;
    const matchSize = filterSizeId.value ? v.sizeId === filterSizeId.value : true;
    return matchColor && matchSize;
  });
});

const variant = ref({
  colorId: "",
  sizeId: "",
  price: null,
  stock: 0,
  images: [],  // ← THAY ĐỔI: từ image -> images (array)
  imageName: "",
});

const previewImages = ref([]);  // ← THAY ĐỔI: từ previewImage -> previewImages (array)

const fieldErrors = ref({
  colorId: "",
  sizeId: "",
  price: "",
  stock: "",
  image: "",
});

// Fetch list
const fetchVariants = async () => {
  try {
    const response = await axios.get(
      `http://localhost:8080/api/admin/products/${productId}/variants`,
      {
        headers: { Authorization: `Bearer ${token}` },
      }
    );

    console.log('🔍 API /products/${productId}/variants response:', response.data);

    const sortedVariants = response.data.sort(
      (a, b) => b.productVariantId - a.productVariantId
    );
    variants.value = sortedVariants;

    // 👉 Tính tổng tồn kho
    totalStock.value = sortedVariants.reduce((acc, cur) => acc + cur.stock, 0);

    console.log('📊 Total stock:', totalStock.value);
    console.log('📦 Variants:', sortedVariants.map(v => ({ id: v.productVariantId, stock: v.stock })));
  } catch (error) {
    console.error("Lỗi khi fetch biến thể:", error);
    iziToast.error({
      title: "Lỗi",
      message: "Không thể tải danh sách biến thể",
      position: "topRight",
    });
  }
};

const fetchProductInfo = async () => {
  try {
    const productData = await getProductById(productId);
    productName.value = productData.name;
  } catch (error) {
    console.error("Không thể tải tên sản phẩm", error);
    iziToast.error({
      title: "Lỗi",
      message: "Không thể tải thông tin sản phẩm",
      position: "topRight",
    });
  }
};

const fetchColorsAndSizes = async () => {
  try {
    const [colorRes, sizeRes] = await Promise.all([
      axios.get("http://localhost:8080/api/admin/colors", {
        headers: { Authorization: `Bearer ${token}` },
      }),
      axios.get("http://localhost:8080/api/admin/sizes", {
        headers: { Authorization: `Bearer ${token}` },
      }),
    ]);
    colors.value = colorRes.data;
    sizes.value = sizeRes.data;
  } catch {
    iziToast.error({
      title: "Lỗi",
      message: "Không thể tải màu sắc và size",
      position: "topRight",
    });
  }
};

// Modal actions
const openAddModal = () => {
  resetVariant();
  isEdit.value = false;
  showModal.value = true;
};

const openEditModal = async (id) => {
  isEdit.value = true;
  currentVariantId.value = id;
  resetFieldErrors();

  try {
    const { data } = await axios.get(
      `http://localhost:8080/api/admin/product-variants/${id}`,
      {
        headers: { Authorization: `Bearer ${token}` },
      }
    );
    console.log('🔍 Backend trả về:', data);
    console.log('📷 imageUrls:', data.imageUrls);

    variant.value = {
      colorId: data.colorId ?? "",
      sizeId: data.sizeId ?? "",
      price: data.price,
      stock: data.stock,
      images: [],
      imageName: data.imageName,
      imageUrls: data.imageUrls || [],  // ← THÊM: Lấy danh sách 3 ảnh hiện tại
    };
    previewImages.value = [];
    showModal.value = true;
  } catch {
    iziToast.error({
      title: "Lỗi",
      message: "Không thể tải dữ liệu biến thể",
      position: "topRight",
    });
  }
};

const closeModal = () => {
  showModal.value = false;
};

const resetVariant = () => {
  variant.value = {
    colorId: "",
    sizeId: "",
    price: null,
    stock: 0,
    images: [],  // ← THAY ĐỔI
    imageName: "",
  };
  previewImages.value = [];  // ← THAY ĐỔI
  resetFieldErrors();
};

const clearFieldError = (field) => {
  fieldErrors.value[field] = "";
};

const resetFieldErrors = () => {
  for (const key in fieldErrors.value) fieldErrors.value[key] = "";
};

const handleImageChange = (e) => {
  const files = Array.from(e.target.files);

  // Giới hạn tối đa 3 ảnh
  if (files.length > 3) {
    iziToast.warning({
      title: "Cảnh báo",
      message: "Chỉ được chọn tối đa 3 ảnh!",
      position: "topRight",
    });
    variant.value.images = files.slice(0, 3);
  } else {
    variant.value.images = files;
  }

  // Tạo preview cho mỗi ảnh
  previewImages.value = [];
  variant.value.images.forEach((file) => {
    const reader = new FileReader();
    reader.onload = (event) => {
      previewImages.value.push(event.target.result);
    };
    reader.readAsDataURL(file);
  });
};

// ← THÊM: Function xóa ảnh preview
const removeImage = (index) => {
  const filesArray = Array.from(variant.value.images);
  filesArray.splice(index, 1);
  variant.value.images = filesArray;
  previewImages.value.splice(index, 1);
};

// Submit form
const handleSubmit = async () => {
  resetFieldErrors();

  const formData = new FormData();
  formData.append("productId", productId);
  formData.append("colorId", variant.value.colorId);
  formData.append("sizeId", variant.value.sizeId);
  formData.append("price", variant.value.price || "");
  formData.append("stock", variant.value.stock);

  // ← THAY ĐỔI: Thêm nhiều ảnh
  if (variant.value.images && variant.value.images.length > 0) {
    variant.value.images.forEach((file) => {
      formData.append("images", file);
    });
  }

  const url = isEdit.value
    ? `http://localhost:8080/api/admin/product-variants/update/${currentVariantId.value}`
    : `http://localhost:8080/api/admin/product-variants`;

  const method = isEdit.value ? "put" : "post";

  try {
    await axios[method](url, formData, {
      headers: {
        Authorization: `Bearer ${token}`,
        "Content-Type": "multipart/form-data",
      },
    });

    iziToast.success({
      title: "Thành công",
      message: isEdit.value ? "Cập nhật biến thể thành công" : "Thêm biến thể thành công",
      position: "topRight",
    });

    closeModal();
    fetchVariants();
  } catch (error) {
    const msg = error.response?.data;
    if (typeof msg === "string" && msg.includes("Lỗi dữ liệu:")) {
      const lines = msg.replace("Lỗi dữ liệu:", "").trim().split("\n");
      for (const line of lines) {
        const [field, err] = line.split(":").map((s) => s.trim());
        if (fieldErrors.value[field] !== undefined) {
          fieldErrors.value[field] = err;
        }
      }
    } else {
      iziToast.error({
        title: "Lỗi hệ thống",
        message: msg || "Đã xảy ra lỗi không xác định",
        position: "topRight",
      });
    }
  }
};

const deleteVariant = async (variantId) => {
  const result = await Swal.fire({
    title: "Bạn chắc chắn?",
    text: "Biến thể sẽ bị xoá vĩnh viễn!",
    icon: "warning",
    showCancelButton: true,
    confirmButtonText: "Xoá",
    cancelButtonText: "Huỷ",
    confirmButtonColor: "#d33",
    cancelButtonColor: "#3085d6",
  });

  if (!result.isConfirmed) return;

  try {
    await axios.delete(`http://localhost:8080/api/admin/product-variants/${variantId}`, {
      headers: { Authorization: `Bearer ${token}` },
    });

    iziToast.success({
      title: "Thành công",
      message: "Đã xoá biến thể thành công",
      position: "topRight",
    });

    fetchVariants();
  } catch (error) {
    iziToast.error({
      title: "Lỗi",
      message: "Không thể xoá biến thể",
      position: "topRight",
    });
  }
};

const clearFilters = () => {
  filterColorId.value = "";
  filterSizeId.value = "";
};

const handleBack = () => {
  router.push("/admin/product");
};

onMounted(async () => {
  await fetchProductInfo();
  await fetchColorsAndSizes();
  await fetchVariants();
});
</script>

<template>
  <div class="container py-5">
    <div class="card p-4">
      <div class="d-flex justify-content-between align-items-center mb-4">
        <h2 class="text-dark fw-bold fs-4 mb-3">
          📦 Biến thể của sản phẩm <span class="text-danger">{{ productName }}</span> (ID:
          {{ productId }})
        </h2>
        <div class="d-flex align-items-center flex-wrap gap-3">
          <button class="btn btn-primary" @click="openAddModal">
            <i class="bi bi-plus-circle"></i>Thêm biến thể
          </button>
        </div>
      </div>

      <div v-if="errorMessage" class="alert alert-danger">{{ errorMessage }}</div>
      <div class="row g-3 mb-3">
        <div class="col-md-3">
          <label class="form-label text-dark">Tìm kiếm màu</label>
          <div class="admin-search-box">
            <select class="admin-select" v-model="filterColorId">
              <option value="">Tất cả màu</option>
              <option v-for="color in colors" :key="color.colorId" :value="color.colorId">
                {{ color.colorName }}
              </option>
            </select>
          </div>
        </div>
        <div class="col-md-3">
          <label class="form-label text-dark">Tìm kiếm kích thước</label>
          <div class="admin-search-box">
            <select class="admin-select" v-model="filterSizeId">
              <option value="">Tất cả kích thước</option>
              <option v-for="size in sizes" :key="size.sizeId" :value="size.sizeId">
                {{ size.sizeName }}
              </option>
            </select>
          </div>
        </div>
      </div>
      <!-- <div class="row mb-3">
        <div class="col-12 d-flex gap-2">
          <button class="btn btn-secondary" @click="clearFilters">
            Xóa tất cả bộ lọc
          </button>
        </div>
      </div> -->
      <!-- Thống kê -->
      <div class="mb-3 d-flex flex-wrap gap-2">
        <span
          class="badge fs-6 shadow-sm d-flex align-items-center gap-2 text-white"
          style="background: linear-gradient(135deg, #17a2b8, #0d6efd)"
        >
          <i class="bi bi-calculator-fill fs-5"></i>
          <strong
            >Tổng tồn kho: <strong class="text-warning">{{ totalStock }}</strong></strong
          >
        </span>
      </div>

      <div class="table-responsive">
        <table class="table table-hover align-middle custom-table">
          <thead>
            <tr>
              <th>STT</th>
              <th style="min-width: 250px;">Ảnh</th>
              <th>Màu</th>
              <th>Size</th>
              <th>Giá</th>
              <th>Tồn kho</th>
              <th>Hành động</th>
            </tr>
          </thead>
          <tbody>
            <tr
              v-for="(variant, index) in filteredVariants"
              :key="variant.productVariantId"
            >
              <td>{{ index + 1 }}</td>
              <td>
                <!-- Hiển thị 3 ảnh nếu có imageUrls -->
                <div v-if="variant.imageUrls && variant.imageUrls.length > 0" class="d-flex gap-2 align-items-center flex-wrap">
                  <div
                    v-for="(imageUrl, imgIndex) in variant.imageUrls"
                    :key="imgIndex"
                    class="position-relative"
                  >
                    <img
                      :src="`http://localhost:8080/images/${imageUrl}`"
                      width="60"
                      height="60"
                      style="object-fit: cover; border-radius: 4px;"
                      class="border"
                    />
                    <span
                      v-if="imgIndex === 0"
                      class="badge bg-success position-absolute"
                      style="font-size: 9px; top: 2px; left: 2px;"
                    >
                      Chính
                    </span>
                  </div>
                </div>
                <!-- Fallback: Hiển thị 1 ảnh cũ -->
                <img
                  v-else-if="variant.imageName"
                  :src="`http://localhost:8080/images/${variant.imageName}`"
                  width="60"
                  height="60"
                  style="object-fit: cover; border-radius: 4px;"
                  class="border"
                />
                <span v-else class="text-muted">Không có ảnh</span>
              </td>
              <td>{{ variant.colorName }}</td>
              <td>{{ variant.sizeName || "Không có" }}</td>
              <td>{{ variant.price.toLocaleString() }}đ</td>
              <td>{{ variant.stock }}</td>
              <td>
                <button
                  class="btn btn-sm btn-warning me-1"
                  @click="openEditModal(variant.productVariantId)"
                >
                  <i class="bi bi-pencil-square"></i> Sửa
                </button>
                <button
                  class="btn btn-sm btn-danger text-white"
                  @click="deleteVariant(variant.productVariantId)"
                >
                  <i class="bi bi-trash"></i> Xoá
                </button>
              </td>
            </tr>
            <tr v-if="variants.length === 0">
              <td colspan="7" class="text-center text-muted fs-5 py-4">
                <i class="bi bi-exclamation-triangle-fill text-warning me-2"></i>
                Không có biến thể nào được tìm thấy.
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <div class="d-flex justify-content-end mt-3">
      <button class="btn btn-link text-primary" @click="handleBack">Quay về</button>
    </div>

    <!-- Modal Form -->
    <div
      v-if="showModal"
      class="modal fade show d-block"
      tabindex="-1"
      style="background: rgba(0, 0, 0, 0.5)"
    >
      <div class="modal-dialog modal-lg">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title">
              {{ isEdit ? "Cập nhật" : "Thêm" }} biến thể sản phẩm #{{ productId }}
            </h5>
            <button class="btn-close" @click="closeModal"></button>
          </div>
          <div class="modal-body">
            <form @submit.prevent="handleSubmit" class="row g-3">
              <div class="col-md-6">
                <label class="form-label">Màu sắc</label>
                <select
                  class="form-select"
                  v-model="variant.colorId"
                  @change="clearFieldError('colorId')"
                >
                  <option value="">-- Chọn màu --</option>
                  <option
                    v-for="color in colors"
                    :key="color.colorId"
                    :value="color.colorId"
                  >
                    {{ color.colorName }}
                  </option>
                </select>
                <div class="text-danger small">{{ fieldErrors.colorId }}</div>
              </div>

              <div class="col-md-6">
                <label class="form-label">Size</label>
                <select
                  class="form-select"
                  v-model="variant.sizeId"
                  @change="clearFieldError('sizeId')"
                >
                  <option value="">-- Không có --</option>
                  <option v-for="size in sizes" :key="size.sizeId" :value="size.sizeId">
                    {{ size.sizeName }}
                  </option>
                </select>
                <div class="text-danger small">{{ fieldErrors.sizeId }}</div>
              </div>

              <div class="col-md-6">
                <label class="form-label">Giá</label>
                <input
                  type="number"
                  class="form-control"
                  v-model="variant.price"
                  @input="clearFieldError('price')"
                />

                <div class="text-danger small">{{ fieldErrors.price }}</div>
              </div>

              <div class="col-md-6">
                <label class="form-label">Tồn kho</label>
                <input
                  type="number"
                  class="form-control"
                  v-model="variant.stock"
                  @input="clearFieldError('stock')"
                />

                <div class="text-danger small">{{ fieldErrors.stock }}</div>
              </div>

              <div class="col-md-12">
                <label class="form-label">Ảnh (tối đa 3 ảnh)</label>
                <input
                  type="file"
                  class="form-control"
                  multiple
                  accept="image/*"
                  @change="
                    (e) => {
                      handleImageChange(e);
                      clearFieldError('image');
                    }
                  "
                />

                <div class="text-danger small">{{ fieldErrors.image }}</div>

                <!-- Preview 3 ảnh -->
                <div v-if="previewImages.length > 0" class="mt-3">
                  <p class="mb-2">Ảnh xem trước:</p>
                  <div class="d-flex gap-2 flex-wrap">
                    <div
                      v-for="(preview, index) in previewImages"
                      :key="index"
                      class="position-relative"
                      style="width: 100px; height: 100px;"
                    >
                      <img
                        :src="preview"
                        class="img-thumbnail w-100 h-100"
                        style="object-fit: cover;"
                      />
                      <button
                        type="button"
                        class="btn btn-danger btn-sm position-absolute top-0 end-0"
                        style="padding: 2px 6px; font-size: 12px;"
                        @click="removeImage(index)"
                      >
                        <i class="bi bi-x"></i>
                      </button>
                      <span
                        v-if="index === 0"
                        class="badge bg-primary position-absolute bottom-0 start-0"
                        style="font-size: 10px;"
                      >
                        Ảnh chính
                      </span>
                    </div>
                  </div>
                </div>

                <!-- Hiển thị ảnh hiện tại khi edit (nếu không có preview) -->
                <div v-else-if="isEdit && variant.imageUrls && variant.imageUrls.length > 0" class="mt-3">
                  <p class="mb-2">Ảnh hiện tại ({{ variant.imageUrls.length }} ảnh):</p>
                  <div class="d-flex gap-2 flex-wrap">
                    <div
                      v-for="(imageUrl, index) in variant.imageUrls"
                      :key="index"
                      class="position-relative"
                      style="width: 100px; height: 100px;"
                    >
                      <img
                        :src="`http://localhost:8080/images/${imageUrl}`"
                        class="img-thumbnail w-100 h-100"
                        style="object-fit: cover;"
                      />
                      <span
                        v-if="index === 0"
                        class="badge bg-success position-absolute bottom-0 start-0"
                        style="font-size: 10px;"
                      >
                        Ảnh chính
                      </span>
                    </div>
                  </div>
                  <small class="text-muted d-block mt-2">
                    <i class="bi bi-info-circle"></i>
                    Chọn ảnh mới để thay thế
                  </small>
                </div>

                <!-- Fallback: Hiển thị ảnh cũ nếu không có imageUrls -->
                <div v-else-if="isEdit && variant.imageName" class="mt-3">
                  <p class="mb-2">Ảnh hiện tại:</p>
                  <img
                    :src="`http://localhost:8080/images/${variant.imageName}`"
                    width="100"
                    class="img-thumbnail"
                  />
                </div>
              </div>

              <div class="col-12 d-flex justify-content-end">
                <button class="btn btn-secondary me-2" type="button" @click="closeModal">
                  Hủy
                </button>
                <button class="btn btn-success" type="submit">
                  {{ isEdit ? "Cập nhật" : "Thêm mới" }}
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
table th,
table td {
  vertical-align: middle;
  text-align: center;
}

/* Fix table header - white background, black text */
table thead th {
  color: #212529 !important;
  background-color: #ffffff !important;
}

/* Fix table body text color */
table tbody td {
  color: #212529 !important;
}
</style>
