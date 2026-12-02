import ActivePrenotationsModal from '@/components/parking/activePrenotationsModal'; //modale esterna
import CompletedPrenotationsModal from '@/components/parking/completedPrenotationsModal';
import OwnedParkingsModal from '@/components/parking/ownedParkingModal'; //modale esterna
import { ENV } from '@/config/env';
import MaterialIcons from '@expo/vector-icons/MaterialIcons';
import AsyncStorage from '@react-native-async-storage/async-storage';
import DateTimePicker from '@react-native-community/datetimepicker';
import { Picker } from '@react-native-picker/picker';
import { useBottomTabBarHeight } from '@react-navigation/bottom-tabs';
import { useFocusEffect } from '@react-navigation/native';
import * as Location from 'expo-location';
import { useLocalSearchParams, useRouter } from 'expo-router';
import React, { useCallback, useEffect, useState } from 'react';

import {
  Alert, Button, Dimensions,
  InteractionManager,
  Keyboard, KeyboardAvoidingView, Modal, Platform, ScrollView,
  StyleSheet,
  Text,
  TextInput,
  TouchableOpacity,
  TouchableWithoutFeedback,
  View
} from 'react-native';
import { Region } from 'react-native-maps';
import { SafeAreaView, useSafeAreaInsets } from 'react-native-safe-area-context';

export interface ReservationAttempt {
  sagaId: string;
  buyerId: string;
  createdAt: string;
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
}

