import java.util.Random;
import java.util.Scanner;

/** Main class: reads input, creates doctors and patients, displays events. */
public class Hospital {
    private static final int TREATMENT_ROOMS = 2;
    private static final Object LOCK = new Object();
    private static final Semaphore patientsDone = new Semaphore(0);

    /** Called by a doctor each time a patient has been treated and has left. */
    public static void patientDone() {
        patientsDone.release();
    }

    public static void log(String msg) {
        synchronized (LOCK) {
            System.out.println(msg);
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Scanner in = new Scanner(System.in);
        System.out.print("Waiting room capacity: ");
        int capacity = in.nextInt();
        System.out.print("Number of doctors: ");
        int numDoctors = in.nextInt();
        System.out.print("Number of patients: ");
        int numPatients = in.nextInt();
        in.close();

        WaitingRoom waitingRoom = new WaitingRoom(capacity);
        TreatmentRooms rooms = new TreatmentRooms(TREATMENT_ROOMS);

        Doctor[] doctors = new Doctor[numDoctors];
        for (int i = 0; i < numDoctors; i++) {
            doctors[i] = new Doctor(i + 1, waitingRoom, rooms);
            doctors[i].start();
        }

        Patient[] patients = new Patient[numPatients];
        StringBuilder sb = new StringBuilder("Patients arriving:\n");
        for (int i = 0; i < numPatients; i++) {
            patients[i] = new Patient(i + 1, waitingRoom);
            sb.append(patients[i]).append(' ');
        }
        log(sb.toString().trim());

        Random random = new Random();
        for (Patient p : patients) {
            p.start();
            Thread.sleep(100 + random.nextInt(300)); // random gap between arrivals
        }

        for (int i = 0; i < numPatients; i++) {
            patientsDone.acquire(); // wait until every patient has been treated and left
        }
        for (Doctor d : doctors) {
            d.interrupt();
        }
        for (Doctor d : doctors) {
            d.join();
        }

        log("All patients have been treated.");
        log("Simulation completed.");
    }
}