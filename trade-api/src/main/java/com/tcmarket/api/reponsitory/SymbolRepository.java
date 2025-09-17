package com.tcmarket.api.reponsitory;

import com.tcmarket.api.entity.GroupSymbol;
import com.tcmarket.api.entity.Symbol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

public interface SymbolRepository  extends JpaRepository<Symbol, UUID> {
    @Query(value = "select s from Symbol s where s.symbol LIKE upper(concat('%', :symbol, '%')) ")
    LinkedList<Symbol> searchBySymbolCode(@Param("symbol") String symbol);

    @Query(value ="SELECT COUNT(s) FROM Symbol s JOIN GroupMapSymbol gms ON s.id = gms.symbol.id JOIN GroupSymbol gs ON gms.groupSymbol.id = gs.id WHERE gs.id =:id AND gms.deletedDate is null ")
    int countSymbolsByGroupName(UUID id);

    @Query(value = "SELECT s FROM Symbol s JOIN GroupMapSymbol gms ON s.id = gms.symbol.id JOIN GroupSymbol gs ON gms.groupSymbol.id = gs.id WHERE gs.id =:id AND gms.deletedDate is null ")
    LinkedList<Symbol> getSymbolsByGroupName(UUID id);

    @Query(value = "SELECT s FROM Symbol s where s.id =:id")
    Symbol getSymbolById(UUID id);

    @Query(value = "SELECT s FROM Symbol s")
    List<Symbol> getAllSymbols();

    @Query(value = "SELECT gs FROM Symbol s JOIN GroupMapSymbol gms ON s.id = gms.symbol.id JOIN GroupSymbol gs ON gms.groupSymbol.id = gs.id WHERE s.id =:id AND gms.deletedDate is null ")
    GroupSymbol getGroupBySymbol(UUID id);
}
