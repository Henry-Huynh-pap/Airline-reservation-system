package gui;

import model.Flight;
import service.FlightService;
import model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.time.*;

public class FlightPanel extends JPanel{
    private final FlightService flightService;
    private final DefaultTableModel tableModel;

    private final JTextField originField = new JTextField(10);
    private final JTextField destinationField = new JTextField(10);
    private final JTextField dateField = new JTextField(8);

    public FlightPanel(FlightService flightService){
        this.flightService = flightService;

        setLayout(new BorderLayout());

        JPanel searchBar = new JPanel();

        searchBar.add(new JLabel("From: "));
        searchBar.add(originField);
        searchBar.add(new JLabel("To: "));
        searchBar.add(destinationField);
        searchBar.add(new JLabel("Date(yyyy-MM-dd): "));
        searchBar.add(dateField);

        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show all");
        searchBar.add(searchButton);
        searchBar.add(showAllButton);

        add(searchBar, BorderLayout.NORTH);

        String[] columns = {"Flight ID","Flight Code", "From", "To", "Departure Time", "Available Seats", "Price"};

        tableModel = new DefaultTableModel(columns, 0);

        JTable table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        searchButton.addActionListener(e -> searchFlights());
        showAllButton.addActionListener(e -> loadAllFlights());
        loadAllFlights();
    }

    private void loadAllFlights(){
        try{
            showFLights(flightService.getAllFlights());
        }
        catch(Exception e){
            showError(e);
        }
    }

    private void searchFlights(){
        String origin = originField.getText().trim();
        String destination = destinationField.getText().trim();
        String dateText = dateField.getText().trim();

        if(origin.isEmpty() || destination.isEmpty() || dateText.isEmpty()){
            JOptionPane.showMessageDialog(this,"Please enter all required fields: from, to, and date."
                    ,"Missing information",JOptionPane.WARNING_MESSAGE);
            return;
        }

        try{
            LocalDate date = LocalDate.parse(dateText);
            List<Flight> flights = flightService.searchFlights(origin, destination, date);

            showFLights(flights);

            if(flights.isEmpty()){
                JOptionPane.showMessageDialog(this,"No flights found",
                        "Result",JOptionPane.INFORMATION_MESSAGE);
            }
        }
        catch(DateTimeParseException e){
            JOptionPane.showMessageDialog(this,"Date must be in format yyyy-MM-dd, e.g. 2026-12-20",
                    "Invalid date",JOptionPane.WARNING_MESSAGE);
        }
        catch(Exception e){
            showError(e);
        }
    }

    public void showFLights(List<Flight> flights){
        tableModel.setRowCount(0);

        for(Flight f : flights){
            tableModel.addRow(new Object[]{
                f.getFlightId(),
                f.getFlightCode(),
                f.getOrigin(),
                f.getDestination(),
                f.getDepartureTime(),
                f.getAvailableSeats(),
                f.getBasePrice(),
            });
        }
    }

    public void showError(Exception e){
        JOptionPane.showMessageDialog(this,e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
    }
}

