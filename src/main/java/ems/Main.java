package ems;

public class Main {
    public static void main(String[] args) {
        try {
            new EmployeeDAO().listAll();
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}