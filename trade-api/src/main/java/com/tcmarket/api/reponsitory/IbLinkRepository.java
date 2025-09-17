package com.tcmarket.api.reponsitory;

import com.tcmarket.api.entity.IB;
import com.tcmarket.api.entity.IbLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.UUID;

public interface IbLinkRepository extends JpaRepository<IbLink, UUID> {
    @Query(value = "select i from IbLink i where i.userId =:idParent and i.userGenId=:userGenId and i.deletedDate is null")
    IbLink checkIblink(UUID idParent,UUID userGenId);
}
