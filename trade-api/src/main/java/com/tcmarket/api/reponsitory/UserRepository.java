package com.tcmarket.api.reponsitory;


import com.tcmarket.api.dto.response.GetListEkycResponse;
import com.tcmarket.api.entity.IB;
import com.tcmarket.api.entity.User;
import com.tcmarket.api.enums.UserProfilEnum;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    User findByEmail(String email);

    @Query(value = "select u from User u where u.email =:email and u.isAdmin = 0")
    User getUserAuthenticate(String email);

    User findByEmailAndPassword(String email, String pass);

    @Query(value = "select u from User u where u.email =:email and u.password =:password and u.isAdmin =:isAdmin")
    User getAuthenticateAdmin(String email, String password, Integer isAdmin);

    @Query(value = "select u from User u where u.email =:email and u.password =:password  and u.isAdmin = 0")
    User getAuthenticateCustomer(String email, String password);

    @Query(value = "select u from User u where u.email =:email and u.isAdmin = 1")
    User checkLoginCustomerByAdmin(String email);

    @Query(value = "select u from User u inner join UserProfile up on u.id = up.user.id where u.email =:email and up.verifyIdentity =:verifyIdentity and  u.isAdmin =0")
    Object getListUserDetail(String email, UserProfilEnum verifyIdentity);

    @Query(value = "select u from User u where u.requestIb = 'REQUEST'")
    List<User> getRequestIb();

    @Query(value = "select u from User u left join UserProfile up on u.id = up.user.id where u.isAdmin=0 and up.verifyIdentity='PENDING' ORDER BY COALESCE(u.updatedDate, u.createdDate) DESC")
    List<User> getListUserDetail(Pageable pageable);

    @Query (value = "SELECT COUNT(id) FROM User where isAdmin=0")
    int countListUser();

    @Query (value = "SELECT u FROM User u where u.isAdmin=0 ORDER BY COALESCE(u.updatedDate, u.createdDate) DESC")
    List<User> getListCustomerDetail(Pageable pageable);

    @Query(value = "select u.userIb from User u where u.email =:requestEmail")
    UUID getIdFromEmail(String requestEmail);

    @Query(value = "select u from User u where u.email =:requestEmail and u.isAdmin = 0")
    User getUserByEmail(String requestEmail);
    @Query(value = "select u from User u where u.requestIb = 'REQUEST' and u.id=:id")
    User getUserRequestIb(UUID id);

    @Query(value = "select i from User u right join IB  i on u.userIb = i.userId where u.id=:id and u.isAdmin=0")
    IB getUserIbFromIdParent(UUID id);

    @Query(value = "select u from User u where u.isAdmin=1")
    User getIdParent();

    @Query(value = "select u from User u where u.userIb=:uuid")
    User findUserIb(UUID uuid);
}
