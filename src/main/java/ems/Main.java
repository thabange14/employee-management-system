package ems;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        EmployeeDAO dao = new EmployeeDAO();

        while (true) {
            System.out.println();
            System.out.println("=== Employee Management System ===");
            System.out.println("1. List all employees");
            System.out.println("2. Give a raise");
            System.out.println("0. Exit");
            System.out.print("Choose: ");

            String choice = in.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> dao.listAll();
                    case "2" -> {
                        System.out.print("Employee ID: ");
                        int id = Integer.parseInt(in.nextLine().trim());
                        System.out.print("Raise percent (e.g. 10): ");
                        double percent = Double.parseDouble(in.nextLine().trim());
                        dao.giveRaise(id, percent);
                    }
                    case "0" -> {
                        System.out.println("Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid choice, try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please type a number.");
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}