import { ParkingDTO } from '@/components/parking/ownedParkingModal'; // o copia la definizione qui
import { ENV } from '@/config/env';
import AsyncStorage from '@react-native-async-storage/async-storage';
import DateTimePicker from '@react-native-community/datetimepicker';
import { Picker } from '@react-native-picker/picker';
import { useLocalSearchParams, useRouter } from 'expo-router';
import React, { useState } from 'react';
import {
    Alert,
    Keyboard,
    KeyboardAvoidingView,
    Platform,
    ScrollView,
    StyleSheet,
    Text,
    TextInput,
    TouchableOpacity,
    TouchableWithoutFeedback,
    View,
} from 'react-native';

export default function RefreshParking() {
  const { parking, vehicleTypes } = useLocalSearchParams();
  const router = useRouter();

  const parsedParking: ParkingDTO = JSON.parse(parking as string);
  const parsedTypes: string[] = JSON.parse(vehicleTypes as string);

  const initialStart = parsedParking.startTime ? new Date(parsedParking.startTime) : new Date();
  const [startTime, setStartTime] = useState(initialStart);

  const [amount, setAmount] = useState(String(parsedParking.tokenRequested));
  const [vehicleType, setVehicleType] = useState(parsedParking.vehicleType);
  const [details, setDetails] = useState(parsedParking.details || '');

  const invokeUrl = ENV.invokeUrl;

  const handleSubmit = async () => {
    const parsedAmount = parseFloat(amount);
    const now = new Date();

    if (isNaN(parsedAmount) || parsedAmount <= 0) {
      Alert.alert('Errore', 'Inserisci un importo valido maggiore di zero.');
      return;
    }

    if (startTime <= now) {
      Alert.alert('Errore', 'La data e ora di inizio deve essere futura.');
      return;
    }

    try {
      const jwt = await AsyncStorage.getItem('authToken');
      const response = await fetch(`${invokeUrl}/api/parking/update`, {
        method: 'PATCH',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${jwt}`,
        },
        body: JSON.stringify({
          id: parsedParking.id,
          startTime: startTime.toISOString(),
          vehicleType,
          tokenRequested: parsedAmount,
          details,
        }),
      });

      if (response.ok) {
        Alert.alert('Successo', 'Parcheggio aggiornato!');
        router.back();
      } else {
        Alert.alert('Errore', 'Impossibile aggiornare il parcheggio.');
      }
    } catch (err) {
      console.error(err);
      Alert.alert('Errore di rete', 'Controlla la connessione.');
    }
  };

  return (
   <TouchableWithoutFeedback onPress={Keyboard.dismiss}>
        <KeyboardAvoidingView
            behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
            style={{ flex: 1 }}
            keyboardVerticalOffset={Platform.OS === 'ios' ? 100 : 0}
        >
            <ScrollView
            contentContainerStyle={styles.container}
            keyboardShouldPersistTaps="handled"
            >
          <Text style={styles.title}>Aggiorna Parcheggio</Text>

          <Text style={styles.label}>Data e Ora di inizio:</Text>
          <DateTimePicker
            value={startTime}
            mode="datetime"
            display="default"
            onChange={(event, date) => date && setStartTime(date)}
          />

          <Text style={styles.label}>Importo richiesto (token):</Text>
          <TextInput
            style={styles.input}
            keyboardType="decimal-pad"
            value={amount}
            onChangeText={setAmount}
          />

          <Text style={styles.label}>Tipo veicolo:</Text>
          <View style={styles.pickerWrapper}>
            <Picker
              selectedValue={vehicleType}
              onValueChange={(itemValue) => setVehicleType(itemValue)}
            >
              {parsedTypes.map((type) => (
                <Picker.Item key={type} label={type} value={type} />
              ))}
            </Picker>
          </View>

          <Text style={styles.label}>Dettagli:</Text>
          <TextInput
            style={[styles.input, { height: 60 }]}
            value={details}
            onChangeText={setDetails}
            multiline
          />

          <TouchableOpacity style={styles.button} onPress={handleSubmit}>
            <Text style={styles.buttonText}>Conferma</Text>
          </TouchableOpacity>

          <TouchableOpacity
            style={[styles.button, { backgroundColor: '#ccc', marginTop: 10 }]}
            onPress={() => router.back()}
          >
            <Text style={styles.buttonText}>Annulla</Text>
          </TouchableOpacity>
        </ScrollView>
      </KeyboardAvoidingView>
    </TouchableWithoutFeedback>
  );
}

const styles = StyleSheet.create({
  container: {
    padding: 24,
    paddingTop: 50,
    backgroundColor: '#F2F4F7',
    flexGrow: 1,
  },
  title: {
    fontSize: 24,
    fontWeight: '700',
    color: '#007AFF',
    marginBottom: 30,
    textAlign: 'center',
  },
  label: {
    marginTop: 12,
    marginBottom: 4,
    fontWeight: '600',
    color: '#333',
    fontSize: 16,
  },
  input: {
    borderWidth: 1,
    borderColor: '#ccc',
    borderRadius: 12,
    padding: 10,
    backgroundColor: '#fff',
    fontSize: 16,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 1 },
    shadowOpacity: 0.05,
    shadowRadius: 2,
    elevation: 1,
  },
  pickerWrapper: {
    borderWidth: 1,
    borderColor: '#ccc',
    borderRadius: 12,
    overflow: 'hidden',
    backgroundColor: '#fff',
    marginTop: 4,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 1 },
    shadowOpacity: 0.05,
    shadowRadius: 2,
    elevation: 1,
  },
  button: {
    backgroundColor: '#007AFF',
    paddingVertical: 14,
    borderRadius: 12,
    alignItems: 'center',
    marginTop: 24,
    shadowColor: '#007AFF',
    shadowOffset: { width: 0, height: 3 },
    shadowOpacity: 0.3,
    shadowRadius: 6,
    elevation: 4,
  },
  buttonText: {
    color: '#fff',
    fontWeight: '700',
    fontSize: 16,
  },
});