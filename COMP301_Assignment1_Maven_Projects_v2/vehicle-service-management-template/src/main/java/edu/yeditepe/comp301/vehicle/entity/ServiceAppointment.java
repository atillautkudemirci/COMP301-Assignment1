package edu.yeditepe.comp301.vehicle.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@NamedQueries({
        @NamedQuery(
                name = "ServiceAppointment.findByVehicleId",
                query = "SELECT a FROM ServiceAppointment a WHERE a.vehicle.id = :vehicleId ORDER BY a.appointmentDate"
        ),
        @NamedQuery(
                name = "ServiceAppointment.totalByCustomerId",
                query = "SELECT COALESCE(SUM(a.estimatedTotal), 0) FROM ServiceAppointment a WHERE a.customer.id = :customerId"
        )
})
public class ServiceAppointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    private LocalDate appointmentDate;

    @NotBlank
    private String status;

    @NotNull
    @PositiveOrZero
    private BigDecimal estimatedTotal;

    @ManyToOne(optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @OneToMany(
            mappedBy = "appointment",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<AppointmentItem> items = new ArrayList<>();

    public void addItem(AppointmentItem item) {
        items.add(item);
        item.setAppointment(this);
    }
}