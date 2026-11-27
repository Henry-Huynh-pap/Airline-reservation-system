import dao.*;
import service.*;
import util.*;
import model.*;
import gui.*;

import javax.swing.*;
import java.time.*;

public class Main {
    public static void main(String[] args) {
        BookingDao bookingDao = new BookingDaoImpl();
        FlightDao flightdao = new FlightDaoImpl();
        PassengerDao passengerDao = new PassengerDaoImpl();

        FlightService flightService = new FlightService(flightdao);
        PricingService pricingService = new PricingService();
        BookingService bookingService = new BookingService(flightdao,passengerDao,bookingDao,pricingService);

        SwingUtilities.invokeLater(() -> {new MainFrame(flightService,bookingService).setVisible(true);});
    }
}