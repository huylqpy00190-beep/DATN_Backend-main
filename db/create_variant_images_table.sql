-- Tạo bảng variant_images để lưu nhiều ảnh cho mỗi variant
CREATE TABLE variant_images (
    variant_image_id INT PRIMARY KEY IDENTITY(1,1),
    product_variant_id INT NOT NULL,
    image_url NVARCHAR(500) NOT NULL,
    display_order INT NOT NULL DEFAULT 0,
    is_primary BIT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT GETDATE(),
    FOREIGN KEY (product_variant_id) REFERENCES product_variants(product_variant_id) ON DELETE CASCADE
);

-- Tạo index để tăng tốc query
CREATE INDEX IX_VariantImages_Variant ON variant_images(product_variant_id, display_order);

-- Migration: Chuyển dữ liệu từ cột image_url sang bảng mới
INSERT INTO variant_images (product_variant_id, image_url, display_order, is_primary)
SELECT 
    product_variant_id,
    image_url,
    0 AS display_order,
    1 AS is_primary
FROM product_variants
WHERE image_url IS NOT NULL AND image_url != '';

-- (Optional) Sau khi migrate xong, có thể xóa cột cũ:
-- ALTER TABLE product_variants DROP COLUMN image_url;
