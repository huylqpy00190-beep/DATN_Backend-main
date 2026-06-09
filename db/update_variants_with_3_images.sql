-- Script: Cập nhật tất cả variants để có 3 ảnh
-- Mỗi variant sẽ có 3 ảnh giống nhau (tạm thời để test UI)
-- Sau đó bạn có thể upload 3 ảnh khác nhau qua Admin

-- ================================================
-- BƯỚC 1: Xóa tất cả ảnh cũ trong variant_images
-- ================================================
DELETE FROM variant_images;

-- ================================================
-- BƯỚC 2: Thêm 3 ảnh cho mỗi variant
-- ================================================
-- Mỗi variant sẽ có:
--   - Ảnh 1: display_order = 0, is_primary = 1 (Ảnh chính)
--   - Ảnh 2: display_order = 1, is_primary = 0
--   - Ảnh 3: display_order = 2, is_primary = 0

INSERT INTO variant_images (product_variant_id, image_url, display_order, is_primary)
SELECT 
    pv.product_variant_id,
    pv.image_url,
    0 AS display_order,
    1 AS is_primary
FROM product_variants pv
WHERE pv.image_url IS NOT NULL AND pv.image_url != ''

UNION ALL

SELECT 
    pv.product_variant_id,
    pv.image_url,
    1 AS display_order,
    0 AS is_primary
FROM product_variants pv
WHERE pv.image_url IS NOT NULL AND pv.image_url != ''

UNION ALL

SELECT 
    pv.product_variant_id,
    pv.image_url,
    2 AS display_order,
    0 AS is_primary
FROM product_variants pv
WHERE pv.image_url IS NOT NULL AND pv.image_url != '';

-- ================================================
-- BƯỚC 3: Kiểm tra kết quả
-- ================================================
-- Xem tổng số ảnh
SELECT COUNT(*) as total_images FROM variant_images;

-- Xem mỗi variant có bao nhiêu ảnh
SELECT 
    product_variant_id,
    COUNT(*) as number_of_images
FROM variant_images
GROUP BY product_variant_id
ORDER BY product_variant_id;

-- Xem chi tiết 3 ảnh của variant đầu tiên
SELECT * FROM variant_images 
WHERE product_variant_id = 1 
ORDER BY display_order;

-- ================================================
-- KẾT QUẢ MONG ĐỢI
-- ================================================
-- - Mỗi variant sẽ có 3 ảnh (cùng 1 file)
-- - display_order: 0, 1, 2
-- - is_primary: chỉ ảnh đầu = 1, còn lại = 0
--
-- SAU ĐÓ:
-- 1. Restart Backend (mvn spring-boot:run)
-- 2. Refresh trang Admin
-- 3. Click "Sửa" variant → Thấy "Ảnh hiện tại (3 ảnh)"
-- 4. Upload 3 ảnh KHÁC NHAU để thay thế
-- ================================================
