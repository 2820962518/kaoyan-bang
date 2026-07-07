package com.example.demo.service;

import com.example.demo.entity.*;
import com.example.demo.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
public class UniversityService {

    private final UniversityRepository universityRepository;
    private final MajorRepository majorRepository;
    private final AdmissionScoreRepository scoreRepository;

    public UniversityService(UniversityRepository universityRepository,
                             MajorRepository majorRepository,
                             AdmissionScoreRepository scoreRepository) {
        this.universityRepository = universityRepository;
        this.majorRepository = majorRepository;
        this.scoreRepository = scoreRepository;
    }

    public List<University> listAll() {
        return universityRepository.findAll();
    }

    public University getById(Long id) {
        return universityRepository.findById(id).orElse(null);
    }

    public List<University> search(String keyword) {
        return universityRepository.findByNameContaining(keyword);
    }

    public University create(University university) {
        return universityRepository.save(university);
    }

    public University update(Long id, University university) {
        university.setId(id);
        return universityRepository.save(university);
    }

    public void delete(Long id) {
        universityRepository.deleteById(id);
    }

    // --- 专业管理 ---
    public List<Major> getMajors(Long universityId) {
        return majorRepository.findByUniversityId(universityId);
    }

    public Major addMajor(Major major) {
        return majorRepository.save(major);
    }

    public void deleteMajor(Long id) {
        majorRepository.deleteById(id);
    }

    // --- 录取分数管理 ---
    public List<AdmissionScore> getScores(Long universityId, Long majorId) {
        if (majorId != null) {
            return scoreRepository.findByUniversityIdAndMajorIdOrderByYearDesc(universityId, majorId);
        }
        return scoreRepository.findByUniversityIdOrderByYearDesc(universityId);
    }

    public AdmissionScore addScore(AdmissionScore score) {
        return scoreRepository.save(score);
    }

    public void deleteScore(Long id) {
        scoreRepository.deleteById(id);
    }

    /**
     * 根据用户目标分数和专业，计算合适的院校分数区间
     */
    public List<Map<String, Object>> matchScore(Integer targetScore, String majorKeyword) {
        List<Map<String, Object>> result = new ArrayList<>();
        // 查找匹配的专业
        List<Major> majors = majorRepository.findByNameContaining(majorKeyword != null ? majorKeyword : "");
        Set<Long> uniIds = new HashSet<>();
        for (Major m : majors) uniIds.add(m.getUniversityId());

        for (Long uniId : uniIds) {
            University uni = universityRepository.findById(uniId).orElse(null);
            if (uni == null) continue;

            List<AdmissionScore> scores = scoreRepository.findByUniversityIdOrderByYearDesc(uniId);
            if (scores.isEmpty()) continue;

            // 取最近一年的平均分
            AdmissionScore latest = scores.get(0);
            BigDecimal avg = latest.getAvgScore();
            if (avg == null) avg = latest.getMinScore();
            if (avg == null) continue;

            double diff = targetScore - avg.doubleValue();

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("universityId", uni.getId());
            item.put("universityName", uni.getName());
            item.put("latestAvgScore", avg);
            item.put("scoreDiff", Math.round(diff * 10.0) / 10.0);
            item.put("level", diff >= 20 ? "冲刺" : (diff >= 0 ? "稳妥" : (diff >= -15 ? "保底" : "差距较大")));
            result.add(item);
        }
        result.sort((a, b) -> Double.compare((Double) b.get("scoreDiff"), (Double) a.get("scoreDiff")));
        return result;
    }
}
