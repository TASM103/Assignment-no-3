import mpi.*;
import java.util.Arrays;

public class ScatterGather {
    public static void main(String[] args) throws Exception {
        // Initialize MPI environment
        MPI.Init(args);

        int rank = MPI.COMM_WORLD.Rank();
        int size = MPI.COMM_WORLD.Size();
        final int UNIT_SIZE = 4;
        final int ROOT = 0;

        if (size != 4) {
            if (rank == ROOT) {
                System.out.println("This program requires exactly 4 processes (np = 4).");
            }
            MPI.Finalize();
            return;
        }

        // Send buffer (16 integers populated at root) and final gathered buffer
        int[] sendBuffer = new int[UNIT_SIZE * size]; // 16 elements
        int[] gatheredBuffer = new int[UNIT_SIZE * size]; // 16 elements

        // Local receive buffer of size 4 for each process
        int[] recvBuffer = new int[UNIT_SIZE];

        // Process 0 populates the 16-integer dataset
        if (rank == ROOT) {
            for (int i = 0; i < sendBuffer.length; i++) {
                sendBuffer[i] = i + 1; // 1 to 16
            }
            System.out.println("Root (Process 0) initial dataset: " + Arrays.toString(sendBuffer));
        }

        // Scatter 4 elements from root's sendBuffer to each process's recvBuffer
        MPI.COMM_WORLD.Scatter(
            sendBuffer, 0, UNIT_SIZE, MPI.INT,
            recvBuffer, 0, UNIT_SIZE, MPI.INT,
            ROOT
        );

        System.out.println("Process " + rank + " received chunk: " + Arrays.toString(recvBuffer));

        // Each worker doubles every received integer locally
        for (int i = 0; i < UNIT_SIZE; i++) {
            recvBuffer[i] *= 2;
        }

        System.out.println("Process " + rank + " doubled chunk:  " + Arrays.toString(recvBuffer));

        // Gather the 4 doubled elements from each process back into root's gatheredBuffer
        MPI.COMM_WORLD.Gather(
            recvBuffer, 0, UNIT_SIZE, MPI.INT,
            gatheredBuffer, 0, UNIT_SIZE, MPI.INT,
            ROOT
        );

        // Root outputs the consolidated result
        if (rank == ROOT) {
            System.out.println("Root (Process 0) gathered doubled dataset: " + Arrays.toString(gatheredBuffer));
        }

        // Finalize MPI environment
        MPI.Finalize();
    }
}