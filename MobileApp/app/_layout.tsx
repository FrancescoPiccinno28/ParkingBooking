// app/_layout.tsx
import AsyncStorage from '@react-native-async-storage/async-storage';
import { DarkTheme, DefaultTheme, ThemeProvider } from '@react-navigation/native';
import { useFonts } from 'expo-font';
import { Stack, useRouter } from 'expo-router';
import { StatusBar } from 'expo-status-bar';
import { jwtDecode } from 'jwt-decode';
import React, { useEffect } from 'react';
import 'react-native-reanimated';

import { useColorScheme } from '@/hooks/useColorScheme';

type JWTPayload = { exp: number };

export default function RootLayout() {
  const router = useRouter();
  const colorScheme = useColorScheme();
  const [loaded] = useFonts({
    SpaceMono: require('../assets/fonts/SpaceMono-Regular.ttf'),
  });

  // Controllo auth appena parte l'app
  useEffect(() => {
    (async () => {
      try {
        const token = await AsyncStorage.getItem('authToken');
        if (!token) {
          // nessun token -> vai a login
          return router.replace('/login');
        }
        const { exp } = jwtDecode<JWTPayload>(token);
        if (exp < Date.now() / 1000) {
          // token scaduto -> pulisco e vado login
          await AsyncStorage.removeItem('authToken');
          //return router.replace('/login');
        }
      } catch (e) {
        console.error('Errore validazione token:', e);
        router.replace('/login');
      }
    })();
  }, [router]);

  if (!loaded) return null;

  return (
    <ThemeProvider value={colorScheme === 'dark' ? DarkTheme : DefaultTheme}>
      <Stack
        screenOptions={{
          headerShown: true,
          headerTitle: '',
        }}
      >
        {/* Gruppo principale di Tabs */}
        <Stack.Screen name="(tabs)" options={{ headerShown: false }} />

        {/* Schermo modale */}
        <Stack.Screen
          name="mapSelect"
          options={{
            presentation: 'modal',
            headerShown: false,
          }}
        />

        {/* Fallback 404 */}
        <Stack.Screen name="+not-found" options={{ title: 'Pagina non trovata' }} />
      </Stack>
      <StatusBar style="auto" />
    </ThemeProvider>
  );
}