package com.vladb.gamecore_app.repository;

import com.vladb.gamecore_app.entity.Purchase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseRepository  extends JpaRepository<Purchase, Integer> {
    List<Purchase> findByUser_UserIdOrderByPurchaseDateDesc(Integer userId);
}
