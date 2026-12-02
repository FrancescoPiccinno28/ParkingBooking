package it.unisalento.pas2425.walletservice.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Document("wallet")
public class Wallet {

    @Id
    private String idWallet;

    private String idUser;



    private double token;

    private Date updatedAt;

    private Date createdAt;

    private List<TokenBlock> blockedTokens;

    public List<TokenBlock> getBlockedTokens() {
        return blockedTokens;
    }

    public void setBlockedTokens(List<TokenBlock> blockedTokens) {
        this.blockedTokens = blockedTokens;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public String getIdWallet() {
        return idWallet;
    }

    public void setIdWallet(String idWallet) {
        this.idWallet = idWallet;
    }

    public String getIdUser() {
        return idUser;
    }

    public void setIdUser(String idUser) {
        this.idUser = idUser;
    }


    public double getToken() {
        return token;
    }

    public void setToken(double token) {
        this.token = token;
    }
}
