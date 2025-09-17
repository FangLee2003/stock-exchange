package com.tcmarket.websocket.reponsitory;

import com.tcmarket.websocket.entity.VolumeTotal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VolumeTotalRepository  extends JpaRepository<VolumeTotal,String> {
}
