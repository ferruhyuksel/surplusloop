package com.surplusloop.user.infrastructure;

import com.surplusloop.user.domain.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    @EntityGraph(attributePaths = "company")
    Optional<User> findByEmailIgnoreCase(String email);

    @EntityGraph(attributePaths = "company")
    Optional<User> findWithCompanyById(Long id);

    boolean existsByEmailIgnoreCase(String email);

    /** Admin arama: e-posta, ad veya şirket adında geçen (büyük/küçük harf duyarsız). */
    @EntityGraph(attributePaths = "company")
    @Query("""
            select u from User u left join u.company c
            where :q = ''
               or lower(u.email) like lower(concat('%', :q, '%'))
               or lower(u.fullName) like lower(concat('%', :q, '%'))
               or lower(c.name) like lower(concat('%', :q, '%'))
            """)
    Page<User> search(@Param("q") String q, Pageable pageable);
}
