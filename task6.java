import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

class Person {
    private int id;
    private String name;
    private int age;

    public Person() {
    }

    public Person(int id, String name, int age) {
        this.id = id;
        this.name = name;
        this.age = age;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public void displayDetails() {
        System.out.println("ID: " + id + " | Name: " + name + " | Age: " + age);
    }
}

class Patient extends Person {
    private String disease;
    private String doctorName;
    private double consultationFee;

    public Patient() {
        super();
    }

    public Patient(int patientId, String patientName, int age, String disease, String doctorName, double consultationFee) {
        super(patientId, patientName, age);
        this.disease = disease;
        this.doctorName = doctorName;
        this.consultationFee = consultationFee;
    }

    public String getDisease() {
        return disease;
    }

    public void setDisease(String disease) {
        this.disease = disease;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(double consultationFee) {
        this.consultationFee = consultationFee;
    }

    @Override
    public void displayDetails() {
        System.out.printf(
            "Patient ID: %d | Name: %s | Age: %d | Disease: %s | Doctor: %s | Consultation Fee: %.2f%n",
            getId(), getName(), getAge(), disease, doctorName, consultationFee
        );
    }
}

class Doctor extends Person {
    private String specialization;
    private double consultationFee;

    public Doctor() {
        super();
    }

    public Doctor(int doctorId, String doctorName, int age, String specialization, double consultationFee) {
        super(doctorId, doctorName, age);
        this.specialization = specialization;
        this.consultationFee = consultationFee;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(double consultationFee) {
        this.consultationFee = consultationFee;
    }

    @Override
    public void displayDetails() {
        System.out.printf(
            "Doctor ID: %d | Name: %s | Age: %d | Specialization: %s | Consultation Fee: %.2f%n",
            getId(), getName(), getAge(), specialization, consultationFee
        );
    }
}

class PatientDAO {
    private final List<Patient> patients = new ArrayList<>();
    private int nextPatientId = 1;

    public Patient registerPatient(String name, int age, String disease, String doctorName, double consultationFee) {
        Patient patient = new Patient(nextPatientId++, name, age, disease, doctorName, consultationFee);
        patients.add(patient);
        return patient;
    }

    public List<Patient> getAllPatients() {
        return new ArrayList<>(patients);
    }

    public Patient searchPatientById(int patientId) {
        for (Patient p : patients) {
            if (p.getId() == patientId) {
                return p;
            }
        }
        return null;
    }

    public boolean updateDoctorAssignment(int patientId, String newDoctorName, double newConsultationFee) {
        Patient patient = searchPatientById(patientId);
        if (patient == null) {
            return false;
        }
        patient.setDoctorName(newDoctorName);
        patient.setConsultationFee(newConsultationFee);
        return true;
    }

    public boolean deletePatient(int patientId) {
        Patient patient = searchPatientById(patientId);
        if (patient == null) {
            return false;
        }
        return patients.remove(patient);
    }
}

public class task6 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        PatientDAO patientDAO = new PatientDAO();

        List<Doctor> doctors = new ArrayList<>();
        doctors.add(new Doctor(1, "Dr. Rajesh Sharma", 45, "Cardiology", 800.0));
        doctors.add(new Doctor(2, "Dr. Priya ", 38, "Neurology", 900.0));
        doctors.add(new Doctor(3, "Dr. Verma", 41, "General Medicine", 500.0));

        while (true) {
            System.out.println("\n========= HOSPITAL MANAGEMENT SYSTEM =========");
            System.out.println("1. View Available Doctors");
            System.out.println("2. Register New Patient");
            System.out.println("3. Display All Patients");
            System.out.println("4. Search Patient by ID");
            System.out.println("5. Update Doctor Assignment");
            System.out.println("6. Delete Patient Record");
            System.out.println("7. Exit");
            System.out.print("Enter your choice: ");

            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a number between 1 and 7.");
                continue;
            }

            switch (choice) {
                case 1:
                    System.out.println("\n--- Available Doctors ---");
                    for (Doctor doc : doctors) {
                        doc.displayDetails();
                    }
                    break;

                case 2:
                    System.out.println("\n--- Register New Patient ---");
                    System.out.print("Enter Patient Name: ");
                    String name = scanner.nextLine();

                    System.out.print("Enter Age: ");
                    int age = Integer.parseInt(scanner.nextLine());

                    System.out.print("Enter Disease: ");
                    String disease = scanner.nextLine();

                    System.out.print("Enter Assigned Doctor Name: ");
                    String doctorName = scanner.nextLine();

                    System.out.print("Enter Consultation Fee: ");
                    double fee = Double.parseDouble(scanner.nextLine());

                    Patient created = patientDAO.registerPatient(name, age, disease, doctorName, fee);
                    System.out.println("Patient registered successfully! Patient ID: " + created.getId());
                    break;

                case 3:
                    System.out.println("\n--- All Registered Patients ---");
                    List<Patient> allPatients = patientDAO.getAllPatients();
                    if (allPatients.isEmpty()) {
                        System.out.println("No patient records found.");
                    } else {
                        for (Patient p : allPatients) {
                            p.displayDetails();
                        }
                    }
                    break;

                case 4:
                    System.out.print("\nEnter Patient ID to search: ");
                    int searchId = Integer.parseInt(scanner.nextLine());
                    Patient found = patientDAO.searchPatientById(searchId);
                    if (found != null) {
                        System.out.println("Patient Found:");
                        found.displayDetails();
                    } else {
                        System.out.println("No patient found with ID: " + searchId);
                    }
                    break;

                case 5:
                    System.out.print("\nEnter Patient ID to update: ");
                    int updateId = Integer.parseInt(scanner.nextLine());
                    if (patientDAO.searchPatientById(updateId) == null) {
                        System.out.println("Patient with ID " + updateId + " does not exist.");
                        break;
                    }
                    System.out.print("Enter New Doctor Name: ");
                    String newDoc = scanner.nextLine();
                    System.out.print("Enter New Consultation Fee: ");
                    double newFee = Double.parseDouble(scanner.nextLine());

                    if (patientDAO.updateDoctorAssignment(updateId, newDoc, newFee)) {
                        System.out.println("Doctor assignment updated successfully!");
                    } else {
                        System.out.println("Failed to update doctor assignment.");
                    }
                    break;

                case 6:
                    System.out.print("\nEnter Patient ID to delete: ");
                    int deleteId = Integer.parseInt(scanner.nextLine());
                    if (patientDAO.deletePatient(deleteId)) {
                        System.out.println("Patient record deleted successfully!");
                    } else {
                        System.out.println("Patient with ID " + deleteId + " not found.");
                    }
                    break;

                case 7:
                    System.out.println("Exiting Hospital Management System!");
                    scanner.close();
                    return;

                default:
                    System.out.println("Invalid choice! Please select 1-7.");
            }
        }
    }
}