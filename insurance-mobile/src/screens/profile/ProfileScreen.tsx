import React from 'react';
import { View, Text, StyleSheet, TouchableOpacity, Alert } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { useAuth } from '../../contexts/AuthContext';
import { Colors, Spacing, FontSize, BorderRadius } from '../../constants/theme';

export default function ProfileScreen() {
  const { user, logout } = useAuth();

  const handleLogout = () => {
    Alert.alert('Sign Out', 'Are you sure you want to sign out?', [
      { text: 'Cancel', style: 'cancel' },
      { text: 'Sign Out', style: 'destructive', onPress: logout },
    ]);
  };

  const initials = (user?.firstName?.[0] ?? '') + (user?.lastName?.[0] ?? '');

  const menuItems = [
    { icon: 'person-outline', label: 'Personal Information', subtitle: 'View your profile details' },
    { icon: 'notifications-outline', label: 'Notifications', subtitle: 'Manage notification preferences' },
    { icon: 'shield-outline', label: 'Security', subtitle: 'Password and authentication' },
    { icon: 'help-circle-outline', label: 'Help & Support', subtitle: 'FAQs and contact support' },
    { icon: 'information-circle-outline', label: 'About', subtitle: 'App version and legal' },
  ];

  return (
    <View style={styles.container}>
      <View style={styles.header}>
        <View style={styles.avatar}>
          <Text style={styles.avatarText}>{initials}</Text>
        </View>
        <Text style={styles.name}>{user?.firstName} {user?.lastName}</Text>
        <Text style={styles.email}>{user?.email}</Text>
        <View style={styles.roleBadge}>
          <Text style={styles.roleText}>{user?.role?.replace('_', ' ')}</Text>
        </View>
      </View>

      <View style={styles.menu}>
        {menuItems.map((item, i) => (
          <TouchableOpacity key={i} style={styles.menuItem} activeOpacity={0.7}>
            <View style={styles.menuIcon}>
              <Ionicons name={item.icon as any} size={20} color={Colors.textSecondary} />
            </View>
            <View style={styles.menuContent}>
              <Text style={styles.menuLabel}>{item.label}</Text>
              <Text style={styles.menuSub}>{item.subtitle}</Text>
            </View>
            <Ionicons name="chevron-forward" size={16} color={Colors.textMuted} />
          </TouchableOpacity>
        ))}
      </View>

      <TouchableOpacity style={styles.logoutBtn} onPress={handleLogout}>
        <Ionicons name="log-out-outline" size={20} color={Colors.danger} />
        <Text style={styles.logoutText}>Sign Out</Text>
      </TouchableOpacity>

      <Text style={styles.version}>PolicyKart Mobile v1.0.0</Text>
    </View>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: Colors.background },
  header: {
    alignItems: 'center', paddingTop: 60, paddingBottom: Spacing.xxl,
    backgroundColor: Colors.surface, borderBottomWidth: 1, borderBottomColor: Colors.border,
  },
  avatar: {
    width: 72, height: 72, borderRadius: 36, backgroundColor: Colors.accentLight,
    alignItems: 'center', justifyContent: 'center', marginBottom: Spacing.md,
  },
  avatarText: { fontSize: FontSize.xxl, fontWeight: '700', color: Colors.accent },
  name: { fontSize: FontSize.lg, fontWeight: '700', color: Colors.text },
  email: { fontSize: FontSize.sm, color: Colors.textSecondary, marginTop: 2 },
  roleBadge: {
    marginTop: Spacing.md, paddingHorizontal: Spacing.lg, paddingVertical: Spacing.xs,
    borderRadius: BorderRadius.full, backgroundColor: Colors.accentLight,
  },
  roleText: { fontSize: FontSize.xs, fontWeight: '600', color: Colors.accent, textTransform: 'capitalize' },
  menu: { marginTop: Spacing.lg, backgroundColor: Colors.surface, borderTopWidth: 1, borderBottomWidth: 1, borderColor: Colors.border },
  menuItem: {
    flexDirection: 'row', alignItems: 'center', paddingVertical: Spacing.lg,
    paddingHorizontal: Spacing.xl, borderBottomWidth: 1, borderBottomColor: Colors.border,
  },
  menuIcon: { width: 36, height: 36, borderRadius: 18, backgroundColor: Colors.surfaceAlt, alignItems: 'center', justifyContent: 'center' },
  menuContent: { flex: 1, marginLeft: Spacing.md },
  menuLabel: { fontSize: FontSize.md, fontWeight: '500', color: Colors.text },
  menuSub: { fontSize: FontSize.xs, color: Colors.textMuted, marginTop: 1 },
  logoutBtn: {
    flexDirection: 'row', alignItems: 'center', justifyContent: 'center', gap: Spacing.sm,
    marginHorizontal: Spacing.xl, marginTop: Spacing.xxl, paddingVertical: Spacing.lg,
    borderRadius: BorderRadius.sm, borderWidth: 1, borderColor: Colors.danger + '30',
    backgroundColor: Colors.dangerLight,
  },
  logoutText: { fontSize: FontSize.md, fontWeight: '600', color: Colors.danger },
  version: { textAlign: 'center', fontSize: FontSize.xs, color: Colors.textMuted, marginTop: Spacing.xl },
});
