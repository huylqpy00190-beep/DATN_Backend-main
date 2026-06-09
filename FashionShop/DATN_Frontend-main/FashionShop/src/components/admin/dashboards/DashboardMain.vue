<script setup>
import { ref, onMounted } from "vue";
import axios from "axios";
import { Chart, registerables } from "chart.js";

Chart.register(...registerables);

const token = localStorage.getItem("token");

const stats = ref({
  totalUsers: 0,
  totalCategories: 0,
  totalProducts: 0,
  totalOrders: 0,
  totalReviews: 0,
  totalRevenue: 0,
});

const monthlyRevenue = ref([]);
const monthlyUserRegistrations = ref([]);

const formatRevenue = (value) => {
  if (value >= 1000000000) {
    return (value / 1000000000).toFixed(1) + 'B₫';
  } else if (value >= 1000000) {
    return (value / 1000000).toFixed(1) + 'M₫';
  } else if (value >= 1000) {
    return (value / 1000).toFixed(0) + 'K₫';
  }
  return value.toLocaleString("vi-VN") + '₫';
};

const fetchDashboardStats = async () => {
  try {
    const res = await axios.get("/api/admin/dashboard/stats", {
      headers: { Authorization: `Bearer ${token}` },
    });
    stats.value = res.data;
  } catch (error) {
    console.error("Lỗi khi lấy dữ liệu thống kê:", error);
  }
};

const fetchMonthlyRevenue = async () => {
  try {
    const res = await axios.get("/api/admin/dashboard/stats/monthly-revenue", {
      headers: { Authorization: `Bearer ${token}` },
    });
    monthlyRevenue.value = res.data;
    drawRevenueChart();
  } catch (error) {
    console.error("Lỗi khi lấy doanh thu theo tháng:", error);
  }
};

const fetchMonthlyUserRegistrations = async () => {
  try {
    const res = await axios.get("/api/admin/dashboard/stats/monthly-user-registrations", {
      headers: { Authorization: `Bearer ${token}` },
    });
    monthlyUserRegistrations.value = res.data;
    drawUserChart();
  } catch (error) {
    console.error("Lỗi khi lấy thống kê người dùng theo tháng:", error);
  }
};

onMounted(() => {
  fetchDashboardStats();
  fetchMonthlyRevenue();
  fetchMonthlyUserRegistrations();
});

let userChart = null;

const drawUserChart = () => {
  const ctx = document.getElementById("userChart");
  if (!ctx) return;

  if (userChart) {
    userChart.destroy();
  }

  const labels = monthlyUserRegistrations.value.map((item) => item.monthYear);
  const data = monthlyUserRegistrations.value.map((item) => item.userCount);

  userChart = new Chart(ctx, {
    type: "line",
    data: {
      labels,
      datasets: [
        {
          label: "Người dùng đăng ký",
          data,
          backgroundColor: "rgba(26, 26, 26, 0.05)",
          borderColor: "#1a1a1a",
          borderWidth: 2,
          tension: 0.4,
          fill: true,
          pointBackgroundColor: "#1a1a1a",
          pointBorderColor: "#ffffff",
          pointBorderWidth: 2,
          pointRadius: 4,
          pointHoverRadius: 6,
          pointHoverBackgroundColor: "#1a1a1a",
          pointHoverBorderColor: "#ffffff",
        },
      ],
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      plugins: {
        legend: {
          display: false,
        },
        tooltip: {
          backgroundColor: "#1a1a1a",
          titleColor: "#ffffff",
          bodyColor: "#ffffff",
          padding: 12,
          borderColor: "#1a1a1a",
          borderWidth: 1,
          displayColors: false,
          callbacks: {
            label: (context) => `${context.raw.toLocaleString("vi-VN")} người`,
          },
        },
      },
      scales: {
        y: {
          beginAtZero: true,
          ticks: {
            precision: 0,
            color: "#666666",
            font: {
              size: 12,
              weight: 500,
            },
          },
          grid: {
            color: "#f0f0f0",
            drawBorder: false,
          },
        },
        x: {
          ticks: {
            color: "#666666",
            font: {
              size: 12,
              weight: 500,
            },
          },
          grid: {
            display: false,
          },
        },
      },
    },
  });
};

