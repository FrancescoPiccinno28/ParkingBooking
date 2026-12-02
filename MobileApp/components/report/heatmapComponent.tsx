// heatmapComponent.tsx
import { ENV } from '@/config/env';
import AsyncStorage from '@react-native-async-storage/async-storage';
import React, { useEffect, useState } from 'react';
import { ActivityIndicator, Dimensions, StyleSheet, Text, TouchableOpacity, View } from 'react-native';
import MapView, { Circle } from 'react-native-maps';

interface HeatmapDTO {
  latitude: number;
  longitude: number;
  reservationCount: number;
  totalTokens: number;
}

type Metric = 'reservationCount' | 'totalTokens';

interface HeatmapComponentProps {
  
  //Metrica iniziale, reservationCount di default
  initialMetric?: Metric;
  //raggio, di default a 50m
  radius?: number;
}

export default function HeatmapComponent({
  initialMetric = 'reservationCount',
  radius = 50,
}: HeatmapComponentProps) {
  const [data, setData] = useState<HeatmapDTO[]>([]);
  const [loading, setLoading] = useState(true);
  const [metric, setMetric] = useState<Metric>(initialMetric);

  useEffect(() => {
    const fetchData = async () => {
      try {
        const token = await AsyncStorage.getItem('authToken');
        if (!token) throw new Error('Token mancante');

        const response = await fetch(
          `${ENV.invokeUrl}/api/booking/report/geographicReport`,
          { headers: { Authorization: `Bearer ${token}` } }
        );

        const json = await response.json();
        console.log('🔥 geographicReport response:', response.status, json);
        if (response.ok && Array.isArray(json)) {
          setData(json);
          console.log('Heatmap data:', json);
        } else {
          setData([]);
        }
      } catch (error) {
        console.error(error);
        setData([]);
      } finally {
        setLoading(false);
      }
    };

    fetchData();
  }, []);

  if (loading) {
    return (
      <View style={styles.loader}>
        <ActivityIndicator size="large" color="#3385c6" />
      </View>
    );
  }

  // Compute max weight for normalization
  const maxWeight = data.length ? Math.max(...data.map(d => d[metric])) : 1;
  const hottestPoint = data.find(d => d[metric] === maxWeight);
  const initialLatitude = hottestPoint?.latitude || data[0]?.latitude || 40.25;
  const initialLongitude = hottestPoint?.longitude || data[0]?.longitude || 18.3;

  return (
    <View>
      <View style={styles.mapContainer}>
        <MapView
          style={styles.map}
          initialRegion={{
            latitude: initialLatitude,
            longitude: initialLongitude,
            latitudeDelta: 0.05,
            longitudeDelta: 0.05,
          }}
        >
          {data.map((point, index) => {
            const intensity = point[metric] / maxWeight;
            // opacity range [0.1..0.55]
            const opacity = 0.1 + 0.45 * intensity;
            return (
              <Circle
                key={index}
                center={{ latitude: point.latitude, longitude: point.longitude }}
                radius={radius}
                strokeColor="transparent"
                fillColor={`rgba(255,0,0,${opacity})`}
              />
            );
          })}
        </MapView>
      </View>

      <View style={styles.buttonContainer}>
        <TouchableOpacity
          style={[styles.button, metric === 'reservationCount' && styles.buttonActive]}
          onPress={() => setMetric('reservationCount')}
        >
          <Text style={[styles.buttonText, metric === 'reservationCount' && styles.buttonTextActive]}>
            Prenotazioni
          </Text>
        </TouchableOpacity>

        <TouchableOpacity
          style={[styles.button, metric === 'totalTokens' && styles.buttonActive]}
          onPress={() => setMetric('totalTokens')}
        >
          <Text style={[styles.buttonText, metric === 'totalTokens' && styles.buttonTextActive]}>
            Token usati
          </Text>
        </TouchableOpacity>
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  mapContainer: {
    height: Dimensions.get('window').height * 0.4,
    width: '100%',
    marginBottom: 12,
    borderRadius: 12,
    overflow: 'hidden',
  },
  map: {
    flex: 1,
  },
  loader: {
    height: Dimensions.get('window').height * 0.4,
    justifyContent: 'center',
    alignItems: 'center',
  },
  buttonContainer: {
    flexDirection: 'row',
    justifyContent: 'space-around',
    marginHorizontal: 16,
    marginBottom: 20,
  },
  button: {
    flex: 1,
    marginHorizontal: 8,
    paddingVertical: 10,
    borderRadius: 8,
    backgroundColor: '#ffffff',
    borderWidth: 1,
    borderColor: '#3385c6',
    alignItems: 'center',
  },
  buttonActive: {
    backgroundColor: '#3385c6',
  },
  buttonText: {
    color: '#3385c6',
    fontWeight: '600',
  },
  buttonTextActive: {
    color: '#ffffff',
  },
});
