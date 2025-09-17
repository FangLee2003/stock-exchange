package com.tcmarket.api.reponsitory;

import com.tcmarket.api.common.PageResponse;
import com.tcmarket.api.entity.Group;
import com.tcmarket.api.enums.GroupEnum;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.*;

public interface GroupRepository extends JpaRepository<Group, UUID> {
    @Query(value = "select g from Group g where g.id =:id and g.deletedDate is null")
    Group getGroupByGroupId(UUID id);
    @Query(value = "select g from Group g where g.deletedDate is null ORDER BY COALESCE(g.updatedDate, g.createdDate) DESC")
    LinkedList<Group> listAllGroup();
    Optional<Group> findById(UUID id);
    @Query(value = "select g from Group g where g.deletedDate is null and g.type = :type")
    LinkedList<Group> filterListAllGroup(GroupEnum type);
    @Query (value = "SELECT COUNT(g.id) FROM Group g where g.deletedDate is null")
    int countListGroup();
    @Query(value = "select g from Group g where g.deletedDate is null")
    LinkedList<Group> getAllListGroup(Pageable pageable);
}