const drawRevenueChart = () => {
  const ctx = document.getElementById("myChart2");
  if (!ctx) return;

  const allMonths = Array.from({ length: 12 }, (_, i) => i + 1);
  const revenueMap = Object.fromEntries(monthlyRevenue.value.map(item => [item.month, item.revenue]));
  const data = allMonths.map(month => revenueMap[month] || 0);

  new Chart(ctx, {
    type: "line",
    data: {
      labels: allMonths.map(m => `Tháng ${m}`),
      datasets: [{
        label: "Doanh thu (VNĐ)",
        data,
        backgroundColor: "rgba(26, 26, 26, 0.05)",
        borderColor: "#1a1a1a",
        borderWidth: 2,
        tension: 0.4,
        fill: true,
        pointBackgroundColor: "#1a1a1a",
        pointBorderColor: "#ffffff",
        pointBorderWidth: 2,
        pointRadius: 4,
        pointHoverRadius: 6,
        pointHoverBackgroundColor: "#1a1a1a",
        pointHoverBorderColor: "#ffffff",
      }],
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      plugins: {
        legend: {
          display: false,
        },
        tooltip: {
          backgroundColor: "#1a1a1a",
          titleColor: "#ffffff",
          bodyColor: "#ffffff",
          padding: 12,
          borderColor: "#1a1a1a",
          borderWidth: 1,
          displayColors: false,
          callbacks: {
            label: (context) => `${context.raw.toLocaleString("vi-VN")} VNĐ`,
          },
        },
      },
      scales: {
        y: {
          beginAtZero: true,
          ticks: {
            color: "#666666",
            font: {
              size: 12,
              weight: 500,
            },
            callback: (value) => value.toLocaleString("vi-VN"),
          },
          grid: {
            color: "#f0f0f0",
            drawBorder: false,
          },
        },
        x: {
          ticks: {
            color: "#666666",
            font: {
              size: 12,
              weight: 500,
            },
          },
          grid: {
            display: false,
          },
        },
      },
    },
  });
};
</script>
<template>
  <div class="dashboard-container">
    <!-- Header Section -->
    <div class="dashboard-header">
      <div class="header-content">
        <h1 class="dashboard-title">Dashboard</h1>
        <p class="dashboard-subtitle">Tổng quan hệ thống quản trị B'Lex</p>
      </div>
    </div>

    <!-- Statistics Cards - Top Row -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon">
          <i class="bi bi-star-fill"></i>
        </div>
        <div class="stat-content">
          <p class="stat-label">Đánh giá</p>
          <h3 class="stat-value">{{ stats.totalReviews }}</h3>
          <span class="stat-desc">Tổng đánh giá sản phẩm</span>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon">
          <i class="bi bi-grid-3x3-gap-fill"></i>
        </div>
        <div class="stat-content">
          <p class="stat-label">Danh mục</p>
          <h3 class="stat-value">{{ stats.totalCategories }}</h3>
          <span class="stat-desc">Các loại sản phẩm</span>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon">
          <i class="bi bi-people-fill"></i>
        </div>
        <div class="stat-content">
          <p class="stat-label">Người dùng</p>
          <h3 class="stat-value">{{ stats.totalUsers }}</h3>
          <span class="stat-desc">Tổng người dùng</span>
        </div>
      </div>
    </div>

    <!-- Main Stats Cards - Bottom Row -->
    <div class="main-stats-grid">
      <div class="main-stat-card">
        <div class="main-stat-icon">
          <i class="bi bi-receipt"></i>
        </div>
        <div class="main-stat-content">
          <h2 class="main-stat-value">{{ stats.totalOrders }}</h2>
          <p class="main-stat-label">Đơn hàng</p>
        </div>
      </div>

      <div class="main-stat-card">
        <div class="main-stat-icon">
          <i class="bi bi-box-seam"></i>
        </div>
        <div class="main-stat-content">
          <h2 class="main-stat-value">{{ stats.totalProducts }}</h2>
          <p class="main-stat-label">Sản phẩm</p>
        </div>
      </div>

      <div class="main-stat-card">
        <div class="main-stat-icon">
          <i class="bi bi-currency-dollar"></i>
        </div>
        <div class="main-stat-content">
          <h2 class="main-stat-value">{{ formatRevenue(stats.totalRevenue) }}</h2>
          <p class="main-stat-label">Doanh thu</p>
        </div>
      </div>
    </div>

    <!-- Charts Section -->
    <div class="charts-grid">
      <div class="chart-card">
        <div class="chart-header">
          <h3 class="chart-title">Người dùng đăng ký</h3>
          <span class="chart-subtitle">Theo tháng</span>
        </div>
        <div class="chart-body">
          <canvas id="userChart"></canvas>
        </div>
      </div>

      <div class="chart-card">
        <div class="chart-header">
          <h3 class="chart-title">Doanh thu</h3>
          <span class="chart-subtitle">Theo tháng</span>
        </div>
        <div class="chart-body">
          <canvas id="myChart2"></canvas>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.dashboard-container {
  max-width: 1400px;
  margin: 0 auto;
}

