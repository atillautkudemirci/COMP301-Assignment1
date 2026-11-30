package edu.yeditepe.comp301.vehicle.service;

import edu.yeditepe.comp301.vehicle.entity.*;
import edu.yeditepe.comp301.vehicle.dto.AppointmentRequest;
import edu.yeditepe.comp301.vehicle.repository.ServiceAppointmentRepository;
import edu.yeditepe.comp301.vehicle.client.PartsInventoryClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final ServiceAppointmentRepository appointmentRepository;
    private final CustomerService customerService;
    private final VehicleService vehicleService;
    private final PartsInventoryClient partsClient;

    @Transactional
    public ServiceAppointment createAppointment(
            AppointmentRequest request
    ) {
        Customer customer =
                customerService.getCustomer(request.customerId());

        Vehicle vehicle =
                vehicleService.getVehicle(request.vehicleId());

        if (!vehicle.getCustomer().getId().equals(customer.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Vehicle does not belong to the customer"
            );
        }

        Map<Long, Integer> quantities = new LinkedHashMap<>();

        for (var item : request.items()) {
            try {
                quantities.merge(
                        item.partId(), item.quantity(), Math::addExact
                );
            } catch (ArithmeticException e) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Invalid quantity"
                );
            }
        }

        Map<Long, BigDecimal> prices = new HashMap<>();

        for (var entry : quantities.entrySet()) {
            Long partId = entry.getKey();

            var part = partsClient.getPart(partId);

            if (!partsClient.checkAvailability(
                    partId, entry.getValue())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Insufficient stock for part: " + partId
                );
            }

            prices.put(partId, part.unitPrice());
        }

        ServiceAppointment appointment = new ServiceAppointment();

        appointment.setCustomer(customer);
        appointment.setVehicle(vehicle);
        appointment.setAppointmentDate(request.appointmentDate());
        appointment.setStatus("PENDING");

        BigDecimal total = BigDecimal.ZERO;

        for (var requestedItem : request.items()) {

            BigDecimal price = prices.get(requestedItem.partId());

            AppointmentItem item = new AppointmentItem();

            item.setDescription(requestedItem.description());
            item.setPartId(requestedItem.partId());
            item.setQuantity(requestedItem.quantity());
            item.setUnitPrice(price);

            BigDecimal subtotal = price.multiply(
                    BigDecimal.valueOf(requestedItem.quantity())
            );

            total = total.add(subtotal);

            appointment.addItem(item);
        }

        appointment.setEstimatedTotal(total);

        return appointmentRepository.save(appointment);
    }

    @Transactional(readOnly = true)
    public ServiceAppointment getAppointment(Long id) {
        ServiceAppointment appointment =
                appointmentRepository.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Appointment not found: " + id
                        ));

        appointment.getItems().size();

        return appointment;
    }

    @Transactional(readOnly = true)
    public List<ServiceAppointment> getByCustomer(Long id) {
        customerService.getCustomer(id);

        return loadItems(
                appointmentRepository.findByCustomerId(id)
        );
    }

    @Transactional(readOnly = true)
    public List<ServiceAppointment> getByVehicle(Long id) {
        vehicleService.getVehicle(id);

        return loadItems(
                appointmentRepository.findByVehicleId(id)
        );
    }

    public BigDecimal getCustomerTotal(Long id) {
        customerService.getCustomer(id);

        return appointmentRepository.totalByCustomerId(id);
    }

    @Transactional(readOnly = true)
    public List<ServiceAppointment> getByStatusAndDate(
            String status, LocalDate date
    ) {
        return loadItems(
                appointmentRepository.findByStatusAndDateAfter(
                        status, date
                )
        );
    }

    private List<ServiceAppointment> loadItems(
            List<ServiceAppointment> appointments
    ) {
        appointments.forEach(a -> a.getItems().size());
        return appointments;
    }
}