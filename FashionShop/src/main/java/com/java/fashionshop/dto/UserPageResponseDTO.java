package com.java.fashionshop.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserPageResponseDTO {
    private List<UserDTO> users;
    private int totalPages;
    private long totalElements;
    private int currentPage;
    private int pageSize;
}
