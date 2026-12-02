import AsyncStorage from '@react-native-async-storage/async-storage';
import { useFocusEffect, useRouter } from 'expo-router';
import { jwtDecode } from 'jwt-decode';
import React, { useEffect, useState } from 'react';
import { Text, View } from 'react-native';

import { ProfileContent } from '@/components/profile/profileContent';
import { CardDTO, UserProfile, WalletDTO } from '@/components/types';
import { ENV } from '@/config/env';

// (opzionale) puoi creare un componente specifico admin
import AdminProfileContent from '@/components/profile/adminProfile'; // crea se non esiste

export default function ProfileScreen() {
  const invokeUrl = ENV.invokeUrl;
  const router = useRouter();

  const [user, setUser] = useState<UserProfile | null>(null);
  const [wallet, setWallet] = useState<WalletDTO | null>(null);
  const [preferredCard, setPreferredCard] = useState<CardDTO | null>(null);
  const [role, setRole] = useState<string | null>(null);
  const [ready, setReady] = useState(false);

  // Caricamento iniziale
  useEffect(() => {
  (async () => {
    try {
      const storedUser   = await AsyncStorage.getItem('userProfile');
      const storedWallet = await AsyncStorage.getItem('wallet');
      const storedCard   = await AsyncStorage.getItem('preferredCard');
      const jwt          = await AsyncStorage.getItem('authToken');

      if (jwt) {
        const decoded: { role?: string } = jwtDecode(jwt);
        setRole(decoded.role ?? 'USER');
      }

      if (storedUser) {
        setUser(JSON.parse(storedUser));
      }

      // **Qui gestiamo il wallet**
      if (storedWallet) {
        setWallet(JSON.parse(storedWallet));
      } else if (jwt) {
        // fetch del wallet se non è in cache
        const resp = await fetch(`${invokeUrl}/api/wallet/get`, {
          headers: {
            Authorization: `Bearer ${jwt}`,
            'Content-Type': 'application/json',
          },
        });
        if (resp.ok) {
          const walletData: WalletDTO = await resp.json();
          setWallet(walletData);
          await AsyncStorage.setItem('wallet', JSON.stringify(walletData));
        } else {
          console.warn('Impossibile caricare il wallet dal server');
        }
      }

      // Carta preferita (come prima)
      if (storedCard) {
        setPreferredCard(JSON.parse(storedCard));
      } else if (jwt) {
        const response = await fetch(`${invokeUrl}/api/payment/card/preferred`, {
          headers: {
            Authorization: `Bearer ${jwt}`,
            'Content-Type': 'application/json',
          },
        });
        if (response.ok) {
          const card: CardDTO = await response.json();
          setPreferredCard(card);
          await AsyncStorage.setItem('preferredCard', JSON.stringify(card));
        }
      }

    } catch (error) {
      console.log('Errore inizializzazione profilo:', error);
    } finally {
      setReady(true);
    }
  })();
}, []);
  // Refresh su focus
  useFocusEffect(
    React.useCallback(() => {
      (async () => {
        try {
          const storedWallet = await AsyncStorage.getItem('wallet');
          const storedCards = await AsyncStorage.getItem('cardsList');
          if (storedWallet) setWallet(JSON.parse(storedWallet));
          if (storedCards) {
            const list: CardDTO[] = JSON.parse(storedCards);
            const pref = list.find(c => c.isPreferred);
            if (pref) setPreferredCard(pref);
          }
        } catch (e) {
          console.error('Errore refresh focus:', e);
        }
      })();
    }, [])
  );

  // Logout handler
  const handleLogout = async () => {
    await AsyncStorage.multiRemove(['authToken', 'wallet', 'preferredCard', 'cardsList']);
    router.replace('/login');
  };

  // Salvataggio veicolo
  const handleSaveVehicle = async (newVehicle: string) => {
    if (!user) return;
    const jwt = await AsyncStorage.getItem('authToken');
    if (!jwt) return;

    const response = await fetch(`${invokeUrl}/api/users/setVehicle/${user.userId}`, {
      method: 'PATCH',
      body: newVehicle,
      headers: {
        Authorization: `Bearer ${jwt}`,
        'Content-Type': 'text/plain',
      },
    });

    if (response.ok) {
      const updatedUser = { ...user, vehicle: newVehicle };
      setUser(updatedUser);
      await AsyncStorage.setItem('userProfile', JSON.stringify(updatedUser));
    } else {
      throw new Error('Errore nel salvataggio del veicolo');
    }
  };

  // Stato di caricamento
  if (!user || !ready) {
    return (
      <View style={{ flex: 1, justifyContent: 'center', alignItems: 'center' }}>
        <Text>Caricamento...</Text>
      </View>
    );
  }

 

  return role === 'ADMIN' ? (
  <AdminProfileContent
    user={user}
    wallet={wallet}
    preferredCard={preferredCard}
    onLogout={handleLogout}
    onSaveVehicle={handleSaveVehicle}
  />
) : (
  <ProfileContent
    user={user}
    wallet={wallet}
    preferredCard={preferredCard}
    onLogout={handleLogout}
    onSaveVehicle={handleSaveVehicle}
  />
);
}