export default function ParkingScreen() {

  const screenWidth = Dimensions.get('window').width;
  const modalWidth = screenWidth > 600 ? 600 : screenWidth * 0.95;  const tabBarH = useBottomTabBarHeight();
  const insets = useSafeAreaInsets();
  const router = useRouter();
  const invokeUrl = ENV.invokeUrl;

  const params = useLocalSearchParams<{ 
    latitude?: string; 
    longitude?: string;
    address?: string;
    token?: string;
    ISOstart?: string;
    detailsParam?: string;
    vehicleType?: string;
  }>();

  const [indirizzo, setIndirizzo] = useState('');
  const [selectedRegion, setSelectedRegion] = useState<Region | null>(null);
  const [vehicleType, setVehicleType] = useState('');
  const [tokenRequested, setTokenRequested] = useState('0');
  const [details, setDetails] = useState('');
  const [vehicleTypes, setVehicleTypes] = useState<string[]>([]);

  const [ownedModalVisible, setOwnedModalVisible] = useState(false);
  const [bookedModalVisible, setBookedModalVisible] = useState(false);
  const [addModalVisible, setAddModalVisible] = useState(false);
  const [completedModalVisible, setCompletedModalVisible] = useState(false);
  const [bookedList, setBookedList] = useState<ParkingDTO[]>([]);

  const [initialiseForm, setInitialiseForm] = useState(false);
  const [startTime, setStartTime] = useState(new Date());
  const [showDatePicker, setShowDatePicker] = useState(false);
  const [showTimePicker, setShowTimePicker] = useState(false);



  const [jwt,setJwt]=useState<string|null>(null);


  const resetForm = () => {
    setIndirizzo('');
    setSelectedRegion(null);
    setVehicleType('');
    setTokenRequested('0');
    setDetails('');
    setStartTime(new Date());
    //setInitialiseForm(false);
  };

  // Caricamento tipi veicolo e posizione utente
  useEffect(() => {
    (async () => {
      
      
     
      const token = await AsyncStorage.getItem('authToken');
      setJwt(token);
      console.log(token)

      const resp = await fetch(`${invokeUrl}/api/parking/getVehicleTypes`, {
        method: 'GET',
        headers: { Authorization: `Bearer ${token}` },
      });
      if (resp.ok) {
        const text = await resp.text();
        try {
          const parsed = JSON.parse(text);
          setVehicleTypes(parsed);
        } catch (e) {
          console.error('Errore parsing vehicleTypes:', text);
          setVehicleTypes([]); // fallback sicuro
        }
      };


       const { status } = await Location.requestForegroundPermissionsAsync();
      if (status !== 'granted') {
        Alert.alert('Permesso negato', 'Non posso accedere alla tua posizione');
        return;
      }
      await Location.getCurrentPositionAsync({});
      
      
    })();
  }, []);

  // Ripristino    dei parametri di ritorno da mapSelect
  useFocusEffect(
  useCallback(() => {
    if (initialiseForm) return;

    const {
      latitude,
      longitude,
      address,
      token,
      ISOstart,
      detailsParam,
      vehicleType,
    } = params;

    if (latitude && longitude && address) {
      setSelectedRegion({
        latitude: parseFloat(latitude),
        longitude: parseFloat(longitude),
        latitudeDelta: 0.005,
        longitudeDelta: 0.005,
      });
      setIndirizzo(address);

      // ⚠️ Compatibilità iOS + Android: InteractionManager + setTimeout
      InteractionManager.runAfterInteractions(() => {
        setTimeout(() => {
          setAddModalVisible(true);
        }, 100); // 100ms è sufficiente
      });
    }

    if (token) setTokenRequested(token);
    if (vehicleType) setVehicleType(vehicleType);
    if (ISOstart) setStartTime(new Date(ISOstart));
    if (detailsParam) setDetails(detailsParam);

    setInitialiseForm(true);
  }, [params, initialiseForm])
);

  const openMapSelect = () => {
    setAddModalVisible(false);
    router.push({
      pathname: '/mapSelect',
      params: {
        mode: 'select',
        token: tokenRequested,
        ISOstart: startTime.toISOString(),
        detailsParam: details,
        vehicleType: vehicleType,
      },
    });
  };

  const onDateChange = (_: any, selectedDate?: Date) => {
    setShowDatePicker(Platform.OS === 'ios');
    if (selectedDate) setStartTime(selectedDate);
  };

  const onTimeChange = (_: any, selectedTime?: Date) => {
    setShowTimePicker(Platform.OS === 'ios');
    if (selectedTime) setStartTime(selectedTime);
  };

  const insertParking = async () => {
    if (!indirizzo || !vehicleType || !selectedRegion) {
      Alert.alert('Attenzione', 'Compila tutti i campi e seleziona la posizione.');
      return;
    }
    if (startTime.getTime() <= Date.now()) {
      Alert.alert('Attenzione', 'La data e ora di inizio devono essere future.');
      return;
    }
    try {
      const profile = await AsyncStorage.getItem('userProfile');
      const user = profile ? JSON.parse(profile) : {};
      const body = {
        indirizzo,
        providerUserId: user.userId || '',
        latitude: selectedRegion.latitude,
        longitude: selectedRegion.longitude,
        startTime: startTime.toISOString(),
        vehicleType,
        tokenRequested: parseFloat(tokenRequested),
        details,
      };
      const jwt = await AsyncStorage.getItem('authToken');
      const resp = await fetch(`${invokeUrl}/api/parking/insert`, {
        method: 'POST',
        headers: { Authorization: `Bearer ${jwt}`, 'Content-Type': 'application/json' },
        body: JSON.stringify(body),
      });
      if (!resp.ok) throw new Error(`HTTP ${resp.status}`);
      Alert.alert('Successo', 'Parcheggio inserito!');
      resetForm();
      setAddModalVisible(false);
    } catch (error) {
      console.error('Error inserting parking:', error);
      Alert.alert('Errore', 'Impossibile inserire il parcheggio');
    }
  };

  const renderParkingItem = (item: ParkingDTO) => (
    <View style={styles.parkingItem} key={item.id}>
      <Text style={styles.parkingName}>{item.indirizzo}</Text>
      <TouchableOpacity onPress={() => Alert.alert('Elimina', `Elimini il parcheggio in ${item.indirizzo}?`)}>
        <MaterialIcons name="delete" size={24} color="#ff5555" />
      </TouchableOpacity>
    </View>
  );

  const addBtnBottom = insets.bottom + tabBarH + 16;

  return (
    <SafeAreaView style={styles.container} edges={['top', 'left', 'right']}>
      <ScrollView contentContainerStyle={styles.scrollContainer}>
        <TouchableOpacity style={styles.blockButton} onPress={() => setOwnedModalVisible(true)}>
          <Text style={styles.blockText}>I miei parcheggi</Text>
        </TouchableOpacity>
        <TouchableOpacity style={styles.blockButton} onPress={() => setBookedModalVisible(true)}>
          <Text style={styles.blockText}>Prenotazioni Attive</Text>
        </TouchableOpacity>
        <TouchableOpacity style={styles.blockButton} onPress={() => setCompletedModalVisible(true)}>
        <Text style={styles.blockText}>Storico Prenotazioni</Text>
        </TouchableOpacity>
      </ScrollView>

      <TouchableOpacity
        style={[styles.addButton, { bottom: addBtnBottom }]}
        onPress={() => setAddModalVisible(true)}
      >
        <MaterialIcons name="add-circle" size={48} color="#007AFF" />
      </TouchableOpacity>

      {/* ADD MODAL */}
<Modal
  visible={addModalVisible}
  animationType="slide"
  transparent
  onRequestClose={() => {
    resetForm();
    setAddModalVisible(false);
  }}
>
  <TouchableWithoutFeedback onPress={Keyboard.dismiss}>
    <KeyboardAvoidingView
      style={styles.modalOverlay}
      behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
      keyboardVerticalOffset={Platform.OS === 'ios' ? insets.top : 0}
    >
      <View style={[styles.modalContent, { width: modalWidth }]}>
        <Text style={styles.modalTitle}>Aggiungi Parcheggio</Text>
        <ScrollView
          contentContainerStyle={styles.modalInner}
          keyboardShouldPersistTaps="handled"
          showsVerticalScrollIndicator={false}
        >
          <Picker selectedValue={vehicleType} onValueChange={setVehicleType} style={styles.picker}>
            <Picker.Item label="Seleziona veicolo" value="" />
            {vehicleTypes.map(t => <Picker.Item key={t} label={t} value={t} />)}
          </Picker>

          <TextInput
            placeholder="Token Richiesti"
            style={styles.input}
            keyboardType="decimal-pad"
            value={tokenRequested}
            onChangeText={txt => setTokenRequested(txt.replace(/[^0-9.]/g, ''))}
          />

          <TextInput
            placeholder="Dettagli"
            style={[styles.input, { height: 80 }]}
            multiline
            value={details}
            onChangeText={setDetails}
          />

          <TouchableOpacity style={styles.dateButton} onPress={() => setShowDatePicker(true)}>
            <Text style={styles.dateButtonText}>
              Seleziona Data: {startTime.toLocaleDateString()}
            </Text>
          </TouchableOpacity>

          {showDatePicker && (
            <DateTimePicker
              value={startTime}
              mode="date"
              display="default"
              onChange={onDateChange}
              minimumDate={new Date()}
            />
          )}

          <TouchableOpacity style={styles.dateButton} onPress={() => setShowTimePicker(true)}>
            <Text style={styles.dateButtonText}>
              Seleziona Ora: {startTime.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
            </Text>
          </TouchableOpacity>

          {showTimePicker && (
            <DateTimePicker
              value={startTime}
              mode="time"
              display="default"
              onChange={onTimeChange}
            />
          )}

          <TouchableOpacity style={styles.locationButton} onPress={openMapSelect}>
            <Text style={styles.locationButtonText}>
              {selectedRegion ? 'Modifica posizione' : 'Seleziona posizione'}
            </Text>
          </TouchableOpacity>

          {indirizzo ? <Text style={styles.coordsText}>{indirizzo}</Text> : null}

          <Button title="Conferma Inserimento" onPress={insertParking} />
          <View style={styles.buttonMargin}>
            <Button title="Chiudi" onPress={() => {
              resetForm();
              setAddModalVisible(false);
            }} />
          </View>
        </ScrollView>
      </View>
    </KeyboardAvoidingView>
  </TouchableWithoutFeedback>
</Modal>

      {/* OWNED MODAL (usiamo componente esterno) */}
      <OwnedParkingsModal visible={ownedModalVisible} onClose={() => setOwnedModalVisible(false)} 
        vehicleTypes={vehicleTypes}
        />
      {/* BOOKED MODAL -> replace with ActivePrenotationsModal */}
      <ActivePrenotationsModal
        visible={bookedModalVisible}
        onClose={() => setBookedModalVisible(false)}
        jwt={jwt}
      />

      <CompletedPrenotationsModal
        visible={completedModalVisible}
        onClose={() => setCompletedModalVisible(false)}
        jwt={jwt}
      />
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#E6F0FA', overflow: 'visible' },
  scrollContainer: { padding: 20, paddingTop: 60, paddingBottom: 20 },
  blockButton: {
    backgroundColor: '#fff',
    padding: 16,
    borderRadius: 12,
    marginBottom: 12,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 4,
    elevation: 3,
  },
  blockText: { fontSize: 18, color: '#007AFF', fontWeight: '600', textAlign: 'center' },
  addButton: { position: 'absolute', right: 30 },
  modalOverlay: {
    flex: 1,
    backgroundColor: 'rgba(0,0,0,0.4)',
    justifyContent: 'center',
    alignItems: 'center',
    paddingHorizontal: 16,
  },
  modalContent: {
    backgroundColor: '#fff',
    borderRadius: 20,
    padding: 20,
    maxHeight: '85%',
    elevation: 10,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.2,
    shadowRadius: 8,
  },
  modalTitle: { fontSize: 22, fontWeight: '700', color: '#007AFF', marginBottom: 16, textAlign: 'center' },
  input: { borderWidth: 1, borderColor: '#ccc', borderRadius: 8, padding: 10, marginBottom: 12 },
  picker: { marginBottom: 12, borderWidth: 1, borderColor: '#ccc', borderRadius: 8 },
  locationButton: { backgroundColor: '#007AFF', padding: 12, borderRadius: 8, marginBottom: 8 },
  locationButtonText: { color: '#fff', textAlign: 'center', fontWeight: '600' },
  dateButton: { backgroundColor: '#28a745', padding: 12, borderRadius: 8, marginBottom: 8 },
  dateButtonText: { color: '#fff', textAlign: 'center', fontWeight: '600' },
  coordsText: { marginBottom: 12, textAlign: 'center', color: '#555' },
  buttonMargin: { marginTop: 10 },
  parkingItem: {
    flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center',
    paddingVertical: 12, borderBottomWidth: 1, borderBottomColor: '#eee'
  },
  parkingName: { fontSize: 16, color: '#333' },
  modalInner: { paddingBottom: 30 },
  modalWrapper: {
  flex: 1,
  backgroundColor: 'rgba(0,0,0,0.4)',
  justifyContent: 'center',
  alignItems: 'center',
  padding: 16,
},

scrollContent: {
  backgroundColor: '#fff',
  borderRadius: 16,
  padding: 24,
  paddingBottom: 40,
},
});