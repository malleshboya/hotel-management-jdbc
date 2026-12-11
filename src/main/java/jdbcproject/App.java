package jdbcproject;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * Console-based Hotel Room Management System using JDBC and MySQL.
 */
public class App {

    private static final int MAX_CUSTOMER_NAME_LENGTH = 50;
    private static final int MAX_ROOM_TYPE_LENGTH = 30;

    public static void main(String[] args) {
        try {
            DBConnection.initializeDatabase();
        } catch (SQLException e) {
            System.err.println("Database connection/initialization failed: " + e.getMessage());
            System.err.println("Please ensure MySQL is running and credentials in DBConnection.java are correct.");
            return;
        }

        BookingDAO bookingDAO = new BookingDAO();
        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                printMenu();
                int choice = readInt(scanner, "Enter your choice: ");

                switch (choice) {
                    case 1:
                        handleAddBooking(scanner, bookingDAO);
                        break;
                    case 2:
                        handleViewAllBookings(bookingDAO);
                        break;
                    case 3:
                        handleSearchBooking(scanner, bookingDAO);
                        break;
                    case 4:
                        handleUpdateBooking(scanner, bookingDAO);
                        break;
                    case 5:
                        handleDeleteBooking(scanner, bookingDAO);
                        break;
                    case 6:
                        System.out.println("Thank you for using Hotel Management System. Goodbye!");
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice! Please select a valid option (1-6).");
                        break;
                }
                System.out.println();
            }
        }
    }

    private static void printMenu() {
        System.out.println("===== HOTEL MANAGEMENT SYSTEM =====");
        System.out.println();
        System.out.println("1. Add Booking");
        System.out.println("2. View All Bookings");
        System.out.println("3. Search Booking");
        System.out.println("4. Update Booking");
        System.out.println("5. Delete Booking");
        System.out.println("6. Exit");
        System.out.println();
    }

    private static void handleAddBooking(Scanner scanner, BookingDAO bookingDAO) {
        Booking booking = readBookingDetails(scanner);
        try {
            if (bookingDAO.addBooking(booking)) {
                System.out.println("Booking Added Successfully!");
                System.out.println("Booking ID: " + booking.getBookingId());
            } else {
                System.out.println("Failed to add booking.");
            }
        } catch (SQLException e) {
            System.out.println("Error adding booking: " + e.getMessage());
        }
    }

    private static void handleViewAllBookings(BookingDAO bookingDAO) {
        try {
            List<Booking> bookings = bookingDAO.getAllBookings();
            if (bookings.isEmpty()) {
                System.out.println("No bookings found.");
                return;
            }

            System.out.println("---------------------------------------------------------------------------------------");
            System.out.printf("%-10s %-20s %-12s %-15s %-15s %-12s%n",
                    "ID", "Customer Name", "Room No", "Room Type", "Days", "Total Amount");
            System.out.println("---------------------------------------------------------------------------------------");
            for (Booking b : bookings) {
                System.out.printf("%-10d %-20s %-12d %-15s %-15d %-12.2f%n",
                        b.getBookingId(),
                        b.getCustomerName(),
                        b.getRoomNumber(),
                        b.getRoomType(),
                        b.getNumberOfDays(),
                        b.getTotalAmount());
            }
            System.out.println("---------------------------------------------------------------------------------------");
        } catch (SQLException e) {
            System.out.println("Error retrieving bookings: " + e.getMessage());
        }
    }

    private static void handleSearchBooking(Scanner scanner, BookingDAO bookingDAO) {
        int bookingId = readPositiveInt(scanner, "Enter Booking ID: ");
        try {
            Booking booking = bookingDAO.searchBooking(bookingId);
            if (booking == null) {
                System.out.println("Booking not found with ID: " + bookingId);
                return;
            }
            printBookingDetails(booking);
        } catch (SQLException e) {
            System.out.println("Error searching booking: " + e.getMessage());
        }
    }

    private static void handleUpdateBooking(Scanner scanner, BookingDAO bookingDAO) {
        int bookingId = readPositiveInt(scanner, "Enter Booking ID to update: ");
        try {
            Booking existing = bookingDAO.searchBooking(bookingId);
            if (existing == null) {
                System.out.println("Booking not found with ID: " + bookingId);
                return;
            }

            System.out.println("Enter new booking details:");
            Booking updated = readBookingDetails(scanner);
            updated.setBookingId(bookingId);

            if (bookingDAO.updateBooking(updated)) {
                System.out.println("Booking Updated Successfully!");
            } else {
                System.out.println("Failed to update booking.");
            }
        } catch (SQLException e) {
            System.out.println("Error updating booking: " + e.getMessage());
        }
    }

    private static void handleDeleteBooking(Scanner scanner, BookingDAO bookingDAO) {
        int bookingId = readPositiveInt(scanner, "Enter Booking ID to delete: ");
        try {
            if (bookingDAO.deleteBooking(bookingId)) {
                System.out.println("Booking Deleted Successfully!");
            } else {
                System.out.println("Booking not found with ID: " + bookingId);
            }
        } catch (SQLException e) {
            System.out.println("Error deleting booking: " + e.getMessage());
        }
    }

    private static Booking readBookingDetails(Scanner scanner) {
        String customerName = readNonEmptyString(scanner, "Enter Customer Name: ", MAX_CUSTOMER_NAME_LENGTH);
        int roomNumber = readPositiveInt(scanner, "Enter Room Number: ");
        String roomType = readNonEmptyString(scanner, "Enter Room Type: ", MAX_ROOM_TYPE_LENGTH);
        int numberOfDays = readPositiveInt(scanner, "Enter Number of Days: ");
        double totalAmount = readNonNegativeDouble(scanner, "Enter Total Amount: ");
        return new Booking(customerName, roomNumber, roomType, numberOfDays, totalAmount);
    }

    private static void printBookingDetails(Booking booking) {
        System.out.println("----- Booking Details -----");
        System.out.println("Booking ID     : " + booking.getBookingId());
        System.out.println("Customer Name  : " + booking.getCustomerName());
        System.out.println("Room Number    : " + booking.getRoomNumber());
        System.out.println("Room Type      : " + booking.getRoomType());
        System.out.println("Number of Days : " + booking.getNumberOfDays());
        System.out.printf("Total Amount   : %.2f%n", booking.getTotalAmount());
    }

    private static String readNonEmptyString(Scanner scanner, String prompt, int maxLength) {
        while (true) {
            System.out.print(prompt);
            System.out.flush();
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("Input cannot be empty. Please try again.");
            } else if (input.length() > maxLength) {
                System.out.println("Input exceeds maximum length of " + maxLength + " characters. Please try again.");
            } else {
                return input;
            }
        }
    }

    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            System.out.flush();
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please enter a valid integer.");
            }
        }
    }

    private static int readPositiveInt(Scanner scanner, String prompt) {
        while (true) {
            int value = readInt(scanner, prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("Value must be greater than 0. Please try again.");
        }
    }

    private static double readNonNegativeDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            System.out.flush();
            String input = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(input);
                if (value >= 0) {
                    return value;
                }
                System.out.println("Amount cannot be negative. Please try again.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid amount. Please enter a valid number.");
            }
        }
    }
}
