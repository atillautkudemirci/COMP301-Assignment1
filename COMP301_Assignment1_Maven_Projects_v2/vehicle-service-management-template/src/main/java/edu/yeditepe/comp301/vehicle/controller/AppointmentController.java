package edu.yeditepe.comp301.vehicle.controller;

import edu.yeditepe.comp301.vehicle.dto.AppointmentRequest;
import edu.yeditepe.comp301.vehicle.entity.ServiceAppointment;
import edu.yeditepe.comp301.vehicle.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping("/appointments")
    public ResponseEntity<ServiceAppointment> create(
            @Valid @RequestBody AppointmentRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(appointmentService.createAppointment(request));
    }

    @GetMapping("/appointments/{id}")
    public ServiceAppointment getAppointment(
            @PathVariable Long id
    ) {
        return appointmentService.getAppointment(id);
    }

    @GetMapping("/vehicles/{id}/appointments")
    public List<ServiceAppointment> getByVehicle(
            @PathVariable Long id
    ) {
        return appointmentService.getByVehicle(id);
    }

    @GetMapping("/appointments")
    public List<ServiceAppointment> getByStatusAndDate(
            @RequestParam String status,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date
    ) {
        return appointmentService.getByStatusAndDate(status, date);
    }
}