package com.Doritech.Dahua.Entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;

import java.util.List;


@Data
@Entity
@Table(name = "wallet")
public class Wallet {

@Id
    @GeneratedValue
    private Long id;
    private String userId;
    private String walletBalance;
    private String walletStatus;
    @OneToMany(mappedBy = "wallet", cascade = CascadeType.ALL)
    @JsonManagedReference
    private List<WalletTrxnHistory> walletTrxnHistory;


}
