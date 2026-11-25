package gui;

import service.*;

import javax.swing.*;

public class MainFrame extends JFrame{

    public MainFrame(FlightService flightService, BookingService bookingService){

        setTitle("Airline Reservation System");
        setSize(900,600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Flight", new FlightPanel(flightService));
        //tabs.addTab("Booking tickets", new BookingPanel(bookingService));
        add(tabs);
    }
}
