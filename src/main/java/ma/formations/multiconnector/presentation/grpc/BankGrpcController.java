package ma.formations.multiconnector.presentation.grpc;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;

import ma.formations.multiconnector.grpc.stub.Bank;
import ma.formations.multiconnector.grpc.stub.BankServiceGrpc;
import ma.formations.multiconnector.service.*;
import ma.formations.multiconnector.dtos.customer.*;
import ma.formations.multiconnector.dtos.bankaccount.*;
import ma.formations.multiconnector.dtos.transaction.*;
import ma.formations.multiconnector.dtos.user.UserDto;
import ma.formations.multiconnector.service.exception.BusinessException;

import org.modelmapper.ModelMapper;
import java.util.function.Supplier;

@GrpcService
@RequiredArgsConstructor
public class BankGrpcController extends BankServiceGrpc.BankServiceImplBase {

    private final ICustomerService customerService;
    private final IBankAccountService bankAccountService;
    private final ITransactionService transactionService;
    private final ModelMapper mapper;

    private String text(Object value) {
        return value == null ? "" : value.toString();
    }

    private Bank.CustomerDTO customer(CustomerDto dto) {
        return Bank.CustomerDTO.newBuilder()
                .setId(dto.getId() == null ? 0L : dto.getId())
                .setUsername(text(dto.getUsername()))
                .setIdentityRef(text(dto.getIdentityRef()))
                .setFirstname(text(dto.getFirstname()))
                .setLastname(text(dto.getLastname()))
                .build();
    }

    private Bank.BankAccountDto account(BankAccountDto dto) {
        var builder = Bank.BankAccountDto.newBuilder()
                .setId(dto.getId() == null ? 0L : dto.getId())
                .setRib(text(dto.getRib()))
                .setAmount(dto.getAmount() == null ? 0.0 : dto.getAmount())
                .setCreatedAt(text(dto.getCreatedAt()))
                .setAccountStatus(text(dto.getAccountStatus()));

        if (dto.getCustomer() != null) {
            builder.setCustomer(customer(dto.getCustomer()));
        }

        return builder.build();
    }

    private Bank.UserDto user(UserDto dto) {
        return Bank.UserDto.newBuilder()
                .setUsername(text(dto.getUsername()))
                .setFirstname(text(dto.getFirstname()))
                .setLastname(text(dto.getLastname()))
                .build();
    }

    private Bank.TransactionDto transaction(TransactionDto dto) {
        var builder = Bank.TransactionDto.newBuilder()
                .setCreatedAt(text(dto.getCreatedAt()))
                .setTransactionType(text(dto.getTransactionType()))
                .setAmount(dto.getAmount() == null ? 0.0 : dto.getAmount());

        if (dto.getBankAccount() != null) {
            builder.setBankAccount(account(dto.getBankAccount()));
        }

        if (dto.getUser() != null) {
            builder.setUser(user(dto.getUser()));
        }

        return builder.build();
    }

