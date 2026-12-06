# Hospital Management System (OOP in Java Mini-Project)

A Spring Boot, Thymeleaf, and embedded H2 web application built for an **Object-Oriented Programming in Java** course.  
All application logic is written purely in **Java**; templates use only **HTML + CSS** (zero JavaScript, Python, PHP, or Node.js).

---

## 1. Technology Stack

- **Java 17+** (application logic, domain model, validation, exceptions, threading)
- **Spring Boot 3.4.4** (Spring Web MVC, Spring Data JPA, Bean Validation)
- **Thymeleaf** (server-side HTML templates, zero JavaScript)
- **Embedded H2 Database** (in-memory relational storage with H2 console)
- **Maven** (`pom.xml`) for building and running in IntelliJ IDEA or CLI

---

## 2. How to Run the Application

### Option A: IntelliJ IDEA
1. Open IntelliJ IDEA and select **File → Open...**.
2. Choose the `hospital-management-system` folder (containing `pom.xml`).
3. Wait for Maven to import dependencies and select a Project SDK (Java 17 or newer).
4. Open `src/main/java/com/hospital/hms/HospitalManagementApplication.java` and click **Run**.
5. Open your browser to **http://localhost:8080**.

### Option B: Command Line (Maven)
```bash
mvn spring-boot:run
```
Then visit:
- **Application UI:** `http://localhost:8080`
- **H2 Database Console:** `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:hospitaldb`, Username: `sa`, empty password)

To run automated tests:
```bash
mvn test
```

---

## 3. Package Structure

```text
com.hospital.hms
├── HospitalManagementApplication.java   # Spring Boot entry point
├── config/
│   └── SampleDataInitializer.java       # Seeds fictional patients, doctors & appointments
├── controller/
│   ├── DashboardController.java         # Dashboard counts & monitor thread view
│   ├── PatientController.java           # Register, search, view, edit & delete patients
│   ├── DoctorController.java            # Doctor directory, add doctor & toggle availability
│   ├── AppointmentController.java       # Book appointments, filter, update status & cancel
│   ├── OopDemoController.java           # Interactive OOP Concepts Showcase (/oop-demo)
│   └── GlobalExceptionHandler.java      # Centralized exception handling
├── dto/
│   ├── AppointmentForm.java             # Form DTO for appointment booking
│   └── WrapperDemoResult.java           # Result object for wrapper/autoboxing demo
├── exception/
│   ├── InvalidHospitalDataException.java # Custom domain validation exception
│   └── ResourceNotFoundException.java    # Missing record exception
├── model/
│   ├── Person.java                      # Abstract base class (inheritance & polymorphism)
│   ├── Patient.java                     # Subclass of Person
│   ├── Doctor.java                      # Subclass of Person
│   ├── Appointment.java                 # Associates Patient, Doctor & AppointmentStatus
│   ├── AppointmentStatus.java           # Enum (BOOKED, COMPLETED, CANCELLED) + valueOf()
│   ├── Gender.java                      # Enum (MALE, FEMALE, OTHER)
│   ├── Resizable.java                   # Interface with resizeWidth(int) & resizeHeight(int)
│   └── ClinicNoticePanel.java           # Concrete class implementing Resizable
├── repository/
│   ├── PatientRepository.java
│   ├── DoctorRepository.java
│   └── AppointmentRepository.java
└── service/
    ├── PatientService.java
    ├── DoctorService.java
    ├── AppointmentService.java
    ├── OopDemoService.java
    ├── HospitalValidationHelper.java
    ├── AppointmentMonitorThread.java    # Custom Thread subclass (super + start())
    ├── AppointmentMonitorService.java   # Starts/stops AppointmentMonitorThread
    └── impl/
        ├── PatientServiceImpl.java
        ├── DoctorServiceImpl.java
        ├── AppointmentServiceImpl.java
        └── OopDemoServiceImpl.java
```

---

## 4. OOP Concepts Demonstrated (Where to Find Each)

