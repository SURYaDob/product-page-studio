package com.productpage.studio.repository;

import com.productpage.studio.model.Draft;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DraftRepository extends JpaRepository<Draft, Long> {
    Optional<Draft> findByProduct_Id(Long productId);
}
