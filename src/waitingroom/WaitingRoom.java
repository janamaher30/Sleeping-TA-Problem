package waitingroom;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.ReentrantLock;
import threads.Student;

public class WaitingRoom {
    private final int totalChairs;
    private final Queue<Student> waitingStudents;

    private final Semaphore chairs;
    private final ReentrantLock queueMutex;

    public WaitingRoom(int totalChairs) {
        this.totalChairs = Math.max(0, totalChairs);
        this.waitingStudents = new LinkedList<>();
        this.chairs = new Semaphore(this.totalChairs, true);   // fair = FIFO for permits
        this.queueMutex = new ReentrantLock(true);              // fair mutex
    }

  
    public boolean tryAddStudent(Student student) {
        if (student == null) {
            return false;
        }
        queueMutex.lock();
        try {
            if (waitingStudents.contains(student)) {
                return false;               // already sitting, don't take a second chair
            }
            if (!chairs.tryAcquire()) {
                return false;               // no free chair
            }
            waitingStudents.add(student);   // chair taken + queued, as one atomic step
            return true;
        } finally {
            queueMutex.unlock();
        }
    }

    public Student takeNextStudent() {
        queueMutex.lock();
        try {
            Student next = waitingStudents.poll();
            if (next != null) {
                chairs.release();           // his chair is free again
            }
            return next;
        } finally {
            queueMutex.unlock();
        }
    }

    public boolean removeStudent(Student student) {
        queueMutex.lock();
        try {
            boolean removed = waitingStudents.remove(student);
            if (removed) {
                chairs.release();           // give the chair back
            }
            return removed;
        } finally {
            queueMutex.unlock();
        }
    }

    public int getWaitingCount() {
        queueMutex.lock();
        try {
            return waitingStudents.size();
        } finally {
            queueMutex.unlock();
        }
    }

    public int getAvailableChairs() {
        queueMutex.lock();   // same mutex, so the value matches the queue exactly
        try {
            return chairs.availablePermits();
        } finally {
            queueMutex.unlock();
        }
    }

    public int getTotalChairs() {
        return totalChairs;
    }
}
