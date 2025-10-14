package com.Doritech.Dahua.Entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CurrentTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.util.Date;

@Data
@Entity
public class WalletTrxnHistory {

    @Id
    @GeneratedValue
    private long id;
    private String userId;
    private String trxnId;
    private String trxnType;
    private String trxnAmount;
    @ManyToOne
    @JoinColumn(name = "wallet_id")
    @JsonBackReference
    private Wallet wallet;
    @CurrentTimestamp
    private Date createdAt;
    @UpdateTimestamp
    private Date updatedAt;

private String TrxnDescription;

}
