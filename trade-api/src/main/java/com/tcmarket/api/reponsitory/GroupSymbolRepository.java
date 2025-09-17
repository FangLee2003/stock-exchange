package com.tcmarket.api.reponsitory;

import com.tcmarket.api.entity.AccountTransaction;
import com.tcmarket.api.entity.GroupSymbol;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface GroupSymbolRepository extends JpaRepository<GroupSymbol, UUID> {
    @Query(value = "select g from GroupSymbol g where g.id =:id and g.deletedDate is null")
    GroupSymbol getGroupSymbolByGroupSymbolId(UUID id);
    @Query (value = "SELECT COUNT(g) FROM GroupSymbol g where g.deletedDate is null ")
    int countListSymbolGroup();
    @Query (value = "SELECT g FROM GroupSymbol g where g.deletedDate is null ORDER BY COALESCE(g.updatedDate, g.createdDate) DESC")
    List<GroupSymbol> getListGroupSymbol(Pageable pageable);
}
