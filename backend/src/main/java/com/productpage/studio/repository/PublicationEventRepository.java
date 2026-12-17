package com.productpage.studio.repository;

import com.productpage.studio.model.PublicationEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PublicationEventRepository extends JpaRepository<PublicationEvent, Long> {
}
