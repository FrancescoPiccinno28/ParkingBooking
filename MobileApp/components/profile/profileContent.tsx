// components/ProfileContent.tsx
import ReviewList from '@/components/review/ReviewList';
import { CardDTO, ReviewDto, UserProfile, WalletDTO } from '@/components/types';
import { ENV } from '@/config/env';
import FontAwesome from '@expo/vector-icons/FontAwesome';
import Ionicons from '@expo/vector-icons/Ionicons';
import AsyncStorage from '@react-native-async-storage/async-storage';
import { useRouter } from 'expo-router';
import React, { useRef, useState } from 'react';
import {
  ActivityIndicator,
  Alert, Image, Keyboard,
  Modal,
  ScrollView, StyleSheet,
  Text, TextInput, TouchableOpacity, View,
} from 'react-native';


type Props = {
  user: UserProfile;
  wallet: WalletDTO | null;
  preferredCard: CardDTO | null;
  onSaveVehicle: (newVehicle: string) => Promise<void>;
  onLogout: () => void;
  extraSections?: React.ReactNode;
};

export function ProfileContent({
  user, wallet, preferredCard,
  onSaveVehicle, onLogout,
  extraSections,
}: Props) {

  const invokeUrl = ENV.invokeUrl;

  const [isEditingVehicle, setIsEditingVehicle] = useState(false);
  const [vehicleInput, setVehicleInput] = useState(user.vehicle || '');
  const vehicleInputRef = useRef<TextInput>(null);
  const router = useRouter();




  const [modalVisible, setModalVisible] = useState(false);
  const [myReviews, setMyReviews] = useState<ReviewDto[] | null>(null);
  const [loadingReviews, setLoadingReviews] = useState(false);

  const startEditingVehicle = () => {
    setIsEditingVehicle(true);
    setTimeout(() => vehicleInputRef.current?.focus(), 100);
  };

  const showVehicleInfo = () => {
    Alert.alert(
      'Formato veicolo',
      "Inserisci tipo e targa: 'fiat 500 - AB123CD'"
    );
  };

  const resetVehicleInput = () => {
    setVehicleInput(user.vehicle || '');
    setIsEditingVehicle(false);
    Keyboard.dismiss();
  };

  const saveVehicleType = async () => {
    if (!vehicleInput.trim()) {
      Alert.alert('Attenzione', 'Il veicolo non può essere vuoto.');
      return;
    }
    try {
      await onSaveVehicle(vehicleInput.trim());
      setIsEditingVehicle(false);
      Keyboard.dismiss();
    } catch (e) {
      Alert.alert('Errore', 'Impossibile salvare il veicolo.');
      resetVehicleInput();
    }
  };

  const logoForType = (type: string) => {
    switch (type?.toLowerCase()) {
      case 'visa':
        return require('../../assets/images/visa.jpg');
      case 'mastercard':
        return require('../../assets/images/mastercard.png');
      default:
        return null;
    }
  };


  const loadMyReviews = async () => {
  setLoadingReviews(true);
  try {
    const token = await AsyncStorage.getItem('authToken');

    const userReviewedId = user.userId;
    console.log("reviewed from profile content:",userReviewedId);
    const response = await fetch(
      `${ENV.invokeUrl}/api/review/getReceived/${userReviewedId}`,
      {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      }
    );
    if (!response.ok)
      throw new Error(`Errore fetch review: ${response.status}`);

   
    const data = await response.json();
    console.log("data:",data)
    setMyReviews(data.reviews || []);
    setModalVisible(true);
  } catch (err) {
    Alert.alert('Errore', 'Impossibile caricare le recensioni.');
  } finally {
    setLoadingReviews(false);
  }
};
  return (
    <ScrollView contentContainerStyle={styles.container} keyboardShouldPersistTaps="handled">
      <View style={styles.profileBox}>
        <Image
          source={require('../../assets/images/quickProfileLogo.png')}
          style={styles.avatar}
        />
        <Text style={styles.label}>Nome</Text>
        <Text style={styles.info}>{user.nome}</Text>
        <Text style={styles.label}>Cognome</Text>
        <Text style={styles.info}>{user.cognome}</Text>
        <Text style={styles.label}>Email</Text>
        <Text style={styles.info}>{user.email}</Text>

        <View style={styles.vehicleRow}>
          <View style={{ flex: 1 }}>
            <View style={styles.labelContainer}>
              <Text style={styles.label}>Veicolo</Text>
              <TouchableOpacity onPress={showVehicleInfo} style={styles.infoIcon}>
                <Text style={styles.infoIconText}>i</Text>
              </TouchableOpacity>
            </View>
            {!isEditingVehicle ? (
              <Text style={styles.vehicleText}>{user.vehicle || 'Non definito'}</Text>
            ) : (
              <TextInput
                ref={vehicleInputRef}
                style={styles.vehicleInput}
                value={vehicleInput}
                onChangeText={setVehicleInput}
                onSubmitEditing={saveVehicleType}
                returnKeyType='done'
                blurOnSubmit={false}
              />
            )}
          </View>
          {!isEditingVehicle && (
            <TouchableOpacity style={styles.changeButton} onPress={startEditingVehicle}>
              <Text style={styles.changeButtonText}>Cambia</Text>
            </TouchableOpacity>
          )}
        </View>
      </View>

      {/* Wallet */}
      <TouchableOpacity style={styles.walletBox} onPress={() => router.push('/walletManager')}>
        <View style={styles.walletContent}>
          <Ionicons name="wallet" size={32} style={styles.walletIcon} />
          {wallet ? (
            <View style={styles.walletInfo}>
              <Text style={styles.walletText}>Token: {wallet.token.toFixed(2)}</Text>
              <Text style={styles.walletText}>Bloccati: {wallet.blockedTokens.length}</Text>
            </View>
          ) : (
            <Text style={styles.extraText}>Caricamento wallet...</Text>
          )}
        </View>
      </TouchableOpacity>

      {/* Carta */}
      <TouchableOpacity style={styles.extraBox} onPress={() => router.push('/card')}>
        <View style={styles.cardContent}>
          <FontAwesome name='credit-card' size={32} color='#666' style={styles.cardIcon} />
          {preferredCard ? (
            <View style={styles.cardInfo}>
              <Text style={styles.cardText}>{preferredCard.maskedNumber}</Text>
              <Text style={styles.cardText}>Exp: {preferredCard.expiryDate}</Text>
            </View>
          ) : (
            <Text style={styles.extraText}>Nessuna carta preferita</Text>
          )}
          {preferredCard?.cardType && (
            <Image
              source={logoForType(preferredCard.cardType)!}
              style={styles.cardLogo}
            />
          )}
        </View>
      </TouchableOpacity>

     <TouchableOpacity style={styles.reviewsButton} onPress={loadMyReviews}>
      <Ionicons name="chatbubble-ellipses-outline" size={20} color="#1E3A8A" style={{ marginRight: 8 }} />
      <Text style={styles.reviewsText}>Recensioni ricevute</Text>
      </TouchableOpacity>


      {/* Sezioni Extra */}
      {extraSections}

      {/* Logout */}
      <TouchableOpacity style={styles.logoutButton} onPress={() => {
        Alert.alert(
          'Sei sicuro?', 'Vuoi davvero uscire?',
          [
            { text: 'Annulla', style: 'cancel' },
            { text: 'Sì, esci', onPress: onLogout },
          ],
        );
      }}>
        <Ionicons name="log-out-outline" size={20} color="white" style={{ marginRight: 8 }} />
        <Text style={styles.logoutText}>Logout</Text>
      </TouchableOpacity>



      <Modal
        animationType="slide"
        transparent={false}
        visible={modalVisible}
        onRequestClose={() => setModalVisible(false)}
      >
        <View style={{ flex: 1, backgroundColor: '#fff', paddingTop: 40 }}>
          <TouchableOpacity
            onPress={() => setModalVisible(false)}
            style={{ padding: 16, alignSelf: 'flex-end' }}
          >
            <Text style={{ color: '#007aff', fontSize: 16 }}>Chiudi</Text>
          </TouchableOpacity>
          {loadingReviews ? (
            <ActivityIndicator size="large" color="#007aff" style={{ marginTop: 40 }} />
          ) : (
            <ScrollView contentContainerStyle={{padding:20}}>
              <ReviewList reviews={myReviews || []} />
            </ScrollView>
          )}
        </View>
      </Modal>
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  wrapper: { flex: 1, backgroundColor: '#D3D3D3' },
  container: { padding: 20, paddingBottom: 80 },
  profileBox: { backgroundColor: '#E6F0FA', borderRadius: 12, padding: 20, marginBottom: 20 },
  avatar: { width: 100, height: 100, borderRadius: 50, alignSelf: 'center', marginBottom: 20 },
  label: { fontWeight: 'bold', color: '#1E3A8A', fontSize: 14, marginBottom: 4 },
  info: { fontSize: 16, color: '#1E3A8A', marginBottom: 12 },
  vehicleRow: { flexDirection: 'row', alignItems: 'center', marginTop: 8 },
  vehicleText: { fontSize: 16, color: '#1E3A8A', marginTop: 4 },
  vehicleInput: { height: 44, borderColor: '#3366cc', borderWidth: 1, borderRadius: 8, paddingHorizontal: 12, backgroundColor: 'white', fontSize: 16, color: '#1E3A8A', marginTop: 4 },
  changeButton: { marginLeft: 10, paddingVertical: 6, paddingHorizontal: 12, backgroundColor: '#3366cc', borderRadius: 8 },
  changeButtonText: { color: 'white', fontWeight: 'bold' },
  walletBox: { backgroundColor: '#E6F0FA', borderRadius: 12, padding: 20, marginBottom: 20, shadowColor: '#000', shadowOpacity: 0.1, shadowRadius: 4, elevation: 2 },
  walletContent: { flexDirection: 'row', alignItems: 'center' },
  walletIcon: { marginRight: 16 },
  walletInfo: { flex: 1 },
  walletText: { fontSize: 16, color: '#1E3A8A' },
  cardContent: {
    alignSelf: 'flex-start',
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
  },
  cardInfo: { flex: 1 },
  cardIcon: { marginRight: 16 },
  cardText: { fontSize: 16, color: '#1E3A8A' },
  cardLogo: { width: 40, height: 24, resizeMode: 'contain', marginLeft: 12 },
  extraBox: {
    backgroundColor: '#E6F0FA',
    borderRadius: 12,
    padding: 20,
    marginBottom: 20,
    alignItems: 'stretch',
  },
  extraText: {
    fontSize: 16,
    color: '#5A7ABF',
    textAlign: 'center',
    marginTop: 8,
    marginBottom: 12,
  },
  infoIcon: { marginLeft: 6, width: 18, height: 18, borderRadius: 9, backgroundColor: '#1E3A8A', justifyContent: 'center', alignItems: 'center' },
  infoIconText: { color: 'white', fontSize: 12, fontWeight: 'bold' },
  labelContainer: { flexDirection: 'row', alignItems: 'center', marginBottom: 4 },
  logoutButton: {
    flexDirection: 'row',
    backgroundColor: '#FF3B30',
    paddingVertical: 12,
    paddingHorizontal: 20,
    borderRadius: 10,
    justifyContent: 'center',
    alignItems: 'center',
    alignSelf: 'center',
    marginTop:15,
    marginBottom: 20,
    shadowColor: '#000',
    shadowOpacity: 0.1,
    shadowOffset: { width: 0, height: 2 },
    shadowRadius: 4,
    elevation: 4,
  },
  logoutText: {
    color: 'white',
    fontSize: 16,
    fontWeight: '600',
  },
  reviewsButton: {
  flexDirection: 'row',
  backgroundColor: '#DDE9FF',
  borderRadius: 10,
  paddingVertical: 12,
  paddingHorizontal: 16,
  marginBottom: 20,
  justifyContent: 'center',
  alignItems: 'center',
  alignSelf: 'stretch',
  shadowColor: '#000',
  shadowOpacity: 0.05,
  shadowOffset: { width: 0, height: 2 },
  shadowRadius: 4,
  elevation: 2,
},
reviewsText: {
  fontSize: 16,
  color: '#1E3A8A',
  fontWeight: '600',
},
});