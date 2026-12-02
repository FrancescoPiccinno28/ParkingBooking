package it.unisalento.pas2425.walletservice.contracts.sagacontracts;


//ragionare se usare gli enum o le routingKey vere e proprie

public enum WalletCommandType {

    ALLOCATE_TOKEN("commands-wallet.allocateToken");


    private final String routingKeyPattern;

    WalletCommandType(String routingKeyPattern){
        this.routingKeyPattern = routingKeyPattern;
    }
}
