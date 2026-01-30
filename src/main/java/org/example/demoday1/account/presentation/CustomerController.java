package org.example.demoday1.account.presentation;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.example.demoday1.account.application.AccountService;
import org.example.demoday1.account.application.dto.CreatedAccountDTO;
import org.example.demoday1.account.application.dto.DisplayCardAccount;
import org.example.demoday1.sharedkernel.service.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/account")
public class CustomerController {
    private AccountService accountService;
    private static final String DEFAULT_PAGE_NUMBER = "0";
    private static final String DEFAULT_PAGE_SIZE = "10";
    private static final String DEFAULT_SORT_FIELD = "id";
    private static final String DEFAULT_SORT_DIRECTION = "asc";

    @Autowired
    public void setAccountService(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    public ResponseEntity<Response<List<DisplayCardAccount>>> getAll(){
        Response<List<DisplayCardAccount>> response = accountService.getAllAccounts();
        return ResponseEntity.status(response.getCode()).body(response);
    }

    @PostMapping("created")
    public Response<DisplayCardAccount> createAccount(@RequestBody CreatedAccountDTO createdAccountDTO) {
        return accountService.createAccount(createdAccountDTO);
    }

    @PutMapping("update")
    public Response<DisplayCardAccount>  updateAccount(@RequestBody CreatedAccountDTO createdAccountDTO) {
        return accountService.updateAccount(createdAccountDTO);
    }

    @GetMapping("/getByUserEmail")
    public ResponseEntity<Response<DisplayCardAccount>> getAccountByUserEmail(@RequestParam String email) {
        Response<DisplayCardAccount> cardAccount = accountService.findByUserEmail(email);
        return ResponseEntity.ok(cardAccount);
    }

    @GetMapping("/search")
    public Response<Page<DisplayCardAccount>> searchAccounts(
            @RequestParam(required = false) BigDecimal minBalance,
            @RequestParam(required = false) BigDecimal maxBalance,
            @RequestParam(defaultValue = DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = DEFAULT_SORT_FIELD) String sortField,
            @RequestParam(defaultValue = DEFAULT_SORT_DIRECTION) String sortDir
    ) throws JsonProcessingException {
        Page<DisplayCardAccount> pageResult = accountService.searchAccounts(
                minBalance, maxBalance, page, size, sortField, sortDir
        );

        return Response.success(pageResult);
    }

    @DeleteMapping("/deleted")
    public ResponseEntity<Response<String>> deleteAccountById(@RequestParam Long id) {
        accountService.deleteAccountById(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
