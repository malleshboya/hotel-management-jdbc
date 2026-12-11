package jdbcproject;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for CRUD operations on the bookings table using JDBC.
 */
public class BookingDAO {

    private static final String INSERT_SQL =
            "INSERT INTO bookings (customer_name, room_number, room_type, number_of_days, total_amount) "
            + "VALUES (?, ?, ?, ?, ?)";
    private static final String SELECT_ALL_SQL =
            "SELECT booking_id, customer_name, room_number, room_type, number_of_days, total_amount "
            + "FROM bookings ORDER BY booking_id";
    private static final String SELECT_BY_ID_SQL =
            "SELECT booking_id, customer_name, room_number, room_type, number_of_days, total_amount "
            + "FROM bookings WHERE booking_id = ?";
    private static final String UPDATE_SQL =
            "UPDATE bookings SET customer_name = ?, room_number = ?, room_type = ?, "
            + "number_of_days = ?, total_amount = ? WHERE booking_id = ?";
    private static final String DELETE_SQL =
            "DELETE FROM bookings WHERE booking_id = ?";

    /**
     * Inserts a new booking record and sets its generated booking_id on the Booking object.
     *
     * @param booking booking details to insert
     * @return true if the booking was inserted successfully
     * @throws SQLException if a database error occurs
     */
    public boolean addBooking(Booking booking) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            bindBookingFields(pstmt, booking);
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        booking.setBookingId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    /**
     * Retrieves all booking records ordered by booking_id.
     *
     * @return list of all bookings
     * @throws SQLException if a database error occurs
     */
    public List<Booking> getAllBookings() throws SQLException {
        List<Booking> bookings = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                bookings.add(mapRowToBooking(rs));
            }
        }
        return bookings;
    }

    /**
     * Searches for a booking by its booking_id.
     *
     * @param bookingId ID of the booking to find
     * @return matching Booking, or null if not found
     * @throws SQLException if a database error occurs
     */
    public Booking searchBooking(int bookingId) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SELECT_BY_ID_SQL)) {
            pstmt.setInt(1, bookingId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToBooking(rs);
                }
            }
        }
        return null;
    }

    /**
     * Updates an existing booking record identified by booking.getBookingId().
     *
     * @param booking booking object containing the ID and updated fields
     * @return true if a matching record was updated
     * @throws SQLException if a database error occurs
     */
    public boolean updateBooking(Booking booking) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(UPDATE_SQL)) {
            bindBookingFields(pstmt, booking);
            pstmt.setInt(6, booking.getBookingId());
            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * Deletes a booking record by its booking_id.
     *
     * @param bookingId ID of the booking to delete
     * @return true if a matching record was deleted
     * @throws SQLException if a database error occurs
     */
    public boolean deleteBooking(int bookingId) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(DELETE_SQL)) {
            pstmt.setInt(1, bookingId);
            return pstmt.executeUpdate() > 0;
        }
    }

    private void bindBookingFields(PreparedStatement pstmt, Booking booking) throws SQLException {
        pstmt.setString(1, booking.getCustomerName());
        pstmt.setInt(2, booking.getRoomNumber());
        pstmt.setString(3, booking.getRoomType());
        pstmt.setInt(4, booking.getNumberOfDays());
        pstmt.setDouble(5, booking.getTotalAmount());
    }

    private Booking mapRowToBooking(ResultSet rs) throws SQLException {
        return new Booking(
                rs.getInt("booking_id"),
                rs.getString("customer_name"),
                rs.getInt("room_number"),
                rs.getString("room_type"),
                rs.getInt("number_of_days"),
                rs.getDouble("total_amount")
        );
    }
}
