package com.enuygun.qa.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.Objects;

/**
 * Represents a Petstore store order as defined by the {@code /store/order} endpoints.
 *
 * <p>{@code @JsonIgnoreProperties(ignoreUnknown = true)} tolerates extra fields that
 * the live API may return without breaking deserialization.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Order {

    private Long id;
    private Long petId;
    private Integer quantity;
    private String shipDate;
    private String status;
    private Boolean complete;

    public Order() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPetId() { return petId; }
    public void setPetId(Long petId) { this.petId = petId; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public String getShipDate() { return shipDate; }
    public void setShipDate(String shipDate) { this.shipDate = shipDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Boolean getComplete() { return complete; }
    public void setComplete(Boolean complete) { this.complete = complete; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Order)) return false;
        Order other = (Order) o;
        return Objects.equals(id, other.id)
                && Objects.equals(petId, other.petId)
                && Objects.equals(status, other.status);
    }

    @Override
    public int hashCode() { return Objects.hash(id, petId, status); }

    @Override
    public String toString() {
        return "Order{id=" + id + ", petId=" + petId
                + ", quantity=" + quantity + ", status='" + status + "'}";
    }
}