    private <T> void execute(StreamObserver<T> observer, Supplier<T> action) {
        try {
            observer.onNext(action.get());
            observer.onCompleted();
        } catch (BusinessException e) {
            observer.onError(Status.INVALID_ARGUMENT
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        } catch (Exception e) {
            observer.onError(Status.INTERNAL
                    .withDescription("Internal server error")
                    .asRuntimeException());
        }
    }

    @Override
    public void customers(Bank.CustomersRequest request,
                          StreamObserver<Bank.CustomersResponse> observer) {
        execute(observer, () -> Bank.CustomersResponse.newBuilder()
                .addAllCustomers(customerService.getAllCustomers()
                        .stream().map(this::customer).toList())
                .build());
    }

    @Override
    public void customerByIdentity(Bank.CustomerByIdentityRequest request,
                                   StreamObserver<Bank.CustomerByIdentityResponse> observer) {
        execute(observer, () -> Bank.CustomerByIdentityResponse.newBuilder()
                .setCustomer(customer(customerService
                        .getCustomByIdentity(request.getIdentityRef())))
                .build());
    }

    @Override
    public void createCustomer(Bank.CreateCustomerRequest request,
                               StreamObserver<Bank.CreateCustomerResponse> observer) {
        execute(observer, () -> {
            var dto = AddCustomerRequest.builder()
                    .username(request.getUsername())
                    .identityRef(request.getIdentityRef())
                    .firstname(request.getFirstname())
                    .lastname(request.getLastname())
                    .build();

            var result = customerService.createCustomer(dto);

            return Bank.CreateCustomerResponse.newBuilder()
                    .setMessage(text(result.getMessage()))
                    .setCustomer(customer(mapper.map(result, CustomerDto.class)))
                    .build();
        });
    }

    @Override
    public void updateCustomer(Bank.UpdateCustomerRequest request,
                               StreamObserver<Bank.UpdateCustomerResponse> observer) {
        execute(observer, () -> {
            var updated = request.getUpdatedCustomer();

            var dto = UpdateCustomerRequest.builder()
                    .username(updated.getUsername())
                    .firstname(updated.getFirstname())
                    .lastname(updated.getLastname())
                    .build();

            var result = customerService.updateCustomer(
                    request.getIdentityRef(), dto);

            return Bank.UpdateCustomerResponse.newBuilder()
                    .setMessage(text(result.getMessage()))
                    .setCustomer(customer(mapper.map(result, CustomerDto.class)))
                    .build();
        });
    }

    @Override
    public void deleteCustomer(Bank.DeleteCustomerRequest request,
                               StreamObserver<Bank.DeleteCustomerResponse> observer) {
        execute(observer, () -> Bank.DeleteCustomerResponse.newBuilder()
                .setMessage(text(customerService
                        .deleteCustomerByIdentityRef(request.getIdentityRef())))
                .build());
    }

    @Override
    public void bankAccounts(Bank.BankAccountsRequest request,
                             StreamObserver<Bank.BankAccountsResponse> observer) {
        execute(observer, () -> Bank.BankAccountsResponse.newBuilder()
                .addAllBankAccount(bankAccountService.getAllBankAccounts()
                        .stream().map(this::account).toList())
                .build());
    }

    @Override
    public void bankAccountByRib(Bank.BankAccountByRibRequest request,
                                 StreamObserver<Bank.BankAccountByRibResponse> observer) {
        execute(observer, () -> Bank.BankAccountByRibResponse.newBuilder()
                .setBankAccount(account(bankAccountService
                        .getBankAccountByRib(request.getRib())))
                .build());
    }

    @Override
    public void addBankAccount(Bank.AddBankAccountRequest request,
                               StreamObserver<Bank.AddBankAccountResponse> observer) {
        execute(observer, () -> {
            var dto = AddBankAccountRequest.builder()
                    .rib(request.getRib())
                    .amount(request.getAmount())
                    .customerIdentityRef(request.getCustomerIdentityRef())
                    .build();

            var result = bankAccountService.saveBankAccount(dto);

            return Bank.AddBankAccountResponse.newBuilder()
                    .setMessage(text(result.getMessage()))
                    .setBankAccount(account(mapper.map(result, BankAccountDto.class)))
                    .build();
        });
    }

    @Override
    public void addWirerTransfer(Bank.AddWirerTransferRequest request,
                                 StreamObserver<Bank.AddWirerTransferResponse> observer) {
        execute(observer, () -> {
            var dto = AddWirerTransferRequest.builder()
                    .ribFrom(request.getRibFrom())
                    .ribTo(request.getRibTo())
                    .amount(request.getAmount())
                    .username(request.getUsername())
                    .build();

            var result = transactionService.wiredTransfer(dto);

            return Bank.AddWirerTransferResponse.newBuilder()
                    .setMessage(text(result.getMessage()))
                    .setTransactionFrom(transaction(result.getTransactionFrom()))
                    .setTransactionTo(transaction(result.getTransactionTo()))
                    .build();
        });
    }

    @Override
    public void getTransactions(Bank.GetTransactionsRequest request,
                                StreamObserver<Bank.GetTransactionsResponse> observer) {
        execute(observer, () -> {
            var dto = GetTransactionListRequest.builder()
                    .rib(request.getRib())
                    .dateFrom(request.getDateFrom())
                    .dateTo(request.getDateTo())
                    .build();

            return Bank.GetTransactionsResponse.newBuilder()
                    .addAllTransaction(transactionService.getTransactions(dto)
                            .stream().map(this::transaction).toList())
                    .build();
        });
    }
}
