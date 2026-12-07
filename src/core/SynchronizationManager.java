package core;
import java.util.concurrent.Semaphore;

public class SynchronizationManager {
    private final int taCount;
    private Semaphore availableTAs;
    private final Semaphore mutex;
    private final Semaphore studentsWaiting;
   
    public SynchronizationManager(int taCount, int chairCount) {
        if (taCount <= 0) {
            throw new IllegalArgumentException(
                "TA count must be greater than zero."
            );
        }
        if (chairCount < 0) {
            throw new IllegalArgumentException(
                "Chair count cannot be negative."
            );
        }
        this.taCount = taCount;
        availableTAs = new Semaphore(taCount, true);
        mutex = new Semaphore(1, true);
        studentsWaiting = new Semaphore(0, true);
    }

    public boolean tryAcquireTA() {
        return availableTAs.tryAcquire();
    }

    public void acquireTA() throws InterruptedException {
        availableTAs.acquire();
    }

    public void releaseTA() {
        availableTAs.release();
    }

    public void acquireMutex() {
        mutex.acquireUninterruptibly();
    }

    public void releaseMutex() {
        mutex.release();
    }

    public void signalStudentWaiting() {
        studentsWaiting.release();
    }

    public void waitForStudent() throws InterruptedException {
        studentsWaiting.acquire();
    }

    public int getAvailableTAs() {
        return availableTAs.availablePermits();
    }

    public void reset() {
        availableTAs.drainPermits();
        availableTAs.release(taCount);
        studentsWaiting.drainPermits();
    }
}