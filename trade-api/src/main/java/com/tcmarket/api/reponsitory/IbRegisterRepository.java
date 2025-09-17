package com.tcmarket.api.reponsitory;

import com.tcmarket.api.entity.IB;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.UUID;

public interface IbRegisterRepository extends JpaRepository<IB, UUID> {
    @Query(value = "select l from IB l where l.userId =:idParent")
    IB checkLevel(UUID idParent);

    @Query(value = "select l from IB l where l.userId =:id")
    IB checkUserIdExists(UUID id);


    @Query(value = "select l from IB l where l.idParent =:id")
    IB checkUserParentIdExists(UUID id);

}
