import './assets/css/main.css'
import './assets/css/flash-sale.css'

import { createApp } from 'vue';
import App from './App.vue';
import router from './router';
import Toast, { POSITION } from 'vue-toastification';
import 'vue-toastification/dist/index.css';

import 'bootstrap/dist/css/bootstrap.min.css';
import 'bootstrap';
import 'bootstrap-icons/font/bootstrap-icons.css';
import 'bootstrap/dist/js/bootstrap.bundle.min.js';
import '@fortawesome/fontawesome-free/css/all.min.css';
import 'swiper/css';
import 'swiper/css/navigation';
import 'swiper/css/pagination';
import 'swiper/css/effect-fade';


const app = createApp(App);
app.use(router);
app.use(Toast, {
  position: POSITION.TOP_CENTER,
  timeout: 2000,
  closeOnClick: true,
  pauseOnHover: true,
  draggable: true,
  hideProgressBar: false,
});

// Đảm bảo favicon luôn được load đúng
router.afterEach((to) => {
  // Cập nhật title - chỉ hiển thị tên thương hiệu
  document.title = "B'Lex - Thời Trang Cao Cấp";

  // Đảm bảo favicon luôn tồn tại (sử dụng PNG với nền trong suốt)
  let link = document.querySelector("link[rel*='icon'][type='image/png']");
  if (!link) {
    link = document.createElement('link');
    link.rel = 'icon';
    link.type = 'image/png';
    link.sizes = '32x32';
    document.head.appendChild(link);
  }
  // Thêm version query để force reload và tránh cache
  link.href = '/favicon.png?v=' + Date.now();
});

app.mount('#app');
