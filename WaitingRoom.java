public class WaitingRoom {
    private Patient[] store; //  بنحط المرضى في array
    private int size; // عدد الأماكن أو الكراسي الموجودة
    private int inptr = 0; // inptr بيحدد المكان اللي هندخل فيه المريض الجديد
    private int outptr = 0; // بيحدد المكان اللي هناخد منه المريض 
    private Semaphore spaces; // Semaphore بيحسب عدد الكراسي الفاضية
    private Semaphore elements; // Semaphore بيحسب عدد المرضى الموجودين في الويتنج روم
    // Semaphore بيضمن إن Thread واحد بس يعدّل في الـ Queue في نفس الوقت
    // وده عشان نحمي ال Critical Section من الـ Race Condition
    private Semaphore queueLock;

    // Constructor: بنجهز الويتنج روم حسب العدد اللي دخلناها
    public WaitingRoom(int capacity) { 
        size = capacity;  // بنحدد عدد الكراسي
        store = new Patient[size]; // بنعمل Array بحجم عدد الكراسي
        //عشان كده قيمة ال Semaphore بتساوي size في البداية كل الكراسي فاضية
        spaces = new Semaphore(size);
        // في البداية مفيش أي مريض في الغرفة  عشان كده قيمة ال Semaphore بتساوي صفر
        elements = new Semaphore(0);
        // بنبدأ بـ 1 عشان Thread واحد بس يدخل الـ Critical Section
        queueLock = new Semaphore(1);
    }

    public void addPatient(Patient p) // مسؤولة عن إدخال مريض جديد للويتنج روم
            throws InterruptedException {

        // بنحاول نحجز كرسي فاضي من غير ما نستنى
        if (!spaces.tryAcquire(0)) {
            // لو مفيش كرسي فاضي يبقى غرفة الانتظار مليانة
            Hospital.log("The waiting room is full.");
            // بنقول إن المريض هيستنى بره لحد ما كرسي يفضى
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
            // بنحط المريض في المكان اللي inptr بيشاور عليه
            store[inptr] = p;
            //Circular Queue
            inptr = (inptr + 1) % size;
            // بنطبع إن المريض دخل الويتنج روم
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
        // لو مفيش مرضى الدكتور هيستنى
        elements.acquire();
        //  بنتأكد بيه إننا قدرنا نحجز queueLock
        boolean removed = false;

        try {
            // بنحجز ال queueLock عشان نمنع أي Thread تاني يعدّل في ال Array
            queueLock.acquire();
            // معناها إننا قدرنا نحجز 
            removed = true;
            // بناخد أول مريض دخل غرفة الانتظار
            Patient p = store[outptr];
            // بنفضّي المكان اللي المريض كان موجود فيه
            store[outptr] = null;

            /* بنحرّك outptr للمكان اللي بعده
             ولو وصلنا لآخر ال Array بنرجع لأولها
            */
            outptr = (outptr + 1) % size;
            // بنرجّع المريض للدكتور عشان يبدأ يتعامل معاه
            return p;

        } finally {
            // بعد ما نخلص تعديل في ال Array بنحرر الـ queueLock
            if (removed) {
                queueLock.release();
            }
            // بنزود عدد الكراسي الفاضية  عشان المريض خرج من غرفة الانتظار
            spaces.release();
        }
    }
}
