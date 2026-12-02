import { ENV } from '@/config/env';
import Ionicons from '@expo/vector-icons/Ionicons';
import AsyncStorage from '@react-native-async-storage/async-storage';
import { useFocusEffect, useRouter } from 'expo-router';

import React, { useCallback, useState } from 'react';


import {
  Alert,
  Button,
  Modal,
  SafeAreaView,
  ScrollView,
  StyleSheet,
  Text,
  TextInput,
  TouchableOpacity,
  View,
} from 'react-native';

// Blocked token structure
interface TokenBlock {
  sagaId: string;
  amount: number;
  createdAt: string;
}

interface WalletDTO {
  idWallet: string;
  idUser: string;
  token: number;
  blockedTokens: TokenBlock[];
}

interface CardDTO {
  id: string;
  maskedNumber: string;
  expiryDate: string;
  cardType: string;
  isPreferred?: boolean;
}

// Transaction record from backend
interface TransactionDTO {
  id: string;
  cardId: string;
  cardNumber: string;
  amount: number;
  createdAt: string;
  net: number;
  type: 'PAYMENT' | 'WITHDRAW';
}

interface TransactionModalProps {
  visible: boolean;
  type: 'PAYMENT' | 'WITHDRAW';
  onClose: () => void;
  amount: string;
  setAmount: (v: string) => void;
  preferredCard: CardDTO | null;
  invokeUrl: string;
  wallet: WalletDTO | null;
  setWallet: (w: WalletDTO) => void;
}

function TransactionModal({
  visible,
  type,
  onClose,
  amount,
  setAmount,
  preferredCard,
  invokeUrl,
  wallet,
  setWallet,
}: TransactionModalProps) {
  const router = useRouter();
  const isPayment = type === 'PAYMENT';
  const title = isPayment ? 'Accredita fondi' : 'Preleva fondi';
  const endpoint = isPayment
    ? '/api/payment/transaction/addFunds'
    : '/api/payment/transaction/withdraw';

  const commissionRate = (globalThis as any).commissionRate ?? 0.2;  
  const gross = parseFloat(amount) || 0;
  const net = (gross * (1 - commissionRate)).toFixed(2);

  const handleModalConfirm = async () => {
    Alert.alert('Operazione', 'Operazione gestita dal tuo gestore bancario');
    try {
      const payload: Omit<TransactionDTO,'id' | 'createdAt' | 'cardNumber' | 'net' | 'type'> = {
        cardId: preferredCard!.id,
        amount: gross,
      };
      const jwt = await AsyncStorage.getItem('authToken');
      console.log(preferredCard!.id);
      const response = await fetch(
        `${invokeUrl}${endpoint}`,
        {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            ...(jwt ? { Authorization: `Bearer ${jwt}` } : {}),
          },
          body: JSON.stringify(payload),
        }
      );
      if (response.ok) {
        Alert.alert(
          'Successo',
          isPayment
            ? "L’accreditamento è andato a buon fine"
            : "Il prelievo è andato a buon fine"
        );
        const stored = await AsyncStorage.getItem('wallet');
        if (stored && wallet) {
          const w: WalletDTO = JSON.parse(stored);
          const delta = isPayment ? parseFloat(net) : -gross;
          const updated: WalletDTO = { ...w, token: w.token + delta };
          await AsyncStorage.setItem('wallet', JSON.stringify(updated));
          setWallet(updated);
        }
        const newTx: TransactionDTO = await response.json();
        try {
          const storedTxs = await AsyncStorage.getItem('latestCardTransactions');
          const txList: TransactionDTO[] = storedTxs ? JSON.parse(storedTxs) : [];
          const updatedTxList = [newTx, ...txList];
          await AsyncStorage.setItem(
            'latestCardTransactions',
            JSON.stringify(updatedTxList)
          );
        } catch (e) {
          console.error('Errore aggiornamento transazioni locali:', e);
        }
      } else {
        Alert.alert('Operazione fallita');
        console.warn('Operazione non riuscita:', response.status);
      }
    } catch (e) {
      console.error('Errore operazione:', e);
      Alert.alert('Errore', 'Si è verificato un problema durante l’operazione');
    }
    onClose();
  };

  return (
    <Modal
      visible={visible}
      transparent
      animationType="slide"
      onRequestClose={onClose}
    >
      <View style={styles.modalOverlay}>
        <View style={styles.modalContent}>
          <Text style={styles.modalHeader}>{title}</Text>
          <TextInput
            style={styles.input}
            placeholder="Importo"
            keyboardType="numeric"
            value={amount}
            onChangeText={setAmount}
          />
          <Text style={styles.modalSubheader}>Carta preferita</Text>
          {preferredCard ? (
            <TouchableOpacity
              style={styles.cardBox}
              onPress={() => router.push('/card')}
            >
              <Text style={styles.cardText}>{preferredCard.maskedNumber}</Text>
              <Text style={styles.cardText}>Exp: {preferredCard.expiryDate}</Text>
            </TouchableOpacity>
          ) : (
            <Text style={styles.noCard}>Nessuna carta preferita</Text>
          )}
          <View style={styles.modalButtons}>
            <Button title="Annulla" onPress={onClose} />
            <Button
              title={isPayment ? 'Aggiungi' : 'Preleva'}
              onPress={() => {
                if (isPayment) {
                  Alert.alert(
                    'Commissione',
                    `All’importo verrà applicata una commissione del ${commissionRate * 100}%, verranno dunque accreditati: ${net} €\n\nVuoi continuare?`,
                    [
                      { text: 'No', style: 'cancel' },
                      { text: 'Si', onPress: handleModalConfirm },
                    ]
                  );
                } else {
                  const amountNum = parseFloat(amount);
                  const walletCents = wallet
                    ? Math.round(wallet.token * 100)
                    : 0;
                  const amountCents = Math.round(amountNum * 100);

                  if (amountCents > walletCents) {
                    Alert.alert('Errore', 'Saldo insufficiente');
                    return;
                  } else {
                    Alert.alert(
                      'Prelievo',
                      `Verranno prelevati ${gross} €, sicuro di continuare?`,
                      [
                        { text: 'No', style: 'cancel' },
                        { text: 'Si', onPress: handleModalConfirm },
                      ]
                    );
                  }
                }
              }}
            />
          </View>
        </View>
      </View>
    </Modal>
  );
}

