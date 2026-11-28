package com.sembunly.vype.modules.social.repository;

import com.sembunly.vype.modules.user.entity.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.*;

public interface SocialUserRepository extends Repository<User, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.id in :ids order by u.id")
    List<User> lockUsers(@Param("ids") Collection<UUID> ids);

    @Query(value = "select distinct u from UserProfile p join p.user u " +
            "where u.active = 1 and u.deletedAt is null and u.status = com.sembunly.vype.modules.user.entity.User.Status.ACTIVE " +
            "and u.id <> :viewerId " +
            "and (lower(u.username) like lower(concat('%', :query, '%')) " +
            "or lower(p.displayName) like lower(concat('%', :query, '%'))) " +
            "and not exists (select b.id from Block b where " +
            "(b.blocker.id = :viewerId and b.blocked.id = u.id) or " +
            "(b.blocker.id = u.id and b.blocked.id = :viewerId))",
            countQuery = "select count(distinct u.id) from UserProfile p join p.user u " +
                    "where u.active = 1 and u.deletedAt is null and u.status = com.sembunly.vype.modules.user.entity.User.Status.ACTIVE " +
                    "and u.id <> :viewerId " +
                    "and (lower(u.username) like lower(concat('%', :query, '%')) " +
                    "or lower(p.displayName) like lower(concat('%', :query, '%'))) " +
                    "and not exists (select b.id from Block b where " +
                    "(b.blocker.id = :viewerId and b.blocked.id = u.id) or " +
                    "(b.blocker.id = u.id and b.blocked.id = :viewerId))")
    Page<User> searchVisible(@Param("viewerId") UUID viewerId, @Param("query") String query, Pageable pageable);
}
