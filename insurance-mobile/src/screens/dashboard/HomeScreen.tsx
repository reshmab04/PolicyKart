import React, { useEffect, useState } from 'react';
import { View, Text, StyleSheet, ScrollView, TouchableOpacity, RefreshControl } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { useAuth } from '../../contexts/AuthContext';
import { Colors, Spacing, FontSize, BorderRadius } from '../../constants/theme';
import api from '../../services/api';

interface Stats {
  totalPolicies: number;
  activePolicies: number;
  totalCustomers: number;
  totalPremiumCollected: number;
  pendingClaims: number;
  claimsApproved: number;
  claimsRejected: number;
  claimsUnderInvestigation: number;
  settlementPending: number;
}

export default function HomeScreen({ navigation }: any) {
  const { user } = useAuth();
  const [stats, setStats] = useState<Stats | null>(null);
  const [refreshing, setRefreshing] = useState(false);

  const fetchStats = async () => {
    try {
      const res = await api.get('/dashboard/admin');
      setStats(res.data?.data);
    } catch {}
  };

  useEffect(() => { fetchStats(); }, []);

  const onRefresh = async () => {
    setRefreshing(true);
    await fetchStats();
    setRefreshing(false);
  };

  const formatCurrency = (n: number) =>
    '₹' + (n >= 100000 ? (n / 100000).toFixed(1) + 'L' : n.toLocaleString('en-IN'));

  const cards = [
    { label: 'Total Policies', value: stats?.totalPolicies ?? '-', icon: 'document-text', color: Colors.accent, bg: Colors.accentLight },
    { label: 'Active Policies', value: stats?.activePolicies ?? '-', icon: 'shield-checkmark', color: Colors.success, bg: Colors.successLight },
    { label: 'Customers', value: stats?.totalCustomers ?? '-', icon: 'people', color: Colors.warning, bg: Colors.warningLight },
    { label: 'Premium Collected', value: stats ? formatCurrency(stats.totalPremiumCollected) : '-', icon: 'wallet', color: Colors.accent, bg: Colors.accentLight },
  ];

  const quickActions = [
    { label: 'Policies', icon: 'document-text-outline', screen: 'Policies', color: Colors.accent },
    { label: 'Claims', icon: 'clipboard-outline', screen: 'Claims', color: Colors.danger },
    { label: 'Calculator', icon: 'calculator-outline', screen: 'Calculator', color: Colors.success },
    { label: 'Profile', icon: 'person-outline', screen: 'Profile', color: Colors.warning },
  ];

  return (
    <ScrollView
      style={styles.container}
      refreshControl={<RefreshControl refreshing={refreshing} onRefresh={onRefresh} tintColor={Colors.accent} />}
    >
      <View style={styles.headerBar}>
        <View>
          <Text style={styles.greeting}>Welcome back,</Text>
          <Text style={styles.name}>{user?.firstName || 'User'}</Text>
        </View>
        <TouchableOpacity style={styles.avatarCircle}>
          <Text style={styles.avatarText}>
            {(user?.firstName?.[0] ?? '') + (user?.lastName?.[0] ?? '')}
          </Text>
        </TouchableOpacity>
      </View>

      <View style={styles.roleBadge}>
        <Ionicons name="shield" size={12} color={Colors.accent} />
        <Text style={styles.roleText}>{user?.role?.replace('_', ' ')}</Text>
      </View>

      <View style={styles.statsGrid}>
        {cards.map((c, i) => (
          <View key={i} style={styles.statCard}>
            <View style={[styles.statIcon, { backgroundColor: c.bg }]}>
              <Ionicons name={c.icon as any} size={20} color={c.color} />
            </View>
            <Text style={styles.statValue}>{c.value}</Text>
            <Text style={styles.statLabel}>{c.label}</Text>
          </View>
        ))}
      </View>

      <Text style={styles.sectionTitle}>Quick Actions</Text>
      <View style={styles.actionsRow}>
        {quickActions.map((a, i) => (
          <TouchableOpacity key={i} style={styles.actionBtn} onPress={() => navigation.navigate(a.screen)}>
            <View style={[styles.actionIcon, { backgroundColor: a.color + '15' }]}>
              <Ionicons name={a.icon as any} size={22} color={a.color} />
            </View>
            <Text style={styles.actionLabel}>{a.label}</Text>
          </TouchableOpacity>
        ))}
      </View>

      {stats && (
        <View style={styles.summaryCard}>
          <Text style={styles.summaryTitle}>Claims Overview</Text>
          <View style={styles.summaryRow}>
            <View style={styles.summaryItem}>
              <Text style={styles.summaryValue}>{stats.pendingClaims}</Text>
              <Text style={styles.summaryLabel}>Pending</Text>
            </View>
            <View style={styles.summaryDivider} />
            <View style={styles.summaryItem}>
              <Text style={styles.summaryValue}>{stats.claimsApproved}</Text>
              <Text style={styles.summaryLabel}>Approved</Text>
            </View>
            <View style={styles.summaryDivider} />
            <View style={styles.summaryItem}>
              <Text style={[styles.summaryValue, { color: Colors.success }]}>
                {stats.settlementPending}
              </Text>
              <Text style={styles.summaryLabel}>To Settle</Text>
            </View>
          </View>
        </View>
      )}

      <View style={{ height: Spacing.xxxl }} />
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: Colors.background },
  headerBar: {
    flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center',
    paddingHorizontal: Spacing.xl, paddingTop: Spacing.xxxl + 20, paddingBottom: Spacing.lg,
    backgroundColor: Colors.primary,
  },
  greeting: { fontSize: FontSize.sm, color: 'rgba(255,255,255,0.7)' },
  name: { fontSize: FontSize.xl, fontWeight: '700', color: Colors.white, marginTop: 2 },
  avatarCircle: {
    width: 44, height: 44, borderRadius: 22, backgroundColor: 'rgba(255,255,255,0.15)',
    alignItems: 'center', justifyContent: 'center',
  },
  avatarText: { fontSize: FontSize.md, fontWeight: '600', color: Colors.white },
  roleBadge: {
    flexDirection: 'row', alignItems: 'center', gap: Spacing.xs,
    backgroundColor: Colors.primary, paddingHorizontal: Spacing.xl,
    paddingBottom: Spacing.lg, borderBottomLeftRadius: BorderRadius.xl,
    borderBottomRightRadius: BorderRadius.xl,
  },
  roleText: { fontSize: FontSize.xs, color: 'rgba(255,255,255,0.7)', textTransform: 'capitalize' },
  statsGrid: {
    flexDirection: 'row', flexWrap: 'wrap', paddingHorizontal: Spacing.lg,
    marginTop: -Spacing.md, gap: Spacing.md,
  },
  statCard: {
    width: '47%', backgroundColor: Colors.surface, borderRadius: BorderRadius.md,
    padding: Spacing.lg, shadowColor: '#000', shadowOffset: { width: 0, height: 1 },
    shadowOpacity: 0.05, shadowRadius: 4, elevation: 2,
  },
  statIcon: {
    width: 40, height: 40, borderRadius: BorderRadius.sm, alignItems: 'center',
    justifyContent: 'center', marginBottom: Spacing.md,
  },
  statValue: { fontSize: FontSize.xl, fontWeight: '700', color: Colors.text },
  statLabel: { fontSize: FontSize.xs, color: Colors.textSecondary, marginTop: 2 },
  sectionTitle: {
    fontSize: FontSize.md, fontWeight: '600', color: Colors.text,
    paddingHorizontal: Spacing.xl, marginTop: Spacing.xxl, marginBottom: Spacing.md,
  },
  actionsRow: {
    flexDirection: 'row', paddingHorizontal: Spacing.lg, gap: Spacing.md,
  },
  actionBtn: { flex: 1, alignItems: 'center' },
  actionIcon: {
    width: 52, height: 52, borderRadius: BorderRadius.md, alignItems: 'center',
    justifyContent: 'center', marginBottom: Spacing.sm,
  },
  actionLabel: { fontSize: FontSize.xs, fontWeight: '500', color: Colors.textSecondary },
  summaryCard: {
    marginHorizontal: Spacing.lg, marginTop: Spacing.xxl, backgroundColor: Colors.surface,
    borderRadius: BorderRadius.md, padding: Spacing.xl, shadowColor: '#000',
    shadowOffset: { width: 0, height: 1 }, shadowOpacity: 0.05, shadowRadius: 4, elevation: 2,
  },
  summaryTitle: { fontSize: FontSize.md, fontWeight: '600', color: Colors.text, marginBottom: Spacing.lg },
  summaryRow: { flexDirection: 'row', alignItems: 'center' },
  summaryItem: { flex: 1, alignItems: 'center' },
  summaryValue: { fontSize: FontSize.xxl, fontWeight: '700', color: Colors.text },
  summaryLabel: { fontSize: FontSize.xs, color: Colors.textSecondary, marginTop: 2 },
  summaryDivider: { width: 1, height: 40, backgroundColor: Colors.border },
});
