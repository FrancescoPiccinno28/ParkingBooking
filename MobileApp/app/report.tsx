import HeatmapComponent from '@/components/report/heatmapComponent';
import { ENV } from '@/config/env';
import AsyncStorage from '@react-native-async-storage/async-storage';
import React, { useEffect, useState } from 'react';
import {
  ActivityIndicator,
  Alert,
  Dimensions,
  ScrollView,
  StyleSheet,
  Text,
  TouchableOpacity,
  View,
} from 'react-native';
import { BarChart } from 'react-native-chart-kit';

type HourlyReport = {
  hour: number;
  count: number;
  totalTokenUsed: number;
};

export default function ReportTab() {
  const [data, setData] = useState<HourlyReport[]>([]);
  const [loading, setLoading] = useState(true);
  const [metric, setMetric] = useState<'count' | 'totalTokenUsed'>('count');

  useEffect(() => {
    const fetchData = async () => {
      try {
        const token = await AsyncStorage.getItem('authToken');
        if (!token) throw new Error('Token mancante');

        const response = await fetch(
          `${ENV.invokeUrl}/api/booking/report/hourlyBookings`,
          {
            method: 'GET',
            headers: {
              Authorization: `Bearer ${token}`,
              'Content-Type': 'application/json',
            },
          }
        );
        if (!response.ok) throw new Error(`HTTP ${response.status}`);

        const json = await response.json();
        if (!Array.isArray(json)) throw new Error('Formato dati non valido');
        setData(json);
      } catch (err) {
        console.error(err);
        Alert.alert('Errore', 'Impossibile recuperare i dati.');
      } finally {
        setLoading(false);
      }
    };
    fetchData();
  }, []);

  if (loading) {
    return (
      <View style={styles.loadingContainer}>
        <ActivityIndicator size="large" color="#3385c6" />
      </View>
    );
  }

  const labels = data.map((d) => `${d.hour}:00`);
  const metricValues = data.map((d) => d[metric]);

  // Trova il valore massimo e indice
  const maxValue = Math.max(...metricValues);
  const indexOfMaxValue = metricValues.indexOf(maxValue);

  // funzioni colore
  const barColorFunctions = metricValues.map((value, index) => {
    return (opacity = 1) => {
      return index === indexOfMaxValue ? `rgba(255, 0, 0, ${opacity})` : `rgba(0, 51, 102, ${opacity})`;
    };
  });

  const chartWidth = Math.max(labels.length * 50, Dimensions.get('window').width);

  return (
    <ScrollView
      style={styles.container}
      contentContainerStyle={styles.contentContainer}
      showsVerticalScrollIndicator={false}
    >
      <Text style={styles.header}>Report Orario</Text>

      <View style={styles.card}>
        <View style={{ flexDirection: 'row' }}>
            {/* Asse Y fisso */}
            <View style={styles.yAxisContainer}>
            {Array.from({ length: 5 }).map((_, idx) => {
                const step = maxValue / 4;
                return (
                <Text key={idx} style={styles.yAxisText}>
                    {Math.round(maxValue - step * idx)}
                </Text>
                );
            })}
            </View>

            {/* Grafico scrollabile */}
            <ScrollView horizontal showsHorizontalScrollIndicator={false}>
            <BarChart
                data={{
                labels,
                // includiamo l'array di funzioni colore nel dataset
                datasets: [{ data: metricValues, colors: barColorFunctions }],
                }}
                yAxisLabel=''
                yAxisSuffix=''
                width={chartWidth}
                height={250}
                fromZero
                withHorizontalLabels={false}
                withVerticalLabels={true}
                //  COLORAZIONE CUSTOM DAL DATASET
                withCustomBarColorFromData={true} 
                flatColor={true}
                chartConfig={{
                backgroundColor: '#ffffff',
                backgroundGradientFrom: '#ffffff',
                backgroundGradientTo: '#ffffff',
                decimalPlaces: 0,
                // La proprietà 'color' qui è di  fallback 
                //  i colori delle barre saranno gestiti da 'colors' nel dataset con withCustomBarColorFromData
                color: (opacity = 1) => `rgba(0, 51, 102, ${opacity})`,
                labelColor: (opacity = 1) => `rgba(0, 51, 102, ${opacity})`,
                style: { borderRadius: 16 },
                propsForLabels: { fontSize: 10, rotation: 45 },
                }}
                verticalLabelRotation={45}
                style={styles.chart}
            />
            </ScrollView>
        </View>
        </View>

      <View style={styles.buttonContainer}>
        <TouchableOpacity
          style={[styles.button, metric === 'count' && styles.buttonActive]}
          onPress={() => setMetric('count')}
        >
          <Text style={[styles.buttonText, metric === 'count' && styles.buttonTextActive]}>
            Prenotazioni
          </Text>
        </TouchableOpacity>

        <TouchableOpacity
          style={[styles.button, metric === 'totalTokenUsed' && styles.buttonActive]}
          onPress={() => setMetric('totalTokenUsed')}
        >
          <Text
            style={[styles.buttonText, metric === 'totalTokenUsed' && styles.buttonTextActive]}
          >
            Token usati
          </Text>
        </TouchableOpacity>
      </View>

      <HeatmapComponent />
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  container: {
    backgroundColor: '#E6F0FA',
  },
  contentContainer: {
    paddingVertical: 40,
    paddingHorizontal: 16,
  },
  loadingContainer: {
    flex: 1,
    backgroundColor: '#E6F0FA',
    justifyContent: 'center',
    alignItems: 'center',
  },
  header: {
    fontSize: 26,
    fontWeight: '700',
    color: '#003366',
    textAlign: 'center',
    marginBottom: 24,
  },
  card: {
    backgroundColor: '#ffffff',
    borderRadius: 16,
    padding: 16,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.1,
    shadowRadius: 8,
    elevation: 3,
    marginBottom: 32,
  },
  chart: {
    borderRadius: 16,
  },
  buttonContainer: {
    flexDirection: 'row',
    justifyContent: 'space-around',
    marginBottom: 40,
  },
  button: {
    flex: 1,
    marginHorizontal: 8,
    paddingVertical: 12,
    borderRadius: 12,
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
  yAxisContainer: {
  justifyContent: 'space-between',
  alignItems: 'flex-end',
  paddingRight: 4,
  paddingVertical: 8,
},
yAxisText: {
  fontSize: 10,
  color: '#003366',
  marginVertical: 6,
},
});