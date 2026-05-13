package de.demo.scdf.simulatorui.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface OrderStatusRepository extends JpaRepository<OrderStatusEntity, String> {

    @Query("SELECT o FROM OrderStatusEntity o ORDER BY o.createdAt DESC")
    List<OrderStatusEntity> findAllOrderedByCreatedAtDesc();
}
