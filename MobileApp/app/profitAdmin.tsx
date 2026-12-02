import { TransactionModal } from '@/components/transactionModal';
import { TransactionDTO } from '@/components/types';
import { ENV } from '@/config/env';
import AsyncStorage from '@react-native-async-storage/async-storage';
import React, { useEffect, useState } from 'react';
import {
    ActivityIndicator,
    Alert,
    SafeAreaView,
    ScrollView,
    StyleSheet,
    Text,
    TouchableOpacity,
    View,
} from 'react-native';
import { LineChart } from 'react-native-chart-kit';

export default function ProfitAdminScreen() {
  const [transactions, setTransactions] = useState<TransactionDTO[]>([]);
  const [loading, setLoading] = useState(false);
  const [modalVisible, setModalVisible] = useState(false);
  const [totalAmount, setTotalAmount] = useState<number>(0);
  const [chartFilter, setChartFilter] = useState<'day' | 'week' | 'month' | 'year'>('week');

  useEffect(() => {
    fetchAdminProfits();
  }, []);

  const fetchAdminProfits = async () => {
    try {
      setLoading(true);
      const jwt = await AsyncStorage.getItem('authToken');
      const res = await fetch(
        `${ENV.invokeUrl}/api/payment/transaction/getAdminProfit`,
        {
          headers: {
            Authorization: `Bearer ${jwt}`,
          },
        }
      );

      if (!res.ok) {
        throw new Error(`Errore nel recupero: ${res.status}`);
      }

      const { transactionList } = (await res.json()) as {
        transactionList: TransactionDTO[];
      };

      const sorted = transactionList
        .sort((a, b) => new Date(b.updatedAt).getTime() - new Date(a.updatedAt).getTime())
        .slice(0, 20)
        .map(tx => ({
          ...tx,
          net: parseFloat(
            (tx.amount * (1 - (globalThis as any).commissionRate || 0)).toFixed(2)
          ),
        }));

      const total = sorted.reduce((sum, tx) => sum + tx.amount, 0);

      setTransactions(sorted);
      setTotalAmount(parseFloat(total.toFixed(2)));
    } catch (error) {
      console.error('Errore fetch profitti admin:', error);
      Alert.alert('Errore', 'Impossibile recuperare i guadagni');
    } finally {
      setLoading(false);
    }
  };

  const getFilteredTransactions = () => {
    const now = new Date();
    return transactions.filter(tx => {
      const txDate = new Date(tx.updatedAt);
      switch (chartFilter) {
        case 'day':
          return txDate.toDateString() === now.toDateString();
        case 'week':
          return txDate > new Date(now.setDate(now.getDate() - 7));
        case 'month':
          return txDate > new Date(now.setMonth(now.getMonth() - 1));
        case 'year':
          return txDate > new Date(now.setFullYear(now.getFullYear() - 1));
        default:
          return true;
      }
    });

  };

    const filteredTransactions = getFilteredTransactions().filter(
    tx => typeof tx.amount === 'number' && !isNaN(tx.amount) && isFinite(tx.amount)
    );

    const chartLabels = filteredTransactions.map(tx =>
    new Date(tx.updatedAt).toLocaleDateString('it-IT', {
        day: '2-digit',
        month: '2-digit',
    })
    );

    const chartData = filteredTransactions.map(tx => tx.amount);

  return (
    <SafeAreaView style={styles.safeArea}>
      <ScrollView contentContainerStyle={styles.container}>
        <Text style={styles.title}>Report Guadagni</Text>

        {totalAmount > 0 && (
          <View style={styles.card}>
            <Text style={styles.cardTitle}>Totale guadagni</Text>
            <Text style={styles.cardValue}>€ {totalAmount.toFixed(2)}</Text>
          </View>
        )}

        <TouchableOpacity style={styles.button} onPress={() => setModalVisible(true)}>
          {loading ? (
            <ActivityIndicator color="#fff" />
          ) : (
            <Text style={styles.buttonText}>Apri dettagli transazioni</Text>
          )}
        </TouchableOpacity>

        <TransactionModal
          visible={modalVisible}
          transactions={transactions}
          loading={loading}
          onClose={() => setModalVisible(false)}
        />

        <View style={styles.chartContainer}>
          <ScrollView
            horizontal
            showsHorizontalScrollIndicator={false}
            contentContainerStyle={styles.filterRowScroll}
            >
            {['day', 'week', 'month', 'year'].map(filter => (
                <TouchableOpacity
                key={filter}
                onPress={() => setChartFilter(filter as any)}
                style={[
                    styles.filterButton,
                    chartFilter === filter && styles.filterButtonActive,
                ]}
                >
                <Text
                    style={[
                    styles.filterText,
                    chartFilter === filter && styles.filterTextActive,
                    ]}
                >
                    {filter === 'day'
                    ? 'Giorno'
                    : filter === 'week'
                    ? 'Settimana'
                    : filter === 'month'
                    ? 'Mese'
                    : 'Anno'}
                </Text>
                </TouchableOpacity>
            ))}
</ScrollView>

          <Text style={styles.chartTitle}>Andamento Guadagni</Text>

          {chartData.length === 0 ? (
            <Text style={{ textAlign: 'center', color: '#6B7280' }}>
                Nessun dato disponibile per il periodo selezionato.
            </Text>
            ) : (
            <ScrollView horizontal>
                <LineChart
                data={{
                    labels: chartLabels,
                    datasets: [{ data: chartData }],
                }}
                width={600}
                height={220}
                chartConfig={{
                    backgroundColor: '#E6F0FA',
                    backgroundGradientFrom: '#E6F0FA',
                    backgroundGradientTo: '#E6F0FA',
                    decimalPlaces: 2,
                    color: () => '#1E3A8A',
                    labelColor: () => '#6B7280',
                    propsForDots: {
                    r: '4',
                    strokeWidth: '2',
                    stroke: '#1E3A8A',
                    },
                }}
                bezier
                style={{
                    borderRadius: 12,
                    marginTop: 16,
                }}
                />
            </ScrollView>
            )}
        </View>
      </ScrollView>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  safeArea: {
    flex: 1,
    backgroundColor: '#E6F0FA',
  },
  container: {
    padding: 24,
    alignItems: 'center',
    justifyContent: 'center',
  },
  title: {
    fontSize: 26,
    fontWeight: '700',
    color: '#1E3A8A',
    marginBottom: 32,
    textAlign: 'center',
  },
  card: {
    backgroundColor: '#fff',
    width: '100%',
    padding: 20,
    borderRadius: 16,
    shadowColor: '#000',
    shadowOpacity: 0.05,
    shadowOffset: { width: 0, height: 2 },
    shadowRadius: 10,
    elevation: 3,
    marginBottom: 32,
    alignItems: 'center',
  },
  cardTitle: {
    fontSize: 16,
    color: '#6B7280',
    marginBottom: 4,
  },
  cardValue: {
    fontSize: 24,
    fontWeight: 'bold',
    color: '#10B981',
  },
  button: {
    backgroundColor: '#1E3A8A',
    paddingVertical: 16,
    paddingHorizontal: 32,
    borderRadius: 12,
    alignItems: 'center',
    shadowColor: '#000',
    shadowOpacity: 0.1,
    shadowOffset: { width: 0, height: 4 },
    shadowRadius: 6,
    elevation: 2,
  },
  buttonText: {
    color: '#fff',
    fontSize: 16,
    fontWeight: '600',
  },
  chartContainer: {
    width: '100%',
    marginTop: 32,
    backgroundColor: '#fff',
    borderRadius: 16,
    padding: 16,
    shadowColor: '#000',
    shadowOpacity: 0.05,
    shadowOffset: { width: 0, height: 2 },
    shadowRadius: 6,
    elevation: 2,
  },
  filterRow: {
    flexDirection: 'row',
    justifyContent: 'space-around',
    marginBottom: 12,
  },
  filterButton: {
    paddingVertical: 6,
    paddingHorizontal: 14,
    borderRadius: 8,
    backgroundColor: '#F3F4F6',
  },
  filterButtonActive: {
    backgroundColor: '#1E3A8A',
  },
  filterText: {
    color: '#1E3A8A',
    fontWeight: '500',
  },
  filterTextActive: {
    color: '#fff',
  },
  chartTitle: {
    fontSize: 16,
    fontWeight: '600',
    color: '#1E3A8A',
    paddingTop:10,
    textAlign: 'center',
  },
  filterRowScroll: {
  paddingHorizontal: 4,
  gap: 8,
},
});