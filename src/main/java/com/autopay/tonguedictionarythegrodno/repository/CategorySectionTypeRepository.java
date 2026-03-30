package com.autopay.tonguedictionarythegrodno.repository;

import com.autopay.tonguedictionarythegrodno.entity.CategorySectionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface CategorySectionTypeRepository extends JpaRepository<CategorySectionType, Integer> {
    List<CategorySectionType> findByCategoryIdOrderByOrderNum(Integer categoryId);
    List<CategorySectionType> findByCategoryIdAndIsRequiredTrueOrderByOrderNum(Integer categoryId);

    @Modifying
    @Transactional
    void deleteByCategoryId(Integer categoryId);

    @Modifying
    @Transactional
    void deleteBySectionTypeId(Integer sectionTypeId);

    boolean existsByCategoryIdAndSectionTypeId(Integer categoryId, Integer sectionTypeId);
}
