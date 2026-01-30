package org.example.demoday1.account.application;

import lombok.extern.slf4j.Slf4j;
import org.example.demoday1.account.application.dto.CreatedAccountDTO;
import org.example.demoday1.account.application.dto.DisplayCardAccount;
import org.example.demoday1.account.domain.Account;
import org.example.demoday1.account.domain.CustomerSpecification;
import org.example.demoday1.account.mapper.AccountMapper;
import org.example.demoday1.account.repository.JpaCustomerRepository;
import org.example.demoday1.sharedkernel.service.Response;
import org.example.demoday1.user.domain.User;
import org.example.demoday1.user.repository.JpaUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class AccountService {

    private final JpaCustomerRepository jpaCustomerRepository;
    private final JpaUserRepository jpaUserRepository;
    private final AccountMapper accountMapper;
    private final KafkaTemplate<String,String> kafkaTemplate;

    @Autowired
    public AccountService(JpaCustomerRepository jpaCustomerRepository, JpaUserRepository jpaUserRepository, AccountMapper accountMapper, KafkaTemplate<String,String> kafkaTemplate) {
        this.jpaCustomerRepository = jpaCustomerRepository;
        this.jpaUserRepository = jpaUserRepository;
        this.accountMapper = accountMapper;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional(readOnly = true)
    public Response<List<DisplayCardAccount>> getAllAccounts() {
        log.info("📌 [GET] Lấy tất cả tài khoản");

        List<Account> accounts = jpaCustomerRepository.findAll();
        log.debug("➡ Số lượng account lấy được: {}", accounts.size());

        List<DisplayCardAccount> cardAccounts =
                accountMapper.listAccountDTOToListDisplayCardAccount(accounts);

        return Response.success(cardAccounts);
    }

    public Response<DisplayCardAccount> findByUserEmail(String email) {
        Account account = jpaCustomerRepository.findByUserEmail(email);
        DisplayCardAccount cardAccount =  accountMapper.accountDTOToDisplayCardAccount(account);
        return Response.success(cardAccount);
    }

    @Transactional
    public Response<DisplayCardAccount> createAccount(CreatedAccountDTO dto) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        User user = jpaUserRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user: " + username));

        if (jpaCustomerRepository.existsByUser(user)) {
            return Response.badRequest("User này đã có tài khoản rồi.");
        }

        Account account = accountMapper.createdAccountDTOToAccount(dto);
        account.setUser(user);
        Account saved = jpaCustomerRepository.save(account);
        DisplayCardAccount display = accountMapper.accountDTOToDisplayCardAccount(saved);

        return Response.created(display);
    }

    @Transactional
    public void deleteAccountById(Long id) {
        Account account = jpaCustomerRepository.findAccountById(id)
                .orElseThrow(() -> new RuntimeException("Account không tồn tại id: "+id));
        jpaCustomerRepository.delete(account);
        Response.success("Account deleted");
    }

    @Transactional
    public Response<DisplayCardAccount> updateAccount(CreatedAccountDTO createdAccountDTO) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        User user = jpaUserRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user: " + username));

        Account account = jpaCustomerRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("User chưa có tài khoản để cập nhật"));


        if (createdAccountDTO.balance() != null && createdAccountDTO.balance().compareTo(BigDecimal.ZERO) >= 0) {
            account.setBalance(createdAccountDTO.balance());
        }

        Account saved = jpaCustomerRepository.save(account);

        DisplayCardAccount display = accountMapper.accountDTOToDisplayCardAccount(saved);

        return Response.created(display);
    }

    public Response<DisplayCardAccount> getAccountById(Long id) {
        Optional<Account> accountOpt = jpaCustomerRepository.findAccountById(id);

        if (accountOpt.isEmpty()) {
            return Response.badRequest("Account không tồn tại với id: " + id);
        }

        DisplayCardAccount display = accountMapper.accountDTOToDisplayCardAccount(accountOpt.get());
        return Response.success(display);
    }

    public Page<DisplayCardAccount> searchAccounts(
            BigDecimal minBalance,
            BigDecimal maxBalance,
            int page,
            int size,
            String sortField,
            String sortDir
    ) {

        Specification<Account> spec = null;


        if (minBalance != null && maxBalance != null) {
            Specification<Account> balanceSpec = CustomerSpecification.hasBalanceBetween(minBalance, maxBalance);
            spec = (spec == null) ? balanceSpec : spec.and(balanceSpec);
        }

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortField).ascending()
                : Sort.by(sortField).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Account> accountsPage = jpaCustomerRepository.findAll(spec, pageable);

        Page<DisplayCardAccount> dtoPage = accountsPage.map(accountMapper::accountDTOToDisplayCardAccount);

        return dtoPage;
    }


}
