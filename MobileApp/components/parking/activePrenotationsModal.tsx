import { ParkingDTO } from '@/components/types';
import { ENV } from '@/config/env';
import AsyncStorage from '@react-native-async-storage/async-storage';
import { useRouter } from 'expo-router';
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

export interface SagaStateDTO {
  id: string | null;
  buyerId: string | null;
  sellerId: string | null;
  parkingId: string;
  status: string;
  updatedAt: string;
  message: string | null;
}

export interface SagaListDTO {
  sagaStateList: SagaStateDTO[];
}

interface Props {
  visible: boolean;
  onClose: () => void;
  jwt: string | null;
}
interface ParkingQueryDTO {
  requestedParkingsIds: string[];
}

export default function ActivePrenotationsModal({ visible, onClose }: Props) {
  const [list, setList] = useState<SagaStateDTO[]>([]);
  const [prenotationsParking, setPrenotationsParking] = useState<ParkingDTO[]>([]);
  const router = useRouter();
  const invokeUrl = ENV.invokeUrl;

  useEffect(() => {
    if (!visible) return;
    (async () => {
      try {
        const jwt = await AsyncStorage.getItem('authToken');

        // 1️⃣ Fetch prenotazioni attive
        const resp = await fetch(
          `${invokeUrl}/api/booking/getActiveReservations`,
          { headers: { Authorization: `Bearer ${jwt}` } }
        );
        if (!resp.ok) throw new Error('Fetch prenotazioni fallito');
        const { sagaStateList } = (await resp.json()) as SagaListDTO;

        //filtro solo quelli ancora attivi
        const filteredSagaList = sagaStateList.filter(
        s => s.status !== 'FAILED' && s.status !== 'COMPLETED'  
        );
    
        setList(filteredSagaList);
        await AsyncStorage.setItem('activeReservations', JSON.stringify(filteredSagaList));

        // Estraggo tutti i parkingId
        const parkingIds = sagaStateList.map(s => s.parkingId);
        const parkingQuery: ParkingQueryDTO = { requestedParkingsIds: parkingIds };

        // 2️⃣ Fetch batch parcheggi
        const batchResp = await fetch(
          `${invokeUrl}/api/parking/batch`,
          {
            method: 'POST',
            headers: {
              Authorization: `Bearer ${jwt}`,
              'Content-Type': 'application/json',
            },
            body: JSON.stringify(parkingQuery),
          }
        );
        if (!batchResp.ok) throw new Error('Fetch batch parcheggi fallito');

        //  l'API restituisce { parkingsList: ParkingDTO[] }
        const json = (await batchResp.json()) as { parkingsList: ParkingDTO[] };
        const parkingArray = json.parkingsList;

        

        setPrenotationsParking(parkingArray);
        await AsyncStorage.setItem('prenotationsParking', JSON.stringify(parkingArray));
      } catch (error) {
        // fallback a dati cached
        const storedList = await AsyncStorage.getItem('activeReservations');
        if (storedList) setList(JSON.parse(storedList));
        const storedParking = await AsyncStorage.getItem('prenotationsParking');
        if (storedParking) setPrenotationsParking(JSON.parse(storedParking));
        Alert.alert('Dati non aggiornati');
      }
    })();
  }, [visible]);

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'PENDING':
        return '#ffc107';
      case 'CONFIRMED':
        return '#28a745';
      case 'CANCELLED':
        return '#6c757d';
      default:
        return '#007AFF';
    }
  };

  const renderItem = (item: SagaStateDTO) => {
    const color = getStatusColor(item.status);
    const parkingObj = prenotationsParking.find(p => p.id === item.parkingId);

    return (
        <View
          style={[styles.block, { borderColor: color }]}
          key={item.id ?? item.parkingId}
        >
          <View style={styles.row}>
            <View style={[styles.dot, { backgroundColor: color }]} />
            <Text style={styles.text}>
              {parkingObj ? parkingObj.indirizzo : "Indirizzo non definito"}
            </Text>
          </View>
          <Text style={styles.subText}>Status: {item.status}</Text>
          <Text style={styles.subText}>
            Ultimo aggiornamento: {new Date(item.updatedAt).toLocaleString()}
          </Text>
          {item.message ? (
            <Text style={styles.subText}>Msg: {item.message}</Text>
          ) : null}

          {parkingObj && (
            <>
              <TouchableOpacity
                style={styles.detailButton}
                onPress={() => {
                  onClose();
                  router.push({
                    pathname: '/poi-details',
                    params: { parking: JSON.stringify(parkingObj) },
                  });
                }}
              >
                <Text style={styles.detailButtonText}>Dettagli Parcheggio</Text>
              </TouchableOpacity>

              <TouchableOpacity
                style={[styles.detailButton, { backgroundColor: '#34A853', marginTop: 8 }]}
                onPress={() => {
                  onClose();
                  router.push({
                    pathname: '/reservation-info',
                    params: { param: JSON.stringify(parkingObj) },
                  });
                }}
              >
                <Text style={styles.detailButtonText}>Dettagli/Finalizzazione Prenotazione</Text>
              </TouchableOpacity>
            </>
          )}
  </View>
);
  };

  return (
    <Modal
      visible={visible}
      animationType="slide"
      transparent
      onRequestClose={onClose}
    >
      <View style={styles.overlay}>
        <View style={styles.modal}>
          <Text style={styles.title}>Prenotazioni Attive</Text>
          <FlatList
            data={list}
            renderItem={({ item }) => renderItem(item)}
            keyExtractor={item => item.id ?? item.parkingId}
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
  subText: {
    fontSize: 14,
    color: '#555',
    marginTop: 4,
  },
  detailButton: {
    marginTop: 12,
    alignSelf: 'flex-start',
    backgroundColor: '#007AFF',
    paddingVertical: 6,
    paddingHorizontal: 12,
    borderRadius: 8,
  },
  detailButtonText: {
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