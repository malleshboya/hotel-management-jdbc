package jdbcproject;

/**
 * Model class representing a hotel room booking record.
 */
public class Booking {
    private int bookingId;
    private String customerName;
    private int roomNumber;
    private String roomType;
    private int numberOfDays;
    private double totalAmount;

    public Booking() {
    }

    public Booking(String customerName, int roomNumber, String roomType, int numberOfDays, double totalAmount) {
        this.customerName = customerName;
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.numberOfDays = numberOfDays;
        this.totalAmount = totalAmount;
    }

    public Booking(int bookingId, String customerName, int roomNumber, String roomType, int numberOfDays, double totalAmount) {
        this.bookingId = bookingId;
        this.customerName = customerName;
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.numberOfDays = numberOfDays;
        this.totalAmount = totalAmount;
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(int roomNumber) {
        this.roomNumber = roomNumber;
    }

    public String getRoomType() {
        return roomType;
    }

    public void setRoomType(String roomType) {
        this.roomType = roomType;
    }

    public int getNumberOfDays() {
        return numberOfDays;
    }

    public void setNumberOfDays(int numberOfDays) {
        this.numberOfDays = numberOfDays;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }
}
