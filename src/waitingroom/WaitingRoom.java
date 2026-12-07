package waitingroom;
import java.util.LinkedList;
import java.util.Queue;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.ReentrantLock;
import threads.Student;

public class WaitingRoom {
    private final int totalChairs;
    private final Queue<Student> directStudents;
    private final Queue<Student> seatedStudentsQueue;
    private final Set<Student> seatedStudents;
    private final Semaphore chairs;
    private final ReentrantLock queueMutex;
    
    public WaitingRoom(int totalChairs) {
        if (totalChairs < 0) {
            throw new IllegalArgumentException(
                "Chair count cannot be negative."
            );
        }
        this.totalChairs = totalChairs;
        directStudents = new LinkedList<>();
        seatedStudentsQueue = new LinkedList<>();
        seatedStudents = new HashSet<>();
        chairs = new Semaphore(totalChairs, true);
        queueMutex = new ReentrantLock(true);
    }

    public boolean addStudentWithoutChair(Student student) {
        if (student == null) {
            return false;
        }
        queueMutex.lock();
        try {
            if (containsStudent(student)) {
                return false;
            }
            directStudents.add(student);
            return true;
        } finally {
            queueMutex.unlock();
        }
    }
    
    public boolean tryAddStudent(Student student) {
        if (student == null) {
            return false;
        }
        queueMutex.lock();
        try {
            if (containsStudent(student)) {
                return false;
            }
            if (!chairs.tryAcquire()) {
                return false;
            }
            seatedStudentsQueue.add(student);
            seatedStudents.add(student);
            return true;
        } finally {
            queueMutex.unlock();
        }
    }

    public Student takeNextStudent() {
        queueMutex.lock();
        try {
            Student nextStudent = directStudents.poll();
            if (nextStudent != null) {
                return nextStudent;
            }
            nextStudent = seatedStudentsQueue.poll();
            if (nextStudent != null) {
                seatedStudents.remove(nextStudent);
                chairs.release();
            }
            return nextStudent;
        } finally {
            queueMutex.unlock();
        }
    }

    public boolean removeStudent(Student student) {
        if (student == null) {
            return false;
        }
        queueMutex.lock();
        try {
            boolean removed = directStudents.remove(student);
            if (seatedStudentsQueue.remove(student)) {
                seatedStudents.remove(student);
                chairs.release();
                removed = true;
            }
            return removed;
        } finally {
            queueMutex.unlock();
        }
    }

    private boolean containsStudent(Student student) {
        return directStudents.contains(student) || seatedStudentsQueue.contains(student);
    }

    public int getWaitingCount() {
        queueMutex.lock();
        try {
            return directStudents.size()+ seatedStudentsQueue.size();
        } finally {
            queueMutex.unlock();
        }
    }
    
    public int getSeatedCount() {
        queueMutex.lock();
        try {
            return seatedStudents.size();
        } finally {
            queueMutex.unlock();
        }
    }

    public int getAvailableChairs() {
        return chairs.availablePermits();
    }

    public int getTotalChairs() {
        return totalChairs;
    }
}
