package com.tcmarket.api.reponsitory;

import com.tcmarket.api.entity.BankAccountAdmin;
import com.tcmarket.api.entity.Group;
import com.tcmarket.api.entity.User;
import com.tcmarket.api.enums.BankAccountAdminEnum;
import com.tcmarket.api.enums.BankAccountEnum;
import com.tcmarket.api.enums.GroupEnum;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BankAccountAdminRepository extends JpaRepository<BankAccountAdmin, UUID> {
    @Query(value = "select g from BankAccountAdmin g where g.id =:id and g.deletedDate is null ORDER BY COALESCE(g.updatedDate, g.createdDate) DESC")
    BankAccountAdmin getBankAccountAdminId(UUID id);

    @Query(value = "select g from BankAccountAdmin g where g.deletedDate is null ORDER BY COALESCE(g.updatedDate, g.createdDate) DESC")
    LinkedList<BankAccountAdmin> listAllBankAccountAdmin();

    @Query(value = "select g from BankAccountAdmin g where g.typeBankAccountAdmin =:typeDigitalCurrency and g.deletedDate is null and g.primaryAccount = 1 and g.expiryDate > current_timestamp")
    List<BankAccountAdmin> getBankAccountAdminByType(BankAccountAdminEnum typeDigitalCurrency);

    @Query(value = "select g from BankAccountAdmin g where g.typeBankAccountAdmin='BANK' and g.deletedDate is null ORDER BY COALESCE(g.updatedDate, g.createdDate) DESC")
    List<BankAccountAdmin> getListBankAdmin(Pageable pageable);

    @Query(value = "select g from BankAccountAdmin g where g.typeBankAccountAdmin='USDT' and g.deletedDate is null ORDER BY COALESCE(g.updatedDate , g.createdDate) desc")
    List<BankAccountAdmin> getListUsdtAdmin(Pageable pageable);

    @Query (value = "SELECT COUNT(id) FROM BankAccountAdmin WHERE typeBankAccountAdmin='BANK' and deletedDate is null")
    int countListBankAdmin();

    @Query (value = "SELECT COUNT(id) FROM BankAccountAdmin WHERE typeBankAccountAdmin='USDT' and deletedDate is null")
    int countListUsdtAdmin();

    @Query(value = "select g from BankAccountAdmin g where g.deletedDate is null and g.primaryAccount=1 and g.typeBankAccountAdmin='BANK'")
    BankAccountAdmin checkPrimaryBankAccount();

    @Query(value = "select g from BankAccountAdmin g where g.deletedDate is null and g.primaryAccount=1 and g.typeBankAccountAdmin='USDT'")
    BankAccountAdmin checkPrimaryUsdtAccount();

    @Query(value = "select g from BankAccountAdmin g where g.deletedDate is null and g.primaryAccount=1 and g.typeBankAccountAdmin='USDT' and g.id=:id")
    BankAccountAdmin checkPrimaryUsdtAccountById(UUID id);

    @Query(value = "select g from BankAccountAdmin g where g.deletedDate is null and g.primaryAccount=1 and g.typeBankAccountAdmin='BANK' and g.id=:id")
    BankAccountAdmin checkPrimaryBankAccountById(UUID id);
}
