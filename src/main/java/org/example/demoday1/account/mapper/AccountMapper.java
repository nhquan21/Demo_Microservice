package org.example.demoday1.account.mapper;

import org.example.demoday1.account.application.dto.CreatedAccountDTO;
import org.example.demoday1.account.application.dto.DisplayCardAccount;
import org.example.demoday1.account.domain.Account;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AccountMapper {
    Account createdAccountDTOToAccount(CreatedAccountDTO createdAccountDTO);
    DisplayCardAccount  accountDTOToDisplayCardAccount(Account account);
    List<DisplayCardAccount> listAccountDTOToListDisplayCardAccount(List<Account> accounts);
}
