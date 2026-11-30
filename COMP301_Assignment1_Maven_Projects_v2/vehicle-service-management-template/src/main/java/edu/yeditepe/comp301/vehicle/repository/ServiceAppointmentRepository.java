package edu.yeditepe.comp301.vehicle.repository;

import edu.yeditepe.comp301.vehicle.entity.ServiceAppointment;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface ServiceAppointmentRepository
        extends JpaRepository<ServiceAppointment, Long> {

    @Query("SELECT a FROM ServiceAppointment a WHERE a.customer.id = :customerId")
    List<ServiceAppointment> findByCustomerId(
            @Param("customerId") Long customerId
    );

    @Query(name = "ServiceAppointment.findByVehicleId")
    List<ServiceAppointment> findByVehicleId(
            @Param("vehicleId") Long vehicleId
    );

    @Query(name = "ServiceAppointment.totalByCustomerId")
    BigDecimal totalByCustomerId(
            @Param("customerId") Long customerId
    );

    @Query("SELECT a FROM ServiceAppointment a WHERE a.status = :status AND a.appointmentDate > :date")
    List<ServiceAppointment> findByStatusAndDateAfter(
            @Param("status") String status,
            @Param("date") LocalDate date
    );
}