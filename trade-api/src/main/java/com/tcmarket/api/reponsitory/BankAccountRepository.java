package com.tcmarket.api.reponsitory;

import com.tcmarket.api.entity.BankAccount;
import com.tcmarket.api.entity.Group;
import com.tcmarket.api.entity.UserOTP;
import com.tcmarket.api.entity.UserProfile;
import com.tcmarket.api.enums.BankAccountEnum;
import com.tcmarket.api.enums.UserProfilEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.LinkedList;
import java.util.Optional;
import java.util.UUID;

public interface BankAccountRepository extends JpaRepository<BankAccount, UUID> {

    @Query("select ba from BankAccount ba where ba.user.id =:id and ba.typeBankAccount=:typeBankAccount")
    LinkedList<BankAccount> getBankAccountByType(UUID id, BankAccountEnum typeBankAccount);

    @Query("select ba from BankAccount ba where ba.id =:id and ba.user.id=:userID")
    BankAccount isCheckBankAccount(UUID id, UUID userID);
    @Query(value = "select g from BankAccount g where g.user=:id")
    LinkedList<BankAccount> getBankAccountById(UUID id);
}
