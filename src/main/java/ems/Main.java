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
            System.out.println("3. Add an employee");
            System.out.println("4. Department summary");
            System.out.println("5. Pending leave requests");
            System.out.println("6. Approve or reject leave");
            System.out.println("7. Terminate an employee");
            System.out.println("8. Generate monthly payroll");
            System.out.println("9. Search by last name");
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
                    case "3" -> {
                        System.out.print("First name: ");
                        String first = in.nextLine().trim();
                        System.out.print("Last name: ");
                        String last = in.nextLine().trim();
                        System.out.print("Email: ");
                        String email = in.nextLine().trim();
                        System.out.print("Hire date (YYYY-MM-DD): ");
                        String hireDate = in.nextLine().trim();
                        System.out.println("Jobs: 1 CTO, 2 Software Engineer, 3 HR Manager, "
                                + "4 Accountant, 5 Sales Executive, 6 Finance Manager");
                        System.out.print("Job ID: ");
                        int jobId = Integer.parseInt(in.nextLine().trim());
                        System.out.println("Departments: 1 Engineering, 2 Human Resources, 3 Finance, 4 Sales");
                        System.out.print("Department ID: ");
                        int deptId = Integer.parseInt(in.nextLine().trim());
                        System.out.print("Manager ID (press Enter for none): ");
                        String m = in.nextLine().trim();
                        Integer managerId = m.isEmpty() ? null : Integer.valueOf(m);
                        System.out.print("Salary: ");
                        double salary = Double.parseDouble(in.nextLine().trim());

                        dao.addEmployee(first, last, email, hireDate, jobId, deptId, managerId, salary);
                    }
                    case "4" -> dao.departmentSummary();
                    case "5" -> dao.listPendingLeave();
                    case "6" -> {
                        System.out.print("Leave request ID: ");
                        int leaveId = Integer.parseInt(in.nextLine().trim());
                        System.out.print("Decision (APPROVED or REJECTED): ");
                        String decision = in.nextLine().trim().toUpperCase();
                        dao.reviewLeave(leaveId, decision);
                    }
                    case "7" -> {
                        System.out.print("Employee ID to terminate: ");
                        int id = Integer.parseInt(in.nextLine().trim());
                        dao.terminateEmployee(id);
                    }
                    case "8" -> {
                        System.out.print("Any date in the month (YYYY-MM-DD): ");
                        String date = in.nextLine().trim();
                        dao.generatePayroll(date);
                    }
                    case "9" -> {
                        System.out.print("Last name starts with: ");
                        String text = in.nextLine().trim();
                        if (text.isEmpty()) {
                            System.out.println("Please type at least one letter.");
                        } else {
                            dao.searchByLastName(text);
                        }
                    }
                    case "0" -> {
                        System.out.println("Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid choice, try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please type a number.");
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid date. Use the format YYYY-MM-DD, e.g. 2026-12-01.");
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}