import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/indexView.vue'
import Dashboard from '@/views/DashboardView.vue'
import Promotion from '@/views/PromotionView.vue'
import Discount from '@/views/DiscountView.vue'
import AdminLayout from '@/layouts/AdminLayout.vue'
import Review from '@/views/admin/ReviewView.vue'
import Order from '@/views/admin/OrderView.vue'
import Category from '@/views/CategoryView.vue'
import User from '@/views/UserView.vue'
import UserAddress from '@/views/admin/UserAddressView.vue'
import Product from '@/views/admin/ProductView.vue'
import Color from '@/views/admin/ColorView.vue'
import size from '@/views/admin/SizeView.vue'
import ProductView from '../views/ProductView.vue'
import LoginView from '../views/LoginView.vue'
import RegisterView from '../views/RegisterView.vue'
import OrderManagementView from '../views/OrderManagementView.vue'
import ReviewHistoryView from '../views/ReviewHistoryView.vue'
import CartView from '../views/CartView.vue'
import CheckOutView from '../views/CheckOutView.vue'
import ContactUsView from '../views/ContactUsView.vue'
import ProfileView from '../views/ProfileView.vue'
import AccountView from '../views/AccountView.vue'
import OrderDetailView from '@/views/OrderDetailView.vue'
import OrderDetailADminView from '@/views/admin/OrderDetailView.vue'
import ChangePasswordView from '../views/ChangePasswordView.vue'
import ProductDetailView from '../views/ProductDetailView.vue'
import AddressView from '../views/AddressView.vue'
import ProductVariantList from '@/components/admin/product/ProductVariantMain.vue'
import ProductPromotions from '@/components/admin/promotions/ProductPromotions.vue'
import InventoryView from '@/views/admin/InventoryView.vue'
import ListAddressView from '@/views/ListAddressView.vue'
import EditAddressView from '@/views/EditAddressView.vue'
import FavoriteView from '@/views/FavoriteView.vue'
import PaymentSuccess from '@/views/PaymentResult.vue'
import userOrder from '@/views/admin/UserOrderView.vue'
import ContactView from '@/views/ContactView.vue'
import FlashSaleView from '@/views/FlashSaleView.vue'
import FlashSaleDetailView from '@/views/FlashSaleDetailView.vue'
import { getProductDetail } from '@/api/ProductClient'
import ErrorView from '@/views/ErrorView.vue'
import { canAccessAdmin, isUserRole } from '@/utils/auth'
import PayOSPaymentSuccess from '@/components/user/PaymentSuccess.vue'
import PayOSPaymentFailed from '@/components/user/PaymentFailed.vue'
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/oauth2/success',
      name: 'Oauth2Success',
      component: () => import('../views/Oauth2SuccessView.vue'),
    },
    {
      path: '/',
      name: 'index',
      component: HomeView,
      meta: { title: 'Trang Chủ' }
    },
    {
      path: '/product',
      name: 'product',
      component: ProductView,
      meta: { title: 'Sản Phẩm' }
    },
    {
      path: '/flash-sales',
      name: 'FlashSales',
      component: FlashSaleView,
      meta: { title: 'Flash Sale' }
    },
    {
      path: '/flash-sale/:id',
      name: 'FlashSaleDetail',
      component: FlashSaleDetailView,
      meta: { title: 'Chi Tiết Flash Sale' }
    },
    {
      path: '/login',
      name: 'login',
      component: LoginView,
      meta: { title: 'Đăng Nhập' }
    },
    {
      path: '/register',
      name: 'register',
      component: RegisterView,
      meta: { title: 'Đăng Ký' }
    },
    {
      path: '/user/order-management',
      name: 'order-management',
      component: OrderManagementView,
      meta: { title: 'Quản Lý Đơn Hàng' }
    },
    {
      path: '/user/order-detail/:id',
      name: 'UserOrderDetail',
      component: OrderDetailView,
      meta: { title: 'Chi Tiết Đơn Hàng' }
    },
    {
      path: '/user/review-history',
      name: 'review-history',
      component: ReviewHistoryView,
      meta: { title: 'Lịch Sử Đánh Giá' }
    },
    {
      path: '/user/cart',
      name: 'cart',
      component: CartView,
      meta: { title: 'Giỏ Hàng' }
    },
    {
      path: '/user/checkout',
      name: 'checkout',
      component: CheckOutView,
      meta: { title: 'Thanh Toán' }
    },
    {
      path: '/payment-success',
      name: 'PaymentSuccess',
      component: PaymentSuccess,
      meta: { title: 'Thanh Toán Thành Công' }
    },
    {
      path: '/payment/success',
      name: 'PayOSPaymentSuccess',
      component: PayOSPaymentSuccess,
      meta: { title: 'Thanh Toán PayOS Thành Công' }
    },
    {
      path: '/payment/failed',
      name: 'PayOSPaymentFailed',
      component: PayOSPaymentFailed,
      meta: { title: 'Thanh Toán PayOS Thất Bại' }
    },
    {
      path: '/payment/cancelled',
      name: 'PayOSPaymentCancelled',
      component: PayOSPaymentFailed,
      meta: { title: 'Đã Hủy Thanh Toán' }
    },
    {
      path: '/payment/error',
      name: 'PayOSPaymentError',
      component: PayOSPaymentFailed,
      meta: { title: 'Lỗi Thanh Toán' }
    },
    {
      path: '/contact-us',
      name: 'contact-us',
      component: ContactUsView,
      meta: { title: 'Liên Hệ' }
    },
    {
      path: '/contact',
      name: 'contact',
      component: ContactView,
      meta: { title: 'Chính Sách' }
    },
    {
      path: '/user/profile',
      name: 'profile',
      component: ProfileView,
      meta: { title: 'Thông Tin Cá Nhân' }
    },
    {
      path: '/user/account',
      name: 'account',
      component: AccountView,
      meta: { title: 'Tài Khoản' }
    },
    {
      path: '/user/change-password',
      name: 'change-password',
      component: ChangePasswordView,
      meta: { title: 'Đổi Mật Khẩu' }
    },
    {
      path: '/product-detail/:id',
      name: 'product-detail',
      component: ProductDetailView,
      meta: { title: 'Chi Tiết Sản Phẩm' },
      beforeEnter: async (to) => {
        try {
          const productId = to.params.id
          const res = await getProductDetail(productId)

          // Nếu API trả null hoặc object rỗng
          if (res.data === null || Object.keys(res.data).length === 0) {
            return { name: 'NotFound' }
          }

          return true // Có dữ liệu -> cho vào trang chi tiết
        } catch {
          // Nếu lỗi mạng hoặc lỗi khác
          return { name: 'NotFound' }
        }
      }
    },
    {
      path: '/:pathMatch(.*)*',
      name: 'NotFound',
      component: ErrorView,
      meta: { title: 'Không Tìm Thấy Trang' }
    },
    {
      path: '/user/address',
      name: 'address',
      component: AddressView,
      meta: { title: 'Thêm Địa Chỉ' }
    },
    {
      path: '/user/listaddress',
      name: 'listaddress',
      component: ListAddressView,
      meta: { title: 'Danh Sách Địa Chỉ' }
    },
    {
      path: '/user/editaddress/:id',
      name: 'editaddress',
      component: EditAddressView,
      props: true,
      meta: { title: 'Chỉnh Sửa Địa Chỉ' }
    },
    {
      path: '/user/favorite',
      name: 'favorite',
      component: FavoriteView,
      props: true,
      meta: { title: 'Sản Phẩm Yêu Thích' }
    },
    {
      path: '/about',
      name: 'about',
      // route level code-splitting
      // this generates a separate chunk (About.[hash].js) for this route
      // which is lazy-loaded when the route is visited.
      component: () => import('../views/AboutView.vue'),
      meta: { title: 'Giới Thiệu' }
    },
    {
      path: '/logout',
      name: 'logout',
      beforeEnter: () => {
        localStorage.removeItem('token')
        localStorage.removeItem('role')
        localStorage.removeItem('user')
        localStorage.removeItem('chatMessages')
        localStorage.removeItem('editAddress')
        localStorage.removeItem('pendingOrder')
        localStorage.removeItem('orderNote')
        localStorage.removeItem('tokenExpiresAt')
        localStorage.removeItem('cartDetails')
        sessionStorage.removeItem('userProfileCache')
        sessionStorage.removeItem('headerCategoryCache')

        // Chuyển hướng đến trang login
        return '/login'
      },
    },

    {
      path: '/admin',
      component: AdminLayout,
      children: [
        {
          path: 'dashboard',
          name: 'Dashboard',
          component: Dashboard,
          meta: { title: 'Trang Quản Trị' }
        },
        {
          path: 'discount',
          name: 'Discount',
          component: Discount,
          meta: { title: 'Quản Lý Giảm Giá' }
        },
        {
          path: 'promotion',
          name: 'Promotion',
          component: Promotion,
          meta: { title: 'Quản Lý Khuyến Mãi' }
        },
        {
          path: 'review',
          name: 'AdminReview',
          component: Review,
          meta: { title: 'Quản Lý Đánh Giá' }
        },
        {
          path: 'product',
          name: 'Product',
          component: Product,
          meta: { title: 'Quản Lý Sản Phẩm' }
        },
        {
          path: 'attribute/colors',
          name: 'Color',
          component: Color,
          meta: { title: 'Quản Lý Màu Sắc' }
        },
        {
          path: 'attribute/sizes',
          name: 'size',
          component: size,
          meta: { title: 'Quản Lý Kích Thước' }
        },
        {
          path: 'product/:id/variants',
          name: 'ProductVariantList',
          component: ProductVariantList,
          meta: { title: 'Biến Thể Sản Phẩm' }
        },
        {
          path: 'ProductPromotions/:promotionId',
          name: 'ProductPromotions',
          component: ProductPromotions,
          meta: { title: 'Sản Phẩm Khuyến Mãi' }
        },
        {
          path: 'category',
          name: 'Category',
          component: Category,
          meta: { title: 'Quản Lý Danh Mục' }
        },
        {
          path: 'order',
          name: 'Order',
          component: Order,
          meta: { title: 'Quản Lý Đơn Hàng' }
        },
        {
          path: 'order/:orderId',
          name: 'OrderDetail',
          component: OrderDetailADminView,
          meta: { title: 'Chi Tiết Đơn Hàng' }
        },
        {
          path: 'users',
          name: 'Users',
          component: User,
          meta: { title: 'Quản Lý Người Dùng' }
        },
        {
          path: 'user',
          redirect: '/admin/users',
        },
        {
          path: 'users/order/:userId',
          name: 'userOrder',
          component: userOrder,
          meta: { title: 'Đơn Hàng Người Dùng' }
        },
        {
          path: '/admin/users/:id/addresses',
          name: 'UserAddress',
          component: UserAddress,
          meta: { title: 'Địa Chỉ Người Dùng' }
        },
        {
          path: 'inventory',
          name: 'Inventory',
          component: InventoryView,
          meta: { title: 'Quản Lý Tồn Kho' }
        },
        {
          path: 'flash-sales',
          name: 'FlashSaleManagement',
          component: () => import('@/views/admin/FlashSaleManagementView.vue'),
          meta: { title: 'Quản Lý Flash Sale' }
        },
        {
          path: 'flash-sales/:id/products',
          name: 'FlashSaleProductManagement',
          component: () => import('@/views/admin/FlashSaleProductManagementView.vue'),
          meta: { title: 'Sản Phẩm Flash Sale' }
        },
      ],
    },
  ],
  scrollBehavior() {
    return { top: 0, behavior: 'smooth' };
  }
})

