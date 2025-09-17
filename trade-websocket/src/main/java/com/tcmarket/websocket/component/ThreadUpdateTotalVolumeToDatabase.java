package com.tcmarket.websocket.component;

import com.tcmarket.websocket.config.QueueEntry;
import com.tcmarket.websocket.dto.VolumeTotal;
import com.tcmarket.websocket.reponsitory.VolumeTotalRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.stream.Collectors;

public class ThreadUpdateTotalVolumeToDatabase extends Thread {
    private static final Logger LOG = LoggerFactory.getLogger(ThreadUpdateTotalVolumeToDatabase.class);
    private final QueueEntry queueEntry;
    private final VolumeTotalRepository volumeTotalRepository;

    public ThreadUpdateTotalVolumeToDatabase(QueueEntry queueEntry, VolumeTotalRepository volumeTotalRepository) {
        this.queueEntry = queueEntry;
        this.volumeTotalRepository = volumeTotalRepository;
    }

    @Override
    public void run() {
        LOG.info("[ThreadUpdateTotalVolumeToDatabase] [run] Lưu totalVolume to database");
        while (true) {
            while (this.queueEntry.queueMapVolumeTotal.size() > 0) {
                List<com.tcmarket.websocket.entity.VolumeTotal> volumeTotals1 = new ArrayList<>();
                for (String key : this.queueEntry.queueMapVolumeTotal.keySet()) {
                    PriorityBlockingQueue<VolumeTotal> volumeTotals = this.queueEntry.queueMapVolumeTotal.get(key);
                    UUID transId = UUID.fromString(key);
                    if (Objects.nonNull(volumeTotals)) {
                        volumeTotals.stream().forEach(v -> {
                            com.tcmarket.websocket.entity.VolumeTotal volumeTotal = new com.tcmarket.websocket.entity.VolumeTotal();
                            volumeTotal.setTransId(transId);
                            volumeTotal.setSymbol(v.getSymbol());
                            volumeTotal.setVolume(v.getVolume());
                            volumeTotal.setMargin(v.getMargin());
                            volumeTotal.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
                            System.out.println("[ThreadUpdateTotalVolumeToDatabase] [run] volumeTotal: " + volumeTotal);
                            volumeTotals1.add(volumeTotal);
                        });
                    }
                }
                if (!volumeTotals1.isEmpty()) {
                    volumeTotalRepository.saveAll(volumeTotals1);
                }
            }

            try {
                Thread.sleep(1000);
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        }
    }
}
