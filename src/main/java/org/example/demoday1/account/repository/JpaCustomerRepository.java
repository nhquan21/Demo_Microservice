package org.example.demoday1.account.repository;

import org.example.demoday1.account.domain.Account;
import org.example.demoday1.user.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JpaCustomerRepository extends JpaRepository<Account,Long>, JpaSpecificationExecutor<Account> {
    boolean existsByUser(User user);
    Optional<Account> findByUser(User user);
    Account findByUserEmail(String userEmail);
    Optional<Account> findAccountById(Long id);
}
