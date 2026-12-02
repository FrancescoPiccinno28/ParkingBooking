import { TransactionDTO } from '@/components/types';
import React from 'react';
import {
  ActivityIndicator,
  Dimensions,
  Modal,
  ScrollView,
  StyleSheet,
  Text,
  TouchableOpacity,
  View,
} from 'react-native';



interface Props {
  visible: boolean;
  transactions: TransactionDTO[];
  loading: boolean;
  onClose: () => void;
}

export const TransactionModal: React.FC<Props> = ({
  visible,
  transactions,
  loading,
  onClose,
}) => {
  const screenHeight = Dimensions.get('window').height;

  return (
    <Modal visible={visible} animationType="slide" transparent>
      <View style={styles.overlay}>
        <View style={[styles.modalContainer, { maxHeight: screenHeight * 0.85 }]}>
          <Text style={styles.modalTitle}>Transazioni Recenti</Text>

          {loading ? (
            <ActivityIndicator size="large" color="#28a745" />
          ) : (
            <ScrollView contentContainerStyle={styles.txList}>
              {transactions.length === 0 ? (
                <Text style={styles.noTx}>Nessuna transazione disponibile</Text>
              ) : (
                transactions.map(tx => (
                  <View key={tx.id} style={styles.txItem}>
                    <Text style={styles.label}>ID</Text>
                    <Text style={styles.value}>{tx.id}</Text>

                    <Text style={styles.label}>Carta</Text>
                    <Text style={styles.value}>{tx.cardNumber}</Text>

                    {tx.purpose === 'PAYMENT' ? (
                      <>
                        <Text style={styles.label}>Importo pagato</Text>
                        <Text style={styles.value}>{tx.amount.toFixed(2)} €</Text>

                        <Text style={styles.label}>Importo versato</Text>
                        <Text style={styles.value}>{tx.net.toFixed(2)} €</Text>
                      </>
                    ) : (
                      <>
                        <Text style={styles.label}>Importo prelevato</Text>
                        <Text style={styles.value}>{tx.amount.toFixed(2)} €</Text>
                      </>
                    )}

                    <Text style={styles.label}>Tipo</Text>
                    <Text style={styles.value}>
                      {tx.purpose === 'PAYMENT' ? 'Versamento' : 'Prelievo'}
                    </Text>

                    <Text style={styles.label}>Data</Text>
                    <Text style={styles.value}>
                      {new Date(tx.createdAt).toLocaleString()}
                    </Text>
                  </View>
                ))
              )}
            </ScrollView>
          )}

          <TouchableOpacity onPress={onClose} style={styles.closeButton}>
            <Text style={styles.closeText}>Chiudi</Text>
          </TouchableOpacity>
        </View>
      </View>
    </Modal>
  );
};

const styles = StyleSheet.create({
  overlay: {
    flex: 1,
    backgroundColor: '#00000088',
    justifyContent: 'center',
    alignItems: 'center',
    padding: 16,
  },
  modalContainer: {
    backgroundColor: '#fff',
    borderRadius: 16,
    width: '100%',
    padding: 20,
    elevation: 5,
  },
  modalTitle: {
    fontSize: 20,
    fontWeight: 'bold',
    color: '#1E3A8A',
    marginBottom: 16,
    textAlign: 'center',
  },
  noTx: {
    textAlign: 'center',
    color: '#888',
    marginTop: 20,
    fontSize: 16,
  },
  txList: {
    paddingBottom: 10,
  },
  txItem: {
    backgroundColor: '#F2F6FF',
    borderRadius: 12,
    padding: 16,
    marginBottom: 12,
    elevation: 2,
    shadowColor: '#000',
    shadowOpacity: 0.1,
    shadowRadius: 4,
    shadowOffset: { width: 0, height: 2 },
  },
  label: {
    fontWeight: 'bold',
    color: '#1E3A8A',
    marginTop: 4,
  },
  value: {
    color: '#333',
    marginBottom: 6,
  },
  closeButton: {
    backgroundColor: '#1E3A8A',
    borderRadius: 8,
    paddingVertical: 12,
    alignItems: 'center',
    marginTop: 10,
  },
  closeText: {
    color: '#fff',
    fontWeight: '600',
    fontSize: 16,
  },
});