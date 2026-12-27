package ma.formations.multiconnector.presentation.rest;

import ma.formations.multiconnector.dtos.transaction.*;
import ma.formations.multiconnector.service.ITransactionService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionRestController {

    private final ITransactionService service;

    public TransactionRestController(ITransactionService service) {
        this.service = service;
    }

    @PostMapping("/transfer")
    public AddWirerTransferResponse transfer(
            @RequestBody AddWirerTransferRequest dto) {
        return service.wiredTransfer(dto);
    }

    @PostMapping("/search")
    public List<TransactionDto> transactions(
            @RequestBody GetTransactionListRequest dto) {
        return service.getTransactions(dto);
    }
}
