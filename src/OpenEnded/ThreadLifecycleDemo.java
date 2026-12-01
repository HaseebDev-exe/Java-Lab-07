package OpenEnded;

//Demonstrates start(), sleep(), join(), and safe stop() functionality
class WorkerTask extends Thread {
 private String taskName;
 private volatile boolean running = true; // Flag to safely stop the thread

 public WorkerTask(String taskName) {
     this.taskName = taskName;
 }

 // Custom stop method to terminate the thread safely
 public void stopTask() {
     running = false;
 }

 @Override
 public void run() {
     System.out.println(taskName + " -> STARTED (Runnable/Running state)");
     try {
         for (int i = 1; i <= 3; i++) {
             if (!running) {
                 System.out.println(taskName + " -> STOPPED early.");
                 return;
             }
             System.out.println(taskName + " -> Working step " + i);
             // Pauses the thread for 500ms (Timed Waiting state)
             Thread.sleep(500); 
         }
     } catch (InterruptedException e) {
         System.out.println(taskName + " interrupted.");
     }
     System.out.println(taskName + " -> FINISHED (Terminated state)");
 }
}

public class ThreadLifecycleDemo {
 public static void main(String[] args) throws InterruptedException {
     WorkerTask calcThread = new WorkerTask("Calculation-Thread");
     WorkerTask logThread = new WorkerTask("Logging-Thread");

     // start() moves the thread from New to Runnable state
     calcThread.start(); 
     
     // join() forces main thread to wait until calcThread finishes before starting logThread
     calcThread.join();  

     logThread.start();
     Thread.sleep(600); // Let logThread run briefly
     logThread.stopTask(); // Safely stop logThread before it finishes all 3 steps
 }
}