export default function WalletManager() {
  const [wallet, setWallet] = useState<WalletDTO | null>(null);
  const [transactions, setTransactions] = useState<TransactionDTO[]>([]);
  const [modalVisible, setModalVisible] = useState(false);
  const [modalType, setModalType] = useState<'PAYMENT' | 'WITHDRAW'>('PAYMENT');
  const [amount, setAmount] = useState('');
  const [preferredCard, setPreferredCard] = useState<CardDTO | null>(null);

  const invokeUrl = ENV.invokeUrl;
  const router = useRouter();

useFocusEffect(
  useCallback(() => {
    let isActive = true;

    const loadWalletAndConfig = async () => {
      // recupera il JWT
      const token = await AsyncStorage.getItem('authToken');
      const authHeader = token ? { Authorization: `Bearer ${token}` } : {};

      // 1) Provo a prendere il wallet dal backend
      try {
        const walletRes = await fetch(
          `${invokeUrl}/api/wallet/get`,
           {
            method: 'GET',
            headers: {
              Authorization: `Bearer ${token}`,
             
            },
          }
        );

        if (walletRes.ok) {
          //const walletJson = await walletRes.json();
          const walletDTO : WalletDTO = await walletRes.json();
          if (isActive) {setWallet(walletDTO)}

          await AsyncStorage.setItem('wallet',JSON.stringify(walletDTO));
        } else {
          throw new Error(`HTTP ${walletRes.status}`);
        }
      } catch {
        // fallback su AsyncStorage
        try {
          const stored = await AsyncStorage.getItem('wallet');
          if (isActive) setWallet(stored ? JSON.parse(stored) : null);
        } catch {
          if (isActive) setWallet(null);
        }
      }

      // 2) Fetch commissionRate
      try {
        const rateRes = await fetch(
          `${invokeUrl}/api/payment/configuration/getPercentage`,
          {
            method: 'GET',
            headers: {
              Authorization: `Bearer ${token}`,
              'Content-Type': 'application/json',
            },
          }
        );
        
        if (rateRes.ok) {
          const text = await rateRes.text(); // esempio: "50.0%"
          const numericString = text.replace('%', '').trim(); // "50.0"
          const percentage = parseFloat(numericString);
          (globalThis as any).commissionRate =
            typeof percentage === 'number' && !isNaN(percentage)
              ? percentage / 100 
              : 0.2;

          console.log("percentage commission:",percentage);
        } else {
    throw new Error(`HTTP ${rateRes.status}`);
  }
      } catch {
        (globalThis as any).commissionRate = 0.2;
      }
    };

    loadWalletAndConfig();

    return () => {
      isActive = false;
    };
  }, [])
);

  useFocusEffect(
    useCallback(() => {
      (async () => {
        const storedCard = await AsyncStorage.getItem('preferredCard');
        setPreferredCard(storedCard ? JSON.parse(storedCard) : null);
      })();
    }, [modalVisible])
  );

  if (wallet === null) {
    return (
      <SafeAreaView style={styles.center}>
        <Text style={styles.loadingText}>Caricamento wallet...</Text>
      </SafeAreaView>
    );
  }

  if (!wallet) {
    return (
      <SafeAreaView style={styles.center}>
        <Text style={styles.errorText}>
          Errore di servizio, visualizzazione wallet momentaneamente in sospeso
        </Text>
      </SafeAreaView>
    );
  }

  return (
    <SafeAreaView style={styles.safeArea}>
      <ScrollView
        contentContainerStyle={styles.container}
        showsVerticalScrollIndicator={false}
      >
        <View>
          <Text style={styles.header}>Token disponibili</Text>
          <Text style={styles.tokenValue}>{wallet.token.toFixed(2)}</Text>

          <Text style={styles.subheader}>Token bloccati</Text>
          {wallet.blockedTokens.map((block, index) => (
            <View key={block.sagaId} style={styles.blockBox}>
              <View style={styles.blockHeader}>
                <Ionicons name="lock-closed" size={20} style={styles.blockIcon} />
                <Text style={styles.blockSaga}>
                  Prenotazione #{index + 1}
                </Text>
              </View>
              <Text style={styles.blockText}>Amount: {block.amount}</Text>
              <Text style={styles.blockText}>
                Created: {new Date(block.createdAt).toLocaleString()}
              </Text>
            </View>
          ))}
        </View>
        <View style={styles.footer}>
          <TouchableOpacity
            style={styles.buttonPrimary}
            onPress={() => { setModalType('PAYMENT'); setModalVisible(true); }}
          >
            <Text style={styles.buttonText}>Aggiungi fondi</Text>
          </TouchableOpacity>
          <TouchableOpacity
            style={styles.buttonSecondary}
            onPress={() => { setModalType('WITHDRAW'); setModalVisible(true); }}
          >
            <Text style={styles.buttonText}>Preleva fondi</Text>
          </TouchableOpacity>
        </View>
        <TransactionModal
          visible={modalVisible}
          type={modalType}
          onClose={() => setModalVisible(false)}
          amount={amount}
          setAmount={setAmount}
          preferredCard={preferredCard}
          invokeUrl={invokeUrl}
          wallet={wallet}
          setWallet={setWallet}
        />
      </ScrollView>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  safeArea: { flex: 1, backgroundColor: '#E6F0FA' },
  container: {
    flexGrow: 1,
    padding: 20,
    justifyContent: 'space-between',
  },
  header: { fontSize: 24, fontWeight: 'bold', color: '#1F3C88', marginBottom: 10 },
  tokenValue: { fontSize: 32, fontWeight: '600', color: '#18327C', marginBottom: 20 },
  subheader: { fontSize: 18, fontWeight: '600', color: '#1F3C88', marginBottom: 10 },
  blockBox: {
    backgroundColor: '#FFFFFF',
    borderRadius: 10,
    padding: 15,
    marginBottom: 12,
    shadowColor: '#000',
    shadowOpacity: 0.05,
    shadowRadius: 4,
    elevation: 2,
  },
  blockHeader: { flexDirection: 'row', alignItems: 'center', marginBottom: 6 },
  blockIcon: { marginRight: 8, color: '#1F3C88' },
  blockSaga: { fontSize: 16, fontWeight: '600', color: '#1F3C88' },
  blockText: { fontSize: 14, color: '#4A4A4A', marginBottom: 4 },
  footer: { marginTop: 20 },
  buttonPrimary: {
    backgroundColor: '#89BFF8',
    paddingVertical: 14,
    borderRadius: 8,
    alignItems: 'center',
    marginBottom: 12,
  },
  buttonSecondary: {
    backgroundColor: '#2ee6a2',
    paddingVertical: 14,
    borderRadius: 8,
    alignItems: 'center',
  },
  buttonText: { color: '#FFFFFF', fontSize: 16, fontWeight: '600' },
  center: { flex: 1, justifyContent: 'center', alignItems: 'center', backgroundColor: '#E6F0FA' },
  loadingText: { fontSize: 18, color: '#555' },
  errorText: { fontSize: 16, color: 'red', textAlign: 'center', margin: 20 },
  modalOverlay: { flex: 1, backgroundColor: 'rgba(0,0,0,0.6)', justifyContent: 'center', alignItems: 'center' },
  modalContent: { width: '85%', backgroundColor: '#FFFFFF', borderRadius: 12, padding: 25 },
  modalHeader: { fontSize: 22, fontWeight: '700', color: '#1F3C88', marginBottom: 15 },
  input: { borderWidth: 1, borderColor: '#BBB', borderRadius: 8, padding: 12, marginBottom: 20, backgroundColor: '#F7F9FC' },
  modalSubheader: { fontSize: 18, fontWeight: '600', color: '#1F3C88', marginBottom: 10 },
  cardBox: { backgroundColor: '#E6F0FA', padding: 14, borderRadius: 8, marginBottom: 20 },
  cardText: { fontSize: 14, color: '#18327C' },
  noCard: { fontStyle: 'italic', color: '#555', marginBottom: 20 },
  modalButtons: { flexDirection: 'row', justifyContent: 'space-between' },
});
