package com.Doritech.Dahua.Repository;

import com.Doritech.Dahua.Entity.WalletTrxnHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WalletTrxnHistoryRepo extends JpaRepository<WalletTrxnHistory,Long> {
}
