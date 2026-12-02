package model;

public class Passenger {
    private int passengerID;
    private int userId;
    private String fullName;
    private String idNumber;
    private String phone;

    public Passenger(){

    }

    public Passenger(int passengerID, int userId,String fullName, String idNumber, String phone) {
        this.passengerID = passengerID;
        this.userId = userId;
        this.fullName = fullName;
        this.idNumber = idNumber;
        this.phone = phone;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getPassengerID() {
        return passengerID;
    }

    public void setPassengerID(int passengerID) {
        this.passengerID = passengerID;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getIdNumber() {
        return idNumber;
    }

    public void setIdNumber(String idNumber) {
        this.idNumber = idNumber;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }


    @Override
    public String toString() {
        return "Passenger{" +
                "passengerID=" + passengerID +
                ", fullName='" + fullName + '\'' +
                ", idNumber='" + idNumber + '\'' +
                ", phone='" + phone ;
    }
}
