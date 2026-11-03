
public class TreatmentRooms {
    private Semaphore rooms;

    public TreatmentRooms(int count) {
        rooms = new Semaphore(count);
    }

    public boolean acquireRoom(long timeoutMillis) throws InterruptedException {
        return rooms.tryAcquire(timeoutMillis);
    }

    public void releaseRoom() {
        rooms.release();
    }
}