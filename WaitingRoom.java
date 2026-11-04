public class WaitingRoom {
    private Patient[] store;
    private int size;
    private int inptr = 0; 
    private int outptr = 0; 
    private Semaphore spaces; // Semaphore بيحسب عدد الكراسي الفاضية
    private Semaphore elements; // Semaphore بيحسب عدد المرضى الموجودين في الويتنج روم
    private Semaphore queueLock;

    // Constructor: بنجهز الويتنج روم حسب العدد اللي دخلناها
    public WaitingRoom(int capacity) { 
        size = capacity; 
        store = new Patient[size]; 
        spaces = new Semaphore(size);
        elements = new Semaphore(0);
        // بنبدأ بـ 1 عشان Thread واحد بس يدخل الـ Critical Section
        queueLock = new Semaphore(1);
    }

    public void addPatient(Patient p) // مسؤولة عن إدخال مريض جديد للويتنج روم
            throws InterruptedException {
        if (!spaces.tryAcquire(0)) {
            Hospital.log("The waiting room is full.");
            Hospital.log(p +
                " is waiting outside for an available seat.");
            spaces.acquire();
        }
        // متغير بنتأكد بيه إننا قدرنا ندخل ال Critical Section
        boolean added = false;

        try {
            // بنحجز الـ queueLock عشان Thread واحد بس يعدّل في الـ Array
            queueLock.acquire();
            // معناها إننا قدرنا نحجز الـ queueLock
            added = true;
            store[inptr] = p;
            //Circular Queue
            inptr = (inptr + 1) % size;
            Hospital.log(p + " entered the waiting room.");

        } finally {
            if (added) {
                queueLock.release();
            }
        }
        // بنزود عدد المرضى الموجودين و نبلغ الدكتور ان في حد جديد ممكن تاخده
        elements.release();
    }

     // دي اللي الدكتور بيستخدمها عشان ياخد مريض
    public Patient removePatient()
            throws InterruptedException {
        elements.acquire();
        //  بنتأكد بيه إننا قدرنا نحجز queueLock
        boolean removed = false;

        try {
            queueLock.acquire();
            removed = true;
            Patient p = store[outptr];
            store[outptr] = null;
            outptr = (outptr + 1) % size;
            return p;

        } finally {
            if (removed) {
                queueLock.release();
            }
            spaces.release();
        }
    }
}
