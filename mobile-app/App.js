import React, { useState } from "react";
import {
  View,
  Text,
  TextInput,
  Button,
  StyleSheet,
  ActivityIndicator,
  SafeAreaView,
  ScrollView,
} from "react-native";

// Remplacez par l'IP de votre PC (hostname -I)
const API_URL = "http://192.168.11.113:8080/api/translate";
const API_USER = "admin";

export default function App() {
  const [password, setPassword] = useState("");
  const [text, setText] = useState("");
  const [translation, setTranslation] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const translate = async () => {
    setError("");
    setTranslation("");

    if (!password) {
      setError("Entrez le mot de passe.");
      return;
    }
    if (!text.trim()) {
      setError("Entrez un texte à traduire.");
      return;
    }

    setLoading(true);
    try {
      const credentials = btoa(API_USER + ":" + password);
      const response = await fetch(API_URL, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Authorization: "Basic " + credentials,
        },
        body: JSON.stringify({ text: text.trim() }),
      });

      if (response.status === 401) {
        setError("Identifiants incorrects (401).");
      } else if (!response.ok) {
        setError("Erreur du serveur (" + response.status + ").");
      } else {
        const data = await response.json();
        setTranslation(data.translation);
      }
    } catch (e) {
      setError("Impossible de joindre le serveur. Est-il lancé ?");
    } finally {
      setLoading(false);
    }
  };

  return (
      <SafeAreaView style={styles.container}>
        <ScrollView contentContainerStyle={styles.content}>
          <Text style={styles.title}>Traduction en Darija</Text>

          <TextInput
              style={styles.input}
              placeholder="Mot de passe"
              secureTextEntry
              value={password}
              onChangeText={setPassword}
          />

          <TextInput
              style={[styles.input, styles.textArea]}
              placeholder="Texte à traduire"
              multiline
              value={text}
              onChangeText={setText}
          />

          <Button title="Traduire" onPress={translate} disabled={loading} />

          {loading && <ActivityIndicator style={styles.spacer} size="large" />}
          {error !== "" && <Text style={styles.error}>{error}</Text>}
          {translation !== "" && (
              <View style={styles.resultBox}>
                <Text style={styles.result}>{translation}</Text>
              </View>
          )}
        </ScrollView>
      </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: "#fff" },
  content: { padding: 20, paddingTop: 50 },
  title: { fontSize: 24, fontWeight: "bold", marginBottom: 20 },
  input: {
    borderWidth: 1,
    borderColor: "#ccc",
    borderRadius: 6,
    padding: 10,
    marginBottom: 12,
    fontSize: 16,
  },
  textArea: { height: 110, textAlignVertical: "top" },
  spacer: { marginTop: 16 },
  error: { color: "#b00020", marginTop: 16 },
  resultBox: {
    marginTop: 16,
    padding: 12,
    borderWidth: 1,
    borderColor: "#ccc",
    borderRadius: 6,
  },
  result: { fontSize: 20, textAlign: "right", writingDirection: "rtl" },
});

