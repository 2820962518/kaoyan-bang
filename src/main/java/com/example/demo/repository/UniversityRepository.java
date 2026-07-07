package com.example.demo.repository;

import com.example.demo.entity.University;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UniversityRepository extends JpaRepository<University, Long> {
    List<University> findByNameContaining(String keyword);
    List<University> findByProvince(String province);
    List<University> findByType(String type);
    List<University> findByTypeContaining(String typeKeyword);
}
