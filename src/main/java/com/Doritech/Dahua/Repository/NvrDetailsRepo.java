package com.Doritech.Dahua.Repository;

import com.Doritech.Dahua.Entity.NvrDetails;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NvrDetailsRepo  extends JpaRepository<NvrDetails ,String> {

    Optional<NvrDetails> findByPanelSerialNo(String serialNumber);
}
