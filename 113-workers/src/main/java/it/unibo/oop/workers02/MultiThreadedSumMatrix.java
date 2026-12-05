package it.unibo.oop.workers02;

import java.util.ArrayList;
import java.util.List;

public class MultiThreadedSumMatrix implements SumMatrix {

    private final int nthread;

    /**
     * Builds a multithreaded matrix sum.
     *
     * @param nthread
     *            no. of thread performing the sum.
     */
    public MultiThreadedSumMatrix(final int nthread) {
        this.nthread = nthread;
    }

    @Override
    public double sum(final double[][] matrix) {
        final int rows = matrix.length;
        if (rows == 0) {
            return 0;
        }

        final int nWorkers = Math.min(nthread, rows);
        final int base = rows / nWorkers;
        final int rest = rows % nWorkers;

        final List<Worker> workers = new ArrayList<>(nWorkers);
        int start = 0;
        for (int t = 0; t < nWorkers; t++) {
            final int end = start + base + (t < rest ? 1 : 0);
            workers.add(new Worker(matrix, start, end));
            start = end;
        }

        for (final Worker w : workers) {
            w.start();
        }

        double total = 0;
        for (final Worker w : workers) {
            try {
                w.join();
                total += w.getResult();
            } catch (final InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(e);
            }
        }
        return total;
    }

    private static class Worker implements Runnable {
        private final double[][] matrix;
        private final int startRow;
        private final int endRow;
        private final Thread thread;
        private double res;

        /**
         * Build a new worker.
         *
         * @param matrix
         *            the matrix to sum
         * @param startRow
         *            the first row (inclusive) for this worker
         * @param endRow
         *            the last row (exclusive) for this worker
         */
        Worker(final double[][] matrix, final int startRow, final int endRow) {
            this.matrix = matrix;
            this.startRow = startRow;
            this.endRow = endRow;
            this.thread = new Thread(this);
        }

        void start() {
            thread.start();
        }

        void join() throws InterruptedException {
            thread.join();
        }

        @Override
        public void run() {
            System.out.println("Working from row " + startRow + " to row " + (endRow - 1));
            double local = 0;
            for (int i = startRow; i < endRow; i++) {
                for (final double v : matrix[i]) {
                    local += v;
                }
            }
            this.res = local;
        }

        /**
         * Returns the sum of the rows assigned to this worker.
         * Must be called after {@link #join()}.
         *
         * @return the partial sum
         */
        double getResult() {
            return this.res;
        }
    }
}