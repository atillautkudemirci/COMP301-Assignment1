package edu.yeditepe.comp301.vehicle.service;

import edu.yeditepe.comp301.vehicle.entity.Customer;
import edu.yeditepe.comp301.vehicle.dto.CustomerRequest;
import edu.yeditepe.comp301.vehicle.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    public Customer registerCustomer(CustomerRequest request) {
        Customer customer = new Customer();

        customer.setFullName(request.fullName());
        customer.setEmail(request.email());
        customer.setPhone(request.phone());

        return customerRepository.save(customer);
    }

    public Customer getCustomer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer not found: " + id
                ));
    }
}