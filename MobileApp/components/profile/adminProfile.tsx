// AdminProfileContent.tsx
import { CardDTO, UserProfile, WalletDTO } from '@/components/types';
import { ENV } from '@/config/env';
import AsyncStorage from '@react-native-async-storage/async-storage';
import { useRouter } from 'expo-router';
import React, { useState } from 'react';
import {
  Alert,
  Keyboard,
  Modal,
  StyleSheet,
  Text,
  TextInput,
  TouchableOpacity,
  TouchableWithoutFeedback,
  View
} from 'react-native';
import { ProfileContent } from './profileContent';

type Props = {
  user: UserProfile;
  wallet: WalletDTO | null;
  preferredCard: CardDTO | null;
  onLogout: () => void;
  onSaveVehicle: (newVehicle: string) => Promise<void>;
};

export default function AdminProfileContent({
  user,
  wallet,
  preferredCard,
  onLogout,
  onSaveVehicle,
}: Props) {
  const [showModal, setShowModal] = useState(false);
  const [commission, setCommission] = useState<string | null>(null);
  const [newCommission, setNewCommission] = useState('');

  const router = useRouter();

  const handleCommissionFetch = async () => {
    try {
      const jwt = await AsyncStorage.getItem('authToken');
      if (!jwt) throw new Error('Token mancante');

      const res = await fetch(
        `${ENV.invokeUrl}/api/payment/configuration/getPercentage`,
        { headers: { Authorization: `Bearer ${jwt}` } }
      );

      const text = await res.text();
      setCommission(text);
      setShowModal(true);
    } catch (e) {
      Alert.alert('Errore', 'Non è stato possibile ottenere la commissione');
    }
  };

  const handleCommissionUpdate = async () => {
    try {
      const jwt = await AsyncStorage.getItem('authToken');
      if (!jwt) throw new Error('Token mancante');

      const percentageRaw = parseFloat(newCommission);
      if (isNaN(percentageRaw) || percentageRaw <= 0 || percentageRaw >= 100) {
        return Alert.alert('Errore', 'Inserisci un valore tra 0 e 100');
      }

      const percentage = percentageRaw / 100;
      const resp = await fetch(
        `${ENV.invokeUrl}/api/payment/configuration/setPercentage?percentage=${percentage}`,
        { method: 'PATCH', headers: { Authorization: `Bearer ${jwt}` } }
      );

      await resp.text();
      Alert.alert('Successo', `Commissione aggiornata a ${percentageRaw}%`);
      setShowModal(false);
      setNewCommission('');
    } catch (e) {
      Alert.alert('Errore', 'Impossibile aggiornare la commissione');
    }
  };

  const extraSections = (
    <View style={{ marginTop: 20 }}>
      <TouchableOpacity onPress={handleCommissionFetch} style={styles.buttonYellow}>
        <Text style={styles.buttonText}>Gestione commissione</Text>
      </TouchableOpacity>

      <TouchableOpacity onPress={() => router.push('../report')} style={styles.buttonBlue}>
        <Text style={styles.buttonText}>Reportistica</Text>
      </TouchableOpacity>

      <TouchableOpacity onPress={() => router.push('../profitAdmin')} style={styles.buttonGreen}>
        <Text style={styles.buttonText}>Guadagni</Text>
      </TouchableOpacity>

      {/* Commission Modal */}
      <Modal visible={showModal} animationType="slide" transparent>
        <TouchableWithoutFeedback onPress={Keyboard.dismiss}>
          <View style={styles.modalOverlay}>
            <View style={styles.modalContent}>
              <Text style={styles.modalTitle}>Commissione attuale</Text>
              <Text style={styles.modalValue}>{commission}</Text>

              <Text style={styles.inputLabel}>Nuova commissione (%)</Text>
              <TextInput
                placeholder="es. 3.5"
                value={newCommission}
                onChangeText={setNewCommission}
                keyboardType="decimal-pad"
                style={styles.input}
              />

              <View style={styles.modalButtons}>
                <TouchableOpacity onPress={() => setShowModal(false)} style={styles.cancelButton}>
                  <Text style={styles.cancelText}>Annulla</Text>
                </TouchableOpacity>

                <TouchableOpacity onPress={handleCommissionUpdate} style={styles.confirmButton}>
                  <Text style={styles.confirmText}>Aggiorna</Text>
                </TouchableOpacity>
              </View>
            </View>
          </View>
        </TouchableWithoutFeedback>
      </Modal>
    </View>
  );

  return (
    <ProfileContent
      user={user}
      wallet={wallet}
      preferredCard={preferredCard}
      onLogout={onLogout}
      onSaveVehicle={onSaveVehicle}
      extraSections={extraSections}
    />
  );
}

const styles = StyleSheet.create({
  buttonYellow: {
    backgroundColor: '#FFEAA7',
    padding: 16,
    borderRadius: 12,
    marginBottom: 12,
    alignItems: 'center',
  },
  buttonBlue: {
    backgroundColor: '#AEDFF7',
    padding: 16,
    borderRadius: 12,
    marginBottom: 12,
    alignItems: 'center',
  },
  buttonGreen: {
    backgroundColor: '#A2E8A2',
    padding: 16,
    borderRadius: 12,
    marginBottom: 12,
    alignItems: 'center',
  },
  buttonText: {
    color: '#1E3A8A',
    fontWeight: '600',
    fontSize: 16,
  },
  modalOverlay: {
    flex: 1,
    backgroundColor: '#00000088',
    justifyContent: 'center',
    padding: 24,
  },
  modalContent: {
    backgroundColor: 'white',
    borderRadius: 12,
    padding: 20,
  },
  modalTitle: {
    fontSize: 18,
    fontWeight: 'bold',
    marginBottom: 10,
    color: '#1E3A8A',
    textAlign: 'center',
  },
  modalValue: {
    fontSize: 22,
    textAlign: 'center',
    color: '#333',
    marginBottom: 20,
  },
  inputLabel: {
    fontSize: 14,
    marginBottom: 6,
    color: '#1E3A8A',
  },
  input: {
    borderWidth: 1,
    borderColor: '#ccc',
    borderRadius: 8,
    paddingHorizontal: 12,
    paddingVertical: 8,
    marginBottom: 20,
    fontSize: 16,
  },
  modalButtons: {
    flexDirection: 'row',
    justifyContent: 'space-between',
  },
  cancelButton: {
    backgroundColor: '#ccc',
    borderRadius: 8,
    paddingVertical: 10,
    paddingHorizontal: 20,
  },
  cancelText: {
    fontWeight: 'bold',
    color: '#333',
  },
  confirmButton: {
    backgroundColor: '#1E90FF',
    borderRadius: 8,
    paddingVertical: 10,
    paddingHorizontal: 20,
  },
  confirmText: {
    fontWeight: 'bold',
    color: 'white',
  },
});