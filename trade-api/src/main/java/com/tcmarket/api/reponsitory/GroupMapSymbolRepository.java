package com.tcmarket.api.reponsitory;

import com.tcmarket.api.entity.GroupMapSymbol;
import com.tcmarket.api.entity.GroupSymbol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.UUID;

public interface GroupMapSymbolRepository extends JpaRepository<GroupMapSymbol, UUID> {
    @Query(value = "select gmb from GroupMapSymbol gmb where gmb.groupSymbol.id =:groupSymbol and gmb.symbol.id=:symbolId and gmb.deletedDate is null")
    GroupMapSymbol findBySymbolOnGroupSymbol(UUID symbolId, UUID groupSymbol);
}
