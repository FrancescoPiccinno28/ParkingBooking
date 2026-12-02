import { ENV } from '@/config/env';
import AsyncStorage from '@react-native-async-storage/async-storage';
import { useFocusEffect } from '@react-navigation/native';
import * as Location from 'expo-location';
import { useRouter } from 'expo-router';
import React, { useCallback, useEffect, useState } from 'react';
import {
  ActivityIndicator,
  Dimensions,
  Modal,
  StyleSheet,
  Text,
  TouchableOpacity,
  View
} from 'react-native';
import MapView, { Callout, Marker, Region } from 'react-native-maps';
import { SafeAreaView, useSafeAreaInsets } from 'react-native-safe-area-context';
import FilterParkingModal from './map/filterParkingModal';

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
  reservationAttemptList: ReservationAttempt[];
  expirationTime: string;
}

type MapViewScreenProps = {
  initialMode?: 'view' | 'select';
  initLat?: number;
  initLng?: number;
  initAddress?: string;
  onConfirm?: (lat: number, lng: number, addr: string) => void;
  onCancel?: () => void;
};

export default function MapViewScreen({
  initialMode = 'view',
  initLat,
  initLng,
  initAddress,
  onConfirm,
  onCancel,
}: MapViewScreenProps) {
  const invokeUrl = ENV.invokeUrl;
  const router = useRouter();
  const isSelectMode = initialMode === 'select';
  const insets = useSafeAreaInsets();
  const { width: screenWidth, height: screenHeight } = Dimensions.get('window');
  // offset dal fondo = inset + 5% dello schermo
  const bottomOffset = insets.bottom + screenHeight * 0.05;

  const [userRegion, setUserRegion] = useState<Region | null>(null);
  const [region, setRegion] = useState<Region | null>(null);
  const [selectedCoord, setSelectedCoord] = useState<Region | null>(null);
  const [markerAddress, setMarkerAddress] = useState<string>('');
  const [parkings, setParkings] = useState<ParkingDTO[]>([]);
  const [selectedParking, setSelectedParking] = useState<ParkingDTO | null>(null);

  // filtri
  const [filterType, setFilterType] = useState<string[]>(['ALL']);
  const [timeFilter, setTimeFilter] = useState<Date | null>(null);
  const [isFilterModalVisible, setFilterModalVisible] = useState<boolean>(false);
  const [isTimePickerVisible, setTimePickerVisible] = useState<boolean>(false);

  useEffect(() => {
    (async () => {
      const { status } = await Location.requestForegroundPermissionsAsync();
      if (status !== 'granted') return;
      const loc = await Location.getCurrentPositionAsync({});
      const base: Region = {
        latitude: loc.coords.latitude,
        longitude: loc.coords.longitude,
        latitudeDelta: 0.01,
        longitudeDelta: 0.01,
      };
      setUserRegion(base);
      setRegion(base);
    })();
  }, []);

  useEffect(() => {
    const loadFromStorage = async () => {
      try {
        const stored = await AsyncStorage.getItem('publicParkings');
        if (stored) setParkings(JSON.parse(stored));
      } catch (e) {
        console.warn('Errore lettura AsyncStorage', e);
      }
    };
    loadFromStorage();
  }, []);

  useEffect(() => {
    if (isSelectMode && initLat != null && initLng != null) {
      setSelectedCoord({ latitude: initLat, longitude: initLng, latitudeDelta: 0.005, longitudeDelta: 0.005 });
      if (initAddress) setMarkerAddress(initAddress);
    }
  }, [isSelectMode, initLat, initLng, initAddress]);

  useFocusEffect(
    useCallback(() => {
      if (!isSelectMode && userRegion) {
        setRegion(userRegion);
        setSelectedCoord(null);
        setMarkerAddress('');
      }
    }, [isSelectMode, userRegion])
  );

  const toggleFilterType = (type: string) => {
    if (type === 'ALL') return setFilterType(['ALL']);
    setFilterType(prev => {
      const newTypes = prev.includes(type)
        ? prev.filter(t => t !== type)
        : [...prev.filter(t => t !== 'ALL'), type];
      return newTypes.length === 0 ? ['ALL'] : newTypes;
    });
  };

  const loadParkings = useCallback(async () => {
    try {
      const jwt = await AsyncStorage.getItem('authToken');
      const res = await fetch(`${invokeUrl}/api/parking/getAll`, {
        method: 'GET',
        headers: { Authorization: `Bearer ${jwt}` }
      });
      if (res.ok) {
        const data = await res.json() as { parkingsList: ParkingDTO[] };
        setParkings(data.parkingsList);
        await AsyncStorage.setItem('publicParkings', JSON.stringify(data.parkingsList));
      }
    } catch (e) {
      console.warn('Errore fetch parcheggi', e);
    }
  }, [invokeUrl]);

  const onMapLongPress = async (e: any) => {
    if (!isSelectMode) return;
    const { latitude, longitude } = e.nativeEvent.coordinate;
    const sel: Region = { latitude, longitude, latitudeDelta: 0.005, longitudeDelta: 0.005 };
    setSelectedCoord(sel);
    const [place] = await Location.reverseGeocodeAsync({ latitude, longitude });
    setMarkerAddress(`${place.street ?? ''}, ${place.city ?? ''}`.trim());
  };

  const confirmSelection = () => {
    if (!selectedCoord) return;
    if (onConfirm) onConfirm(selectedCoord.latitude, selectedCoord.longitude, markerAddress);
    else router.push({
      pathname: '/Parking',
      params: {
        latitude: selectedCoord.latitude.toString(),
        longitude: selectedCoord.longitude.toString(),
        address: markerAddress
      }
    });
  };

  const openModal = (p: ParkingDTO) => setSelectedParking(p);
  const closeModal = () => setSelectedParking(null);
  const goToDetails = () => {
    if (!selectedParking) return;
    const target = selectedParking;
    setSelectedParking(null);
    setTimeout(() => router.push({
      pathname: '/poi-details',
      params: { parking: JSON.stringify(target) }
    }), 100);
  };

  const handleTimeConfirm = (date: Date) => {
    setTimeFilter(date);
    setTimePickerVisible(false);
  };
  const hideTimePicker = () => setTimePickerVisible(false);
  const handleReset = () => {
    setFilterType(['ALL']);
    setTimeFilter(null);
    setFilterModalVisible(false);
  };

  const filteredParkings = parkings.filter(p => {
    const typeMatch = filterType.includes('ALL') || filterType.includes(p.vehicleType);
    let timeMatch = true;
    if (timeFilter) {
      const start = new Date(p.startTime), exp = new Date(p.expirationTime);
      timeMatch = timeFilter >= start && timeFilter <= exp;
    }
    return typeMatch && timeMatch;
  });

  if (!region) {
    return (
      <View style={styles.loadingContainer}>
        <ActivityIndicator size="large" />
        <Text>Loading map...</Text>
      </View>
    );
  }

  return (
    <View style={styles.container}>
      {isSelectMode && (
        <TouchableOpacity
          style={styles.backButton}
          onPress={() => (onCancel ? onCancel() : router.back())}
        >
          <Text style={styles.backText}>← Indietro</Text>
        </TouchableOpacity>
      )}
      <TouchableOpacity style={styles.reloadButton} onPress={loadParkings}>
        <Text style={styles.reloadText}>Ricarica</Text>
      </TouchableOpacity>
      <TouchableOpacity style={styles.filterButton} onPress={() => setFilterModalVisible(true)}>
        <Text style={styles.filterText}>Filtra</Text>
      </TouchableOpacity>

      <MapView
        style={styles.map}
        region={region}
        onRegionChangeComplete={setRegion}
        onLongPress={onMapLongPress}
      >
        {userRegion && (
          <Marker coordinate={userRegion} title="La tua posizione" pinColor="blue" />
        )}
        {filteredParkings.map(p => (
          <Marker
            key={p.id}
            coordinate={{ latitude: p.latitude, longitude: p.longitude }}
            onPress={() => openModal(p)}
          />
        ))}
        {isSelectMode && selectedCoord && (
          <Marker coordinate={selectedCoord} pinColor="green">
            <Callout>
              <Text>{markerAddress}</Text>
            </Callout>
          </Marker>
        )}
      </MapView>

      {isSelectMode && selectedCoord && (
        <SafeAreaView
          style={[
            styles.footer,
            { bottom: bottomOffset }
          ]}
          edges={['bottom']}
        >
          <TouchableOpacity
            style={[styles.confirmButton, { width: screenWidth - 40 }]}
            onPress={confirmSelection}
          >
            <Text style={styles.confirmButtonText}>Conferma posizione</Text>
          </TouchableOpacity>
        </SafeAreaView>
      )}

      <FilterParkingModal
        visible={isFilterModalVisible}
        filterType={filterType}
        timeFilter={timeFilter}
        onClose={() => setFilterModalVisible(false)}
        onReset={handleReset}
        onApply={() => setFilterModalVisible(false)}
        onSelectTime={() => setTimePickerVisible(true)}
        onConfirmTime={handleTimeConfirm}
        onCancelTime={hideTimePicker}
        toggleFilterType={toggleFilterType}
        isTimePickerVisible={isTimePickerVisible}
      />

      <Modal
        visible={!!selectedParking}
        animationType="slide"
        transparent
        onRequestClose={closeModal}
      >
        <View style={styles.modalOverlay}>
          <View style={styles.modalContent}>
            {selectedParking && (
              <>
                <Text style={styles.addressText}>{selectedParking.indirizzo}</Text>
                <Text style={styles.detailsText}>{selectedParking.details}</Text>
                <TouchableOpacity style={styles.button} onPress={goToDetails}>
                  <Text style={styles.buttonText}>Vai ai dettagli</Text>
                </TouchableOpacity>
                <TouchableOpacity style={styles.closeButton} onPress={closeModal}>
                  <Text style={styles.closeButtonText}>Chiudi</Text>
                </TouchableOpacity>
              </>
            )}
          </View>
        </View>
      </Modal>
    </View>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1 },
  backButton: {
    position: 'absolute', top: 40, left: 20, zIndex: 10,
    flexDirection: 'row', alignItems: 'center',
    backgroundColor: 'rgba(255,255,255,0.85)',
    paddingVertical: 8, paddingHorizontal: 14,
    borderRadius: 20, shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 }, shadowOpacity: 0.2,
    shadowRadius: 3, elevation: 5,
  },
  backText: { fontSize: 16, fontWeight: '600', color: '#007AFF' },
  reloadButton: {
    position: 'absolute', top: 40, right: 20, zIndex: 10,
    backgroundColor: 'rgba(255,255,255,0.85)',
    paddingVertical: 8, paddingHorizontal: 14,
    borderRadius: 20, shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 }, shadowOpacity: 0.2,
    shadowRadius: 3, elevation: 5,
  },
  reloadText: { fontSize: 16, fontWeight: '600', color: '#28a745' },
  filterButton: {
    position: 'absolute', top: 80, right: 20, zIndex: 10,
    backgroundColor: 'rgba(255,255,255,0.85)',
    paddingVertical: 8, paddingHorizontal: 14,
    borderRadius: 20, shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 }, shadowOpacity: 0.2,
    shadowRadius: 3, elevation: 5,
  },
  filterText: { fontSize: 16, fontWeight: '600', color: '#007AFF' },
  map: { flex: 1 },

  footer: {
    position: 'absolute',
    left: 20,
    right: 20,
    alignItems: 'center',
  },

  confirmButton: {
    backgroundColor: '#007AFF',
    paddingVertical: 14,
    borderRadius: 12,
    alignItems: 'center',
    justifyContent: 'center',
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 3 },
    shadowOpacity: 0.2,
    shadowRadius: 5,
    elevation: 4,
  },
  confirmButtonText: {
    color: '#fff', fontSize: 17, fontWeight: '600', letterSpacing: 0.5,
  },

  loadingContainer: {
    flex: 1, justifyContent: 'center', alignItems: 'center',
  },
  modalOverlay: {
    flex: 1, backgroundColor: 'rgba(0,0,0,0.5)',
    justifyContent: 'center', alignItems: 'center',
  },
  modalContent: {
    width: '80%', backgroundColor: '#fff',
    borderRadius: 10, padding: 20, alignItems: 'center',
  },
  addressText: {
    fontSize: 20, fontWeight: 'bold', marginBottom: 10, textAlign: 'center',
  },
  detailsText: {
    fontSize: 14, color: '#555', marginBottom: 20, textAlign: 'center',
  },
  button: {
    backgroundColor: '#007AFF', paddingVertical: 10,
    paddingHorizontal: 20, borderRadius: 5, marginBottom: 10,
  },
  buttonText: { color: '#fff', fontSize: 16 },
  closeButton: { paddingVertical: 8, paddingHorizontal: 16 },
  closeButtonText: { color: 'rgba(0,0,0,0.6)', fontSize: 14 },
});