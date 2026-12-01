import mpi.*;

public class PingPong {
    public static void main(String[] args) throws Exception {
        // 1. Initialize MPI environment
        MPI.Init(args);

        int rank = MPI.COMM_WORLD.Rank();
        int size = MPI.COMM_WORLD.Size();
        final int THRESHOLD = 10;

        if (size < 2) {
            if (rank == 0) {
                System.out.println("Ping-Pong requires at least 2 processes.");
            }
            MPI.Finalize();
            return;
        }

        // MPJ Express array buffers are used for Send/Recv
        int[] counter = new int[1];
        int tag = 0;

        if (rank == 0) {
            counter[0] = 0; // Process 0 initializes counter to 0
            System.out.println("Process 0 initialized counter = " + counter[0]);

            while (true) {
                // Send counter to Process 1
                MPI.COMM_WORLD.Send(counter, 0, 1, MPI.INT, 1, tag);

                if (counter[0] >= THRESHOLD) {
                    break;
                }

                // Receive incremented counter back from Process 1
                MPI.COMM_WORLD.Recv(counter, 0, 1, MPI.INT, 1, tag);
                System.out.println("Process 0 received counter = " + counter[0]);

                if (counter[0] >= THRESHOLD) {
                    break;
                }
            }
        } else if (rank == 1) {
            while (true) {
                // Receive counter from Process 0
                MPI.COMM_WORLD.Recv(counter, 0, 1, MPI.INT, 0, tag);
                System.out.println("Process 1 received counter = " + counter[0]);

                // Increment counter by 1
                counter[0]++;
                System.out.println("Process 1 incremented counter to = " + counter[0]);

                // Send updated counter back to Process 0
                MPI.COMM_WORLD.Send(counter, 0, 1, MPI.INT, 0, tag);

                if (counter[0] >= THRESHOLD) {
                    break;
                }
            }
        }

        // 3. Cleanly exit MPI environment
        MPI.Finalize();
        System.out.println("Process " + rank + " exited cleanly.");
    }
}