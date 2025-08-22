package aj;
import java.sql.*;
import java.util.Scanner;

public class hospital {

    static final String url = "jdbc:mysql://localhost:3306/hospital";
    static final String US = "root";
    static final String PA = "Akash@***#$7"; // Change to your actual MySQL password

    public static void main(String[] args) {
        try (Connection con = DriverManager.getConnection(url, US, PA)) {
            createTables(con);

            Scanner sc = new Scanner(System.in);
            while (true) {
                System.out.println("\n--- Hospital Management System ---");
                System.out.println("1. Add Patient");
                System.out.println("2. Add Doctor");
                System.out.println("3. Book Appointment");
                System.out.println("4. Exit");
                System.out.print("Enter your choice: ");
                int choice = sc.nextInt();

                switch (choice) {
                    case 1:
                        addPatient(con, sc);
                        break;
                    case 2:
                        addDoctor(con, sc);
                        break;
                    case 3:
                        bookAppointment(con, sc);
                        break;
                    case 4:
                        System.out.println("Exiting...");
                        return;
                    default:
                        System.out.println("Invalid choice!");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void createTables(Connection con) throws SQLException {
        Statement st = con.createStatement();

        String createPatients = "CREATE TABLE IF NOT EXISTS patients (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "name VARCHAR(100)," +
                "age INT," +
                "gender VARCHAR(10)" +
                ")";
        st.executeUpdate(createPatients);

        String createDoctors = "CREATE TABLE IF NOT EXISTS doctors (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "name VARCHAR(100)," +
                "specialization VARCHAR(100)" +
                ")";
        st.executeUpdate(createDoctors);

        String createAppointments = "CREATE TABLE IF NOT EXISTS appointments (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "patient_id INT," +
                "doctor_id INT," +
                "date DATE," +
                "FOREIGN KEY (patient_id) REFERENCES patients(id)," +
                "FOREIGN KEY (doctor_id) REFERENCES doctors(id)," +
                "UNIQUE (doctor_id, date)" +
                ")";
        st.executeUpdate(createAppointments);

        System.out.println(" Tables created successfully (if not exists).");
    }

    private static void addPatient(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter patient name: ");
        sc.nextLine();
        String name = sc.nextLine();
        System.out.print("Enter age: ");
        int age = sc.nextInt();
        System.out.print("Enter gender: ");
        String gender = sc.next();

        String query = "INSERT INTO patients (name, age, gender) VALUES (?, ?, ?)";
        PreparedStatement ps = con.prepareStatement(query);
        ps.setString(1, name);
        ps.setInt(2, age);
        ps.setString(3, gender);
        ps.executeUpdate();

        System.out.println(" Patient added successfully.");
    }

    private static void addDoctor(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter doctor name: ");
        sc.nextLine();
        String name = sc.nextLine();
        System.out.print("Enter specialization: ");
        String specialization = sc.nextLine();

        String query = "INSERT INTO doctors (name, specialization) VALUES (?, ?)";
        PreparedStatement ps = con.prepareStatement(query);
        ps.setString(1, name);
        ps.setString(2, specialization);
        ps.executeUpdate();

        System.out.println(" Doctor added successfully.");
    }

    private static void bookAppointment(Connection con, Scanner sc) throws SQLException {
        showPatients(con);
        System.out.print("Enter patient ID: ");
        int patientId = sc.nextInt();
        if (!doesPatientExist(con, patientId)) {
            System.out.println(" Patient ID does not exist!");
            return;
        }

        showDoctors(con);
        System.out.print("Enter doctor ID: ");
        int doctorId = sc.nextInt();
        if (!doesDoctorExist(con, doctorId)) {
            System.out.println(" Doctor ID does not exist!");
            return;
        }

        System.out.print("Enter appointment date (yyyy-mm-dd): ");
        String dateStr = sc.next();
        java.sql.Date date = java.sql.Date.valueOf(dateStr);

        if (isDoctorAvailable(con, doctorId, date)) {
            String query = "INSERT INTO appointments (patient_id, doctor_id, date) VALUES (?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, patientId);
            ps.setInt(2, doctorId);
            ps.setDate(3, date);
            ps.executeUpdate();

            System.out.println(" Appointment booked successfully.");
        } else {
            System.out.println(" Doctor is already booked on this date. Choose another date.");
        }
    }

    private static boolean isDoctorAvailable(Connection con, int doctorId, java.sql.Date date) throws SQLException {
        String query = "SELECT * FROM appointments WHERE doctor_id = ? AND date = ?";
        PreparedStatement ps = con.prepareStatement(query);
        ps.setInt(1, doctorId);
        ps.setDate(2, date);
        ResultSet rs = ps.executeQuery();
        return !rs.next();
    }

    private static boolean doesDoctorExist(Connection con, int doctorId) throws SQLException {
        String query = "SELECT id FROM doctors WHERE id = ?";
        PreparedStatement ps = con.prepareStatement(query);
        ps.setInt(1, doctorId);
        ResultSet rs = ps.executeQuery();
        return rs.next();
    }

    private static boolean doesPatientExist(Connection con, int patientId) throws SQLException {
        String query = "SELECT id FROM patients WHERE id = ?";
        PreparedStatement ps = con.prepareStatement(query);
        ps.setInt(1, patientId);
        ResultSet rs = ps.executeQuery();
        return rs.next();
    }

    private static void showDoctors(Connection con) throws SQLException {
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery("SELECT * FROM doctors");
        System.out.println("\n--- Available Doctors ---");
        while (rs.next()) {
            System.out.println("ID: " + rs.getInt("id") +
                    ", Name: " + rs.getString("name") +
                    ", Specialization: " + rs.getString("specialization"));
        }
    }

    private static void showPatients(Connection con) throws SQLException {
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery("SELECT * FROM patients");
        System.out.println("\n--- Registered Patients ---");
        while (rs.next()) {
            System.out.println("ID: " + rs.getInt("id") +
                    ", Name: " + rs.getString("name") +
                    ", Age: " + rs.getInt("age") +
                    ", Gender: " + rs.getString("gender"));
        }
    }
}
