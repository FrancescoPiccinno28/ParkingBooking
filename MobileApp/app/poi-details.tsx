import { UserProfile } from '@/components/types';
import { ENV } from '@/config/env';
import AsyncStorage from '@react-native-async-storage/async-storage';
import { useLocalSearchParams, useRouter } from 'expo-router';
import { jwtDecode } from 'jwt-decode';
import { Alert, KeyboardAvoidingView, Platform, ScrollView } from 'react-native';


import { ParkingDTO } from '@/components/MapViewScreen';
import { useEffect, useRef, useState } from 'react';
import {
  Animated,
  Easing,
  StyleSheet,
  Text,
  TouchableOpacity,
  View,
} from 'react-native';

interface JwtPayload {
    userId: string;
    sub: string;
    role: string;
    iat: number;
    exp: number;
  }

const getStatusStyle = (status: string) => {
  switch (status) {
    case 'AVAILABLE':
      return {
        backgroundColor: '#d4f5d2',
        dotColor: '#2ecc71',
      };
    case 'RESERVED':
      return {
        backgroundColor: '#ffe5b4',
        dotColor: '#ffa500',
      };
    case 'OCCUPIED':
      return {
        backgroundColor: '#f8d7da',
        dotColor: '#e74c3c',
      };
    case 'EXPIRED':
      return {
        backgroundColor: '#e0e0e0',
        dotColor: '#a0a0a0',
      };
    default:
      return {
        backgroundColor: '#cccccc',
        dotColor: '#999999',
      };
  }
};

