package com.java.fashionshop.services;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.itextpdf.io.font.PdfEncodings;
import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.java.fashionshop.dto.*;
import com.java.fashionshop.entity.*;
import com.java.fashionshop.enums.OrderStatus;
import com.java.fashionshop.enums.OrderReturnStatus;
import com.java.fashionshop.enums.PaymentMethod;
import com.java.fashionshop.enums.PaymentStatus;
import com.java.fashionshop.jpa.*;
import com.java.fashionshop.request.OrderCreateRequest;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class OrderService {

	@Autowired
	private JpaOrder orderRepository;

	@Autowired
	private JpaUser userRepository;

	@Autowired
	private JpaDiscount discountRepository;

	@Autowired
	private JpaProductVariant productVariantRepository;

	@Autowired
	private JpaOrderDetail jpaOrderDetail;

	@Autowired
	private JpaOrderReturnEntity jpaOrderReturnEntity;

	@Autowired
	private EmailService emailService;

	@Autowired
	private ProductVariantService productVariantService;

	public OrderEntity save(OrderEntity order) {
		return orderRepository.save(order);
	}

	private Integer getAuthenticatedUserId() {
		Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
		String email;
		if (principal instanceof UserDetails) {
			email = ((UserDetails) principal).getUsername();
		} else {
			email = principal.toString();
		}
		UserEntity user = userRepository.findByEmail(email)
				.orElseThrow(() -> new RuntimeException("Không tìm thấy user với email: " + email));
		return user.getUserId();
	}

	@Transactional
	public OrderDTO createOrder(OrderCreateRequest request) {
		Integer userId = getAuthenticatedUserId();
		if (request.getIdempotencyKey() != null) {
			OrderEntity existingOrder = orderRepository.findByIdempotencyKey((request.getIdempotencyKey()));
			if (existingOrder != null) {
				return convertToDTO(existingOrder);
			}
		}
		UserEntity user = userRepository.findById(userId)
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy user với id: " + userId));

		OrderEntity order = new OrderEntity();
		order.setUser(user);
		order.setCreatedAt(LocalDateTime.now());
		order.setOrderItems(new ArrayList<>()); // Khởi tạo list
		
		// Create order address from request
		OrderAddressEntity orderAddress = new OrderAddressEntity();
		orderAddress.setOrder(order); // Set bidirectional relationship
		orderAddress.setCustomerName(request.getCustomerName());
		orderAddress.setPhoneNumber(request.getPhoneNumber());
		orderAddress.setAddressLine(request.getAddressLine());
		orderAddress.setProvinceId(request.getProvinceId());
		orderAddress.setProvinceName(request.getProvinceName());
		orderAddress.setDistrictId(request.getDistrictId());
		orderAddress.setDistrictName(request.getDistrictName());
		orderAddress.setWardId(request.getWardId());
		orderAddress.setWardName(request.getWardName());
		order.setAddress(orderAddress);
		
		order.setIdempotencyKey(request.getIdempotencyKey());
		order.setPaymentMethod(PaymentMethod.valueOf(request.getPaymentMethod().toUpperCase()));
		order.setOrderStatus(OrderStatus.PENDING);
		if ("VNPAY".equalsIgnoreCase(request.getPaymentMethod())) {
			order.setPaymentStatus(PaymentStatus.PAID);
		} else {
			order.setPaymentStatus(PaymentStatus.PENDING);
		}
		order.setShippingFee(request.getShippingFee() != null ? request.getShippingFee() : BigDecimal.ZERO);
		order.setDiscountAmount(BigDecimal.ZERO);

		if (request.getDiscountCode() != null) {
			DiscountEntity discount = discountRepository.findByDiscountCode(request.getDiscountCode()).orElse(null);
			if (discount != null && discount.getStatus() && discount.getEndDate().isAfter(LocalDateTime.now())) {
				if (discount.getQuantityLimit() != null && discount.getQuantityLimit() > 0) {
					discount.setQuantityLimit(discount.getQuantityLimit() - 1);
					discountRepository.save(discount);
					order.setDiscountCode(discount.getDiscountCode());

					// ✅ Dùng discountAmount từ frontend
					BigDecimal discountAmount = request.getDiscountAmount() != null ? request.getDiscountAmount()
							: BigDecimal.ZERO;
					order.setDiscountAmount(discountAmount);
				} else {
					throw new RuntimeException("Mã giảm giá đã hết lượt sử dụng");
				}
			}
		}

		BigDecimal totalAmount = BigDecimal.ZERO;
		for (OrderCreateRequest.OrderDetailRequest detailRequest : request.getOrderDetails()) {
			if (detailRequest.getQuantity() <= 0) {
				throw new IllegalArgumentException("Số lượng phải lớn hơn 0");
			}

			ProductVariantEntity variant = productVariantRepository.findById(detailRequest.getProductVariantId())
					.orElseThrow(() -> new EntityNotFoundException(
							"Không tìm thấy product variant với id: " + detailRequest.getProductVariantId()));

			if (variant.getStock() < detailRequest.getQuantity()) {
				throw new RuntimeException("Hết hàng cho variant: " + variant.getProductVariantId());
			}

			BigDecimal price = detailRequest.getPrice();
			if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
				price = variant.getPrice(); // fallback nếu thiếu
			}

			OrderItemEntity detail = new OrderItemEntity();
			detail.setOrder(order);
			detail.setQuantity(detailRequest.getQuantity());
			detail.setPrice(price); // ✅ dùng giá từ request nếu có
			detail.setProductVariant(variant);
			
			// Snapshot product details at time of purchase
			detail.setProductName(variant.getProduct().getName());
			detail.setColorName(variant.getColor().getColorName());
			detail.setSizeName(variant.getSize().getSizeName());
			detail.setDiscountAmount(BigDecimal.ZERO); // Per-item discount, set to 0 for now
			// Subtotal and finalAmount will be calculated in @PrePersist

			order.getOrderDetails().add(detail);
			totalAmount = totalAmount.add(price.multiply(new BigDecimal(detail.getQuantity())));
		}
		
		// Tính final amount
		BigDecimal finalAmount = totalAmount.add(order.getShippingFee()).subtract(order.getDiscountAmount());
		order.setTotalAmount(totalAmount);
		order.setFinalAmount(finalAmount);
		
		// Tạo order number unique
		String orderNumber = "ORD-" + System.currentTimeMillis();
		order.setOrderNumber(orderNumber);
		
		order = orderRepository.save(order);

		adjustStockForOrder(order, false);

		return convertToDTO(order);
	}

	public List<OrderDTO> getUserOrders() {
		Integer userId = getAuthenticatedUserId();

		UserEntity user = userRepository.findById(userId)
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy user với id: " + userId));

		return orderRepository.findByUser(user).stream().map(this::convertToDTO).collect(Collectors.toList());
	}

	public OrderDTO getOrderDetails(Integer orderId) {
		Integer userId = getAuthenticatedUserId();

		OrderEntity order = orderRepository.findById(orderId)
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy order với id: " + orderId));

		if (!order.getUser().getUserId().equals(userId)) {
			throw new SecurityException("Không có quyền truy cập order");
		}

		return convertToDTO(order);
	}

	@Transactional
	public void cancelOrder(Integer orderId) {
		Integer userId = getAuthenticatedUserId();

		OrderEntity order = orderRepository.findById(orderId)
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy order với id: " + orderId));

		if (!order.getUser().getUserId().equals(userId)) {
			throw new SecurityException("Không có quyền hủy order");
		}

		if (order.getOrderStatus() != OrderStatus.PENDING) {
			throw new IllegalStateException("Chỉ có thể hủy order ở trạng thái Pending");
		}

		// Hoàn stock khi hủy đơn hàng
		adjustStockForOrder(order, true);

		order.setOrderStatus(OrderStatus.CANCELLED);
		orderRepository.save(order);
	}

	@Transactional
	public OrderDTO updateOrder(Integer orderId, OrderDTO orderDTO) {
		OrderEntity order = orderRepository.findById(orderId)
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy order với id: " + orderId));

		// Lưu trạng thái trước để so sánh
		OrderStatus previousStatus = order.getOrderStatus();

		// Convert OrderDTO address string to OrderAddressEntity if needed
		// For now, skip address update as it's complex
		
		// Convert payment method from String to enum
		if (orderDTO.getPaymentMethod() != null) {
			order.setPaymentMethod(PaymentMethod.valueOf(orderDTO.getPaymentMethod().toUpperCase()));
		}
		
		// Convert status from int to enum
		if (orderDTO.getStatus() != null) {
			order.setOrderStatus(OrderStatus.values()[orderDTO.getStatus()]);
		}
		
		// Convert payment status from int to enum
		if (orderDTO.getPaymentStatus() != null) {
			order.setPaymentStatus(PaymentStatus.values()[orderDTO.getPaymentStatus()]);
		}
		
		order.setShippingFee(orderDTO.getShippingFee());
		order.setDiscountAmount(orderDTO.getDiscountAmount());

		if (orderDTO.getUserId() != null) {
			UserEntity user = userRepository.findById(orderDTO.getUserId()).orElseThrow(
					() -> new EntityNotFoundException("Không tìm thấy user với id: " + orderDTO.getUserId()));
			order.setUser(user);
		}

		if (orderDTO.getDiscountCode() != null) {
			DiscountEntity discount = discountRepository.findByDiscountCode(orderDTO.getDiscountCode()).orElseThrow(
					() -> new EntityNotFoundException("Không tìm thấy discount với id: " + orderDTO.getDiscountCode()));
			order.setDiscountCode(discount.getDiscountCode());
			order.setDiscountAmount(calculateDiscount(order, discount));
		} else {
			order.setDiscountCode(null);
			order.setDiscountAmount(BigDecimal.ZERO);
		}

		// Xử lý OrderDetails
		order.getOrderDetails().clear();
		BigDecimal totalAmount = BigDecimal.ZERO;
		for (OrderDetailDTO detailDTO : orderDTO.getOrderDetails()) {
			if (detailDTO.getQuantity() <= 0) {
				throw new IllegalArgumentException("Số lượng phải lớn hơn 0");
			}

			ProductVariantEntity variant = productVariantRepository.findById(detailDTO.getProductVariantId())
					.orElseThrow(() -> new EntityNotFoundException(
							"Không tìm thấy product variant với id: " + detailDTO.getProductVariantId()));

//			if (variant.getStock() < detailDTO.getQuantity()) {
//				throw new RuntimeException("Hết hàng cho variant: " + variant.getProductVariantId());
//			}

			OrderItemEntity detail = new OrderItemEntity();
			detail.setOrder(order);
			detail.setQuantity(detailDTO.getQuantity());
			detail.setPrice(variant.getPrice());
			detail.setProductVariant(variant);
			// Set required fields for validation
			detail.setProductName(variant.getProduct().getName());
			detail.setColorName(variant.getColor().getColorName());
			detail.setSizeName(variant.getSize() != null ? variant.getSize().getSizeName() : null);
			detail.setDiscountAmount(BigDecimal.ZERO);
			
			order.getOrderDetails().add(detail);
			totalAmount = totalAmount.add(detail.getPrice().multiply(new BigDecimal(detail.getQuantity())));
		}
		
		// Nếu đơn hàng được giao (status = 3 = SHIPPING), tự động đánh dấu đã thanh toán
		if ((order.getOrderStatus() == OrderStatus.SHIPPING || order.getOrderStatus() == OrderStatus.DELIVERED) 
				&& previousStatus != order.getOrderStatus()) {
			order.setPaymentStatus(PaymentStatus.PAID);
		}

		order.setTotalAmount(totalAmount.add(order.getShippingFee()).subtract(order.getDiscountAmount()));
		order = orderRepository.save(order);

		// Gửi email thông báo hủy đơn nếu đơn hàng bị hủy
		if ((previousStatus == OrderStatus.PENDING || previousStatus == OrderStatus.CONFIRMED) 
				&& order.getOrderStatus() == OrderStatus.CANCELLED) {
		    try {
		        String subject = "Thông báo hủy đơn hàng #" + order.getOrderId();
		        String content = "Xin chào " + order.getUser().getFullName() + ",\n\n"
		                + "Đơn hàng #" + order.getOrderId() + " của bạn đã bị HỦY.\n"
		                + "Lý do: Đơn hàng không đáp ứng điều kiện xử lý hoặc theo yêu cầu từ khách hàng.\n\n"
		                + "Nếu bạn cần thêm thông tin hoặc hỗ trợ, vui lòng liên hệ với chúng tôi:\n"
		                + "- Email: customers@lhex.vn\n"
		                + "- SĐT: customers@lhex.vn\n\n"
		                + "Xin cảm ơn bạn đã quan tâm và ủng hộ FashionShop!";
		        
		        emailService.sendEmail(order.getUser().getEmail(), subject, content);

		        // Hoàn stock khi hủy đơn hàng
		        adjustStockForOrder(order, true);
		    } catch (Exception e) {
		        e.printStackTrace(); // log lỗi gửi email, không rollback transaction
		    }
		}

		return convertToDTO(order);
	}

	@Transactional
	public void deleteOrder(Integer orderId) {
		OrderEntity order = orderRepository.findById(orderId)
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy order với id: " + orderId));

		// Hoàn stock nếu order ở trạng thái SHIPPING
		if (order.getOrderStatus() == OrderStatus.SHIPPING) {
			adjustStockForOrder(order, true);
		}

		orderRepository.delete(order);
	}

	private void adjustStockForOrder(OrderEntity order, boolean isRestock) {
		for (OrderItemEntity detail : order.getOrderDetails()) {
			ProductVariantEntity variant = detail.getProductVariant();
			int quantity = detail.getQuantity();
			if (isRestock) {
				variant.setStock(variant.getStock() + quantity);
			} else {
				variant.setStock(variant.getStock() - quantity);
			}
			productVariantRepository.save(variant);
		}
	}

	private BigDecimal calculateDiscount(OrderEntity order, DiscountEntity discount) {
		BigDecimal total = order.getOrderDetails().stream()
				.map(detail -> detail.getPrice().multiply(new BigDecimal(detail.getQuantity())))
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		BigDecimal discountAmount = total.multiply(new BigDecimal(discount.getDiscountPercent() / 100.0));
		if (discount.getMaxDiscountAmount() != null) {
			discountAmount = discountAmount.min(new BigDecimal(discount.getMaxDiscountAmount()));
		}
		return discountAmount;
	}

		private OrderDTO convertToDTO(OrderEntity order) {
		List<OrderDetailDTO> orderDetails = order.getOrderDetails().stream()
				.map(detail -> {
					String imageUrl = null;
					// Lấy ảnh đầu tiên từ variant_images
					List<String> variantImages = productVariantService.getVariantImageUrls(
						detail.getProductVariant().getProductVariantId()
					);
					if (!variantImages.isEmpty()) {
						imageUrl = variantImages.get(0);
					} else {
						// Fallback về imageName của variant
						imageUrl = detail.getProductVariant().getImageName();
					}
					
					return new OrderDetailDTO(
						detail.getOrderDetailId(), 
						detail.getQuantity(), 
						detail.getPrice(),
						detail.getProductVariant().getProductVariantId(),
						detail.getProductVariant().getProduct().getName(), 
						imageUrl,
						detail.getProductVariant().getSize().getSizeName(),
						detail.getProductVariant().getColor().getColorName()
					);
				})
				.collect(Collectors.toList());

		return new OrderDTO(
			order.getOrderId(), 
			order.getTotalAmount(), 
			order.getCreatedAt(), 
			order.getAddress() != null ? order.getAddress().getFullAddress() : null,
			order.getOrderStatus() != null ? order.getOrderStatus().ordinal() : 0, 
			order.getShippingFee(), 
			order.getDiscountAmount(), 
			order.getPaymentMethod() != null ? order.getPaymentMethod().name() : null,
			order.getPaymentStatus() != null ? order.getPaymentStatus().ordinal() : 0, 
			order.getUser().getUserId(), 
			order.getDiscountCode(), 
			orderDetails,
			order.getUser().getFullName()
		);
	}

	public Page<OrderDTO> getAllOrders(Pageable pageable) {
		// Ghi đè sort theo status ASC
		Pageable sortedPageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
				Sort.by(Sort.Direction.ASC, "orderStatus"));

		return orderRepository.findAll(sortedPageable).map(this::convertToDTO);
	}

	public OrderDTO getOrderById(Integer orderId) {
		OrderEntity order = orderRepository.findById(orderId)
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy order với id: " + orderId));
		return convertToDTO(order);
	}

	public byte[] exportInvoicePdf(Integer orderId) {
		OrderEntity order = orderRepository.findById(orderId)
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy order với id: " + orderId));
		
		// Get address information from OrderAddressEntity
		OrderAddressEntity orderAddress = order.getAddress();
		String fullName = orderAddress != null ? orderAddress.getCustomerName() : "";
		String phoneNumber = orderAddress != null ? orderAddress.getPhoneNumber() : "";
		String address = orderAddress != null ? orderAddress.getFullAddress() : "";
		
		DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
		DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
		try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
			PdfWriter writer = new PdfWriter(baos);
			PdfDocument pdf = new PdfDocument(writer);
			Document document = new Document(pdf, PageSize.A4);
			document.setMargins(30, 30, 30, 30);

			PdfFont font = PdfFontFactory.createFont("src/main/resources/static/fonts/DejaVuSans.ttf",
					PdfEncodings.IDENTITY_H);
			PdfFont boldFont = PdfFontFactory.createFont("src/main/resources/static/fonts/DejaVuSans-Bold.ttf",
					PdfEncodings.IDENTITY_H);
			DeviceRgb brandColor = new DeviceRgb(0, 102, 204);

			Paragraph title = new Paragraph("HÓA ĐƠN BÁN HÀNG").setFont(boldFont).setFontSize(20)
					.setTextAlignment(TextAlignment.CENTER).setFontColor(brandColor).setMarginBottom(10);
			document.add(title);

			document.add(new Paragraph("CÔNG TY CỔ PHẦN L'HEX INTERNATIONAL FASHION TRADING").setFont(boldFont)
					.setFontSize(12).setTextAlignment(TextAlignment.LEFT));
			document.add(new Paragraph("Địa chỉ: Toà nhà FPT Polytechnic, Đ. Số 22, Thường Thạnh, Cái Răng, Cần Thơ")
					.setFont(font).setFontSize(10));
			document.add(new Paragraph("Số điện thoại:  0378 447 716 | Email: customers@lhex.vn").setFont(font)
					.setFontSize(10).setMarginBottom(20));

			document.add(new Paragraph("").setBorderBottom(new SolidBorder(brandColor, 1)).setMarginBottom(10));

			Table infoTable = new Table(UnitValue.createPercentArray(new float[] { 1, 1 }));
			infoTable.setWidth(UnitValue.createPercentValue(100));
			infoTable.addCell(new Cell().setBorder(Border.NO_BORDER)
					.add(new Paragraph("Mã hóa đơn: #" + order.getOrderId()).setFont(boldFont).setFontSize(10)));
			infoTable.addCell(new Cell().setBorder(Border.NO_BORDER)
					.add(new Paragraph("Ngày xuất: " + LocalDateTime.now().format(dateTimeFormatter)).setFont(font)
							.setFontSize(10)));
			infoTable.addCell(new Cell().setBorder(Border.NO_BORDER).add(
					new Paragraph("Người đặt: " + order.getUser().getFullName()).setFont(boldFont).setFontSize(10)));
			infoTable.addCell(new Cell().setBorder(Border.NO_BORDER).add(
					new Paragraph("Ngày đặt hàng: " + order.getCreatedAt().format(dateTimeFormatter))
							.setFont(font).setFontSize(10)));
			infoTable.addCell(new Cell().setBorder(Border.NO_BORDER)
					.add(new Paragraph("Người nhận: " + fullName).setFont(font).setFontSize(10)));
			infoTable.addCell(new Cell().setBorder(Border.NO_BORDER)
					.add(new Paragraph("Phương thức thanh toán: " + order.getPaymentMethod()).setFont(font)
							.setFontSize(10)));
			infoTable.addCell(new Cell().setBorder(Border.NO_BORDER)
					.add(new Paragraph("Số điện thoại người nhận: " + phoneNumber).setFont(font).setFontSize(10)));
			infoTable.addCell(new Cell().setBorder(Border.NO_BORDER)
					.add(new Paragraph("Trạng thái thanh toán: "
							+ (order.getPaymentStatus() == PaymentStatus.PAID ? "Đã thanh toán" : "Chưa thanh toán")).setFont(font)
							.setFontSize(10)));
			infoTable.addCell(new Cell().setBorder(Border.NO_BORDER)
					.add(new Paragraph("Địa chỉ người nhận: " + address).setFont(font).setFontSize(10)));
			infoTable.addCell(new Cell().setBorder(Border.NO_BORDER).add(new Paragraph("")));
			document.add(infoTable);
			document.add(new Paragraph("").setMarginBottom(20));

			// Bảng chi tiết đơn hàng
			float[] columnWidths = { 1, 4, 1, 2, 2 };
			Table table = new Table(UnitValue.createPercentArray(columnWidths));
			table.setWidth(UnitValue.createPercentValue(100));
			table.setBorder(new SolidBorder(ColorConstants.LIGHT_GRAY, 1));

			// Tiêu đề bảng
			table.addHeaderCell(new Cell().setBackgroundColor(brandColor).setFont(boldFont).setFontSize(10)
					.setFontColor(ColorConstants.WHITE).setTextAlignment(TextAlignment.CENTER)
					.add(new Paragraph("STT")));
			table.addHeaderCell(new Cell().setBackgroundColor(brandColor).setFont(boldFont).setFontSize(10)
					.setFontColor(ColorConstants.WHITE).setTextAlignment(TextAlignment.CENTER)
					.add(new Paragraph("Sản phẩm")));
			table.addHeaderCell(new Cell().setBackgroundColor(brandColor).setFont(boldFont).setFontSize(10)
					.setFontColor(ColorConstants.WHITE).setTextAlignment(TextAlignment.CENTER)
					.add(new Paragraph("Số lượng")));
			table.addHeaderCell(new Cell().setBackgroundColor(brandColor).setFont(boldFont).setFontSize(10)
					.setFontColor(ColorConstants.WHITE).setTextAlignment(TextAlignment.CENTER)
					.add(new Paragraph("Đơn giá")));
			table.addHeaderCell(new Cell().setBackgroundColor(brandColor).setFont(boldFont).setFontSize(10)
					.setFontColor(ColorConstants.WHITE).setTextAlignment(TextAlignment.CENTER)
					.add(new Paragraph("Thành tiền")));

			// Nội dung bảng
			int index = 1;
			BigDecimal subtotal = BigDecimal.ZERO;
			for (OrderItemEntity detail : order.getOrderDetails()) {
				BigDecimal total = detail.getPrice().multiply(new BigDecimal(detail.getQuantity()));
				subtotal = subtotal.add(total);

				table.addCell(new Cell().setFont(font).setFontSize(10).setTextAlignment(TextAlignment.CENTER)
						.add(new Paragraph(String.valueOf(index++))));
				table.addCell(new Cell().setFont(font).setFontSize(10)
						.add(new Paragraph(detail.getProductVariant().getProduct().getName() + " ("
								+ detail.getProductVariant().getSize().getSizeName() + ", "
								+ detail.getProductVariant().getColor().getColorName() + ")")));
				table.addCell(new Cell().setFont(font).setFontSize(10).setTextAlignment(TextAlignment.CENTER)
						.add(new Paragraph(String.valueOf(detail.getQuantity()))));
				table.addCell(new Cell().setFont(font).setFontSize(10).setTextAlignment(TextAlignment.RIGHT)
						.add(new Paragraph(String.format("%,.0f VND", detail.getPrice()))));
				table.addCell(new Cell().setFont(font).setFontSize(10).setTextAlignment(TextAlignment.RIGHT)
						.add(new Paragraph(String.format("%,.0f VND", total))));
			}
			document.add(table);
			document.add(new Paragraph("").setMarginBottom(20));

			Table summaryTable = new Table(UnitValue.createPercentArray(new float[] { 3, 1 }));
			summaryTable.setWidth(UnitValue.createPercentValue(50));
			summaryTable.setHorizontalAlignment(com.itextpdf.layout.properties.HorizontalAlignment.RIGHT);

			summaryTable.addCell(new Cell().setBorder(Border.NO_BORDER)
					.add(new Paragraph("Tạm tính").setFont(font).setFontSize(10)));
			summaryTable.addCell(
					new Cell().setBorder(Border.NO_BORDER).add(new Paragraph(String.format("%,.0f VND", subtotal))
							.setFont(font).setFontSize(10).setTextAlignment(TextAlignment.RIGHT)));

			summaryTable.addCell(new Cell().setBorder(Border.NO_BORDER)
					.add(new Paragraph("Phí vận chuyển").setFont(font).setFontSize(10)));
			summaryTable.addCell(new Cell().setBorder(Border.NO_BORDER)
					.add(new Paragraph(String.format("%,.0f VND", order.getShippingFee())).setFont(font).setFontSize(10)
							.setTextAlignment(TextAlignment.RIGHT)));

			summaryTable.addCell(new Cell().setBorder(Border.NO_BORDER)
					.add(new Paragraph("Giảm giá").setFont(font).setFontSize(10)));
			summaryTable.addCell(new Cell().setBorder(Border.NO_BORDER)
					.add(new Paragraph(String.format("-%,.0f VND", order.getDiscountAmount())).setFont(font)
							.setFontSize(10).setTextAlignment(TextAlignment.RIGHT)));

			summaryTable.addCell(new Cell().setBorder(Border.NO_BORDER)
					.add(new Paragraph("Tổng cộng").setFont(boldFont).setFontSize(12)));
			summaryTable.addCell(new Cell().setBorder(Border.NO_BORDER)
					.add(new Paragraph(String.format("%,.0f VND", order.getTotalAmount())).setFont(boldFont)
							.setFontSize(12).setTextAlignment(TextAlignment.RIGHT)));

			document.add(summaryTable);
			document.add(new Paragraph("").setMarginBottom(20));

			Paragraph footer = new Paragraph("Cảm ơn quý khách đã mua sắm tại L'Hex Shop!\n"
					+ "Vui lòng liên hệ hỗ trợ qua email customers@lhex.vn hoặc hotline  0378 447 716.").setFont(font)
					.setFontSize(10).setTextAlignment(TextAlignment.CENTER).setFontColor(ColorConstants.DARK_GRAY)
					.setMarginTop(10);
			document.add(footer);

			document.close();
			return baos.toByteArray();
		} catch (Exception e) {
			throw new RuntimeException("Lỗi tạo PDF", e);
		}
	}

	public Page<ProductDTO> getBestSellingProducts(Pageable pageable) {
		Page<Object[]> results = orderRepository.findBestSellingProducts(pageable);
		return results.map(result -> {
			ProductEntity product = (ProductEntity) result[0];
			Long totalSold = (Long) result[1];

			ProductDTO dto = new ProductDTO();
			dto.setProductId(product.getProductId());
			dto.setName(product.getName());
			dto.setDescription(product.getDescription());
			dto.setDateCreated(product.getDateCreated());
			dto.setStatus(product.getStatus());
			dto.setCategoryId(product.getCategory().getCategoryId());
			dto.setCategoryName(product.getCategory().getCategoryName());
			dto.setViewCount(totalSold.intValue()); // tạm dùng viewCount làm totalSold

			List<ProductVariantDTO> variants = product.getVariants().stream().map(v -> {
				ProductVariantDTO variantDTO = new ProductVariantDTO();
				variantDTO.setProductVariantId(v.getProductVariantId());
				variantDTO.setStock(v.getStock());
				variantDTO.setPrice(v.getPrice());
				variantDTO.setImageName(v.getImageName());
				variantDTO.setColorId(v.getColor().getColorId());
				variantDTO.setColorName(v.getColor().getColorName());
				variantDTO.setSizeId(v.getSize().getSizeId());
				variantDTO.setSizeName(v.getSize().getSizeName());
				return variantDTO;
			}).collect(Collectors.toList());

			dto.setVariants(variants);
			return dto;
		});
	}

	@Transactional
	public void requestReturn(Integer orderId, OrderReturnDTO dto) {
		Integer userId = getAuthenticatedUserId();
		OrderEntity order = orderRepository.findById(orderId)
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy order với id: " + orderId));

		if (!order.getUser().getUserId().equals(userId)) {
			throw new SecurityException("Không có quyền gửi yêu cầu trả hàng cho đơn này");
		}

		if (order.getOrderStatus() != OrderStatus.DELIVERED) {
			throw new IllegalStateException("Chỉ có thể yêu cầu trả hàng khi đơn đã giao");
		}

		if (jpaOrderReturnEntity.findByOrder(order).isPresent()) {
			throw new IllegalStateException("Đơn hàng đã gửi yêu cầu trả hàng");
		}

		OrderReturnEntity returnRequest = new OrderReturnEntity();
		returnRequest.setOrder(order);
		returnRequest.setUser(order.getUser());
		returnRequest.setReason(dto.getReason());
		returnRequest.setReasonDetail(dto.getReason()); // Set reason detail
		returnRequest.setRefundAmount(order.getFinalAmount());
		returnRequest.setStatus(OrderReturnStatus.PENDING);
		
		// TODO: Handle media files (images/videos) via OrderReturnMediaEntity
		// For now, skip media handling as it requires separate entity management

		jpaOrderReturnEntity.save(returnRequest);

		order.setOrderStatus(OrderStatus.RETURNED);
		orderRepository.save(order);
	}

	private String convertListToJson(List<String> list) {
		return list != null ? new Gson().toJson(list) : "[]";
	}

	@Transactional
	public void acceptReturn(Integer orderId) {
		OrderEntity order = orderRepository.findById(orderId)
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy order với id: " + orderId));

		OrderReturnEntity returnRequest = jpaOrderReturnEntity.findByOrder(order)
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy yêu cầu trả hàng"));

		if (order.getOrderStatus() != OrderStatus.RETURNED || returnRequest.getStatus() != OrderReturnStatus.PENDING) {
			throw new IllegalStateException("Yêu cầu không hợp lệ hoặc đã xử lý");
		}

		returnRequest.setStatus(OrderReturnStatus.APPROVED);
		jpaOrderReturnEntity.save(returnRequest);

		order.setOrderStatus(OrderStatus.RETURNED);
		order.setPaymentStatus(PaymentStatus.REFUNDED);
		adjustStockForOrder(order, true); // Trả lại hàng vào kho
		orderRepository.save(order);

		try {
			String subject = "Kết quả xử lý yêu cầu trả hàng - Đơn #" + order.getOrderId();
			String content = "Yêu cầu trả hàng của bạn cho đơn hàng #" + order.getOrderId() + " đã được CHẤP NHẬN.\n\n"
					+ "Vui lòng liên hệ với chúng tôi để được hoàn tiền:\n" + "- Email: customers@lhex.vn\n"
					+ "- SĐT: 0378 447 716\n\n" + "Xin cảm ơn bạn đã tin tưởng mua sắm tại L'Hex Shop!";

			emailService.sendEmail(order.getUser().getEmail(), subject, content);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	@Transactional
	public void rejectReturn(Integer orderId) {
		OrderEntity order = orderRepository.findById(orderId)
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy order với id: " + orderId));

		OrderReturnEntity returnRequest = jpaOrderReturnEntity.findByOrder(order)
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy yêu cầu trả hàng"));

		if (order.getOrderStatus() != OrderStatus.RETURNED || returnRequest.getStatus() != OrderReturnStatus.PENDING) {
			throw new IllegalStateException("Yêu cầu không hợp lệ hoặc đã xử lý");
		}

		returnRequest.setStatus(OrderReturnStatus.REJECTED);
		jpaOrderReturnEntity.save(returnRequest);

		order.setOrderStatus(OrderStatus.DELIVERED); // Trả lại trạng thái "đã giao"
		orderRepository.save(order);

		try {
			String subject = "Kết quả xử lý yêu cầu trả hàng - Đơn #" + order.getOrderId();
			String content = "Xin chào " + order.getUser().getFullName() + ",\n\n"
					+ "Rất tiếc, yêu cầu trả hàng của bạn cho đơn hàng #" + order.getOrderId() + " đã bị TỪ CHỐI.\n"
					+ "Nếu bạn có thắc mắc hoặc cần hỗ trợ thêm, vui lòng liên hệ với chúng tôi:\n"
					+ "- Email: customers@lhex.vn\n" + "- SĐT: 0378 447 716\n\n"
					+ "Xin cảm ơn bạn đã tin tưởng mua sắm tại L'Hex Shop!";

			emailService.sendEmail(order.getUser().getEmail(), subject, content);
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	public OrderReturnDTO getReturnRequestByOrderId(Integer orderId) {
		OrderEntity order = orderRepository.findById(orderId)
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy đơn hàng với id: " + orderId));

		OrderReturnEntity returnRequest = jpaOrderReturnEntity.findByOrder(order)
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy yêu cầu trả hàng"));

		OrderReturnDTO dto = new OrderReturnDTO();
		dto.setReason(returnRequest.getReason());
		
		// TODO: Load media from OrderReturnMediaEntity
		// For now, return empty lists
		dto.setImageUrls(new ArrayList<>());
		dto.setVideoUrls(new ArrayList<>());
		
		return dto;
	}

	private List<String> convertJsonToList(String json) {
		return json != null ? new Gson().fromJson(json, new TypeToken<List<String>>() {
		}.getType()) : new ArrayList<>();
	}

	private List<String> parseJsonToList(String json) {
		return new Gson().fromJson(json, new TypeToken<List<String>>() {
		}.getType());
	}

	public Long getTotalSoldQuantityByProductId(Integer productId) {
		Long totalSold = jpaOrderDetail.getTotalSoldQuantityByProductId(productId);
		return totalSold != null ? totalSold : 0L;
	}

	public OrderEntity findByTxnRef(String txnRef) {
		return orderRepository.findByTxnRef(txnRef)
				.orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng với mã giao dịch: " + txnRef));
	}

	public Page<OrderDTO> getOrdersByUserId(Integer userId, Pageable pageable) {
		return orderRepository.findByUser_UserId(userId, pageable).map(this::convertToDTO);
	}

	public boolean isOrderReturnRejected(Integer orderId) {
		OrderEntity order = orderRepository.findById(orderId)
				.orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng"));

		return jpaOrderReturnEntity.findByOrder(order)
				.map(returnRequest -> returnRequest.getStatus() == OrderReturnStatus.REJECTED)
				.orElse(false);
	}
}
