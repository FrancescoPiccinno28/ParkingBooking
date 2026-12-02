import AsyncStorage from '@react-native-async-storage/async-storage';
import { Image } from 'expo-image';
import { router } from 'expo-router';
import { jwtDecode } from 'jwt-decode';
import { useEffect, useState } from 'react';
import { StyleSheet, TouchableOpacity, View } from 'react-native';

import ParallaxScrollView from '@/components/ParallaxScrollView';
import { ThemedText } from '@/components/ThemedText';
import { ThemedView } from '@/components/ThemedView';

// Definizione esplicita dei percorsi accettati dall'app (allineati alle cartelle in /app)
type AppRoute =
  | '/Parking'
  | '/map/mapIndex'
  | '/walletManager'
  | '/login'
  | '/profile';

interface QuickAction {
  label: string;
  route: AppRoute;
  icon: any;
}

export default function HomeScreen() {
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    const checkToken = async () => {
      try {
        const token = await AsyncStorage.getItem('authToken');
        if (!token) {
          router.push('/login');
          return;
        }

        const decoded: { exp: number } = jwtDecode(token);
        const isExpired = decoded.exp * 1000 < Date.now();

        if (isExpired) {
          await AsyncStorage.removeItem('authToken');
          router.push('/login');
        }
      } catch (error) {
        console.error('Error checking token:', error);
        router.push('/login');
      } finally {
        setIsLoading(false);
      }
    };

    checkToken();
  }, []);

  if (isLoading) return null;

  // Elenco delle azioni rapide con percorsi strettamente tipizzati
  const quickActions: QuickAction[] = [
    { label: 'Trova Parcheggio', route: '/map/mapIndex', icon: require('@/assets/images/quickMapLogo.png') },
    { label: 'Gestione Parcheggi/Prenotazioni',  route: '/Parking',      icon: require('@/assets/images/quickParkingLogo.png') },
    { label: 'Profilo',            route: '/profile', icon: require('@/assets/images/quickProfileLogo.png') },
    //{ label: 'Gestione Wallet',     route: '/walletManager',         icon: require('@/assets/images/quickWalletLogo.png') },
  ];

  return (
    <ParallaxScrollView
       headerBackgroundColor={{ light: '#A1CEDC', dark: '#1D3D47' }}
       headerImage={
        <View style={styles.headerContainer}>
           <Image
           source={require('@/assets/images/ParallaxBackground.png')}
           style={styles.headerImage}
         />
        </View>
      }>
      <ThemedView style={styles.container}>
        {/* Header */}
        <View style={styles.header}>
          <ThemedText type="title">Benvenuto su SwApp!</ThemedText>
         
        </View>

        {/* Quick Actions */}
        <ThemedView style={styles.section}>
          <ThemedText type="subtitle">Azioni rapide</ThemedText>
          <View style={styles.actionsGrid}>
            {quickActions.map((action) => (
              <TouchableOpacity
                key={action.label}
                style={styles.actionButton}
                onPress={() => router.push({ pathname: action.route })}
              >
                <Image source={action.icon} style={styles.actionIcon} />
                <ThemedText type="defaultSemiBold">{action.label}</ThemedText>
              </TouchableOpacity>
            ))}
          </View>
        </ThemedView>

        
      </ThemedView>
    </ParallaxScrollView>
  );
}

const styles = StyleSheet.create({
  container: {
    padding: 16,
  },
  header: {
    flexDirection: 'row',
    alignItems: 'center',
    marginBottom: 24,
  },
  section: {
    marginBottom: 24,
  },
  reactLogo: {
    height: 178,
    width: 290,
    bottom: 0,
    left: 0,
    position: 'absolute',
  },
  actionsGrid: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    justifyContent: 'space-between',
    marginTop: 12,
  },
  actionButton: {
    width: '48%',
    backgroundColor: '#fff',
    borderRadius: 12,
    padding: 16,
    alignItems: 'center',
    marginBottom: 12,
    shadowColor: '#000',
    shadowOpacity: 0.1,
    shadowOffset: { width: 0, height: 2 },
    shadowRadius: 4,
    elevation: 2,
  },
  actionIcon: {
    width: 32,
    height: 32,
    marginBottom: 8,
  },
  headerImage:{
    width:'100%',
    height:'100%',
    resizeMode:'cover'
  },
  headerContainer: {
    width: '100%',
    height: 250,
  },
});

