package gui;

import model.TicketClass;
import service.BookingService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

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

    }

    private void loadBooking(){

    }

    private void cancelSelected(){

    }
}