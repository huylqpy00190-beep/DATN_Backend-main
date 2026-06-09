package com.java.fashionshop.jpa;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.java.fashionshop.entity.UserEntity;
import com.java.fashionshop.enums.UserRole;

public interface JpaUser extends JpaRepository<UserEntity, Integer>, JpaSpecificationExecutor<UserEntity> {
    Optional<UserEntity> findByEmail(String email);
    long countByRole(UserRole role);

    @Query(value = """
    	    SELECT 
    	        FORMAT(created_at, 'MM/yyyy') AS monthYear,
    	        COUNT(*) AS userCount
    	    FROM users
    	    GROUP BY FORMAT(created_at, 'MM/yyyy')
    	    ORDER BY MIN(created_at) ASC
    	    """, nativeQuery = true)
    	List<Map<String, Object>> countUsersByMonthYear();
    
    @Query("""
    	    SELECT COUNT(o)
    	    FROM OrderEntity o
    	    WHERE o.user.userId = :userId
    	""")
    	Integer countOrdersByUserId(@Param("userId") Integer userId);

}
