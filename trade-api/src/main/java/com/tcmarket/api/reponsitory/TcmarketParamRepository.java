package com.tcmarket.api.reponsitory;

import com.tcmarket.api.entity.GroupSymbol;
import com.tcmarket.api.entity.TcmarketParam;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface TcmarketParamRepository extends JpaRepository<TcmarketParam, UUID> {
    @Query(value = "SELECT COUNT(t.id) FROM TcmarketParam t")
    int countRecord();

    @Query (value = "SELECT t FROM TcmarketParam t ORDER BY COALESCE(t.updatedDate, t.createdDate) DESC")
    List<TcmarketParam> getListTcmarketParam(Pageable pageable);

    @Query (value = "SELECT t FROM TcmarketParam t")
    List<TcmarketParam> getListTcmarketParam();
    @Query(value = "SELECT t.tcmarketValue FROM TcmarketParam t where t.tcmarketKey = 'TC_GROUP_SYMBOL_DATA'")
    String getValueMapGroupSymbol();

    @Query(value = "SELECT t FROM TcmarketParam t where t.tcmarketKey = 'TC_GROUP_SYMBOL_DATA'")
    TcmarketParam getMapGroupSymbol();
}
