import java.util.Random;

public class Doctor extends Thread {
    private static final long ROOM_TIMEOUT_MS = 3000; 
 
    private int id;
    private WaitingRoom waitingRoom;
    private TreatmentRooms rooms;
    private Random random = new Random();
 
    public Doctor(int id, WaitingRoom waitingRoom, TreatmentRooms rooms) {
        this.id = id;
        this.waitingRoom = waitingRoom;
        this.rooms = rooms;
    }
 
    public void run() {
        try {
            while (true) {
                // الدكتور بيستنى (idle) لحد ما يبقى في مريض في غرفة الانتظار
                Patient p = waitingRoom.removePatient();
                Hospital.log("Doctor " + id + " is assigned to " + p + ".");
                Hospital.log("Doctor " + id + " is trying to acquire a treatment room.");
 
                if (rooms.acquireRoom(ROOM_TIMEOUT_MS)) {
                    // نجح في حجز غرفة علاج
                    Hospital.log("Doctor " + id + " acquired a treatment room.");
                    Hospital.log("Doctor " + id + " begins treating " + p + ".");
 
                    // مدة علاج عشوائية من 2 لـ 5 ثواني (أطول من الـ timeout بتاع حجز الغرفة)
                    Thread.sleep(2000 + random.nextInt(3000));
 
                    Hospital.log("Doctor " + id + " finished treating " + p + ".");
                    rooms.releaseRoom();
                    Hospital.log("Doctor " + id + " released the treatment room.");
                    Hospital.log("Doctor " + id + " is now available.");
                    Hospital.log(p + " left.");
                    Hospital.patientDone(); // نبلغ الـ Hospital إن مريض خلص
                } else {
                    // فشل في حجز غرفة خلال 3 ثواني -> نرجّع المريض لغرفة الانتظار
                    Hospital.log("Doctor " + id + " could not acquire a treatment room.");
                    Hospital.log("Doctor " + id + " is sending " + p + " back to the waiting room.");
                    waitingRoom.addPatient(p);
                    Hospital.log("Doctor " + id + " is now available.");
                }
            }
        } catch (InterruptedException e) {
            // الـ Hospital عمل interrupt بعد ما كل المرضى خلصوا -> الدكتور يخرج
        }
    }
}
