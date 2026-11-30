package edu.yeditepe.comp301.vehicle.service;

import edu.yeditepe.comp301.vehicle.entity.*;
import edu.yeditepe.comp301.vehicle.dto.VehicleRequest;
import edu.yeditepe.comp301.vehicle.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final CustomerService customerService;

    public Vehicle registerVehicle(
            Long customerId, VehicleRequest request
    ) {
        Customer customer = customerService.getCustomer(customerId);

        Vehicle vehicle = new Vehicle();

        vehicle.setPlateNumber(request.plateNumber());
        vehicle.setBrand(request.brand());
        vehicle.setModel(request.model());
        vehicle.setProductionYear(request.productionYear());
        vehicle.setCustomer(customer);

        return vehicleRepository.save(vehicle);
    }

    public List<Vehicle> getVehicles(Long customerId) {
        customerService.getCustomer(customerId);

        return vehicleRepository.findByCustomerId(customerId);
    }

    public Vehicle getVehicle(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Vehicle not found: " + id
                ));
    }
}