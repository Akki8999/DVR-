package com.Doritech.Dahua.Repository;

import com.Doritech.Dahua.Entity.CameraEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CameraRepository extends JpaRepository<CameraEntity, Long> {

    List<CameraEntity> findByPanelSerialNo(String panelSerialNo);

    Optional<CameraEntity> findByCameraIp(String cameraIp);

    Optional<CameraEntity> findByRtspUrl(String rtspUrl);

    boolean existsByCameraIpAndPanelSerialNo(String cameraIp, String panelSerialNo);
}
