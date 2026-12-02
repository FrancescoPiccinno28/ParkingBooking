import { ENV } from '@/config/env';
import Ionicons from '@expo/vector-icons/Ionicons';
import AsyncStorage from '@react-native-async-storage/async-storage';
import { useRouter } from 'expo-router';
import { jwtDecode } from 'jwt-decode';
import React, { useState } from 'react';
import {
  ActivityIndicator,
  ImageBackground,
  KeyboardAvoidingView,
  Platform,
  ScrollView,
  StyleSheet,
  Text,
  TextInput,
  TouchableOpacity,
  View,
} from 'react-native';

export const options = {
  headerShown: false,
};

export default function LoginScreen() {
  const invokeUrl = ENV.invokeUrl;

  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const router = useRouter();

  interface JwtPayload {
    userId: string;
    sub: string;
    role: string;
    iat: number;
    exp: number;
  }

  const handleLogin = async () => {
    if (!username || !password) {
      setError('Username o password mancanti');
      return;
    }

    setLoading(true);
    setError('');

    const userDto = { email: username, password };

    try {
      const response = await fetch(invokeUrl + '/api/users/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(userDto),
      });

      if (!response.ok) {
        setError(response.status >= 500 ? 'Errore di rete' : 'Credenziali non valide');
        return;
      }

      const { jwt } = await response.json();
      if (!jwt) {
        setError('Autenticazione fallita');
        return;
      }

      await AsyncStorage.setItem('authToken', jwt);
      const decoded: JwtPayload & { userId: string; role?: string } = jwtDecode(jwt);
      const userId = decoded.userId;
      const role = decoded.role;

      const userProfileRes = await fetch(invokeUrl + `/api/users/${userId}`, {
        headers: { Authorization: `Bearer ${jwt}` },
      });

      const userProfile = await userProfileRes.json();
      userProfile.userId = userId;
      if (role) userProfile.role = role;

      await AsyncStorage.setItem('userProfile', JSON.stringify(userProfile));
      router.replace('/');
    } catch (err) {
      console.log('Error: ', err);
      setError('Errore');
    } finally {
      setLoading(false);
    }
  };

  const signUp = () => {
    router.push('/signUp');
  };

  return (
    <ImageBackground
      source={require('../assets/images/backgroundLogin.png')}
      style={styles.background}
    >
      <KeyboardAvoidingView
        style={styles.container}
        behavior={Platform.OS === 'ios' ? 'padding' : undefined}
        keyboardVerticalOffset={60}
      >
        <ScrollView
          contentContainerStyle={styles.scrollContainer}
          keyboardShouldPersistTaps="handled"
          bounces={false}
          alwaysBounceVertical={false}
        >
          <View style={styles.loginBox}>
            <Text style={styles.title}>Login</Text>
            <TextInput
              style={styles.input}
              placeholder="Email"
              value={username}
              onChangeText={setUsername}
              autoCapitalize="none"
              keyboardType="email-address"
            />
            <View style={styles.passwordContainer}>
              <TextInput
                style={styles.passwordInput}
                placeholder="Password"
                value={password}
                onChangeText={setPassword}
                secureTextEntry={!showPassword}
              />
              <TouchableOpacity onPress={() => setShowPassword(prev => !prev)}>
                <Ionicons
                  name={showPassword ? 'eye-off' : 'eye'}
                  size={22}
                  color="#666"
                  style={styles.eyeIcon}
                />
              </TouchableOpacity>
            </View>

            {error ? <Text style={styles.error}>{error}</Text> : null}

            <View style={styles.buttonRow}>
              <View style={styles.buttonWrapper}>
                <TouchableOpacity
                  style={[styles.customButton, loading && { opacity: 0.6 }]}
                  onPress={handleLogin}
                  disabled={loading}
                >
                  {loading ? (
                    <ActivityIndicator color="#1A73E8" />
                  ) : (
                    <Text style={styles.buttonText}>Login</Text>
                  )}
                </TouchableOpacity>
              </View>
              <View style={styles.buttonWrapper}>
                <TouchableOpacity style={styles.customButton} onPress={signUp} disabled={loading}>
                  <Text style={styles.buttonText}>Sign Up</Text>
                </TouchableOpacity>
              </View>
            </View>
          </View>
        </ScrollView>
      </KeyboardAvoidingView>
    </ImageBackground>
  );
}

const styles = StyleSheet.create({
  background: {
    flex: 1,
    resizeMode: 'cover',
  },
  container: {
    flex: 1,
  },
  scrollContainer: {
    flexGrow: 1,
    justifyContent: 'center',
    alignItems: 'center',
    paddingHorizontal: 20,
  },
  loginBox: {
    backgroundColor: 'white',
    width: '90%',
    maxWidth: 450,
    padding: 20,
    borderRadius: 12,
    shadowColor: '#000',
    shadowOpacity: 0.2,
    shadowRadius: 6,
    shadowOffset: { width: 0, height: 3 },
    elevation: 5,
  },
  title: {
    fontSize: 28,
    fontWeight: 'bold',
    marginBottom: 20,
    textAlign: 'center',
  },
  input: {
    height: 44,
    borderColor: '#ccc',
    borderWidth: 1,
    borderRadius: 6,
    paddingHorizontal: 10,
    marginBottom: 15,
    backgroundColor: 'white',
  },
  passwordContainer: {
    flexDirection: 'row',
    alignItems: 'center',
    borderColor: '#ccc',
    borderWidth: 1,
    borderRadius: 6,
    paddingHorizontal: 10,
    marginBottom: 15,
    backgroundColor: 'white',
  },
  passwordInput: {
    flex: 1,
    height: 44,
  },
  eyeIcon: {
    marginLeft: 10,
  },
  error: {
    color: 'red',
    marginBottom: 10,
    textAlign: 'center',
  },
  buttonRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    marginTop: 10,
  },
  buttonWrapper: {
    flex: 1,
    marginHorizontal: 5,
  },
  customButton: {
    backgroundColor: '#E6F0FA',
    paddingVertical: 12,
    borderRadius: 8,
    alignItems: 'center',
    justifyContent: 'center',
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.15,
    shadowRadius: 3,
    elevation: 3,
  },
  buttonText: {
    color: '#1A73E8',
    fontSize: 16,
    fontWeight: '600',
  },
});