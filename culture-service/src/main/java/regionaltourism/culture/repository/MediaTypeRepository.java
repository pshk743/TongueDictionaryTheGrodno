package regionaltourism.culture.repository;

import regionaltourism.culture.entity.MediaType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MediaTypeRepository extends JpaRepository<MediaType, Integer> {
    Optional<MediaType> findByCode(String code);
}
