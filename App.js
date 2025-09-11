import React, { useEffect, useState } from 'react';
import { View, Text, Alert, BackHandler } from 'react-native';
import { NativeModules } from 'react-native';

const { AppKeyModule } = NativeModules;

const App = () => {
  const [appKey, setAppKey] = useState(null);

  useEffect(() => {
    const loadAppKey = async () => {
      try {
        // 1️⃣ Get encrypted key from native module
        const encrypted = await AppKeyModule.getEncryptedAppKey();
        console.log('🔒 Encrypted App Key:', encrypted);

        // 2️⃣ Decrypt it using the native module
        const decrypted = await AppKeyModule.decryptAppKey(encrypted);
        console.log('🔑 Decrypted App Key:', decrypted);

        // Update state to display in UI
        setAppKey(decrypted);

        // 3️⃣ Optional: show in alert dialog
        Alert.alert(
          'App Key',
          decrypted,
          [
            { text: 'Close App', onPress: () => BackHandler.exitApp() },
            { text: 'OK', style: 'cancel' },
          ],
          { cancelable: false }
        );
      } catch (error) {
        console.error('❌ Failed to load app key:', error);
        setAppKey('Error loading key');
      }
    };

    loadAppKey();
  }, []);

  return (
    <View style={{ flex: 1, justifyContent: 'center', alignItems: 'center', padding: 16 }}>
      <Text style={{ fontSize: 18, fontWeight: 'bold' }}>
        App Key: {appKey ?? 'Loading...'}
      </Text>
    </View>
  );
};

export default App;
