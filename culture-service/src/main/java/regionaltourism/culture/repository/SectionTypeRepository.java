package regionaltourism.culture.repository;

import regionaltourism.culture.entity.SectionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SectionTypeRepository extends JpaRepository<SectionType, Integer> {
    List<SectionType> findByLanguageId(Integer languageId);
    Optional<SectionType> findByCode(String code);
}
