import { ENV } from '@/config/env';
import Ionicons from '@expo/vector-icons/Ionicons';
import { useRouter } from "expo-router";
import React, { useState } from "react";
import {
  Alert,
  ImageBackground,
  KeyboardAvoidingView,
  Platform,
  ScrollView,
  StyleSheet,
  Text,
  TextInput,
  TouchableOpacity,
  View,
} from "react-native";

export default function SignUpScreen() {
  const invokeUrl = ENV.invokeUrl;

  const [email, setEmail] = useState('');
  const [name, setName] = useState('');
  const [surname, setSurname] = useState('');
  const [password, setPassword] = useState('');
  const [passwordConfirm, setPasswordConfirm] = useState('');
  const [error, setError] = useState('');
  const router = useRouter();

  const [showPassword, setShowPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);

  const handleSignUp = async () => {
    setError("");
    if (!name || !surname || !email || !password || !passwordConfirm) {
      setError("Compila tutti i campi");
      return;
    }
    if (password !== passwordConfirm) {
      setError("Le password non coincidono");
      return;
    }

    const userDto = { nome: name, cognome: surname, email, password };

    try {
      const response = await fetch(invokeUrl + '/api/users/signUp', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(userDto),
      });

      if (!response.ok) {
        setError("Errore nel salvataggio dell'utente");
        Alert.alert(
          "",
          "La registrazione non è andata a buon fine",
          [{ text: "OK", onPress: () => router.replace("/login") }],
          { cancelable: false }
        );
      } else {
        router.back();
        Alert.alert(
          "Registrazione completata",
          "Ora puoi effettuare il login.",
          [{ text: "OK", onPress: () => router.replace("/login") }],
          { cancelable: false }
        );
      }
    } catch (err) {
      console.log('Error: ', err);
      setError("Errore generico");
    }
  };

  return (
    <ImageBackground
      source={require('../assets/images/backgroundLogin.png')}
      style={styles.background}
    >
      <KeyboardAvoidingView
        style={styles.wrapper}
        behavior={Platform.OS === "ios" ? "padding" : undefined}
        keyboardVerticalOffset={60}
      >
        <ScrollView
          contentContainerStyle={styles.container}
          keyboardShouldPersistTaps="handled"
        >
          <View style={styles.innerBox}>
            <Text style={styles.title}>Registrazione</Text>

            <TextInput
              style={styles.input}
              placeholder="Nome"
              value={name}
              onChangeText={setName}
              autoCapitalize="words"
            />
            <TextInput
              style={styles.input}
              placeholder="Cognome"
              value={surname}
              onChangeText={setSurname}
              autoCapitalize="words"
            />
            <TextInput
              style={styles.input}
              placeholder="Email"
              value={email}
              onChangeText={setEmail}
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




            {/*Blocco conferma password */}
            <View style={styles.passwordContainer}>
              <TextInput
                style={styles.passwordInput}
                placeholder="Conferma Password"
                value={passwordConfirm}
                onChangeText={setPasswordConfirm}
                secureTextEntry={!showConfirmPassword}
              />
              <TouchableOpacity onPress={() => setShowConfirmPassword(prev => !prev)}>
                <Ionicons
                  name={showConfirmPassword ? 'eye-off' : 'eye'}
                  size={22}
                  color="#666"
                  style={styles.eyeIcon}
                />
              </TouchableOpacity>
            </View>

            {error ? <Text style={styles.error}>{error}</Text> : null}

            <TouchableOpacity style={styles.buttonPrimary} onPress={handleSignUp}>
              <Text style={styles.buttonText}>Registrati</Text>
            </TouchableOpacity>

            <TouchableOpacity style={styles.buttonSecondary} onPress={() => router.back()}>
              <Text style={styles.buttonText}>Annulla</Text>
            </TouchableOpacity>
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
  wrapper: {
    flex: 1,
    backgroundColor: 'rgba(0,0,0,0.4)',
  },
  container: {
    flexGrow: 1,
    justifyContent: "center",
    padding: 20,
  },
  innerBox: {
    backgroundColor: 'rgba(255,255,255,0.95)',
    padding: 20,
    borderRadius: 16,
    shadowColor: '#000',
    shadowOpacity: 0.15,
    shadowOffset: { width: 0, height: 4 },
    shadowRadius: 6,
    elevation: 6,
  },
  title: {
    fontSize: 28,
    fontWeight: "bold",
    marginBottom: 20,
    textAlign: "center",
    color: "#007AFF",
  },
  input: {
    height: 44,
    borderColor: "#007AFF",
    borderWidth: 1,
    borderRadius: 8,
    paddingHorizontal: 12,
    marginBottom: 15,
    backgroundColor: "white",
  },
  error: {
    color: "red",
    marginBottom: 10,
    textAlign: "center",
    fontWeight: '600',
  },
  buttonPrimary: {
    backgroundColor: "#007AFF",
    paddingVertical: 12,
    borderRadius: 8,
    alignItems: "center",
    marginTop: 8,
  },
  buttonSecondary: {
    backgroundColor: "#6c757d",
    paddingVertical: 12,
    borderRadius: 8,
    alignItems: "center",
    marginTop: 12,
  },
  buttonText: {
    color: "white",
    fontWeight: "bold",
    fontSize: 16,
  },
  passwordContainer: {
  flexDirection: 'row',
  alignItems: 'center',
  borderWidth: 1,
  borderColor: '#007AFF',
  borderRadius: 8,
  paddingHorizontal: 12,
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
});