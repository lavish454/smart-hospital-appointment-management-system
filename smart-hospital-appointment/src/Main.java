import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final List<Doctor> doctors = List.of(
            new Doctor(101, "Dr. Amit", "Cardiologist", 800),
            new Doctor(102, "Dr. Priya", "Dermatologist", 600),
            new Doctor(103, "Dr. Rahul", "Neurologist", 1000),
            new Doctor(104, "Dr. Neha", "Dentist", 500),
            new Doctor(105, "Dr. Karan", "Orthopedic", 700)
    );
    private static final Map<Integer, Patient> patients = Map.of(
            201, new Patient(201, "Rahul"),
            202, new Patient(202, "Ananya"),
            203, new Patient(203, "Vivek"),
            204, new Patient(204, "Sneha"),
            205, new Patient(205, "Arjun")
    );
    private static final List<Appointment> appointments = new ArrayList<>();
    private static int nextAppointmentId = 5001;

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");
            switch (choice) {
                case 1 -> displayDoctors(doctors);
                case 2 -> searchDoctorsBySpecialization();
                case 3 -> searchPatientById();
                case 4 -> bookAppointment();
                case 5 -> displayAppointments();
                case 6 -> searchAppointmentById();
                case 7 -> cancelAppointment();
                case 8 -> displayTodaysAppointments();
                case 9 -> generateReport();
                case 10 -> generateAsyncReport();
                case 11 -> running = false;
                case 12 -> showDoctorsAboveFee();
                case 13 -> showDoctorsByFee();
                default -> System.out.println("Please enter a number from 1 to 13.");
            }
            System.out.println();
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("HOSPITAL APPOINTMENT MANAGEMENT");
        System.out.println("1. Display all doctors");
        System.out.println("2. Search doctors by specialization");
        System.out.println("3. Search patient by ID");
        System.out.println("4. Book appointment");
        System.out.println("5. Display all appointments");
        System.out.println("6. Search appointment by ID");
        System.out.println("7. Cancel appointment");
        System.out.println("8. Display today's appointments");
        System.out.println("9. Generate hospital report");
        System.out.println("10. Generate async report");
        System.out.println("11. Exit");
        System.out.println("12. Show doctors with fees above Rs.600");
        System.out.println("13. Sort doctors by consultation fee");
    }

    private static void displayDoctors(List<Doctor> records) {
        if (records.isEmpty()) {
            System.out.println("No doctors found.");
            return;
        }
        System.out.printf("%-6s %-14s %-18s %s%n", "ID", "Name", "Specialization", "Fee");
        records.forEach(doctor -> System.out.printf("%-6d %-14s %-18s Rs.%d%n",
                doctor.id(), doctor.name(), doctor.specialization(), doctor.fee()));
    }

    private static void searchDoctorsBySpecialization() {
        String specialization = readText("Enter specialization: ");
        Predicate<Doctor> matches = doctor -> doctor.specialization().equalsIgnoreCase(specialization);
        displayDoctors(doctors.stream().filter(matches).toList());
    }

    private static void searchPatientById() {
        int id = readInt("Enter patient ID: ");
        Optional.ofNullable(patients.get(id)).ifPresentOrElse(
                patient -> System.out.printf("Patient ID: %d%nPatient Name: %s%n", patient.id(), patient.name()),
                () -> System.out.println("Patient not found."));
    }

    private static void showDoctorsAboveFee() {
        Predicate<Doctor> aboveThreshold = doctor -> doctor.fee() > 600;
        System.out.println("Doctors with fees above Rs.600:");
        displayDoctors(doctors.stream().filter(aboveThreshold).toList());
    }

    private static void showDoctorsByFee() {
        System.out.println("Doctors sorted by consultation fee:");
        displayDoctors(doctors.stream().sorted(Comparator.comparingInt(Doctor::fee)).toList());
    }

    private static void bookAppointment() {
        System.out.println("BOOK APPOINTMENT");
        int patientId = readInt("Enter patient ID: ");
        int doctorId = readInt("Enter doctor ID: ");
        Optional<Patient> patient = Optional.ofNullable(patients.get(patientId));
        Optional<Doctor> doctor = doctors.stream().filter(item -> item.id() == doctorId).findFirst();
        if (patient.isEmpty()) {
            System.out.println("Patient ID is not valid.");
            return;
        }
        if (doctor.isEmpty()) {
            System.out.println("Doctor ID is not valid.");
            return;
        }

        LocalDate date = readDate("Enter date (yyyy-MM-dd): ");
        LocalTime time = readTime("Enter time (HH:mm): ");
        boolean duplicate = appointments.stream().anyMatch(appointment ->
                appointment.status() == AppointmentStatus.BOOKED
                        && appointment.doctorId() == doctorId
                        && appointment.date().equals(date)
                        && appointment.time().equals(time));
        if (duplicate) {
            System.out.println("This doctor already has an appointment at that date and time.");
            return;
        }

        Appointment appointment = new Appointment(nextAppointmentId++, patientId, patient.get().name(),
                doctorId, doctor.get().name(), date, time, doctor.get().fee(), AppointmentStatus.BOOKED);
        appointments.add(appointment);
        BookingResult result = new BookingSuccess(appointment);
        switch (result) {
            case BookingSuccess success -> printAppointment(success.appointment());
            case BookingFailure failure -> System.out.println(failure.message());
        }
    }

    private static void displayAppointments() {
        if (appointments.isEmpty()) {
            System.out.println("No appointments found.");
            return;
        }
        appointments.forEach(Main::printAppointment);
    }

    private static void searchAppointmentById() {
        int id = readInt("Enter appointment ID: ");
        appointments.stream().filter(appointment -> appointment.id() == id).findFirst()
                .ifPresentOrElse(Main::printAppointment, () -> System.out.println("Appointment not found."));
    }

    private static void cancelAppointment() {
        int id = readInt("Enter appointment ID to cancel: ");
        Optional<Appointment> appointment = appointments.stream()
                .filter(item -> item.id() == id && item.status() == AppointmentStatus.BOOKED)
                .findFirst();
        if (appointment.isPresent()) {
            appointments.set(appointments.indexOf(appointment.get()), appointment.get().withStatus(AppointmentStatus.CANCELLED));
            System.out.println("Appointment cancelled.");
        } else {
            System.out.println("Booked appointment not found.");
        }
    }

    private static void displayTodaysAppointments() {
        List<Appointment> todays = appointments.stream()
                .filter(appointment -> appointment.date().equals(LocalDate.now()))
                .toList();
        if (todays.isEmpty()) {
            System.out.println("No appointments are scheduled for today.");
        } else {
            todays.forEach(Main::printAppointment);
        }
    }

    private static void generateReport() {
        String report = buildStatisticsReport() + System.lineSeparator() + buildRevenueReport();
        System.out.println(report);
    }

    private static String buildStatisticsReport() {
        long total = appointments.size();
        long booked = countByStatus(AppointmentStatus.BOOKED);
        long cancelled = countByStatus(AppointmentStatus.CANCELLED);
        var byDoctor = appointments.stream()
                .collect(Collectors.groupingBy(Appointment::doctorName, Collectors.counting()));
        String highest = byDoctor.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(entry -> entry.getKey() + " (" + entry.getValue() + ")")
                .orElse("No appointments");
        String doctorCounts = doctors.stream()
                .map(doctor -> doctor.name() + ": " + byDoctor.getOrDefault(doctor.name(), 0L))
                .collect(Collectors.joining(System.lineSeparator()));
        return """
                HOSPITAL REPORT
                Total appointments: %d
                Booked appointments: %d
                Cancelled appointments: %d
                Doctor with most appointments: %s
                Appointments by doctor:
                %s
                """.formatted(total, booked, cancelled, highest, doctorCounts);
    }

    private static String buildRevenueReport() {
        int revenue = appointments.stream()
                .filter(appointment -> appointment.status() == AppointmentStatus.BOOKED)
                .mapToInt(Appointment::fee)
                .sum();
        return "Total revenue: Rs." + revenue;
    }

    private static void generateAsyncReport() {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Callable<String> statisticsTask = Main::buildStatisticsReport;
            Callable<String> revenueTask = Main::buildRevenueReport;
            Future<String> statistics = executor.submit(statisticsTask);
            Future<String> revenue = executor.submit(revenueTask);
            String statisticsReport = statistics.get();
            String revenueReport = revenue.get();

            Supplier<String> combinedReport = () -> statisticsReport + System.lineSeparator() + revenueReport;
            Function<String, String> addTitle = report -> "ASYNC HOSPITAL REPORT" + System.lineSeparator() + report;
            Consumer<String> printReport = System.out::println;
            CompletableFuture.supplyAsync(combinedReport)
                    .thenApply(addTitle)
                    .thenAccept(printReport)
                    .join();
        } catch (Exception exception) {
            System.out.println("The report could not be generated.");
        } finally {
            executor.shutdown();
        }
    }

    private static long countByStatus(AppointmentStatus status) {
        return appointments.stream().filter(appointment -> appointment.status() == status).count();
    }

    private static void printAppointment(Appointment appointment) {
        String status = switch (appointment.status()) {
            case BOOKED -> "BOOKED";
            case CANCELLED -> "CANCELLED";
        };
        System.out.printf("Appointment ID: %d%nPatient Name: %s%nDoctor Name: %s%nDate: %s%nTime: %s%nFee: Rs.%d%nStatus: %s%n%n",
                appointment.id(), appointment.patientName(), appointment.doctorName(),
                appointment.date().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")),
                appointment.time().format(DateTimeFormatter.ofPattern("hh:mm a")),
                appointment.fee(), status);
    }

    private static String readText(String prompt) {
        System.out.print(prompt);
        String value = scanner.nextLine().strip();
        while (value.isBlank()) {
            System.out.print("Please enter a value: ");
            value = scanner.nextLine().strip();
        }
        return value;
    }

    private static int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readText(prompt));
            } catch (NumberFormatException exception) {
                System.out.println("Enter a valid number.");
            }
        }
    }

    private static LocalDate readDate(String prompt) {
        while (true) {
            try {
                return LocalDate.parse(readText(prompt));
            } catch (DateTimeParseException exception) {
                System.out.println("Enter the date in yyyy-MM-dd format.");
            }
        }
    }

    private static LocalTime readTime(String prompt) {
        while (true) {
            try {
                return LocalTime.parse(readText(prompt));
            } catch (DateTimeParseException exception) {
                System.out.println("Enter the time in HH:mm format.");
            }
        }
    }

    private enum AppointmentStatus {
        BOOKED,
        CANCELLED
    }

    private record Doctor(int id, String name, String specialization, int fee) { }

    private record Patient(int id, String name) { }

    private record Appointment(int id, int patientId, String patientName, int doctorId,
                               String doctorName, LocalDate date, LocalTime time, int fee,
                               AppointmentStatus status) {
        private Appointment withStatus(AppointmentStatus newStatus) {
            return new Appointment(id, patientId, patientName, doctorId, doctorName, date, time, fee, newStatus);
        }
    }

    private sealed interface BookingResult permits BookingSuccess, BookingFailure { }

    private record BookingSuccess(Appointment appointment) implements BookingResult { }

    private record BookingFailure(String message) implements BookingResult { }
}
