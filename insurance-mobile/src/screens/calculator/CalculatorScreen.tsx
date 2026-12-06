import React, { useState } from 'react';
import {
  View, Text, StyleSheet, ScrollView, TouchableOpacity, ActivityIndicator, Alert,
} from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { Colors, Spacing, FontSize, BorderRadius } from '../../constants/theme';
import api from '../../services/api';
import { Picker } from '../../components/Picker';

interface Breakdown {
  productName: string;
  basePremium: number;
  ageLoading: number;
  riskLoading: number;
  riderPremium: number;
  addOnCharges: number;
  discount: number;
  subtotal: number;
  taxPercentage: number;
  taxAmount: number;
  finalPremium: number;
}

const CATEGORIES = [
  { label: 'Term Life', value: 'TERM' },
  { label: 'Whole Life', value: 'LIFE' },
  { label: 'Health', value: 'HEALTH' },
  { label: 'Motor', value: 'MOTOR' },
  { label: 'Travel', value: 'TRAVEL' },
];

export default function CalculatorScreen() {
  const [category, setCategory] = useState('TERM');
  const [age, setAge] = useState(30);
  const [coverage, setCoverage] = useState(1000000);
  const [duration, setDuration] = useState(5);
  const [loading, setLoading] = useState(false);
  const [breakdown, setBreakdown] = useState<Breakdown | null>(null);

  const formatCurrency = (n: number) =>
    '₹' + n.toLocaleString('en-IN', { maximumFractionDigits: 2 });

  const handleCalculate = async () => {
    setLoading(true);
    setBreakdown(null);
    try {
      const prodRes = await api.get('/products', { params: { category } });
      const products = prodRes.data?.data;
      if (!products?.length) {
        Alert.alert('Error', 'No products available for this category');
        return;
      }
      const res = await api.get(`/products/${products[0].id}/calculate-premium`, {
        params: { customerAge: age, coverageAmount: coverage, policyDuration: duration, hasRiders: false, hasAddOns: false },
      });
      setBreakdown(res.data?.data);
    } catch {
      Alert.alert('Error', 'Failed to calculate premium');
    } finally {
      setLoading(false);
    }
  };

  return (
    <ScrollView style={styles.container} contentContainerStyle={styles.content}>
      <View style={styles.card}>
        <Text style={styles.cardTitle}>Insurance Type</Text>
        <View style={styles.chipRow}>
          {CATEGORIES.map((c) => (
            <TouchableOpacity
              key={c.value}
              style={[styles.chip, category === c.value && styles.chipActive]}
              onPress={() => { setCategory(c.value); setBreakdown(null); }}
            >
              <Text style={[styles.chipText, category === c.value && styles.chipTextActive]}>
                {c.label}
              </Text>
            </TouchableOpacity>
          ))}
        </View>

        <SliderField label="Your Age" value={age} min={18} max={65} unit=" years" onChange={(v) => { setAge(v); setBreakdown(null); }} />
        <SliderField
          label="Coverage"
          value={coverage}
          min={100000}
          max={10000000}
          step={100000}
          format={(v) => '₹' + (v >= 100000 ? (v / 100000).toFixed(0) + 'L' : v.toLocaleString('en-IN'))}
          onChange={(v) => { setCoverage(v); setBreakdown(null); }}
        />
        <SliderField label="Duration" value={duration} min={1} max={30} unit=" yrs" onChange={(v) => { setDuration(v); setBreakdown(null); }} />

        <TouchableOpacity style={styles.calcBtn} onPress={handleCalculate} disabled={loading}>
          {loading ? (
            <ActivityIndicator color={Colors.white} />
          ) : (
            <>
              <Ionicons name="calculator" size={18} color={Colors.white} />
              <Text style={styles.calcBtnText}>Calculate Premium</Text>
            </>
          )}
        </TouchableOpacity>
      </View>

      {breakdown && (
        <View style={styles.resultCard}>
          <Text style={styles.resultTitle}>Premium Breakdown</Text>
          <Text style={styles.resultProduct}>{breakdown.productName}</Text>

          <Row label="Base Premium" value={formatCurrency(breakdown.basePremium)} />
          <Row label="Age Loading" value={formatCurrency(breakdown.ageLoading)} />
          <Row label="Risk Loading" value={formatCurrency(breakdown.riskLoading)} />
          {breakdown.discount > 0 && (
            <Row label="Discount" value={'-' + formatCurrency(breakdown.discount)} isGreen />
          )}
          <View style={styles.divider} />
          <Row label="Subtotal" value={formatCurrency(breakdown.subtotal)} bold />
          <Row label={`Tax (${breakdown.taxPercentage}%)`} value={formatCurrency(breakdown.taxAmount)} />
          <View style={styles.divider} />

          <View style={styles.totalRow}>
            <Text style={styles.totalLabel}>Annual Premium</Text>
            <Text style={styles.totalValue}>{formatCurrency(breakdown.finalPremium)}</Text>
          </View>
          <Text style={styles.monthlyNote}>
            ~ {formatCurrency(Math.round(breakdown.finalPremium / 12))}/month
          </Text>
        </View>
      )}
    </ScrollView>
  );
}

