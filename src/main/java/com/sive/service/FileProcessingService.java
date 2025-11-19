package com.sive.service;

import com.sive.repository.StatusRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class FileProcessingService {

    private final WatchService fileWatcher;
    private final BlockingQueue<FileJob> jobBlockingQueue;
    private final ExecutorService threadPool = Executors.newFixedThreadPool(6);
    private final StatusRepository statusRepository;

    @Autowired
    public FileProcessingService(WatchService fileWatcher, BlockingQueue<FileJob> jobBlockingQueue, StatusRepository statusRepository) {
        this.fileWatcher = fileWatcher;
        this.jobBlockingQueue = jobBlockingQueue;
        this.statusRepository = statusRepository;
    }

    private void startFileWatcher() {
        new Thread(() -> {
            while (true) {
                try {
                    WatchKey key = fileWatcher.take();
                    for (WatchEvent<?> event : key.pollEvents()) {
                        Path filePath = (Path) event.context();

                        FileJob job = new FileJob(UUID.randomUUID().toString(), filePath);
                        //statusRepository.update(job.id, Status.RECEIVED);
                        jobBlockingQueue.put(job);
                    }
                    key.reset();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        }).start();
    }

    private void startWorkers() {
        for (int i = 0; i < 6; i++) {
            threadPool.submit(() -> {
                try {
                    while (true) {
                        FileJob job = jobBlockingQueue.take();
                        process(job);
                    }
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            });
        }
    }

    private final Object processLock = new Object();

    private void process(FileJob job) {
        //This ensures that status updates and file writes for the same job happen together without interleaving from other threads.

        synchronized (processLock) {
        /*try {
            statusRepo.update(job.id, Status.IN_PROGRESS);

            List<Row> rows = parseFile(job.filePath);   // business logic
            validate(rows);
            writeToDatabase(rows);

            archive(job.filePath);
            statusRepo.update(job.id, Status.COMPLETED);

        } catch (Exception e) {
            statusRepo.update(job.id, Status.FAILED);
            sendToRetryQueue(job);
        }*/
        }
    }
}

