package com.example.demo.repository;

import com.example.demo.entity.AdmissionScore;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AdmissionScoreRepository extends JpaRepository<AdmissionScore, Long> {
    List<AdmissionScore> findByUniversityIdAndMajorIdOrderByYearDesc(Long universityId, Long majorId);
    List<AdmissionScore> findByUniversityIdOrderByYearDesc(Long universityId);
    List<AdmissionScore> findByUniversityIdAndYear(Long universityId, Integer year);
}
