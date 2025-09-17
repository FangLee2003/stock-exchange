package com.tcmarket.api.reponsitory;

import com.tcmarket.api.entity.CurrencyAdmin;
import com.tcmarket.api.entity.GroupSymbol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.LinkedList;
import java.util.UUID;

public interface CurrencyAdminRepository extends JpaRepository<CurrencyAdmin, UUID> {
    @Query(value = "select g from CurrencyAdmin g where g.id =:id and g.deletedDate is null")
    CurrencyAdmin getCurrencyAdminId(UUID id);
    @Query(value = "select g from CurrencyAdmin g where g.deletedDate is null ORDER BY COALESCE(g.updatedDate,g.createdDate) desc")
    LinkedList<CurrencyAdmin> listAllCurrencyAdmin();
    @Query(value = "select g from CurrencyAdmin g where g.currency =:currency and g.deletedDate is null")
    CurrencyAdmin getCurrencyAdminIdByType(String currency);
    @Query(value = "select g from CurrencyAdmin g where g.id =:id and g.deletedDate is null")
    CurrencyAdmin getCurrencyAdminById(UUID id);
    @Query(value = "select count(g) from CurrencyAdmin g where g.deletedDate is null")
    int countCurrencyAdmin();
    @Query(value = "select g from CurrencyAdmin g where g.currency =:code and g.deletedDate is null")
    CurrencyAdmin getCurrency(String code);

    @Query(value = "select g from CurrencyAdmin g where g.deletedDate is null")
    CurrencyAdmin getAmountCurrencyAdmin();
}
