package gui;

import model.*;
import service.BookingService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class BookingPanel extends JPanel {
    private final BookingService bookingService;
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField flightIdField = new JTextField(5);
    private final JTextField passengerIdField = new JTextField(5);
    private final JTextField seatField = new JTextField(5);

    private final JComboBox<TicketClass> ticketClassBox = new JComboBox<>(TicketClass.values());

    public BookingPanel(BookingService bookingService){
        this.bookingService = bookingService;

        setLayout(new BorderLayout());

        JPanel form = new JPanel();

        form.add(new JLabel("Flight ID: "));
        form.add(flightIdField);
        form.add(new JLabel("Passenger ID: "));
        form.add(passengerIdField);
        form.add(new JLabel("Seat: "));
        form.add(seatField);
        form.add(new JLabel("Ticket class: "));
        form.add(ticketClassBox);

        JButton bookTicketButton = new JButton("Book ticket");
        form.add(bookTicketButton);
        add(form, BorderLayout.NORTH);

        String[] columns = {"Booking ID", "Flight ID", "Seat", "Ticket class", "Price", "Status"};

        tableModel = new DefaultTableModel(columns, 0);

        table = new JTable(tableModel);
        add(new JScrollPane(table),BorderLayout.CENTER);

        JPanel bottom = new JPanel();

        JButton viewButton = new JButton("View passenger's tickets");
        bottom.add(viewButton);
        JButton cancelButton = new JButton("Cancel selected ticket");
        bottom.add(cancelButton);
        add(bottom,BorderLayout.SOUTH);

        bookTicketButton.addActionListener(e -> bookTicket());
        viewButton.addActionListener(e -> loadBooking());
        cancelButton.addActionListener(e -> cancelSelected());
    }

    private void bookTicket(){
        try{
            int fLightId = readInt(flightIdField,"Flight ID");
            int passengerId = readInt(passengerIdField, "Passenger ID");
            String seatNumber = seatField.getText().trim();
            TicketClass ticketClass = (TicketClass) ticketClassBox.getSelectedItem();
            Booking booking = bookingService.bookTicket(fLightId,passengerId,seatNumber,ticketClass);
            JOptionPane.showMessageDialog(this,
                    "Booking successful: Flight ID: " + booking.getFlightId() + ", Passenger ID: " + booking.getPassengerId()
                            + ", Seat " + booking.getSeatNumber() + " , Ticket class: " + booking.getTicketClass(),
                            "Success",JOptionPane.INFORMATION_MESSAGE);
            loadBooking();
        }
        catch(Exception e){
            showError(e);
        }
    }

    private void loadBooking(){
        try{
            int passengerId = readInt(passengerIdField,"Passenger ID");
            List<Booking> bookings = bookingService.getBookingsByPassenger(passengerId);
            tableModel.setRowCount(0);

            for(Booking b : bookings){
                tableModel.addRow(new Object[]{
                        b.getBookingId(),b.getFlightId(),b.getSeatNumber(),
                        b.getTicketClass(),b.getPrice(),b.getStatus(),
                });
            }
        }
        catch(Exception e){
            showError(e);
        }
    }

    private void cancelSelected(){

    }

    private int readInt(JTextField field, String label){
        try{
            return Integer.parseInt(field.getText().trim());
        }
        catch(NumberFormatException e){
            throw new IllegalArgumentException(label + " must be prime number");
        }
    }

    private void showError(Exception e){
        JOptionPane.showMessageDialog(this,e.getMessage(),"Error",JOptionPane.WARNING_MESSAGE);
    }
}