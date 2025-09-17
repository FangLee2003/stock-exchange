package com.tcmarket.api.reponsitory;

import com.tcmarket.api.dto.response.MasterResponse;
import com.tcmarket.api.entity.AccountTransaction;
import com.tcmarket.api.entity.Group;
import com.tcmarket.api.entity.Symbol;
import com.tcmarket.api.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

public interface AccountTransactionRepository extends JpaRepository<AccountTransaction, UUID> {
    @Query(value = "select ac from AccountTransaction ac where ac.id =:id and ac.user.id =:userId")
    AccountTransaction isCheckAccountExits(UUID id, UUID userId);
    @Query(value = "select u from AccountTransaction u where u.requestMaster = 'REQUEST'")
    List<AccountTransaction> getListRequest();
    @Query(value = "SELECT a FROM AccountTransaction a JOIN User u ON a.user = u.id WHERE a.requestMaster = 'REQUEST' ORDER BY COALESCE(a.updatedDate, a.createdDate) DESC")
    List<AccountTransaction> getListDetailRequest();

    @Query(value = "SELECT a FROM AccountTransaction a JOIN Group g ON a.group.id = g.id WHERE a.requestMaster = 'SUCCESS' AND g.type = 'LIVE'")
    List<AccountTransaction> getListMasterApprove(Pageable pageable);

    @Query (value = "SELECT COUNT(a) FROM AccountTransaction a JOIN Group g ON a.group.id = g.id WHERE a.requestMaster = 'SUCCESS' AND g.type = 'LIVE'")
    int countListMasterApprove();

    @Query(value = "SELECT a FROM AccountTransaction a JOIN Group g ON a.group.id = g.id WHERE a.user.id =:userId AND a.user =:userId AND g.type='LIVE' AND a.id!=:id")
    List<AccountTransaction> getListAccountForUser(UUID id, UUID userId);

    @Query (value = "SELECT COUNT(id) FROM AccountTransaction ")
    int countAccountTransactionById();

    @Query (value = "SELECT u FROM AccountTransaction u ORDER BY COALESCE(u.updatedDate, u.createdDate) DESC")
    List<AccountTransaction> getAccountListTransaction(Pageable pageable);

    @Query(value = "select COUNT(u.id) from AccountTransaction u where u.requestMaster = 'REQUEST'")
    int countRequestMaster();
    @Query(value = "select u from AccountTransaction u where u.requestMaster = 'REQUEST' and u.id=:id")
    AccountTransaction getAccountRequest(UUID id);
    @Query(value = "select u from AccountTransaction u where u.requestMaster = 'REQUEST'")
    List<AccountTransaction> getListAccountRequestMaster(Pageable pageable);

    @Query(value = "select u from AccountTransaction u where u.id=:id")
    AccountTransaction getAccountTransaction(UUID id);
    @Query(value = "select distinct u.leverageCode from AccountTransaction u order by u.leverageCode")
    LinkedList<String> getListLeverageCode();

    @Query(value = "select a from AccountTransaction a join Group g on g.id = a.group.id where a.id =:id and g.type = 'LIVE' and g.deletedDate is null")
    AccountTransaction checkLiveGroupByTransId(UUID id);
    @Query(value = "select count(a) from AccountTransaction a JOIN User u on u.id = a.user.id" +
            " WHERE (UPPER(u.email) LIKE UPPER(CONCAT('%', :email, '%')) OR UPPER(a.transactionAccount) LIKE UPPER(CONCAT('%', :email, '%'))) AND a.requestMaster = 'SUCCESS'")
    int countMasterResult(@Param("email") String email);

    @Query(value = "select a.id, a.user.id, a.transactionAccount, a.requestMaster, u.name, u.email, u.linkAvatar from AccountTransaction a JOIN User u on u.id = a.user.id" +
            " WHERE (UPPER(u.email) LIKE UPPER(CONCAT('%', :email, '%')) OR UPPER(a.transactionAccount) LIKE UPPER(CONCAT('%', :email, '%'))) AND a.requestMaster = 'SUCCESS'")
    Page<Object[]> responseMasterResult(@Param("email") String email, Pageable pageable);
}
