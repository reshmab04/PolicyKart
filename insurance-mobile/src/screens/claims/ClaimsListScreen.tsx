import React, { useState, useEffect } from 'react';
import { View, Text, StyleSheet, FlatList, TouchableOpacity, ActivityIndicator, RefreshControl } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { Colors, Spacing, FontSize, BorderRadius } from '../../constants/theme';
import api from '../../services/api';

interface Claim {
  id: number;
  claimNumber: string;
  policyNumber: string;
  claimType: string;
  status: string;
  claimAmount: number;
  filedDate: string;
}

const statusColors: Record<string, { bg: string; text: string }> = {
  FILED: { bg: Colors.accentLight, text: Colors.accent },
  UNDER_INVESTIGATION: { bg: Colors.warningLight, text: Colors.warning },
  APPROVED: { bg: Colors.successLight, text: Colors.success },
  REJECTED: { bg: Colors.dangerLight, text: Colors.danger },
  SETTLED: { bg: Colors.successLight, text: Colors.success },
  PENDING: { bg: Colors.warningLight, text: Colors.warning },
};

export default function ClaimsListScreen() {
  const [claims, setClaims] = useState<Claim[]>([]);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);

  const fetchClaims = async () => {
    try {
      const res = await api.get('/claims', { params: { page: 0, size: 20 } });
      setClaims(res.data?.data?.content ?? []);
    } catch {} finally {
      setLoading(false);
      setRefreshing(false);
    }
  };

  useEffect(() => { fetchClaims(); }, []);

  const onRefresh = () => { setRefreshing(true); fetchClaims(); };

  const formatCurrency = (n: number) =>
    '₹' + n.toLocaleString('en-IN', { maximumFractionDigits: 0 });

  const renderItem = ({ item }: { item: Claim }) => {
    const sc = statusColors[item.status] || statusColors.PENDING;
    return (
      <View style={styles.card}>
        <View style={styles.cardTop}>
          <View style={[styles.iconWrap, { backgroundColor: Colors.dangerLight }]}>
            <Ionicons name="clipboard" size={18} color={Colors.danger} />
          </View>
          <View style={{ flex: 1, marginLeft: Spacing.md }}>
            <Text style={styles.claimNum}>{item.claimNumber}</Text>
            <Text style={styles.policyRef}>Policy: {item.policyNumber}</Text>
          </View>
          <View style={[styles.badge, { backgroundColor: sc.bg }]}>
            <Text style={[styles.badgeText, { color: sc.text }]}>{item.status.replace('_', ' ')}</Text>
          </View>
        </View>
        <View style={styles.cardBottom}>
          <View style={styles.meta}>
            <Ionicons name="calendar-outline" size={13} color={Colors.textMuted} />
            <Text style={styles.metaText}>{item.filedDate}</Text>
          </View>
          <Text style={styles.amount}>{formatCurrency(item.claimAmount)}</Text>
        </View>
      </View>
    );
  };

  if (loading) {
    return <View style={styles.center}><ActivityIndicator size="large" color={Colors.accent} /></View>;
  }

  return (
    <View style={styles.container}>
      <FlatList
        data={claims}
        keyExtractor={(item) => item.id.toString()}
        renderItem={renderItem}
        contentContainerStyle={styles.list}
        refreshControl={<RefreshControl refreshing={refreshing} onRefresh={onRefresh} tintColor={Colors.accent} />}
        ListEmptyComponent={
          <View style={styles.empty}>
            <Ionicons name="clipboard-outline" size={48} color={Colors.textMuted} />
            <Text style={styles.emptyText}>No claims found</Text>
          </View>
        }
      />
    </View>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: Colors.background },
  center: { flex: 1, alignItems: 'center', justifyContent: 'center' },
  list: { padding: Spacing.lg },
  card: {
    backgroundColor: Colors.surface, borderRadius: BorderRadius.md, padding: Spacing.lg,
    marginBottom: Spacing.md, shadowColor: '#000', shadowOffset: { width: 0, height: 1 },
    shadowOpacity: 0.05, shadowRadius: 4, elevation: 2,
  },
  cardTop: { flexDirection: 'row', alignItems: 'center' },
  iconWrap: { width: 36, height: 36, borderRadius: BorderRadius.sm, alignItems: 'center', justifyContent: 'center' },
  claimNum: { fontSize: FontSize.md, fontWeight: '600', color: Colors.text },
  policyRef: { fontSize: FontSize.xs, color: Colors.textMuted, marginTop: 1 },
  badge: { paddingHorizontal: Spacing.sm, paddingVertical: 3, borderRadius: BorderRadius.full },
  badgeText: { fontSize: 10, fontWeight: '600', textTransform: 'uppercase' },
  cardBottom: {
    flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center',
    marginTop: Spacing.md, paddingTop: Spacing.md, borderTopWidth: 1, borderTopColor: Colors.border,
  },
  meta: { flexDirection: 'row', alignItems: 'center', gap: Spacing.xs },
  metaText: { fontSize: FontSize.xs, color: Colors.textMuted },
  amount: { fontSize: FontSize.md, fontWeight: '700', color: Colors.text },
  empty: { alignItems: 'center', paddingTop: 80 },
  emptyText: { fontSize: FontSize.md, color: Colors.textMuted, marginTop: Spacing.md },
});
