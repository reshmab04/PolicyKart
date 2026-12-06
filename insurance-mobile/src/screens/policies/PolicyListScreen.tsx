import React, { useState } from 'react';
import { View, Text, StyleSheet, FlatList, TouchableOpacity, ActivityIndicator, RefreshControl } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { Colors, Spacing, FontSize, BorderRadius } from '../../constants/theme';
import api from '../../services/api';

interface Policy {
  id: number;
  policyNumber: string;
  productName: string;
  status: string;
  startDate: string;
  endDate: string;
  premiumAmount: number;
  coverageAmount: number;
}

const statusColors: Record<string, { bg: string; text: string }> = {
  ACTIVE: { bg: Colors.successLight, text: Colors.success },
  LAPSED: { bg: Colors.dangerLight, text: Colors.danger },
  EXPIRED: { bg: '#f1f5f9', text: Colors.textMuted },
  PENDING: { bg: Colors.warningLight, text: Colors.warning },
};

export default function PolicyListScreen({ navigation }: any) {
  const [policies, setPolicies] = useState<Policy[]>([]);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [page, setPage] = useState(0);
  const [hasMore, setHasMore] = useState(true);

  const fetchPolicies = async (p = 0, refresh = false) => {
    try {
      const res = await api.get('/policies', { params: { page: p, size: 15 } });
      const content = res.data?.data?.content ?? [];
      const totalPages = res.data?.data?.totalPages ?? 1;
      setPolicies(refresh ? content : [...policies, ...content]);
      setHasMore(p + 1 < totalPages);
      setPage(p);
    } catch {} finally {
      setLoading(false);
      setRefreshing(false);
    }
  };

  React.useEffect(() => { fetchPolicies(); }, []);

  const onRefresh = () => { setRefreshing(true); fetchPolicies(0, true); };

  const formatCurrency = (n: number) =>
    '₹' + n.toLocaleString('en-IN', { maximumFractionDigits: 0 });

  const renderItem = ({ item }: { item: Policy }) => {
    const sc = statusColors[item.status] || statusColors.PENDING;
    return (
      <TouchableOpacity style={styles.card} activeOpacity={0.7}>
        <View style={styles.cardTop}>
          <View style={{ flex: 1 }}>
            <Text style={styles.policyNum}>{item.policyNumber}</Text>
            <Text style={styles.productName}>{item.productName}</Text>
          </View>
          <View style={[styles.badge, { backgroundColor: sc.bg }]}>
            <Text style={[styles.badgeText, { color: sc.text }]}>{item.status}</Text>
          </View>
        </View>
        <View style={styles.cardDivider} />
        <View style={styles.cardBottom}>
          <View style={styles.cardMeta}>
            <Ionicons name="calendar-outline" size={14} color={Colors.textMuted} />
            <Text style={styles.metaText}>{item.startDate} — {item.endDate}</Text>
          </View>
          <View style={styles.cardAmounts}>
            <Text style={styles.premiumLabel}>Premium</Text>
            <Text style={styles.premiumValue}>{formatCurrency(item.premiumAmount)}</Text>
          </View>
        </View>
      </TouchableOpacity>
    );
  };

  if (loading) {
    return (
      <View style={styles.center}>
        <ActivityIndicator size="large" color={Colors.accent} />
      </View>
    );
  }

  return (
    <View style={styles.container}>
      <FlatList
        data={policies}
        keyExtractor={(item) => item.id.toString()}
        renderItem={renderItem}
        contentContainerStyle={styles.list}
        refreshControl={<RefreshControl refreshing={refreshing} onRefresh={onRefresh} tintColor={Colors.accent} />}
        onEndReached={() => hasMore && fetchPolicies(page + 1)}
        onEndReachedThreshold={0.3}
        ListEmptyComponent={
          <View style={styles.empty}>
            <Ionicons name="document-text-outline" size={48} color={Colors.textMuted} />
            <Text style={styles.emptyText}>No policies found</Text>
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
  cardTop: { flexDirection: 'row', alignItems: 'flex-start' },
  policyNum: { fontSize: FontSize.md, fontWeight: '600', color: Colors.text },
  productName: { fontSize: FontSize.sm, color: Colors.textSecondary, marginTop: 2 },
  badge: { paddingHorizontal: Spacing.md, paddingVertical: Spacing.xs, borderRadius: BorderRadius.full },
  badgeText: { fontSize: FontSize.xs, fontWeight: '600' },
  cardDivider: { height: 1, backgroundColor: Colors.border, marginVertical: Spacing.md },
  cardBottom: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'flex-end' },
  cardMeta: { flexDirection: 'row', alignItems: 'center', gap: Spacing.xs },
  metaText: { fontSize: FontSize.xs, color: Colors.textMuted },
  cardAmounts: { alignItems: 'flex-end' },
  premiumLabel: { fontSize: FontSize.xs, color: Colors.textMuted },
  premiumValue: { fontSize: FontSize.md, fontWeight: '600', color: Colors.accent },
  empty: { alignItems: 'center', paddingTop: 80 },
  emptyText: { fontSize: FontSize.md, color: Colors.textMuted, marginTop: Spacing.md },
});
