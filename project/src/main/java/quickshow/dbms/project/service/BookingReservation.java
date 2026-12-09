package quickshow.dbms.project.service;

import lombok.*;
import quickshow.dbms.project.model.PaymentMethod;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Data
public class BookingReservation{
       private Integer bookingId;
    private  Integer showId;
    private  Integer screenId;
    private  Long totalAmount;
    private   Integer totalSeatCount;
    private  PaymentMethod paymentMethod;
}