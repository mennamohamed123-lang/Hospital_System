public class Patient extends Thread {
    private int id;
    private WaitingRoom waitingRoom;

    // Constructor: بياخد رقم المريض وغرفة الانتظار عشان نربط كل مريض بغرفةالانتظار بتاعته  
    public Patient(int id, WaitingRoom waitingRoom) {
        this.id = id;
        this.waitingRoom = waitingRoom;
    }

    public void run() {
        // المريض وصل المستشفى
        Hospital.log("P" + id + " arrived.");

        try {
            // هيحاول يدخل الويتنج روم لو مليانة هيستنى لو في مكان هيدل
            waitingRoom.addPatient(this);
        } catch (InterruptedException e) {
            // لو ال  Thread اتعمله Interrupt وهو مستني بنرجّع الـ Interrupt تاني
            Thread.currentThread().interrupt();
        }
    }
    
    // التو سترينج علشان يظهر P1,P2 
    public String toString() {
        return "P" + id;
    }
}
