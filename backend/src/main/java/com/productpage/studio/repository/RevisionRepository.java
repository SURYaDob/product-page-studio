package com.productpage.studio.repository;

import com.productpage.studio.model.Revision;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RevisionRepository extends JpaRepository<Revision, Long> {
    List<Revision> findByProduct_IdOrderByRevisionNumberDesc(Long productId);
    Optional<Revision> findTopByProduct_IdOrderByRevisionNumberDesc(Long productId);
    Optional<Revision> findByIdAndProduct_Id(Long id, Long productId);
}