| OOP Concept | Implementation Location | How It Is Demonstrated |
|---|---|---|
| **Classes & Objects** | `Patient`, `Doctor`, `Appointment`, `ClinicNoticePanel` | Core domain entities instantiated and persisted via JPA/H2. |
| **Encapsulation** | `Person`, `Patient`, `Doctor`, `Appointment` | All fields are `private` with explicit constructors, getters, and setters. |
| **Inheritance & Polymorphism** | `Person` → `Patient`, `Doctor`; `OopDemoServiceImpl.getPolymorphicDirectory()` | Abstract `Person` defines `getRoleLabel()` and `getDisplaySummary()`, overridden by `Patient` and `Doctor` and invoked via `List<Person>`. |
| **Interface** | `Resizable`, `ClinicNoticePanel` | `Resizable` declares `resizeWidth(int width)` and `resizeHeight(int height)`; `ClinicNoticePanel` implements it and is tested live on `/oop-demo`. |
| **Enum & `valueOf()`** | `AppointmentStatus.java` (`BOOKED`, `COMPLETED`, `CANCELLED`) | `AppointmentStatus.parseFromInput(String)` calls `AppointmentStatus.valueOf(...)` when booking or updating appointment statuses. |
| **Custom Exception (`try / catch / throw / finally`)** | `InvalidHospitalDataException.java`, `AppointmentStatus.parseFromInput()`, `OopDemoServiceImpl.resizePanel()` | Throws `InvalidHospitalDataException` on invalid input, catches `IllegalArgumentException` / `NumberFormatException`, and logs cleanup in `finally`. |
| **Threads (`extends Thread`)** | `AppointmentMonitorThread.java`, `AppointmentMonitorService.java` | Subclasses `Thread`, calls `super(threadName)` in constructor, and is launched with `monitorThread.start()` to monitor upcoming `BOOKED` appointments. |
| **Wrapper Classes & Autoboxing / Unboxing** | `Patient.getAge()`, `ClinicNoticePanel.getAreaPixels()`, `OopDemoServiceImpl.calculateAgeAndConsultationFee()` | Uses `Integer.valueOf()`, `Double.valueOf()`, unboxing for age/fee arithmetic, and autoboxing back to `Integer` / `Double`. |
| **Clean Package Separation** | `model`, `dto`, `exception`, `repository`, `service`, `service.impl`, `config`, `controller` | Separation of concerns modeled cleanly for presentation. |

---

## 5. Sample Demonstration Workflow

### Workflow 1: Register a Patient
1. Click **Patients** → **+ Register Patient** (`/patients/new`).
2. Enter sample fictional input:
   - **Patient ID:** `PAT-1006`
   - **Full Name:** `Diya Kulkarni`
   - **Date of Birth:** `1999-08-15`
   - **Gender:** `Female`
   - **Phone:** `+91-98111-22334`
   - **Email:** `diya.kulkarni@example.org`
   - **Address:** `19 Sunrise Lane, Bengaluru`
3. Submit **Register Patient**.
   - **Output:** Redirects to `/patients` with banner *"Patient 'Diya Kulkarni' (PAT-1006) registered successfully."* and displays computed age via `Integer getAge()`.

### Workflow 2: Book & Manage an Appointment
1. Click **Appointments** → **+ Book Appointment** (`/appointments/new`).
2. Select **Patient:** `PAT-1006 - Diya Kulkarni` and **Doctor:** `DOC-101 - Dr. Ananya Rao (Cardiology)`.
3. Choose a future date (e.g., tomorrow), time `10:30`, status `BOOKED`, and reason `"Follow-up cardiac evaluation"`.
4. Submit **Confirm Booking**.
   - **Validation check:** Choosing a past date or an `On Leave` doctor (e.g., `DOC-104`) triggers `InvalidHospitalDataException` and shows a clear error banner.
5. In `/appointments`, change status dropdown to `COMPLETED` and click **Update** (parses via `AppointmentStatus.valueOf("COMPLETED")`), or click **Cancel** to set status to `CANCELLED`.

### Workflow 3: Live OOP Concepts Showcase (`/oop-demo`)
1. Click **OOP Concepts** in the top navigation bar.
2. Resize the `ClinicNoticePanel` (`Resizable` interface) by entering `480` width × `220` height.
3. Calculate consultation fee for birth year `1958` and base fee `600` (demonstrates `Integer`/`Double` unboxing & senior discount).
4. Test `AppointmentStatus.valueOf()` with `PENDING` to demonstrate `InvalidHospitalDataException` (`try / catch / throw / finally`).
5. Inspect the live `AppointmentMonitorThread` cycle logs and the `List<Person>` polymorphic summary table.
