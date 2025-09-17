//package com.tcmarket.api.component;
//
//import com.hazelcast.core.HazelcastInstance;
//import com.hazelcast.map.IMap;
//import com.tcmarket.api.constants.MessageUnit;
//import com.tcmarket.api.entity.Notification;
//import com.tcmarket.api.reponsitory.NotificationRepository;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.ApplicationArguments;
//import org.springframework.boot.ApplicationRunner;
//import org.springframework.stereotype.Component;
//
//import java.util.List;
//
//@Component
//public class DataLoader implements ApplicationRunner {
//    @Autowired
//    NotificationRepository notificationRepository;
//
//    @Autowired
//    HazelcastInstance hazelcastInstance;
//    private IMap<String, Notification> iMapNotify;
//
//
//    @Override
//    public void run(ApplicationArguments args) {
//        List<Notification> listNotify = notificationRepository.findAll();
//        IMap<String, Notification> iMapNotify = hazelcastInstance.getMap(MessageUnit.NOTIFY_HAZELCAST);
//        for (Notification notify : listNotify
//        ) {
//            iMapNotify.put(notify.getTitle(), notify);
//        }
//
//    }
//}
