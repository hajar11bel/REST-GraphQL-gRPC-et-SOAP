package ma.formations.multiconnector.presentation.soap;

import jakarta.jws.*;
import jakarta.jws.soap.SOAPBinding;
import ma.formations.multiconnector.dtos.customer.*;
import ma.formations.multiconnector.dtos.bankaccount.*;
import ma.formations.multiconnector.dtos.transaction.*;
import ma.formations.multiconnector.service.*;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@WebService(serviceName = "BankWS")
@SOAPBinding
public class BankSoapController {

    private final ICustomerService customerService;
    private final IBankAccountService bankService;
    private final ITransactionService transactionService;

    public BankSoapController(ICustomerService customerService,
                              IBankAccountService bankService,
                              ITransactionService transactionService) {
        this.customerService = customerService;
        this.bankService = bankService;
        this.transactionService = transactionService;
    }

    @WebMethod
    @WebResult(name = "Customer")
    public List<CustomerDto> customers() {
        return customerService.getAllCustomers();
    }

    @WebMethod
    public CustomerDto customerByIdentity(
            @WebParam(name = "identity") String identity) {
        return customerService.getCustomByIdentity(identity);
    }

    @WebMethod
    public AddCustomerResponse createCustomer(
            @WebParam(name = "customer") AddCustomerRequest dto) {
        return customerService.createCustomer(dto);
    }

    @WebMethod
    public UpdateCustomerResponse changeCustomer(
            @WebParam(name = "identityRef") String identityRef,
            @WebParam(name = "customer") UpdateCustomerRequest dto) {
        return customerService.updateCustomer(identityRef, dto);
    }

    @WebMethod
    public String deleteCustomer(
            @WebParam(name = "identityRef") String identityRef) {
        return customerService.deleteCustomerByIdentityRef(identityRef);
    }

    @WebMethod
    @WebResult(name = "BankAccount")
    public List<BankAccountDto> bankAccounts() {
        return bankService.getAllBankAccounts();
    }

    @WebMethod
    public BankAccountDto bankAccountByRib(
            @WebParam(name = "rib") String rib) {
        return bankService.getBankAccountByRib(rib);
    }

    @WebMethod
    public AddBankAccountResponse createBankAccount(
            @WebParam(name = "account") AddBankAccountRequest dto) {
        return bankService.saveBankAccount(dto);
    }

    @WebMethod
    public AddWirerTransferResponse createWirerTransfer(
            @WebParam(name = "transfer") AddWirerTransferRequest dto) {
        return transactionService.wiredTransfer(dto);
    }

    @WebMethod
    @WebResult(name = "Transaction")
    public List<TransactionDto> getTransactions(
            @WebParam(name = "request") GetTransactionListRequest dto) {
        return transactionService.getTransactions(dto);
    }
}
