package com.java.fashionshop;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;
import org.springframework.scheduling.annotation.EnableScheduling;

import com.java.fashionshop.entity.CategoryEntity;
import com.java.fashionshop.entity.ColorEntity;
import com.java.fashionshop.entity.SizeEntity;
import com.java.fashionshop.jpa.JpaCategory;
import com.java.fashionshop.jpa.JpaColors;
import com.java.fashionshop.jpa.JpaSizes;

@SpringBootApplication
@EnableScheduling
public class FashionShopApplication {

    public static void main(String[] args) {
        SpringApplication.run(FashionShopApplication.class, args);
    }
    @Bean
    @Order(1) // Run after DatabaseInitializer (Order 0)
    CommandLineRunner initData(
            JpaCategory categoryRepo,
            JpaSizes sizeRepo,
            JpaColors colorRepo
    ) {
        return args -> {
            // Thêm category mẫu
            if (categoryRepo.count() == 0) {
                CategoryEntity ao = new CategoryEntity();
                ao.setCategoryName("Áo");
                ao.setStatus(true);
                ao = categoryRepo.save(ao);
                
                CategoryEntity quan = new CategoryEntity();
                quan.setCategoryName("Quần");
                quan.setStatus(true);
                quan = categoryRepo.save(quan);
                
                CategoryEntity giay = new CategoryEntity();
                giay.setCategoryName("Giày");
                giay.setStatus(true);
                giay = categoryRepo.save(giay);
                
                CategoryEntity phuKien = new CategoryEntity();
                phuKien.setCategoryName("Phụ kiện");
                phuKien.setStatus(true);
                phuKien = categoryRepo.save(phuKien);

                CategoryEntity aoThun = new CategoryEntity();
                aoThun.setCategoryName("Áo thun");
                aoThun.setStatus(true);
                aoThun.setParent(ao);
                categoryRepo.save(aoThun);
                
                CategoryEntity aoSoMi = new CategoryEntity();
                aoSoMi.setCategoryName("Áo sơ mi");
                aoSoMi.setStatus(true);
                aoSoMi.setParent(ao);
                categoryRepo.save(aoSoMi);
                
                CategoryEntity quanJeans = new CategoryEntity();
                quanJeans.setCategoryName("Quần jeans");
                quanJeans.setStatus(true);
                quanJeans.setParent(quan);
                categoryRepo.save(quanJeans);
                
                CategoryEntity quanShort = new CategoryEntity();
                quanShort.setCategoryName("Quần short");
                quanShort.setStatus(true);
                quanShort.setParent(quan);
                categoryRepo.save(quanShort);
                
                CategoryEntity giaySneaker = new CategoryEntity();
                giaySneaker.setCategoryName("Giày sneaker");
                giaySneaker.setStatus(true);
                giaySneaker.setParent(giay);
                categoryRepo.save(giaySneaker);
                
                CategoryEntity giayLuoi = new CategoryEntity();
                giayLuoi.setCategoryName("Giày lười");
                giayLuoi.setStatus(true);
                giayLuoi.setParent(giay);
                categoryRepo.save(giayLuoi);
                
                CategoryEntity tuiXach = new CategoryEntity();
                tuiXach.setCategoryName("Túi xách");
                tuiXach.setStatus(true);
                tuiXach.setParent(phuKien);
                categoryRepo.save(tuiXach);
                
                CategoryEntity non = new CategoryEntity();
                non.setCategoryName("Nón");
                   non.setStatus(true);
                non.setParent(phuKien);
                categoryRepo.save(non);
                
                CategoryEntity kinhMat = new CategoryEntity();
                kinhMat.setCategoryName("Kính mắt");
                kinhMat.setStatus(true);
                kinhMat.setParent(phuKien);
                categoryRepo.save(kinhMat);

                System.out.println("✅ Đã thêm Category & SubCategory mẫu!");
            }

            // Thêm size mẫu
            if (sizeRepo.count() == 0) {
                // Size quần áo
                String[] clothingSizes = {"S", "M", "L", "XL", "XXL", "Free Size"};
                for (String size : clothingSizes) {
                    SizeEntity sizeEntity = new SizeEntity();
                    sizeEntity.setSizeName(size);
                    sizeRepo.save(sizeEntity);
                }

                // Size giày
                int[] shoeSizes = {36, 37, 38, 39, 40, 41, 42, 43, 44};
                for (int size : shoeSizes) {
                    SizeEntity sizeEntity = new SizeEntity();
                    sizeEntity.setSizeName(String.valueOf(size));
                    sizeRepo.save(sizeEntity);
                }

                // Size vòng tay
                String[] braceletSizes = {"15cm", "16cm", "17cm", "18cm", "19cm", "20cm"};
                for (String size : braceletSizes) {
                    SizeEntity sizeEntity = new SizeEntity();
                    sizeEntity.setSizeName(size);
                    sizeRepo.save(sizeEntity);
                }

                // Size dây chuyền
                String[] necklaceSizes = {"40cm", "45cm", "50cm", "55cm", "60cm"};
                for (String size : necklaceSizes) {
                    SizeEntity sizeEntity = new SizeEntity();
                    sizeEntity.setSizeName(size);
                    sizeRepo.save(sizeEntity);
                }

                // Size nhẫn
                String[] ringSizes = {"5", "6", "7", "8", "9", "10", "11"};
                for (String size : ringSizes) {
                    SizeEntity sizeEntity = new SizeEntity();
                    sizeEntity.setSizeName("Ring " + size);
                    sizeRepo.save(sizeEntity);
                }

                System.out.println("✅ Đã thêm size quần áo, size giày, vòng tay, dây chuyền, và nhẫn!");
            }

            // Thêm màu mẫu
            if (colorRepo.count() == 0) {
                String[] colors = {"Đen", "Trắng", "Xám", "Xanh", "Đỏ", "Vàng", "Hồng", "Nâu"};
                for (String color : colors) {
                    ColorEntity colorEntity = new ColorEntity();
                    colorEntity.setColorName(color);
                    colorRepo.save(colorEntity);
                }
                System.out.println("✅ Đã thêm màu mẫu!");
            }
        };
    }

}