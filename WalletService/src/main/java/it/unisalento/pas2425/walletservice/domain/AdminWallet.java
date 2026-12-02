package it.unisalento.pas2425.walletservice.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "admin_wallet_collection")
public class  AdminWallet {

    @Id
    private String id = "singletonAdminWalletDocument"; // Un ID che è sempre lo stesso, per avere un oggetto singolo

    private String adminWalletId; //  (l'ID del wallet reale dell'admin)

    public AdminWallet() {}
    public AdminWallet(String adminWalletId) {
        this.adminWalletId = adminWalletId;

    }


    public String getAdminWalletId() { return adminWalletId; }
    public void setAdminWalletId(String adminWalletId) { this.adminWalletId = adminWalletId; }

    @Override
    public String toString() {
        return "AdminWallet{" +
                "id='" + id + '\'' +
                ", adminWalletId='" + adminWalletId + '\'' +
                '}';
    }
}