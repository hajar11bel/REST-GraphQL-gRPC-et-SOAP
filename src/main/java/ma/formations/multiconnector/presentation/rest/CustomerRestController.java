package ma.formations.multiconnector.presentation.rest;

import ma.formations.multiconnector.dtos.customer.*;
import ma.formations.multiconnector.service.ICustomerService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerRestController {

    private final ICustomerService service;

    public CustomerRestController(ICustomerService service) {
        this.service = service;
    }

    @GetMapping
    public List<CustomerDto> customers() {
        return service.getAllCustomers();
    }

    @GetMapping("/{identity}")
    public CustomerDto customer(@PathVariable String identity) {
        return service.getCustomByIdentity(identity);
    }

    @PostMapping
    public AddCustomerResponse create(@RequestBody AddCustomerRequest dto) {
        return service.createCustomer(dto);
    }

    @PutMapping("/{identity}")
    public UpdateCustomerResponse update(
            @PathVariable String identity,
            @RequestBody UpdateCustomerRequest dto) {
        return service.updateCustomer(identity, dto);
    }

    @DeleteMapping("/{identity}")
    public String delete(@PathVariable String identity) {
        return service.deleteCustomerByIdentityRef(identity);
    }
}