// Hàm lấy role người dùng
function getUserRole() {
  try {
    return localStorage.getItem('role') ?? null
  } catch {
    return null
  }
}

// Hàm kiểm tra token hết hạn
function isTokenExpired() {
  const expiresAt = localStorage.getItem('tokenExpiresAt')
  return !expiresAt || Date.now() > Number(expiresAt)
}

// Navigation Guard kiểm tra phân quyền truy cập
router.beforeEach((to, from, next) => {
  const role = getUserRole()
  const isLoggedIn = role !== null && !isTokenExpired()

  // Nếu token hết hạn -> xóa localStorage và điều hướng đến login
  if (isTokenExpired()) {
    localStorage.removeItem('token')
    localStorage.removeItem('role')
    localStorage.removeItem('tokenExpiresAt')
    localStorage.removeItem('user')
  }

  // Chưa đăng nhập hoặc token hết hạn
  if (!isLoggedIn) {
    if (to.path.startsWith('/admin') || to.path.startsWith('/user')) {
      return next({
        path: '/login',
        query: { redirect: to.fullPath }, // Gửi thông tin redirect qua URL
      });
    } else {
      return next();
    }
  }


  if (to.path.startsWith('/admin') && !canAccessAdmin(role)) {
    return next('/')
  }

  if (to.path.startsWith('/user') && canAccessAdmin(role) && to.path !== '/user/profile') {
    return next()
  }

  if (isUserRole(role) && to.path.startsWith('/admin')) {
    return next('/')
  }

  next() // Hợp lệ, cho phép vào
})
export default router
