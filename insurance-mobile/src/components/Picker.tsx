import React from 'react';
import { View, Text, TouchableOpacity, StyleSheet } from 'react-native';
import { Colors, Spacing, FontSize, BorderRadius } from '../constants/theme';

interface PickerProps {
  options: { label: string; value: string }[];
  selected: string;
  onChange: (value: string) => void;
}

export function Picker({ options, selected, onChange }: PickerProps) {
  return (
    <View style={styles.row}>
      {options.map((o) => (
        <TouchableOpacity
          key={o.value}
          style={[styles.chip, selected === o.value && styles.chipActive]}
          onPress={() => onChange(o.value)}
        >
          <Text style={[styles.text, selected === o.value && styles.textActive]}>
            {o.label}
          </Text>
        </TouchableOpacity>
      ))}
    </View>
  );
}

const styles = StyleSheet.create({
  row: { flexDirection: 'row', flexWrap: 'wrap', gap: Spacing.sm },
  chip: {
    paddingHorizontal: Spacing.md, paddingVertical: Spacing.sm,
    borderRadius: BorderRadius.full, borderWidth: 1, borderColor: Colors.border,
  },
  chipActive: { backgroundColor: Colors.primary, borderColor: Colors.primary },
  text: { fontSize: FontSize.sm, color: Colors.textSecondary },
  textActive: { color: Colors.white, fontWeight: '600' },
});
