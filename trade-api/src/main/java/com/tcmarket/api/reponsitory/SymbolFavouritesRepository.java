package com.tcmarket.api.reponsitory;

import com.tcmarket.api.entity.AccountTransaction;
import com.tcmarket.api.entity.GroupSymbol;
import com.tcmarket.api.entity.Symbol;
import com.tcmarket.api.entity.SymbolFavourites;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface SymbolFavouritesRepository extends JpaRepository<SymbolFavourites, UUID> {
    @Query(value = "select s from SymbolFavourites s where s.id =:id")
    SymbolFavourites getSymbolFavouritesById(UUID id);

    @Query(value = "SELECT sy FROM SymbolFavourites sf left join Symbol  sy on sy.id = sf.symbolId WHERE sf.transId=:id")
    List<Symbol> getListAccountJoinSymbolFavourites(UUID id);

    @Query(value = "select s from SymbolFavourites s where s.transId =:tranId and s.symbolId=:symbolId")
    SymbolFavourites checkSymbolIsSaved(UUID tranId, UUID symbolId);

    @Query(value = "select s from SymbolFavourites s where s.transId =:tranId and s.symbolId=:symbolId")
    SymbolFavourites isSymbolFavourite(UUID tranId, UUID symbolId);

    @Query(value = "select s from SymbolFavourites s where s.transId =:id")
    List<SymbolFavourites> getListSymbolFavouriteByTranId(UUID id);
}
