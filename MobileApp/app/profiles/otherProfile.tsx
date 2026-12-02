import ReviewList from '@/components/review/ReviewList';
import ReviewModal from '@/components/review/reviewModal';
import { JwtPayload, ReviewDto, UserProfile } from '@/components/types';
import { ENV } from '@/config/env';
import AsyncStorage from '@react-native-async-storage/async-storage';
import { useLocalSearchParams, useRouter } from 'expo-router';
import { jwtDecode } from 'jwt-decode';
import React, { useEffect, useState } from 'react';
import {
  Modal,
  ScrollView,
  StyleSheet,
  Text,
  TouchableOpacity,
  View,
} from 'react-native';



export default function OtherProfile() {
  const router = useRouter();


  const { providerProfile, otherUserId } = useLocalSearchParams();

  const [reviews, setReviews] = useState<ReviewDto[]>([]);
  const [jwt, setJwt] = useState<string | null>(null);
  const [modalVisible, setModalVisible] = useState(false);

  const [reviewerId, setReviewerId] = useState<string | null>(null);
  const [userReviewedId, setUserReviewedId] = useState<string | null>(null);
  const [authorUsername, setAuthorUsername] = useState<string | null>(null);

  const isArray = Array.isArray(otherUserId);

  let profile: UserProfile | null = null;
  try {
    if (providerProfile) {
      profile = JSON.parse(providerProfile as string) as UserProfile;
    }
  } catch (e) {
    console.warn('Errore parsing providerProfile:', e);
  }

  const nome = profile?.nome || '-';
  const cognome = profile?.cognome || '-';
  const email = profile?.email || '-';
  const vehicle = profile?.vehicle || '-';


  





  useEffect(() => {
    const fetchData = async () => {
      try {
        const token = await AsyncStorage.getItem('authToken');
        if (!token) throw new Error('Token non trovato');
        setJwt(token);

        const decoded: JwtPayload & { userId: string; role?: string } = jwtDecode(token);
        const reviewerId = decoded.userId;
        console.log("reviewer:", reviewerId);
        setReviewerId(reviewerId);
        setAuthorUsername(decoded.sub);

        if (!isArray && otherUserId) {
          setUserReviewedId(otherUserId);
          const response = await fetch(
            `${ENV.invokeUrl}/api/review/getReceived/${otherUserId}`,
            {
              headers: {
                Authorization: `Bearer ${token}`,
              },
            }
          );
          if (!response.ok)
            throw new Error(`Errore fetch review: ${response.status}`);
          const data = await response.json();
          setReviews(data.reviews || []);
        }
      } catch (err) {
        console.error('Errore caricamento dati profilo o recensioni:', err);
      }
    };

    fetchData();
  }, [otherUserId]);

  return (

    
    <View style={styles.container}>
      <ScrollView contentContainerStyle={styles.scrollContainer}>

        {providerProfile && (
        <View style={styles.block}>
          <Text style={styles.title}>Profilo Utente</Text>
          <View style={styles.fieldRow}>
            <Text style={styles.label}>Nome:</Text>
            <Text style={styles.value}>{nome}</Text>
          </View>
          <View style={styles.fieldRow}>
            <Text style={styles.label}>Cognome:</Text>
            <Text style={styles.value}>{cognome}</Text>
          </View>
          <View style={styles.fieldRow}>
            <Text style={styles.label}>Email:</Text>
            <Text style={styles.value}>{email}</Text>
          </View>
          <View style={styles.fieldRow}>
            <Text style={styles.label}>Veicolo:</Text>
            <Text style={styles.value}>{vehicle}</Text>
          </View>
        </View>
        )}
        {!isArray && (
          <TouchableOpacity
            style={styles.reviewButton}
            onPress={() => setModalVisible(true)}
          >
            <Text style={styles.reviewButtonText}>Lascia una Recensione</Text>
          </TouchableOpacity>
        )}

        {!isArray && <ReviewList reviews={reviews} email={email} />}
        
      </ScrollView>

      <Modal
        animationType="slide"
        transparent={true}
        visible={modalVisible}
        onRequestClose={() => setModalVisible(false)}
      >
        {reviewerId && userReviewedId && (
          <ReviewModal
            onClose={() => setModalVisible(false)}
            userReviewedId={userReviewedId}
            authorId={reviewerId}
            authorUsername={authorUsername ?? 'Anonymous'}
          />
        )}
      </Modal>
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#f9fcff',
  },
  scrollContainer: {
    padding: 20,
  },
  block: {
    backgroundColor: '#ffffff',
    borderRadius: 12,
    padding: 20,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 4,
    elevation: 3,
    marginBottom: 20,
  },
  title: {
    fontSize: 22,
    fontWeight: 'bold',
    color: '#007aff',
    marginBottom: 16,
  },
  fieldRow: {
    flexDirection: 'row',
    marginBottom: 12,
  },
  label: {
    fontWeight: '600',
    width: 90,
    color: '#005bb5',
  },
  value: {
    flex: 1,
    fontWeight: '400',
    color: '#333',
  },
  reviewBlock: {
    backgroundColor: '#eef5ff',
    borderRadius: 12,
    padding: 16,
    marginBottom: 16,
  },
  reviewTitle: {
    fontSize: 18,
    fontWeight: 'bold',
    color: '#005bb5',
    marginBottom: 10,
  },
  reviewField: {
    fontSize: 15,
    marginBottom: 6,
    color: '#333',
  },
  reviewSection: {
    backgroundColor: '#ffffff',
    borderRadius: 12,
    padding: 20,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 4,
    elevation: 3,
    marginBottom: 20,
  },
  emptyMessage: {
    fontSize: 16,
    color: '#888',
    fontStyle: 'italic',
    textAlign: 'center',
    marginTop: 10,
  },
  reviewButton: {
    backgroundColor: '#4a90e2',
    paddingVertical: 12,
    borderRadius: 10,
    alignItems: 'center',
    marginBottom: 20,
    shadowColor: '#000',
    shadowOpacity: 0.1,
    shadowOffset: { width: 0, height: 2 },
    shadowRadius: 4,
    elevation: 3,
  },
  reviewButtonText: {
    color: '#fff',
    fontSize: 16,
    fontWeight: 'bold',
  },
  
reviewStars: {
  fontSize: 18,
  color: '#f1c40f',
  marginBottom: 6,
},
reviewMeta: {
  fontSize: 14,
  color: '#666',
},
reviewDivider: {
  height: 1,
  backgroundColor: '#ddd',
  marginTop: 16,
},
});