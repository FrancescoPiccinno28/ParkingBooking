import React from 'react';
import { Modal, StyleSheet, Text, TouchableOpacity, View } from 'react-native';
import DateTimePickerModal from 'react-native-modal-datetime-picker';

type Props = {
  visible: boolean;
  filterType: string[];
  timeFilter: Date | null;
  onClose: () => void;
  onReset: () => void;
  onApply: () => void;
  onSelectTime: () => void;
  onConfirmTime: (date: Date) => void;
  onCancelTime: () => void;
  toggleFilterType: (type: string) => void;
  isTimePickerVisible: boolean;
};

const FilterParkingModal: React.FC<Props> = ({
  visible,
  filterType,
  timeFilter,
  onClose,
  onReset,
  onApply,
  onSelectTime,
  onConfirmTime,
  onCancelTime,
  toggleFilterType,
  isTimePickerVisible,
}) => {
  return (
    <Modal visible={visible} transparent animationType="fade" onRequestClose={onClose}>
      <View style={styles.modalOverlay}>
        <View style={styles.filterModalContent}>
          {['ALL', 'CAR', 'MOTORBIKE', 'CAMION'].map((type) => (
            <TouchableOpacity
              key={type}
              style={[
                styles.filterOption,
                filterType.includes(type) && styles.filterOptionSelected,
              ]}
              onPress={() => toggleFilterType(type)}
            >
              <Text
                style={[
                  styles.filterOptionText,
                  filterType.includes(type) && styles.filterOptionTextSelected,
                ]}
              >
                {type === 'ALL' ? 'Tutti' : type}
              </Text>
            </TouchableOpacity>
          ))}
          <TouchableOpacity style={styles.timeButton} onPress={onSelectTime}>
         <Text style={styles.timeButtonText}>
            {timeFilter
                ? timeFilter.toLocaleString('it-IT', {
                    day: '2-digit',
                    month: '2-digit',
                    year: 'numeric',
                    hour: '2-digit',
                    minute: '2-digit',
                })
                : 'Seleziona data e ora'}
            </Text>
          </TouchableOpacity>
          <DateTimePickerModal
            isVisible={isTimePickerVisible}
            mode="datetime"
            onConfirm={onConfirmTime}
            onCancel={onCancelTime}
          />
          <TouchableOpacity style={styles.applyButton} onPress={onApply}>
            <Text style={styles.applyButtonText}>Applica filtro</Text>
          </TouchableOpacity>
          <TouchableOpacity style={styles.resetButton} onPress={onReset}>
            <Text style={styles.resetButtonText}>Reset</Text>
          </TouchableOpacity>
          <TouchableOpacity onPress={onClose}>
            <Text style={styles.closeFilterText}>Chiudi</Text>
          </TouchableOpacity>
        </View>
      </View>
    </Modal>
  );
};

export default FilterParkingModal;

const styles = StyleSheet.create({
  modalOverlay: {
    flex: 1,
    backgroundColor: 'rgba(0,0,0,0.5)',
    justifyContent: 'center',
    alignItems: 'center',
  },
  filterModalContent: {
    width: '85%',
    backgroundColor: '#fefefe',
    borderRadius: 16,
    padding: 24,
    alignItems: 'center',
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.2,
    shadowRadius: 8,
    elevation: 6,
  },
  filterOption: {
    paddingVertical: 12,
    paddingHorizontal: 20,
    width: '100%',
    marginVertical: 6,
    borderWidth: 1,
    borderColor: '#007AFF',
    borderRadius: 10,
    backgroundColor: '#fff',
  },
  filterOptionSelected: {
    backgroundColor: '#007AFF',
    borderColor: '#005bb5',
  },
  filterOptionText: {
    fontSize: 17,
    color: '#007AFF',
    textAlign: 'center',
    fontWeight: '500',
  },
  filterOptionTextSelected: {
    color: '#fff',
    fontWeight: '700',
  },
  timeButton: {
    marginTop: 20,
    borderWidth: 1,
    borderColor: '#ccc',
    borderRadius: 8,
    paddingVertical: 12,
    paddingHorizontal: 24,
    backgroundColor: '#f9f9f9',
  },
  timeButtonText: {
    fontSize: 16,
    color: '#007AFF',
    fontWeight: '500',
  },
  applyButton: {
    backgroundColor: '#28a745',
    paddingVertical: 12,
    paddingHorizontal: 28,
    borderRadius: 8,
    marginTop: 20,
  },
  applyButtonText: {
    color: '#fff',
    fontSize: 16,
    fontWeight: '600',
  },
  resetButton: {
    marginTop: 10,
    borderWidth: 1,
    borderColor: '#dc3545',
    backgroundColor: '#fff0f0',
    borderRadius: 8,
    paddingVertical: 12,
    paddingHorizontal: 28,
  },
  resetButtonText: {
    fontSize: 16,
    color: '#dc3545',
    fontWeight: '500',
  },
  closeFilterText: {
    marginTop: 20,
    fontSize: 15,
    color: '#555',
    textDecorationLine: 'underline',
  },
});