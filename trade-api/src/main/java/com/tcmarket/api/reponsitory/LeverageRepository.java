package com.tcmarket.api.reponsitory;

import com.tcmarket.api.entity.BankAccount;
import com.tcmarket.api.entity.Leverage;
import com.tcmarket.api.entity.User;
import com.tcmarket.api.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LeverageRepository extends JpaRepository<Leverage, UUID> {
    @Query(value = "select l from Leverage  l where l.leverageCode =:leverageCode")
    Leverage getLeverByCode(String leverageCode);

}