export default function PoiDetailsScreen() {

  const router = useRouter();
  const invokeUrl= ENV.invokeUrl;
  
  const params = useLocalSearchParams();
  const { parking: parkingParamRaw, parkingId } = useLocalSearchParams();
  const [parking,setParking]=useState<ParkingDTO | null>(null);

  const [userId, setUserId] = useState<string | null>(null);
  const pulseAnim = useRef(new Animated.Value(1)).current;

  const [providerProfile, setProviderProfile] = useState<UserProfile | null>(null);
  
  const [jwt,setJwt]=useState<string|null>(null);


// 1) Caricamento jwt + parking
useEffect(() => {
  const loadParking = async () => {
    try {
      const token = await AsyncStorage.getItem('authToken');
      if (!token) throw new Error('Nessun token trovato');
      setJwt(token);
      const decoded: JwtPayload = jwtDecode(token);
      setUserId(decoded.userId);

      let dto: ParkingDTO;
      if (parkingParamRaw) {
        const raw = Array.isArray(parkingParamRaw) ? parkingParamRaw[0] : parkingParamRaw;
        dto = JSON.parse(raw) as ParkingDTO;
      } else if (parkingId) {
        const id = Array.isArray(parkingId) ? parkingId[0] : parkingId;
        const res = await fetch(`${invokeUrl}/api/parking/${id}`, {
          headers: { Authorization: `Bearer ${token}` },
        });
        if (!res.ok) throw new Error(`Fetch parking fallita: ${res.status}`);
        dto = await res.json();
        
      } else {
        
        throw new Error(`Né parkingParam né parkingId presenti`);
      }
      setParking(dto);
      console.log(parking)
      
    } catch (e) {
      console.error('Errore caricamento parking:', e);
    }
  };
  loadParking();
}, [parkingParamRaw, parkingId] /* solo quando cambiano i params */);

// 2) Caricamento providerProfile *dopo* che parking è pronto
useEffect(() => {
  // Se mancano ancora parking o jwt, esco
  if (!parking || !jwt) return;

  const loadProvider = async () => {
    try {
      const res = await fetch(`${invokeUrl}/api/users/${parking.providerUserId}`, {
        headers: { Authorization: `Bearer ${jwt}` },
      });
      if (!res.ok) throw new Error(`Fetch provider failed: ${res.status}`);
      const profile: UserProfile = await res.json();
      setProviderProfile(profile);
    } catch (e) {
      console.error('Errore caricamento provider:', e);
    }
  };
  loadProvider();
}, [parking, jwt]);  

  useEffect(() => {
    Animated.loop(
      Animated.sequence([
        Animated.timing(pulseAnim, {
          toValue: 1.3,
          duration: 800,
          useNativeDriver: true,
          easing: Easing.inOut(Easing.ease),
        }),
        Animated.timing(pulseAnim, {
          toValue: 1,
          duration: 800,
          useNativeDriver: true,
          easing: Easing.inOut(Easing.ease),
        }),
      ])
    ).start();
  }, [pulseAnim]);

  if (!parking) return <Text>Errore: nessun dato parcheggio.</Text>;

  const startTimeDate = new Date(parking.startTime);
  const expirationDate = new Date(parking.expirationTime);
  const now = new Date();
  const isExpired = expirationDate < now;

  // Determina lo status da visualizzare
  const displayStatus = isExpired && parking.status !== 'AVAILABLE'
    ? 'EXPIRED'
    : parking.status;

  // Ottieni i colori base in base allo status
  let { backgroundColor, dotColor } = getStatusStyle(displayStatus);

  // Se era AVAILABLE ma la data è passata, usa verde scuro
  if (parking.status === 'AVAILABLE' && isExpired) {
    backgroundColor = '#28a745';
    dotColor = '#1e7e34';
  }

  // Verifica se l'utente è il provider del parcheggio
  const isOwner = userId !== null && userId === parking.providerUserId;


  //Verifica se l'utente ha già prenotato il parcheggio
  const hasUserReserved =
  parking?.reservationAttemptList?.some((attempt) => attempt.buyerId === userId) ?? false;

  const handleBooking = async () => {
    try {
      const payload={
        buyerId:userId,
        parkingId:parking.id,
        amount:parking.tokenRequested,
      }
      const response = await fetch(invokeUrl+'/api/booking/makeReservation', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${jwt}` ,

        },
        body: JSON.stringify(payload),
      });
      if(!response.ok) {
        console.log("Errore nella richiesta, codice: "+response.status);
      }else{
        // se va bene, torna indietro
        Alert.alert(
              "Prenotazione effettuata",
              "La tua prenotazione è andata a buon fine!",
              [
                {
                  text: "OK",
                  onPress: () => {
                    const router = useRouter()
                    router.back()
                  }
                }
              ],
              { cancelable: false }
            )
        router.replace('/map/mapIndex');
      }
      
      console.log('Risposta prenotazione:', response.status);
    } catch (error) {
      console.error('Errore nella prenotazione:', error);
    }
  };


return (
  <KeyboardAvoidingView
    style={styles.container}
    behavior={Platform.OS === 'ios' ? 'padding' : undefined}
    keyboardVerticalOffset={Platform.OS === 'ios' ? 80 : 0}
  >
    <ScrollView
          style={{ flex: 1 }} // occupa tutto lo spazio disponibile in orizzontale
          contentContainerStyle={[styles.scrollContent, { width: '100%' }]} // forza la larghezza minima
          keyboardShouldPersistTaps="handled"
          showsVerticalScrollIndicator={false}
        >
     
      <View style={styles.header}>
        <Text style={styles.address}>{parking.indirizzo}</Text>
        <View style={[styles.statusBox, { backgroundColor }]}>
          <Animated.View
            style={[
              styles.statusDot,
              {
                backgroundColor: dotColor,
                transform: [{ scale: pulseAnim }],
              },
            ]}
          />
          <Text style={styles.statusText}>{displayStatus}</Text>
        </View>
      </View>

      <View style={styles.detailsContainer}>
        <Text style={styles.title}>Dettagli Parcheggio</Text>
        <Text style={styles.description}>{parking.details}</Text>
      </View>

      <View style={styles.detailsContainer}>
        <Text style={styles.title}>Token Richiesti:</Text>
        <Text style={styles.description}>{parking.tokenRequested}</Text>
      </View>

      <View style={styles.detailsContainer}>
        <Text style={styles.title}> Veicolo adatto: </Text>
        <Text style={styles.description}>{parking.vehicleType}</Text>
      </View>


      <View style={styles.timeContainer}>
        <Text style={styles.timeLabel}>Disponibile dalle:</Text>
        <Text style={styles.timeValue}>
          {startTimeDate.toLocaleString('it-IT', {
            day: '2-digit',
            month: '2-digit',
            year: 'numeric',
            hour: '2-digit',
            minute: '2-digit',
          })}
        </Text>
        <Text style={styles.timeLabel}>Prenotazioni chiuse dalle:</Text>
        <Text style={styles.timeValue}>
          {expirationDate.toLocaleString('it-IT', {
            day: '2-digit',
            month: '2-digit',
            year: 'numeric',
            hour: '2-digit',
            minute: '2-digit',
          })}
        </Text>
      </View>

      {!isOwner && (
        <View style={styles.detailsContainer}>
          <Text style={styles.title}>Profilo venditore</Text>
          <Text style={styles.description}>{providerProfile?.nome}</Text>
          <TouchableOpacity
            style={[styles.button, styles.profileButton]}
            onPress={() =>
              router.replace({
                pathname: '../profiles/otherProfile',
                params: { 
                  providerProfile: JSON.stringify(providerProfile),
                  otherUserId: parking.providerUserId,
                 },
              })
            }
          >
            <Text style={styles.buttonText}>Visualizza Profilo</Text>
          </TouchableOpacity>
        </View>
      )}

      {isOwner ? (
        <TouchableOpacity
          style={[styles.button, styles.buttonDisabled]}
          disabled
        >
          <Text style={styles.buttonText}>Questo è un tuo parcheggio</Text>
        </TouchableOpacity>
      ) : hasUserReserved ? null : (
        <TouchableOpacity
          style={[
            styles.button,
            (displayStatus === 'EXPIRED' || displayStatus === 'OCCUPIED') &&
              styles.buttonDisabled,
          ]}
          onPress={handleBooking}
          disabled={displayStatus === 'EXPIRED' || displayStatus === 'OCCUPIED'}
        >
        <Text style={styles.buttonText}>Prenota</Text>
      </TouchableOpacity>
    )}


   
    </ScrollView>
  </KeyboardAvoidingView>
);
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#E6F0FA',
    padding: 20,
  },
  header: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 20,
  },
  address: {
    fontSize: 18,
    fontWeight: 'bold',
    color: '#2c3e50',
    flex: 1,
    flexWrap: 'wrap',
  },
  statusBox: {
    flexDirection: 'row',
    alignItems: 'center',
    borderRadius: 12,
    paddingVertical: 6,
    paddingHorizontal: 12,
    marginLeft: 12,
  },
  statusDot: {
    width: 10,
    height: 10,
    borderRadius: 5,
    marginRight: 8,
  },
  statusText: {
    fontSize: 14,
    fontWeight: 'bold',
    color: '#2c3e50',
  },
  detailsContainer: {
    backgroundColor: '#f0f6fc',
    borderRadius: 12,
    padding: 16,
    shadowColor: '#000',
    shadowOpacity: 0.05,
    shadowOffset: { width: 0, height: 2 },
    marginTop:16,
    shadowRadius: 6,
    elevation: 3,
  },
  title: {
    fontSize: 20,
    color: '#34495e',
    fontWeight: 'bold',
    marginBottom: 8,
  },
  description: {
    fontSize: 16,
    color: '#3b3b3b',
    marginBottom: 12,
  },
  timeContainer: {
    backgroundColor: '#f0f6fc',
    marginTop: 20,
    padding: 16,
    shadowColor: '#000',
    shadowOpacity: 0.05,
    shadowOffset: { width: 0, height: 2 },
    shadowRadius: 6,
    elevation: 3,
    borderRadius: 12,
  },
  profileButton: {
    marginTop:5,
},
  arrivalButton:{marginTop:5},
  timeLabel: {
    fontSize: 20,
    color: '#34495e',
    fontWeight: 'bold',
    marginBottom: 8,
  },
  timeValue: {
    fontSize: 16,
    color: '#3b3b3b',
  },
  button: {
    marginTop: 30,
    backgroundColor: '#4a90e2',
    paddingVertical: 12,
    borderRadius: 10,
    alignItems: 'center',
    shadowColor: '#000',
    shadowOpacity: 0.1,
    shadowOffset: { width: 0, height: 2 },
    shadowRadius: 4,
    elevation: 3,
  },
  buttonDisabled: {
    backgroundColor: '#ccc',
  },
  buttonText: {
    color: '#fff',
    fontSize: 16,
    fontWeight: 'bold',
  },
  scrollContent: {
  padding: 20,
  paddingBottom: 50,
},
});
