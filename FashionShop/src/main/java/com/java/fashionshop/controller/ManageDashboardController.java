package com.java.fashionshop.controller;

import com.java.fashionshop.dto.DashboardStatsDTO;
import com.java.fashionshop.enums.UserRole;
import com.java.fashionshop.jpa.JpaCategory;
import com.java.fashionshop.jpa.JpaOrder;
import com.java.fashionshop.jpa.JpaProduct;
import com.java.fashionshop.jpa.JpaReview;
import com.java.fashionshop.jpa.JpaUser;
import com.java.fashionshop.services.DashboardService;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
@RequiredArgsConstructor
public class ManageDashboardController {
	@Autowired
	private JpaOrder orderRepository;

	private final JpaUser jpaUser;
	private final JpaCategory jpaCategory;
	private final JpaProduct jpaProduct;
	private final JpaOrder jpaOrder;
	private final JpaReview jpaReview;
	private final DashboardService dashboardService;

	@GetMapping("/dashboard/stats")
	public DashboardStatsDTO getDashboardStats() {
		long userCount = jpaUser.countByRole(UserRole.USER);
		long totalCategories = jpaCategory.count();
		long totalProducts = jpaProduct.count();
		long totalOrders = jpaOrder.count();
		long totalReviews = jpaReview.count();
		BigDecimal totalRevenue = jpaOrder.getTotalRevenueWithPaymentStatus1();

		return new DashboardStatsDTO(userCount, totalCategories, totalProducts, totalOrders, totalReviews,
				totalRevenue);
	}

    @GetMapping("/dashboard/stats/monthly-revenue")
    public ResponseEntity<List<Map<String, Object>>> getMonthlyRevenue() {
        // ✅ gọi service để trả đủ 12 tháng
        return ResponseEntity.ok(dashboardService.getMonthlyRevenueFullYear());
    }

    @GetMapping("/dashboard/stats/monthly-user-registrations")
    public ResponseEntity<List<Map<String, Object>>> getMonthlyUserRegistrations() {
        return ResponseEntity.ok(dashboardService.getMonthlyUserRegistrationsFullYear());
    }
}
