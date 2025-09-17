package com.tcmarket.api.reponsitory;

import com.tcmarket.api.entity.UserProfile;
import com.tcmarket.api.enums.UserProfilEnum;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

public interface UserProfileRepository extends JpaRepository<UserProfile, UUID> {
    @Query(value = "select up from UserProfile up where up.user.id =:userId and up.verifyIdentity =:verifyIdentity")
    UserProfile getUserProfile(UUID userId, UserProfilEnum verifyIdentity);

    @Query(value = "select up from UserProfile up where up.verifyIdentity = 'PENDING'")
    LinkedList<UserProfile> getListUserProfilePending();

    @Query(value = "select up from UserProfile up where up.id =:id and up.verifyIdentity = 'PENDING'")
    UserProfile getUserProfileID(UUID id);

    @Query(value = "select up from UserProfile up where up.user.id =:id and up.verifyIdentity = 'PENDING'")
    UserProfile getListUserProfileIDPending(UUID id);

    @Query(value = "select up from UserProfile up where up.user.id =:userId order by up.updatedDate desc ")
    List<UserProfile> getListAllUserProfile(UUID userId);

    @Query (value = "SELECT COUNT(id) FROM UserProfile WHERE verifyIdentity='PENDING'")
    int countListProfilePending();

    @Query(value = "select up from UserProfile up where up.user.id=:id")
    UserProfile getProfileById(UUID id);
}
