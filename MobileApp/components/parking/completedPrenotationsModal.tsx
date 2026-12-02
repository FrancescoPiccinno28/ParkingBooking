import { ParkingDTO } from '@/components/types';
import { ENV } from '@/config/env';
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
  onClose: () => void;
  jwt: string | null;
};

interface ParkingQueryDTO {
  requestedParkingsIds: string[];
}

type ReservationDTO = {
  id: string;
  userId: string;
  parkingId: string;
  startTime: string;
  endTime: string;
  sagaId: string;
  tokenUsed: number;
  createdAt: string;
};

export default function CompletedPrenotationsModal({ visible, onClose, jwt }: Props) {
  const [reservations, setReservations] = useState<ReservationDTO[]>([]);
  const [parkingInfos, setParkingInfos] = useState<ParkingDTO[]>([]);

  useEffect(() => {
    if (!visible || !jwt) return;

    (async () => {
      try {
        // 1️⃣ Recupero prenotazioni
        const resp = await fetch(`${ENV.invokeUrl}/api/booking/reservationHistory`, {
          method: 'GET',
          headers: {
            Authorization: `Bearer ${jwt}`,
          },
        });

        if (!resp.ok) throw new Error(`HTTP ${resp.status}`);

        const data = await resp.json();
        const reservationsList: ReservationDTO[] = data.reservations ?? [];
        setReservations(reservationsList);

        // 2️⃣ Estrai parkingId unici
        const parkingIds = Array.from(new Set(reservationsList.map(r => r.parkingId)));
        if (parkingIds.length === 0) return;

        const parkingQuery: ParkingQueryDTO = {
          requestedParkingsIds: parkingIds,
        };

        // 3️⃣ Chiamata batch parcheggi
        const parkingResp = await fetch(`${ENV.invokeUrl}/api/parking/batch`, {
          method: 'POST',
          headers: {
            Authorization: `Bearer ${jwt}`,
            'Content-Type': 'application/json',
          },
          body: JSON.stringify(parkingQuery), // 🔧 fix importante
        });

        if (!parkingResp.ok) throw new Error(`HTTP ${parkingResp.status}`);

        const json = (await parkingResp.json()) as { parkingsList: ParkingDTO[] };
        setParkingInfos(json.parkingsList ?? []);
      } catch (err) {
        console.error(err);
        Alert.alert('Errore', 'Impossibile caricare le prenotazioni completate');
      }
    })();
  }, [visible, jwt]);

  const renderItem = ({ item }: { item: ReservationDTO }) => {
    const parking = parkingInfos.find(p => p.id === item.parkingId);

    return (
      <View style={styles.block}>
        <Text style={styles.text}>Token utilizzati: {item.tokenUsed}</Text>
        <Text style={styles.text}>
          Orario Transazione: {new Date(item.createdAt).toLocaleString()}
        </Text>
        <Text style={styles.text}>ID operazione: {item.id}</Text>
        {parking ? (
          <Text style={styles.text}>Indirizzo parcheggio: {parking.indirizzo}</Text>
        ) : (
          <Text style={styles.text}>Informazioni sul parcheggio non disponibili</Text>
        )}
      </View>
    );
  };

  return (
    <Modal visible={visible} animationType="slide" transparent onRequestClose={onClose}>
      <View style={styles.overlay}>
        <View style={styles.modal}>
          <Text style={styles.title}>Prenotazioni Completate</Text>
          <FlatList
            data={reservations}
            renderItem={renderItem}
            keyExtractor={item => item.id}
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
    borderWidth: 1,
    borderColor: '#ccc',
    borderRadius: 12,
    padding: 12,
    marginBottom: 12,
    backgroundColor: '#F9FBFF',
  },
  text: {
    fontSize: 14,
    color: '#333',
    marginBottom: 4,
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