function SliderField({ label, value, min, max, step = 1, unit = '', format, onChange }: {
  label: string; value: number; min: number; max: number; step?: number; unit?: string;
  format?: (v: number) => string; onChange: (v: number) => void;
}) {
  const display = format ? format(value) : `${value}${unit}`;
  return (
    <View style={sfStyles.field}>
      <View style={sfStyles.row}>
        <Text style={sfStyles.label}>{label}</Text>
        <Text style={sfStyles.value}>{display}</Text>
      </View>
      <View style={sfStyles.sliderRow}>
        <TouchableOpacity onPress={() => onChange(Math.max(min, value - step))} style={sfStyles.stepBtn}>
          <Ionicons name="remove" size={16} color={Colors.textSecondary} />
        </TouchableOpacity>
        <View style={sfStyles.trackWrap}>
          <View style={sfStyles.track} />
          <View style={[sfStyles.trackFill, { width: `${((value - min) / (max - min)) * 100}%` }]} />
        </View>
        <TouchableOpacity onPress={() => onChange(Math.min(max, value + step))} style={sfStyles.stepBtn}>
          <Ionicons name="add" size={16} color={Colors.textSecondary} />
        </TouchableOpacity>
      </View>
    </View>
  );
}

function Row({ label, value, bold, isGreen }: { label: string; value: string; bold?: boolean; isGreen?: boolean }) {
  return (
    <View style={rowStyles.row}>
      <Text style={[rowStyles.label, bold && rowStyles.bold]}>{label}</Text>
      <Text style={[rowStyles.value, bold && rowStyles.bold, isGreen && { color: Colors.success }]}>{value}</Text>
    </View>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: Colors.background },
  content: { padding: Spacing.lg },
  card: {
    backgroundColor: Colors.surface, borderRadius: BorderRadius.md, padding: Spacing.xl,
    shadowColor: '#000', shadowOffset: { width: 0, height: 1 }, shadowOpacity: 0.05, shadowRadius: 4, elevation: 2,
  },
  cardTitle: { fontSize: FontSize.md, fontWeight: '600', color: Colors.text, marginBottom: Spacing.md },
  chipRow: { flexDirection: 'row', flexWrap: 'wrap', gap: Spacing.sm, marginBottom: Spacing.xl },
  chip: {
    paddingHorizontal: Spacing.md, paddingVertical: Spacing.sm, borderRadius: BorderRadius.full,
    borderWidth: 1, borderColor: Colors.border, backgroundColor: Colors.surface,
  },
  chipActive: { backgroundColor: Colors.primary, borderColor: Colors.primary },
  chipText: { fontSize: FontSize.sm, color: Colors.textSecondary },
  chipTextActive: { color: Colors.white, fontWeight: '600' },
  calcBtn: {
    flexDirection: 'row', alignItems: 'center', justifyContent: 'center', gap: Spacing.sm,
    backgroundColor: Colors.primary, borderRadius: BorderRadius.sm, height: 48, marginTop: Spacing.xl,
  },
  calcBtnText: { color: Colors.white, fontSize: FontSize.md, fontWeight: '600' },
  resultCard: {
    backgroundColor: Colors.surface, borderRadius: BorderRadius.md, padding: Spacing.xl, marginTop: Spacing.lg,
    shadowColor: '#000', shadowOffset: { width: 0, height: 1 }, shadowOpacity: 0.05, shadowRadius: 4, elevation: 2,
  },
  resultTitle: { fontSize: FontSize.lg, fontWeight: '700', color: Colors.text },
  resultProduct: { fontSize: FontSize.sm, color: Colors.textSecondary, marginBottom: Spacing.lg },
  divider: { height: 1, backgroundColor: Colors.border, marginVertical: Spacing.md },
  totalRow: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' },
  totalLabel: { fontSize: FontSize.md, fontWeight: '700', color: Colors.text },
  totalValue: { fontSize: FontSize.xl, fontWeight: '700', color: Colors.accent },
  monthlyNote: { fontSize: FontSize.xs, color: Colors.textMuted, textAlign: 'right', marginTop: 2 },
});

const sfStyles = StyleSheet.create({
  field: { marginBottom: Spacing.xl },
  row: { flexDirection: 'row', justifyContent: 'space-between', marginBottom: Spacing.sm },
  label: { fontSize: FontSize.sm, fontWeight: '500', color: Colors.text },
  value: { fontSize: FontSize.sm, fontWeight: '600', color: Colors.accent },
  sliderRow: { flexDirection: 'row', alignItems: 'center', gap: Spacing.sm },
  stepBtn: {
    width: 32, height: 32, borderRadius: 16, borderWidth: 1, borderColor: Colors.border,
    alignItems: 'center', justifyContent: 'center',
  },
  trackWrap: { flex: 1, height: 6, borderRadius: 3, position: 'relative' },
  track: { position: 'absolute', left: 0, right: 0, top: 0, bottom: 0, backgroundColor: Colors.surfaceAlt, borderRadius: 3 },
  trackFill: { position: 'absolute', left: 0, top: 0, bottom: 0, backgroundColor: Colors.accent, borderRadius: 3 },
});

const rowStyles = StyleSheet.create({
  row: { flexDirection: 'row', justifyContent: 'space-between', paddingVertical: Spacing.xs },
  label: { fontSize: FontSize.sm, color: Colors.textSecondary },
  value: { fontSize: FontSize.sm, color: Colors.text },
  bold: { fontWeight: '600', color: Colors.text },
});
