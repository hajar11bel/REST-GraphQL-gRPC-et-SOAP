package ma.formations.multiconnector.presentation.rest;

import ma.formations.multiconnector.dtos.bankaccount.*;
import ma.formations.multiconnector.service.IBankAccountService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class BankAccountRestController {

    private final IBankAccountService service;

    public BankAccountRestController(IBankAccountService service) {
        this.service = service;
    }

    @GetMapping
    public List<BankAccountDto> accounts() {
        return service.getAllBankAccounts();
    }

    @GetMapping("/{rib}")
    public BankAccountDto account(@PathVariable String rib) {
        return service.getBankAccountByRib(rib);
    }

    @PostMapping
    public AddBankAccountResponse create(@RequestBody AddBankAccountRequest dto) {
        return service.saveBankAccount(dto);
    }
}
