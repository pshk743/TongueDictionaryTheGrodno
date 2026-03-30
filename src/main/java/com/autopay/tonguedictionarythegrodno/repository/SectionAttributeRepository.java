package com.autopay.tonguedictionarythegrodno.repository;

import com.autopay.tonguedictionarythegrodno.entity.SectionAttribute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SectionAttributeRepository extends JpaRepository<SectionAttribute, Integer> {
    List<SectionAttribute> findBySectionTypeIdOrderByOrderNum(Integer sectionTypeId);
    List<SectionAttribute> findBySectionTypeIdAndLanguageIdOrderByOrderNum(Integer sectionTypeId, Integer languageId);
    void deleteBySectionTypeId(Integer sectionTypeId);
}
