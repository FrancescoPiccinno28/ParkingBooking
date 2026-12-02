import { ENV } from '@/config/env';
import AsyncStorage from '@react-native-async-storage/async-storage';
import * as Haptics from 'expo-haptics';
import React, { useEffect, useState } from 'react';
import {
    Keyboard,
    KeyboardAvoidingView,
    Platform,
    Pressable,
    StyleSheet,
    Text,
    TextInput,
    TouchableOpacity,
    TouchableWithoutFeedback,
    View,
} from 'react-native';

interface ReviewModalProps {
  onClose: () => void;
  userReviewedId: string;
  authorId: string;
  authorUsername: string,
}

interface ReviewDto {
  score: number;
  comment: string;
  authorId: string;
  userReviewedId: string;
  date: string;
  authorUsername:string;
}

export default function ReviewModal({ onClose, userReviewedId, authorId ,authorUsername}: ReviewModalProps) {
  const [score, setScore] = useState<number>(0);
  const [comment, setComment] = useState<string>('');
  //const [authorId, setAuthorId] = useState<string | null>(null);

  useEffect(() => {
    
  }, []);

  

const handleSubmit = async () => {
  if (!authorId || !userReviewedId) return;

  const review: ReviewDto = {
    score,
    comment,
    authorId,
    userReviewedId,
    authorUsername,
    date: new Date().toISOString(),
  };

  try {
    const token = await AsyncStorage.getItem('authToken');
    if (!token) throw new Error('Token non trovato');

    const response = await fetch(`${ENV.invokeUrl}/api/review/insert`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${token}`,
      },
      body: JSON.stringify(review),
    });

    if (!response.ok) {
      throw new Error(`Errore inserimento recensione: ${response.status}`);
    }

    console.log('ReviewDto inserito correttamente:', review);
    onClose();
  } catch (err) {
    console.error('Errore durante l\'inserimento della recensione:', err);
  }
};

  //per il feedback aptico
  const handleStarPress = (value: number) => {
  Haptics.selectionAsync();
  setScore(value);
    };

  return (
    <TouchableWithoutFeedback onPress={Keyboard.dismiss}>
    <KeyboardAvoidingView
        behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
        style={styles.overlay}
    >
        <View style={styles.modalContainer}>
        <Text style={styles.title}>Lascia una Recensione</Text>

        <Text style={styles.label}>Punteggio:</Text>
        <View style={styles.starRow}>
            {[1, 2, 3, 4, 5].map((val) => (
            <Pressable key={val} onPress={() => handleStarPress(val)}>
                <Text style={score >= val ? styles.starActive : styles.starInactive}>★</Text>
            </Pressable>
            ))}
        </View>

        <Text style={styles.label}>Commento:</Text>
        <TextInput
            style={styles.textInput}
            placeholder="Scrivi qui il tuo commento..."
            multiline
            numberOfLines={4}
            value={comment}
            onChangeText={setComment}
        />

        <View style={styles.buttonRow}>
            <TouchableOpacity style={styles.cancelButton} onPress={onClose}>
            <Text style={styles.buttonText}>Annulla</Text>
            </TouchableOpacity>
            <TouchableOpacity style={styles.submitButton} onPress={handleSubmit}>
            <Text style={styles.buttonText}>OK</Text>
            </TouchableOpacity>
        </View>
        </View>
    </KeyboardAvoidingView>
    </TouchableWithoutFeedback>
  );

  
}

const styles = StyleSheet.create({
  overlay: {
    flex: 1,
    backgroundColor: 'rgba(0,0,0,0.3)',
    justifyContent: 'center',
    alignItems: 'center',
    padding: 20,
  },
  modalContainer: {
    backgroundColor: '#fff',
    borderRadius: 12,
    padding: 20,
    width: '100%',
    maxWidth: 400,
    shadowColor: '#000',
    shadowOpacity: 0.2,
    shadowOffset: { width: 0, height: 4 },
    shadowRadius: 8,
    elevation: 5,
  },
  title: {
    fontSize: 20,
    fontWeight: 'bold',
    color: '#007aff',
    marginBottom: 16,
    textAlign: 'center',
  },
  label: {
    fontSize: 16,
    fontWeight: '600',
    marginBottom: 6,
    color: '#333',
  },
  textInput: {
    borderWidth: 1,
    borderColor: '#ccc',
    borderRadius: 8,
    padding: 10,
    textAlignVertical: 'top',
    marginBottom: 16,
    color: '#000',
  },
  starRow: {
    flexDirection: 'row',
    marginBottom: 16,
  },
  starActive: {
    fontSize: 28,
    color: '#f5b301',
    marginHorizontal: 4,
  },
  starInactive: {
    fontSize: 28,
    color: '#ccc',
    marginHorizontal: 4,
  },
  buttonRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
  },
  cancelButton: {
    backgroundColor: '#ccc',
    padding: 12,
    borderRadius: 8,
    flex: 1,
    marginRight: 10,
    alignItems: 'center',
  },
  submitButton: {
    backgroundColor: '#4a90e2',
    padding: 12,
    borderRadius: 8,
    flex: 1,
    marginLeft: 10,
    alignItems: 'center',
  },
  buttonText: {
    color: '#fff',
    fontWeight: 'bold',
  },
});