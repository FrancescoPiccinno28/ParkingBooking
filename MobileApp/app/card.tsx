import { TransactionModal } from '@/components/transactionModal';
import { TransactionDTO } from '@/components/types';
import { ENV } from '@/config/env';
import AsyncStorage from '@react-native-async-storage/async-storage';
import React, { useEffect, useState } from 'react';
import {
  Alert,
  Button,
  Image,
  Modal,
  ScrollView,
  StyleSheet,
  Text,
  TextInput,
  TouchableOpacity,
  View,
} from 'react-native';

interface CardDTO {
  id: string;
  userId: string;
  maskedNumber: string;
  cardType: string;
  expiryDate: string;
  cvv: string | null;
  isPreferred?: boolean;
}

interface CardListPayload {
  cardList: CardDTO[];
}



export default function CardScreen() {
  const invokeUrl = ENV.invokeUrl;
  const [cards, setCards] = useState<CardDTO[]>([]);
  const [selectedId, setSelectedId] = useState<string | null>(null);
  const [isModalVisible, setIsModalVisible] = useState(false);

  const [transactions, setTransactions] = useState<TransactionDTO[]>([]);
  const [isTransactionModalVisible, setTransactionModalVisible] = useState(false);
  const [loadingTx, setLoadingTx] = useState(false);

  const [number, setNumber] = useState('');
  const [expirationDate, setExpirationDate] = useState('');
  const [cvc, setCvc] = useState('');
  const [cardType, setCardType] = useState('');

  useEffect(() => {
    (async () => {
      try {
        const stored = await AsyncStorage.getItem('cardsList');
        const jwt = await AsyncStorage.getItem('authToken');
        let list: CardDTO[] = [];

        if (stored) {
          list = JSON.parse(stored);
        } else {
          const response = await fetch(`${invokeUrl}/api/payment/card/getAll`, {
            method: 'GET',
            headers: { Authorization: `Bearer ${jwt}` },
          });
          if (!response.ok) {
            if (response.status === 404) {
              list = [];
            } else {
              throw new Error('Errore nel recupero delle carte');
            }
          } else {
            const payload: CardListPayload = await response.json();
            list = payload.cardList;
            await AsyncStorage.setItem('cardsList', JSON.stringify(list));
          }
        }

        setCards(list);
        const preferred = list.find(c => c.isPreferred);
        if (preferred) setSelectedId(preferred.id);
      } catch (e) {
        console.error('Failed to load or fetch cardsList', e);
      }
    })();
  }, []);

  const onSelect = (id: string) => setSelectedId(id);

  const onSave = async () => {
    console.log(selectedId);
    if (!selectedId) {
      Alert.alert('Errore', 'Seleziona prima una carta preferita');
      return;
    }
    try {
      const jwt = await AsyncStorage.getItem('authToken');
      const response = await fetch(
        `${invokeUrl}/api/payment/card/preferred/${selectedId}`,
        { method: 'PATCH', headers: { Authorization: `Bearer ${jwt}` } }
      );
      if (response.ok) {
        Alert.alert('Successo', 'Carta preferita impostata correttamente');
        const updated = cards.map(c => ({
          ...c,
          isPreferred: c.id === selectedId,
        }));
        setCards(updated);
        const prefCard = updated.find(c => c.isPreferred);
        await AsyncStorage.setItem('cardsList', JSON.stringify(updated));
        await AsyncStorage.setItem('preferredCard', JSON.stringify(prefCard));
      } else {
        Alert.alert('Errore', 'Impossibile impostare la carta preferita');
      }
    } catch {
      Alert.alert('Errore', 'Si è verificato un errore di rete');
    }
  };

  const onDelete = () => {
    if (!selectedId) {
      Alert.alert('Errore', 'Seleziona prima una carta da eliminare');
      return;
    }
    Alert.alert('Conferma eliminazione', 'Sicuro di voler eliminare questa carta?', [
      { text: 'Annulla', style: 'cancel' },
      {
        text: 'Elimina',
        style: 'destructive',
        onPress: async () => {
          try {
            const jwt = await AsyncStorage.getItem('authToken');
            const response = await fetch(
              `${invokeUrl}/api/payment/card/remove/${selectedId}`,
              { method: 'DELETE', headers: { Authorization: `Bearer ${jwt}` } }
            );
            if (response.ok) {
              const filtered = cards.filter(c => c.id !== selectedId);
              setCards(filtered);
              await AsyncStorage.setItem('cardsList', JSON.stringify(filtered));
              setSelectedId(null);
              Alert.alert('Successo', 'Carta eliminata correttamente');
            } else {
              Alert.alert('Errore', 'Impossibile eliminare la carta');
            }
          } catch {
            Alert.alert('Errore', 'Si è verificato un errore di rete');
          }
        },
      },
    ]);
  };

  const fetchTransactions = async () => {
    setLoadingTx(true);
    try {
      const jwt = await AsyncStorage.getItem('authToken');
      const res = await fetch(`${invokeUrl}/api/payment/transaction/get`, {
        headers: jwt ? { Authorization: `Bearer ${jwt}` } : {},
      });
      if (!res.ok) throw new Error(`Status ${res.status}`);
      const { transactionList } = (await res.json()) as { transactionList: TransactionDTO[] };

      const sorted: TransactionDTO[] = transactionList
        .sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime())
        .slice(0, 15)
        .map((tx): TransactionDTO => ({
          ...tx,
          net:
            tx.amount < 0
              ? 0
              : parseFloat((tx.amount * (1 - (globalThis as any).commissionRate)).toFixed(2)),
        }));

      setTransactions(sorted);
      await AsyncStorage.setItem('latestCardTransactions', JSON.stringify(sorted));
    } catch (e) {
      console.error('Errore recupero transazioni:', e);
      try {
        const stored = await AsyncStorage.getItem('latestCardTransactions');
        const localTx: TransactionDTO[] = stored ? JSON.parse(stored) : [];
        if (localTx.length === 0) {
          Alert.alert('Nessuna transazione', 'Non sono presenti transazioni salvate');
        }
        setTransactions(localTx);
      } catch (e2) {
        console.error('Errore lettura transazioni da AsyncStorage:', e2);
        Alert.alert('Errore', 'Impossibile caricare le transazioni');
      }
    } finally {
      setLoadingTx(false);
      setTransactionModalVisible(true);
    }
  };

  const openModal = () => setIsModalVisible(true);
  const closeModal = () => setIsModalVisible(false);
  const closeTransactionModal = () => setTransactionModalVisible(false);

  const formatCardNumber = (text: string) => {
    const digits = text.replace(/\D/g, '');
    const groups = digits.match(/.{1,4}/g);
    return groups ? groups.join(' ') : digits;
  };

  const validateInputs = (): boolean => {
    const onlyDigits = number.replace(/\s/g, '');
    if (onlyDigits.length !== 16) {
      Alert.alert('Errore', 'Il numero carta deve contenere 16 cifre');
      return false;
    }
    const expRegex = /^(0[1-9]|1[0-2])\/(\d{2})$/;
    const expMatch = expirationDate.match(expRegex);
    if (!expMatch) {
      Alert.alert('Errore', 'La data di scadenza deve essere nel formato MM/YY');
      return false;
    }
    const month = parseInt(expMatch[1], 10);
    const year = 2000 + parseInt(expMatch[2], 10);
    const expDate = new Date(year, month - 1, 1);
    const now = new Date();
    if (expDate <= new Date(now.getFullYear(), now.getMonth(), 1)) {
      Alert.alert('Errore', 'La data di scadenza deve essere futura');
      return false;
    }
    if (!/^\d{3}$/.test(cvc)) {
      Alert.alert('Errore', 'Il CVV deve essere di 3 cifre');
      return false;
    }
    return true;
  };

  const onAddCard = async () => {
    if (!validateInputs()) return;
    const jwt = await AsyncStorage.getItem('authToken');
    const masked = `**** ${number.replace(/\s/g, '').slice(-4)}`;
    const cardDto = { maskedNumber: masked, expiryDate: expirationDate, cvv: cvc, cardType };
    try {
      const response = await fetch(`${invokeUrl}/api/payment/card/add`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${jwt}` },
        body: JSON.stringify(cardDto),
      });
      if (response.ok) {
        const newCard: CardDTO = await response.json();
        const updated = [...cards, newCard];
        setCards(updated);
        await AsyncStorage.setItem('cardsList', JSON.stringify(updated));
      } else {
        Alert.alert('Errore', 'Impossibile aggiungere la carta');
      }
    } catch {
      Alert.alert('Errore', 'Si è verificato un errore di rete');
    }
    closeModal();
  };

  const logoForType = (type: string) => {
    if (!type) return null;
    switch (type.toLowerCase()) {
      case 'visa':
        return require('../assets/images/visa.jpg');
      case 'mastercard':
        return require('../assets/images/mastercard.png');
      default:
        return null;
    }
  };

  return (
    <View style={{ flex: 1 }}>
      <ScrollView contentContainerStyle={styles.container}>
        <TouchableOpacity style={styles.txButton} onPress={fetchTransactions}>
          <Text style={styles.subheader}>Transazioni recenti</Text>
        </TouchableOpacity>

        {cards.map(card => {
          const isSelected = card.id === selectedId;
          const logo = logoForType(card.cardType);
          return (
            <TouchableOpacity
              key={card.id}
              style={[styles.cardBlock, isSelected && styles.cardBlockSelected]}
              onPress={() => onSelect(card.id)}
            >
              <View>
                <Text style={styles.cardType}>{card.cardType}</Text>
                <Text style={styles.cardText}>{card.maskedNumber}</Text>
                <Text style={styles.cardText}>Exp: {card.expiryDate}</Text>
              </View>
              {logo && <Image source={logo} style={styles.logo} />}
            </TouchableOpacity>
          );
        })}

        <View style={styles.buttonContainer}>
          <TouchableOpacity style={styles.saveButton} onPress={onSave}>
            <Text style={styles.buttonText}>Salva preferenze</Text>
          </TouchableOpacity>

          <TouchableOpacity style={styles.addButton} onPress={openModal}>
            <Text style={[styles.buttonText, { color: '#5A7ABF' }]}>Aggiungi carta</Text>
          </TouchableOpacity>

          <TouchableOpacity style={styles.deleteButton} onPress={onDelete}>
            <Text style={styles.buttonText}>Rimuovi carta</Text>
          </TouchableOpacity>
        </View>
      </ScrollView>

      {/* Modale aggiunta carta */}
      <Modal visible={isModalVisible} transparent animationType="slide" onRequestClose={closeModal}>
        <View style={styles.modalOverlay}>
          <View style={styles.modalContent}>
            <TouchableOpacity style={styles.closeButton} onPress={closeModal}>
              <Text style={styles.closeButtonText}>X</Text>
            </TouchableOpacity>
            <Text style={styles.modalTitle}>Aggiungi nuova carta</Text>
            <TextInput
              style={styles.input}
              placeholder="Numero carta"
              keyboardType="numeric"
              value={number}
              onChangeText={t => setNumber(formatCardNumber(t))}
            />
            <TextInput
              style={styles.input}
              placeholder="Data di scadenza (MM/YY)"
              value={expirationDate}
              onChangeText={setExpirationDate}
            />
            <TextInput
              style={styles.input}
              placeholder="CVC"
              keyboardType="numeric"
              secureTextEntry
              value={cvc}
              onChangeText={setCvc}
            />
            <TextInput
              style={styles.input}
              placeholder="Tipo carta (es. VISA)"
              value={cardType}
              onChangeText={setCardType}
            />
            <Button title="Aggiungi" onPress={onAddCard} />
          </View>
        </View>
      </Modal>

      {/* Modale transazioni */}
      <TransactionModal
        visible={isTransactionModalVisible}
        transactions={transactions}
        loading={loadingTx}
        onClose={closeTransactionModal}
       
      />
    </View>
  );
}

const styles = StyleSheet.create({
  container: { padding: 20 },
  cardBlock: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    padding: 16,
    borderRadius: 12,
    backgroundColor: '#FFFFFF',
    marginBottom: 12,
    borderWidth: 2,
    borderColor: 'transparent',
  },
  cardBlockSelected: {
    backgroundColor: '#E6F0FA',
    borderColor: '#5A7ABF',
  },
  cardType: { fontSize: 14, fontWeight: 'bold', color: '#1E3A8A' },
  cardText: { fontSize: 16, color: '#1E3A8A', marginTop: 4 },
  logo: { width: 40, height: 24, resizeMode: 'contain' },
  buttonContainer: { marginTop: 24 },
  saveButton: {
    backgroundColor: '#5A7ABF',
    paddingVertical: 14,
    borderRadius: 8,
    alignItems: 'center',
    marginBottom: 12,
  },
  addButton: {
    backgroundColor: '#FFFFFF',
    paddingVertical: 14,
    borderRadius: 8,
    alignItems: 'center',
    borderWidth: 2,
    borderColor: '#5A7ABF',
  },
  deleteButton: {
    marginTop: 12,
    backgroundColor: '#FF4D4F',
    paddingVertical: 14,
    borderRadius: 8,
    alignItems: 'center',
  },
  buttonText: { fontSize: 16, fontWeight: 'bold', color: '#FFFFFF' },
  modalOverlay: {
    flex: 1,
    backgroundColor: 'rgba(0,0,0,0.5)',
    justifyContent: 'center',
    alignItems: 'center',
  },
  modalContent: { width: '80%', backgroundColor: '#FFF', borderRadius: 12, padding: 20 },
  closeButton: { position: 'absolute', top: 10, right: 10 },
  closeButtonText: { fontSize: 18, fontWeight: 'bold' },
  modalTitle: { fontSize: 18, fontWeight: 'bold', marginBottom: 12 },
  input: { borderWidth: 1, borderColor: '#CCC', borderRadius: 8, padding: 10, marginBottom: 12 },
  subheader: { fontSize: 18, fontWeight: 'bold', marginBottom: 10, color: '#1E3A8A' },
  txButton: {
    backgroundColor: '#4CAF50',
    paddingVertical: 14,
    borderRadius: 8,
    alignItems: 'center',
    marginBottom: 20,
  },
});