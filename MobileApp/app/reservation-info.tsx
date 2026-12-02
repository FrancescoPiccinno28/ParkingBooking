import { ParkingDTO, ReservationAttempt, UserProfile } from '@/components/types';
import { ENV } from '@/config/env';
import AsyncStorage from '@react-native-async-storage/async-storage';
import { useLocalSearchParams, useRouter } from 'expo-router';
import { useEffect, useState } from 'react';

import {
  Alert,
  ScrollView,
  StyleSheet,
  Text,
  TouchableOpacity,
  View
} from 'react-native';

interface SagaStateDTO {
  id: string;
  buyerId: string;
  sellerId: string;
  parkingId: string;
  status: string;
  updatedAt: string;
  message: string;
}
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


interface SagaListDTO {
  sagaStateList: SagaStateDTO[];
}
interface ValidationDTO {
    sagaId: string;
}

export default function ReservationInfoScreen() {
  const invokeUrl = ENV.invokeUrl;


  const { param } = useLocalSearchParams();
  const [parking, setParking] = useState<ParkingDTO | null>(null);
  const [sagaMap, setSagaMap] = useState<Record<string, SagaStateDTO>>({});
  const [isSeller, setIsSeller] = useState<boolean>(false);

  const [userId, setUserId] = useState<string | null>(null);
  const [jwt,setJwt] = useState<string| null>(null);


  //per il mapping per mostrare non l'id ma l'email
  const [userMap, setUserMap] = useState<Record<string, UserProfile>>({});

  const router=useRouter();

  // 1. Parsing param e setParking
  useEffect(() => {
    if (param) {
      try {
        const parsed: ParkingDTO = JSON.parse(param as string);
        setParking(parsed);
      } catch (e) {
        console.error('Errore parsing ParkingDTO:', e);
      }
    }
  }, [param]);

  // 2. Caricamento profilo utente e verifica ruolo
  useEffect(() => {
    const checkIfSeller = async () => {
      try {
        if (!parking) return;
        const profileStr = await AsyncStorage.getItem('userProfile');
        if (!profileStr) return;
        const profile = JSON.parse(profileStr);
        const isProvider = profile.userId === parking.providerUserId;
        
        
        setIsSeller(isProvider);
        setUserId(profile.userId);
      } catch (err) {
        console.error('Errore lettura userProfile:', err);
      }
    };
    checkIfSeller();
  }, [parking]);

  // 3. Fetch dei saga status
  useEffect(() => {
    const fetchSagaStates = async () => {

      try {
        if (!parking) return;

        const token = await AsyncStorage.getItem('authToken');
        setJwt(token);
        const response = await fetch(
          `${invokeUrl}/api/booking/getSagasForParking/${parking.id}`,
          {
            headers: {
              Authorization: `Bearer ${token}`,
            },
          }
        );
        if (response.ok) {
          const data: SagaListDTO = await response.json();
          const map: Record<string, SagaStateDTO> = {};
        
          data.sagaStateList.forEach((saga) => {
            map[saga.buyerId] = saga;
            console.log("sagaStatus:",saga.status)

          });
          setSagaMap(map);
        } else {
          console.warn('Errore fetch saga status');
        }

       
      } catch (err) {
        console.error('Errore durante la fetch dei saga status:', err);
      }
    };

    fetchSagaStates();
  }, [parking]);



  useEffect(() => {
  const fetchUserInfos = async () => {
    if (!parking || !parking.reservationAttemptList) return;

    const token = await AsyncStorage.getItem('authToken');
    const map: Record<string, UserProfile> = {};

    await Promise.all(
      parking.reservationAttemptList.map(async (attempt) => {
        try {
          const res = await fetch(`${invokeUrl}/api/users/get/${attempt.buyerId}`, {
            headers: {
              Authorization: `Bearer ${token}`,
            },
          });

          if (res.ok) {
            const user: UserProfile = await res.json();
            map[attempt.buyerId] = user;
          }
        } catch (err) {
          console.error(`Errore fetch user ${attempt.buyerId}:`, err);
        }
      })
    );

    setUserMap(map);
  };

  fetchUserInfos();
}, [parking]);

  const handleConfirm = async (attempt: ReservationAttempt) => {
        try {
            if(parking){
              const now = new Date()
              const startTimeDate = new Date(parking.startTime);
              
            if (startTimeDate > now) {
              const formattedTime = startTimeDate.toLocaleString('it-IT', {
                timeZone: 'Europe/Rome',
                hour: '2-digit',
                minute: '2-digit',
                day: '2-digit',
                month: '2-digit',
                year: 'numeric',
              });

              Alert.alert(
                'Parcheggio non ancora disponibile',
                `Il parcheggio sarà disponibile allo scambio dalle: ${formattedTime}\nRiprova più tardi.`
              );
              return; 
            }

            }


            console.log('handleConfirm triggered for', attempt.sagaId);
            console.log('handle confirm userJWT\n:', jwt);

            const apiEndpoint = isSeller ? 'sellerValidation' : 'buyerArrived';
            const validationDTO: ValidationDTO = { sagaId: attempt.sagaId };
            console.log(validationDTO);
            const apiFullAddress=`${invokeUrl}/api/booking/userValidation/${apiEndpoint}`
            console.log(apiFullAddress)

            const res = await fetch(apiFullAddress, {
            method: 'POST',
            headers: {
                Authorization: `Bearer ${jwt}`,
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(validationDTO),
            });
         
            //se tutto va bene, tolgo l'utente dalla schermata
            if (res.ok) {
            if (isSeller) {
              Alert.alert('Successo', 'Lo scambio di parcheggi è in corso');
            } else {
              Alert.alert('Successo', 'Aspetta che il venditore confermi il tuo arrivo');
            }

            // aggiorna il wallet
            const response = await fetch(`${invokeUrl}/api/wallet/get`, {
              method: 'GET',
              headers: {
                Authorization: `Bearer ${jwt}`,
                'Content-Type': 'application/json',
              },
            });

            if (response.ok && response.json) {
              const data: WalletDTO = await response.json();
              await AsyncStorage.setItem('wallet', JSON.stringify(data));
            }

            // Chiedi se lasciare una recensione
            const otherUserId = isSeller ? attempt.buyerId : parking?.providerUserId;

            Alert.alert(
              'Vuoi lasciare una recensione?',
              'Hai completato lo scambio. Vuoi recensire l’altro utente?',
              [
                {
                  text: 'No',
                  style: 'cancel',
                  onPress: () => router.replace('/Parking'),
                },
                {
                  text: 'Sì',
                  onPress: () =>
                    router.replace({
                      pathname: '../profiles/otherProfile',
                      params: { otherUserId: otherUserId },
                    }),
                },
              ]
            );
          }
        } catch (e) {
            console.log('Errore nella conferma: ', e);
        }
};

  const renderStatusLabel = (status: string): string => {
    switch (status) {
      case 'WAITING_FOR_BUYER_ARRIVAL':
        return 'In attesa dell’arrivo dell’acquirente';
      case 'WAITING_FOR_SELLER_VALIDATION':
        return 'In attesa della validazione dell venditore';
      default:
        return 'Stato sconosciuto';
    }
  };

  if (!parking) {
    return (
      <View style={styles.container}>
        <Text style={styles.text}>Caricamento dati parcheggio...</Text>
      </View>
    );
  }

  return (
    <ScrollView contentContainerStyle={styles.container}>
      <Text style={styles.title}>Prenotazioni per:</Text>
      <Text style={styles.addressText}>{parking.indirizzo}</Text>

        {/* se apre seller, mostro tutte le prenotazioni, altrimenti solo quella propria*/}
      {parking.reservationAttemptList
        .filter((attempt) => {
            if (isSeller) return true;
            return attempt.buyerId === userId;
        })
        .map((attempt) => {
            const saga = sagaMap[attempt.buyerId];
            const status = saga?.status;

    const shouldShowButton =
      (isSeller && status === 'WAITING_FOR_SELLER_VALIDATION') ||
      (!isSeller && status === 'WAITING_FOR_BUYER_ARRIVAL');

    return (
      <View key={attempt.sagaId} style={styles.card}>
        <Text style={styles.label}>Acquirente:</Text>
        <Text style={styles.value}>
          {userMap[attempt.buyerId]?.email || attempt.buyerId}
        </Text>

        <Text style={styles.label}>Creato il:</Text>
        <Text style={styles.value}>
          {new Date(attempt.createdAt).toLocaleString()}
        </Text>

        {saga && (
          <>
            <Text style={styles.label}>Stato della prenotazione:</Text>
            <Text style={styles.value}>{renderStatusLabel(status)}</Text>
          </>
        )}

        {shouldShowButton && (
          <TouchableOpacity
            style={styles.button}
            onPress={() => handleConfirm(attempt)}
          >
            <Text style={styles.buttonText}>Conferma dell'arrivo</Text>
          </TouchableOpacity>
        )}
      </View>
        );
    })}
      
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  container: {
    backgroundColor: '#E6F0FA',
    padding: 16,
    flexGrow: 1,
  },
  title: {
    fontSize: 22,
    fontWeight: '700',
    marginBottom: 20,
    color: '#1D3557',
    textAlign: 'center',
  },
  addressText: {
    fontSize: 18,
    fontWeight: '600',
    marginBottom: 20,
    color: '#1D3557',
    textAlign: 'center',
  },
  text: {
    fontSize: 16,
    color: '#333',
    textAlign: 'center',
  },
  card: {
    backgroundColor: '#ffffff',
    padding: 18,
    borderRadius: 16,
    marginBottom: 16,
    shadowColor: '#000',
    shadowOpacity: 0.08,
    shadowOffset: { width: 0, height: 2 },
    shadowRadius: 6,
    elevation: 3,
    borderLeftWidth: 5,
    borderLeftColor: '#007AFF',
  },
  label: {
    fontWeight: 'bold',
    color: '#333',
    fontSize: 15,
  },
  value: {
    marginBottom: 10,
    color: '#444',
    fontSize: 15,
  },
  button: {
    backgroundColor: '#007AFF',
    paddingVertical: 10,
    paddingHorizontal: 14,
    borderRadius: 10,
    alignSelf: 'flex-start',
    marginTop: 8,
  },
  buttonText: {
    color: '#fff',
    fontWeight: '600',
    fontSize: 14,
  },
});