package edu.yeditepe.comp301.vehicle.client;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.client.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.math.BigDecimal;

@Component
public class PartsInventoryClient {

    private final RestClient restClient;

    public PartsInventoryClient(
            @Qualifier("partsRestClient") RestClient restClient
    ) {
        this.restClient = restClient;
    }

    public record PartResponse(
            Long id,
            String partName,
            BigDecimal unitPrice,
            Integer availableQuantity
    ) {}

    public record AvailabilityResponse(
            Long partId,
            Integer requestedQuantity,
            Integer availableQuantity,
            boolean available
    ) {}

    public PartResponse getPart(Long id) {
        try {
            PartResponse part = restClient.get()
                    .uri("/api/parts/{id}", id)
                    .retrieve()
                    .body(PartResponse.class);

            if (part == null || part.unitPrice() == null
                    || part.unitPrice().signum() < 0) {
                throw unavailable();
            }

            return part;

        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Part not found: " + id
            );
        } catch (RestClientException e) {
            throw unavailable();
        }
    }

    public boolean checkAvailability(Long id, int quantity) {
        try {
            AvailabilityResponse response = restClient.get()
                    .uri("/api/parts/{id}/availability?quantity={quantity}",
                            id, quantity)
                    .retrieve()
                    .body(AvailabilityResponse.class);

            if (response == null) {
                throw unavailable();
            }

            return response.available();

        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Part not found: " + id
            );
        } catch (HttpClientErrorException.Conflict e) {
            return false;
        } catch (RestClientException e) {
            throw unavailable();
        }
    }

    private ResponseStatusException unavailable() {
        return new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Parts Inventory Service is unavailable"
        );
    }
}