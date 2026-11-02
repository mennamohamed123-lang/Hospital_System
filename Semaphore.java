public class Semaphore {

    private int value;

    public Semaphore() {
        this(0);
    }

    public Semaphore(int initial) {
        value = initial;
    }


    public synchronized void acquire() throws InterruptedException {
        while (value == 0) {
            wait();
        }
        value--;
    }


    public synchronized void release() {
        value++;
        notify();
    }


    public synchronized boolean tryAcquire(long timeout) throws InterruptedException {
        long deadline = System.currentTimeMillis() + timeout;
        while (value == 0) {
            long remaining = deadline - System.currentTimeMillis();
            if (remaining <= 0) {
                return false;
            }
            wait(remaining);
        }
        value--;
        return true;
    }
}