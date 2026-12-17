package com.grocery.inventory.repository;

import com.grocery.inventory.model.GroceryItem;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface GroceryItemRepository
        extends JpaRepository<GroceryItem, Long>, JpaSpecificationExecutor<GroceryItem> {

    /** Row lock so two people tapping +/- at the same moment never overwrite each other. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from GroceryItem i where i.id = :id")
    Optional<GroceryItem> findByIdForUpdate(@Param("id") Long id);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
