import { ENV } from '@/config/env';
import AsyncStorage from '@react-native-async-storage/async-storage';
import { useRouter } from 'expo-router';
import { RefreshCcw, Trash2 } from 'lucide-react-native';
import React, { useEffect, useState } from 'react';
import {
  Alert,
  FlatList,
  Modal,
  StyleSheet,
  Text,
  TouchableOpacity,
  View,
} from 'react-native';

type Props = {
  visible: boolean;
  vehicleTypes: string[];
  onClose: () => void;
};

export interface ReservationAttempt {
  sagaId: string;
  buyerId: string;
  createdAt: string; // ISO 8601
}

export interface ParkingDTO {
  id: string;
  indirizzo: string;
  providerUserId: string;
  latitude: number;
  longitude: number;
  startTime: string;
  vehicleType: string;
  tokenRequested: number;
  details: string;
  status: string;
  expirationTime: string;
  reservationAttemptList: ReservationAttempt[];
}

export interface ParkingListDTO {
  parkingsList: ParkingDTO[];
}

export default function OwnedParkingsModal({ visible, onClose, vehicleTypes = [] }: Props) {
  const [list, setList] = useState<ParkingDTO[]>([]);
  const router = useRouter();
  const invokeUrl = ENV.invokeUrl;

  useEffect(() => {
    if (!visible) return;
    (async () => {
      try {
        const jwt = await AsyncStorage.getItem('authToken');
        const resp = await fetch(`${invokeUrl}/api/parking/getOwnParkings`, {
          headers: { Authorization: `Bearer ${jwt}` },
        });
        if (resp.ok) {
          const data: ParkingListDTO = await resp.json();
          setList(data.parkingsList);
          await AsyncStorage.setItem('ownParkings', JSON.stringify(data.parkingsList));
        } else {
          throw new Error('Fetch failed');
        }
      } catch (error) {
        const stored = await AsyncStorage.getItem('ownParkings');
        if (stored) {
          setList(JSON.parse(stored));
        }
        Alert.alert('Dati non aggiornati');
      }
    })();
  }, [visible]);

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'AVAILABLE':
        return '#28a745';
      case 'OCCUPIED':
        return '#dc3545';
      case 'RESERVED':
        return '#ff9b47';
      case 'EXPIRED':
        return '#6c757d';
      default:
        return '#6c627d';
    }
  };

  const renderItem = (item: ParkingDTO) => {
    const now = new Date();
    const expirationDate = new Date(item.expirationTime);
    const effectiveStatus = expirationDate < now ? 'EXPIRED' : item.status;
    const color = getStatusColor(effectiveStatus);

    return (
      <View style={[styles.block, { borderColor: color }]}>
        <View style={styles.row}>
          <View style={[styles.dot, { backgroundColor: color }]} />
          <Text style={styles.text}>{item.indirizzo}</Text>
        </View>

        <View style={{ flexDirection: 'row', alignItems: 'center' }}>
          <TouchableOpacity
            style={[styles.button, styles.infoButton]}
            onPress={() => {
              onClose();
              router.push({
                pathname: '/poi-details',
                params: { parking: JSON.stringify(item) },
              });
            }}
          >
            <Text style={styles.buttonText}>Info</Text>
          </TouchableOpacity>

          <TouchableOpacity
            onPress={() => {
              Alert.alert(
                'Conferma eliminazione',
                'Sei sicuro di voler eliminare questo parcheggio?',
                [
                  { text: 'Annulla', style: 'cancel' },
                  {
                    text: 'Elimina',
                    style: 'destructive',
                    onPress: async () => {
                      try {
                        const jwt = await AsyncStorage.getItem('authToken');
                        const resp = await fetch(`${invokeUrl}/api/parking/delete/${item.id}`, {
                          method: 'DELETE',
                          headers: {
                            Authorization: `Bearer ${jwt}`,
                          },
                        });
                        if (resp.ok) {
                          setList((prev) => prev.filter((p) => p.id !== item.id));
                        } else {
                          Alert.alert('Errore', 'Impossibile eliminare il parcheggio.');
                        }
                      } catch (err) {
                        console.error(err);
                        Alert.alert('Errore di rete', 'Controlla la connessione.');
                      }
                    },
                  },
                ],
                { cancelable: true }
              );
            }}
            style={{ marginLeft: 12 }}
          >
            <Trash2 color="red" size={25} />
          </TouchableOpacity>

          {effectiveStatus === 'OCCUPIED' && (
            <TouchableOpacity
              onPress={() => {
                onClose();
                router.push({
                  pathname: '/refreshParking',
                  params: {
                    parking: JSON.stringify(item),
                    vehicleTypes: JSON.stringify(vehicleTypes),
                  },
                });
              }}
              style={{ marginLeft: 12 }}
            >
              <RefreshCcw color="green" size={22} />
            </TouchableOpacity>
          )}
        </View>

        {effectiveStatus === 'RESERVED' && (
          <TouchableOpacity
            style={styles.button}
            onPress={() => {
              onClose();
              router.push({
                pathname: '/reservation-info',
                params: { param: JSON.stringify(item) },
              });
            }}
          >
            <Text style={styles.buttonText}>Prenotazioni</Text>
          </TouchableOpacity>
        )}
      </View>
    );
  };

  return (
    <Modal visible={visible} animationType="slide" transparent onRequestClose={onClose}>
      <View style={styles.overlay}>
        <View style={styles.modal}>
          <Text style={styles.title}>I miei parcheggi</Text>
          <FlatList
            data={list}
            renderItem={({ item }) => renderItem(item)}
            keyExtractor={(item) => item.id}
          />
          <TouchableOpacity style={styles.closeButton} onPress={onClose}>
            <Text style={styles.closeButtonText}>Chiudi</Text>
          </TouchableOpacity>
        </View>
      </View>
    </Modal>
  );
}