/* Header */
.dashboard-header {
  margin-bottom: 32px;
}

.header-content {
  background: #ffffff;
  padding: 32px 40px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  border: 1px solid #e5e5e5;
}

.dashboard-title {
  font-size: 32px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0 0 8px 0;
  letter-spacing: -0.5px;
}

.dashboard-subtitle {
  font-size: 15px;
  color: #666666;
  margin: 0;
  font-weight: 500;
}

/* Stats Grid - Top Row */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 24px;
  margin-bottom: 24px;
}

.stat-card {
  background: #ffffff;
  border-radius: 12px;
  padding: 28px;
  display: flex;
  align-items: flex-start;
  gap: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid #e5e5e5;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
  border-color: #1a1a1a;
}

.stat-icon {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  flex-shrink: 0;
  background: #1a1a1a;
  color: #ffffff;
}

.stat-content {
  flex: 1;
}

.stat-label {
  font-size: 13px;
  color: #666666;
  margin: 0 0 8px 0;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.stat-value {
  font-size: 36px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0 0 6px 0;
  line-height: 1;
}

.stat-desc {
  font-size: 14px;
  color: #999999;
  font-weight: 500;
}

/* Main Stats Grid - Bottom Row */
.main-stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 24px;
  margin-bottom: 32px;
}

.main-stat-card {
  background: #ffffff;
  border-radius: 12px;
  padding: 32px;
  display: flex;
  align-items: center;
  gap: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid #e5e5e5;
  position: relative;
  overflow: hidden;
}

.main-stat-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: #1a1a1a;
}

.main-stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
  border-color: #1a1a1a;
}

.main-stat-icon {
  width: 72px;
  height: 72px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  flex-shrink: 0;
  background: #f8f8f8;
  color: #1a1a1a;
  border: 1px solid #e5e5e5;
  transition: all 0.3s ease;
}

.main-stat-card:hover .main-stat-icon {
  transform: scale(1.1);
  background: #1a1a1a;
  color: #ffffff;
  border-color: #1a1a1a;
}

.main-stat-content {
  flex: 1;
}

.main-stat-value {
  font-size: 42px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0 0 8px 0;
  line-height: 1;
}

.main-stat-label {
  font-size: 15px;
  color: #666666;
  margin: 0;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

/* Charts Grid */
.charts-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(500px, 1fr));
  gap: 24px;
}

.chart-card {
  background: #ffffff;
  border-radius: 12px;
  padding: 28px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  border: 1px solid #e5e5e5;
  transition: all 0.3s ease;
}

.chart-card:hover {
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
  border-color: #1a1a1a;
}

.chart-header {
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 2px solid #f5f5f5;
}

.chart-title {
  font-size: 20px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0 0 6px 0;
}

.chart-subtitle {
  font-size: 13px;
  color: #999999;
  font-weight: 500;
}

.chart-body {
  position: relative;
  height: 320px;
}

.chart-body canvas {
  max-height: 320px;
}

/* Responsive */
@media (max-width: 1200px) {
  .charts-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .dashboard-header {
    margin-bottom: 24px;
  }

  .header-content {
    padding: 24px 28px;
  }

  .dashboard-title {
    font-size: 26px;
  }

  .dashboard-subtitle {
    font-size: 14px;
  }

  .stats-grid,
  .main-stats-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }

  .stat-card,
  .main-stat-card {
    padding: 20px;
  }

  .stat-value {
    font-size: 28px;
  }

  .main-stat-value {
    font-size: 32px;
  }

  .chart-card {
    padding: 20px;
  }

  .chart-body {
    height: 280px;
  }
}

@media (max-width: 576px) {
  .stat-icon {
    width: 56px;
    height: 56px;
    font-size: 24px;
  }

  .main-stat-icon {
    width: 64px;
    height: 64px;
    font-size: 28px;
  }

  .stat-value {
    font-size: 24px;
  }

  .main-stat-value {
    font-size: 28px;
  }
}
</style>
