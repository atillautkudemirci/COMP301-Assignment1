package edu.yeditepe.comp301.vehicle.controller;

import edu.yeditepe.comp301.vehicle.dto.*;
import edu.yeditepe.comp301.vehicle.entity.*;
import edu.yeditepe.comp301.vehicle.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;
    private final VehicleService vehicleService;
    private final AppointmentService appointmentService;

    @PostMapping
    public ResponseEntity<Customer> registerCustomer(
            @Valid @RequestBody CustomerRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(customerService.registerCustomer(request));
    }

    @PostMapping("/{id}/vehicles")
    public ResponseEntity<Vehicle> registerVehicle(
            @PathVariable Long id,
            @Valid @RequestBody VehicleRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(vehicleService.registerVehicle(id, request));
    }

    @GetMapping("/{id}/vehicles")
    public List<Vehicle> getVehicles(@PathVariable Long id) {
        return vehicleService.getVehicles(id);
    }

    @GetMapping("/{id}/appointments")
    public List<ServiceAppointment> getAppointments(
            @PathVariable Long id
    ) {
        return appointmentService.getByCustomer(id);
    }

    @GetMapping("/{id}/appointments/total")
    public BigDecimal getTotal(@PathVariable Long id) {
        return appointmentService.getCustomerTotal(id);
    }
}