package it.unisalento.pas2425.walletservice.dto;

import it.unisalento.pas2425.walletservice.domain.TokenBlock;

import java.util.List;
import java.util.Map;

public class WalletDTO {

    private String idWallet;

    private String idUser;

    private double token;

    // si riferisce ai token non spendibili, in quanto parte di un processo saga in corso
    private List<TokenBlock> blockedTokens;

    public List<TokenBlock> getBlockedTokens() {
        return blockedTokens;
    }

    public void setBlockedTokens(List<TokenBlock> blockedTokens) {
        this.blockedTokens = blockedTokens;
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