const styles = StyleSheet.create({
  overlay: {
    flex: 1,
    backgroundColor: 'rgba(0,0,0,0.4)',
    justifyContent: 'center',
    alignItems: 'center',
    padding: 16,
  },
  modal: {
    backgroundColor: '#fff',
    borderRadius: 16,
    padding: 24,
    width: '100%',
    maxHeight: '85%',
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 6 },
    shadowOpacity: 0.15,
    shadowRadius: 10,
    elevation: 10,
  },
  title: {
    fontSize: 22,
    fontWeight: '700',
    color: '#007AFF',
    marginBottom: 20,
    textAlign: 'center',
  },
  block: {
    borderWidth: 2,
    borderRadius: 16,
    padding: 16,
    marginBottom: 16,
    backgroundColor: '#F9FBFF',
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.05,
    shadowRadius: 4,
    elevation: 2,
  },
  row: {
    flexDirection: 'row',
    alignItems: 'center',
    marginBottom: 8,
  },
  dot: {
    width: 14,
    height: 14,
    borderRadius: 7,
    marginRight: 10,
    borderWidth: 2,
    borderColor: '#fff',
  },
  text: {
    fontSize: 17,
    color: '#333',
    fontWeight: '600',
    flexShrink: 1,
  },
  button: {
    backgroundColor: '#007AFF',
    paddingVertical: 6,
    paddingHorizontal: 12,
    borderRadius: 8,
    alignItems: 'center',
    alignSelf: 'flex-start',
    marginTop: 8,
  },
  infoButton: {
    marginLeft: 8,
  },
  buttonText: {
    color: '#fff',
    fontWeight: '600',
    fontSize: 13,
  },
  closeButton: {
    backgroundColor: '#007AFF',
    paddingVertical: 12,
    borderRadius: 8,
    alignItems: 'center',
    marginTop: 16,
  },
  closeButtonText: {
    color: '#fff',
    fontWeight: '600',
    fontSize: 16,
  },
});