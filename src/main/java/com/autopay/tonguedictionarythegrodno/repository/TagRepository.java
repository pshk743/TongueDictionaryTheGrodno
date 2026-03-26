package com.autopay.tonguedictionarythegrodno.repository;

import com.autopay.tonguedictionarythegrodno.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TagRepository extends JpaRepository<Tag, Integer> {
    List<Tag> findByLanguageId(Integer languageId);
    Optional<Tag> findByNameAndLanguageId(String name, Integer languageId);
    Optional<Tag> findByName(String name);
}
