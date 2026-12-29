package edu.course.booking;

public class BookingRequest {
    private final String CustomerId;
    private final String EventId;
    private final int TicketQuantity;
    private final int PricePerTicketInCents;
    private final CustomerType customerType;
    private final int totalOrdersInLastYear;
    private final boolean subscribedToNewsletter;

    public BookingRequest(String customerId, String eventId, int ticketQuantity, int pricePerTicketInCents, CustomerType customerType, int totalOrdersInLastYear, boolean subscribedToNewsletter) {
        CustomerId = customerId;
        EventId = eventId;
        TicketQuantity = ticketQuantity;
        PricePerTicketInCents = pricePerTicketInCents;
        this.customerType = customerType;
        this.totalOrdersInLastYear = totalOrdersInLastYear;
        this.subscribedToNewsletter = subscribedToNewsletter;
    }

    public String getCustomerId() {
        return CustomerId;
    }

    public String getEventId() {
        return EventId;
    }

    public int getTicketQuantity() {
        return TicketQuantity;
    }

    public int getPricePerTicketInCents() {
        return PricePerTicketInCents;
    }

    public CustomerType getCustomerType() {
        return customerType;
    }

    public int getTotalOrdersInLastYear() {
        return totalOrdersInLastYear;
    }

    public boolean isSubscribedToNewsletter() {
        return subscribedToNewsletter;
    }

    public boolean IsValid() {
        if (CustomerId == null || CustomerId.trim().isEmpty()) {
            return false;
        }
        if (EventId == null || EventId.trim().isEmpty()) {
            return false;
        }
        if (TicketQuantity < 1 || TicketQuantity > 5) {
            return false;
        }
        return PricePerTicketInCents > 0;
    }
}
