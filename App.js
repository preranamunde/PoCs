import React, { useEffect } from 'react';
import { NativeModules } from 'react-native';

const { AppKeyModule } = NativeModules;

const App = () => {
  useEffect(() => {
    const loadAppKey = async () => {
      try {
        const appKey = await AppKeyModule.getEncryptedAppKey();
        console.log('🔑 App Key:', appKey);
      } catch (error) {
        console.error('❌ Failed to load app key:', error.message);
      }
    };

    loadAppKey();
  }, []);

  return null; // nothing rendered, just loads key
};

export default App;
