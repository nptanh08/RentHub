import React, { useState, useEffect, useMemo, useRef } from 'react';
import { 
  Building2, ShieldCheck, Users, BarChart3, 
  CheckCircle2, XCircle, Search, RefreshCw, Eye, 
  ArrowUpRight, Lock, Unlock, 
  MapPin, ChevronRight, Check, X,
  TrendingUp, Download, Sparkles, AlertCircle,
  Flag, EyeOff, ShieldAlert, Calendar, FileText,
  Receipt, Printer, ArrowLeftRight, Phone, Mail
} from 'lucide-react';
import { 
  refreshAllFromFirestore,
  subscribeRooms,
  subscribeLandlords,
  subscribeReports,
  subscribeUsers,
  subscribeAppointments,
  subscribeRentalRecords,
  subscribeMonthlyBills,
  approveRoomInFirestore,
  rejectRoomInFirestore,
  hideRoomInFirestore,
  confirmLandlordGuaranteeInFirestore,
  resolveReportInFirestore,
  toggleBanUserInFirestore,
  updateUserRoleInFirestore
} from './firebaseService';

export default function App() {
  const [activeTab, setActiveTab] = useState('moderation'); // moderation | reports | users | analytics
  const [moderationSubTab, setModerationSubTab] = useState('rooms'); // rooms | kyc_guarantee
  const [isRefreshing, setIsRefreshing] = useState(false);
  const [isFirebaseConnected, setIsFirebaseConnected] = useState(false);

  // Data States (100% lấy trực tiếp từ Firebase Cloud Firestore, không dùng localStorage/mockData)
  const [rooms, setRooms] = useState([]);
  const [landlords, setLandlords] = useState([]);
  const [reports, setReports] = useState([]);
  const [users, setUsers] = useState([]);
  const [appointments, setAppointments] = useState([]);
  const [rentalRecords, setRentalRecords] = useState([]);
  const [monthlyBills, setMonthlyBills] = useState([]);

  // Filter & Search States
  const [roomFilter, setRoomFilter] = useState('ALL');
  const [reportFilter, setReportFilter] = useState('PENDING'); // PENDING | PROCESSED | ALL
  const [userRoleFilter, setUserRoleFilter] = useState('ALL');
  const [userStatusFilter, setUserStatusFilter] = useState('ALL'); // ALL | ACTIVE | BANNED
  const [userSearch, setUserSearch] = useState('');
  const [selectedRoomModal, setSelectedRoomModal] = useState(null);
  const [rejectModalRoom, setRejectModalRoom] = useState(null);
  const [rejectReasonInput, setRejectReasonInput] = useState('');
  const [selectedUserModal, setSelectedUserModal] = useState(null);
  const [banModalUser, setBanModalUser] = useState(null);
  const [banReasonInput, setBanReasonInput] = useState('');
  const [toastMessage, setToastMessage] = useState(null);
  const [processingRoomId, setProcessingRoomId] = useState(null);
  const [processingReportId, setProcessingReportId] = useState(null);
  const [processingUserId, setProcessingUserId] = useState(null);

  // 1. KẾT NỐI REALTIME FIREBASE FIRESTORE (ZERO MOCK FALLBACK)
  const [currentTimeMs, setCurrentTimeMs] = useState(() => Date.now());
  const seenReportIdsRef = useRef(new Set());
  const reportsLoadedOnceRef = useRef(false);
  const toastTimerRef = useRef(null);

  const showToast = (msg, durationMs = 3500) => {
    setToastMessage(msg);
    if (toastTimerRef.current) clearTimeout(toastTimerRef.current);
    toastTimerRef.current = setTimeout(() => setToastMessage(null), durationMs);
  };

  useEffect(() => {
    const clockTimer = setInterval(() => setCurrentTimeMs(Date.now()), 60_000);
    // Dọn dẹp mọi dữ liệu cache cũ trong localStorage nếu còn tồn tại
    try {
      localStorage.removeItem('renthub_rooms');
      localStorage.removeItem('renthub_landlords');
      localStorage.removeItem('renthub_reports');
      localStorage.removeItem('renthub_users');
    } catch {
      // Ignore storage errors
    }

    const unsubRooms = subscribeRooms(data => {
      setRooms(Array.isArray(data) ? data : []);
    }, setIsFirebaseConnected);

    const unsubLandlords = subscribeLandlords(data => {
      setLandlords(Array.isArray(data) ? data : []);
    });

    const unsubReports = subscribeReports(data => {
      const list = Array.isArray(data) ? data : [];
      if (reportsLoadedOnceRef.current) {
        const newlyAddedPending = list.filter(
          r => r && r.id && !seenReportIdsRef.current.has(r.id) && (r.status === 'PENDING' || !r.status)
        );
        if (newlyAddedPending.length > 0) {
          const latest = newlyAddedPending[0];
          const label = latest.roomTitle || latest.roomCode || 'Phòng trọ';
          showToast(`🚩 Báo cáo vi phạm mới cần xác minh: ${label} (${latest.reportCategory || 'Vi phạm'})`, 5000);
        }
      } else {
        reportsLoadedOnceRef.current = true;
      }
      list.forEach(r => {
        if (r && r.id) seenReportIdsRef.current.add(r.id);
      });
      setReports(list);
    });

    const unsubUsers = subscribeUsers(data => {
      setUsers(Array.isArray(data) ? data : []);
    });

    const unsubAppointments = subscribeAppointments(data => {
      setAppointments(Array.isArray(data) ? data : []);
    });

    const unsubContracts = subscribeRentalRecords(data => {
      setRentalRecords(Array.isArray(data) ? data : []);
    });

    const unsubBills = subscribeMonthlyBills(data => {
      setMonthlyBills(Array.isArray(data) ? data : []);
    });

    return () => {
      clearInterval(clockTimer);
      unsubRooms();
      unsubLandlords();
      unsubReports();
      unsubUsers();
      unsubAppointments();
      unsubContracts();
      unsubBills();
      if (toastTimerRef.current) clearTimeout(toastTimerRef.current);
    };
  }, []);

  // 1. MODERATION ACTIONS
  const handleApproveRoom = async (roomId) => {
    if (processingRoomId) return;
    setProcessingRoomId(roomId);
    try {
      const ok = await approveRoomInFirestore(roomId);
      if (!ok) {
        showToast("❌ Không thể cập nhật trạng thái phê duyệt lên Firebase Firestore.");
        return;
      }
      setRooms(prev => prev.map(r => r.id === roomId ? { ...r, status: 'APPROVED', rejectReason: '' } : r));
      showToast("✅ Đã phê duyệt / mở lại bài đăng trên Firebase! Tin đã hiển thị công khai trên App Mobile.");
      if (selectedRoomModal?.id === roomId) setSelectedRoomModal(null);
    } finally {
      setProcessingRoomId(null);
    }
  };

  const handleHideRoom = async (roomId) => {
    if (processingRoomId) return;
    setProcessingRoomId(roomId);
    try {
      const ok = await hideRoomInFirestore(roomId);
      if (!ok) {
        showToast("❌ Không thể tạm ẩn bài đăng lên Firebase Firestore.");
        return;
      }
      setRooms(prev => prev.map(r => r.id === roomId ? { ...r, status: 'HIDDEN', listingActive: false } : r));
      showToast("🚫 Đã tạm ẩn bài đăng khỏi ứng dụng khách thuê. Bạn có thể bấm 'Mở Lại Tin' bất cứ lúc nào.");
      if (selectedRoomModal?.id === roomId) setSelectedRoomModal(null);
    } finally {
      setProcessingRoomId(null);
    }
  };

  const handleOpenRejectModal = (room) => {
    setRejectModalRoom(room);
    setRejectReasonInput('');
  };

  const handleConfirmRejectRoom = async () => {
    if (!rejectModalRoom) return;
    const reason = rejectReasonInput.trim();
    if (!reason) {
      showToast("⚠️ Vui lòng nhập lý do từ chối cụ thể trước khi xác nhận.");
      return;
    }
    const ok = await rejectRoomInFirestore(rejectModalRoom.id, reason);
    if (!ok) {
      showToast("❌ Không thể cập nhật trạng thái từ chối lên Firebase Firestore.");
      return;
    }
    setRooms(prev => prev.map(r => r.id === rejectModalRoom.id ? { ...r, status: 'REJECTED', rejectReason: reason } : r));
    showToast(`⚠️ Đã từ chối bài đăng ${rejectModalRoom.roomCode || rejectModalRoom.title}. Lý do đã lưu lên Firebase.`);
    setRejectModalRoom(null);
    if (selectedRoomModal?.id === rejectModalRoom.id) setSelectedRoomModal(null);
  };

  // 2. GUARANTEE CONFIRMATION (Ký duyệt Bảo lãnh RentHub)
  const handleConfirmGuarantee = async (landlordId) => {
    const ok = await confirmLandlordGuaranteeInFirestore(landlordId);
    if (!ok) {
      showToast("❌ Không thể duyệt bảo lãnh: tài khoản không tồn tại hoặc lỗi ghi Firestore.");
      return;
    }
    const today = new Date().toLocaleDateString('vi-VN');
    setLandlords(prev => prev.map(l => {
      if (l.id === landlordId) {
        return {
          ...l,
          guaranteeStatus: 'APPROVED',
          kycStatus: 'VERIFIED',
          guaranteeSignedDate: today,
          isVerified: true
        };
      }
      return l;
    }));

    setUsers(prev => prev.map(u => {
      if (u.id === landlordId || u.userId === landlordId) {
        return { ...u, isVerified: true, isGuaranteeSigned: true, guaranteeStatus: 'APPROVED', guaranteeSignedDate: today };
      }
      return u;
    }));

    showToast("🛡️ ĐÃ KÝ DUYỆT THÀNH CÔNG BẢO LÃNH TRÊN FIREBASE! App Mobile của Chủ trọ sẽ tự động cập nhật.");
  };

  // 3. REPORT ACTIONS (Xử lý Báo cáo tin vi phạm từ sinh viên)
  const handleResolveReport = async (reportId, actionType, note) => {
    if (processingReportId) return;
    setProcessingReportId(reportId);
    try {
      const ok = await resolveReportInFirestore(reportId, actionType, note);
      if (!ok) {
        showToast("❌ Lỗi cập nhật xử lý báo cáo lên Firebase Firestore.");
        return;
      }
      setReports(prev => prev.map(r => r.id === reportId ? { ...r, status: actionType, adminNotes: note } : r));
      showToast(actionType === 'HIDDEN_ROOM'
        ? "🚫 Đã tạm ẩn bài đăng vi phạm trên Firebase."
        : "✅ Đã xử lý báo cáo vi phạm trên Firebase.");
    } finally {
      setProcessingReportId(null);
    }
  };

  // 4. USER MANAGEMENT ACTIONS (BAN / UNBAN / ROLE SWITCH)
  const handleRequestToggleBanUser = (user) => {
    if (!user || user.role === 'ADMIN' || processingUserId) return;
    if (user.status === 'ACTIVE') {
      setBanModalUser(user);
      setBanReasonInput('');
    } else {
      handleExecuteToggleBanUser(user.id, 'ACTIVE', '');
    }
  };

  const handleExecuteToggleBanUser = async (userId, newStatus, reason = '') => {
    if (!userId || processingUserId) return;
    setProcessingUserId(userId);
    try {
      const ok = await toggleBanUserInFirestore(userId, newStatus, reason);
      if (!ok) {
        showToast("❌ Không thể cập nhật trạng thái tài khoản lên Firebase.");
        return;
      }
      const now = Date.now();
      const appliedReason = newStatus === 'BANNED' ? (reason.trim() || 'Vi phạm chính sách cộng đồng RentHub.') : '';
      const todayStr = new Date(now).toLocaleDateString('vi-VN');
      setUsers(prev => prev.map(u => u.id === userId ? {
        ...u,
        status: newStatus,
        banReason: appliedReason,
        bannedAt: newStatus === 'BANNED' ? now : null,
        bannedAtFormatted: newStatus === 'BANNED' ? todayStr : null
      } : u));
      setSelectedUserModal(prev => prev && prev.id === userId ? {
        ...prev,
        status: newStatus,
        banReason: appliedReason,
        bannedAt: newStatus === 'BANNED' ? now : null,
        bannedAtFormatted: newStatus === 'BANNED' ? todayStr : null
      } : prev);
      setBanModalUser(null);
      setBanReasonInput('');
      showToast(newStatus === 'BANNED'
        ? "⛔ Đã khóa tài khoản trên Firebase & gửi thông báo tới người dùng."
        : "✅ Đã mở khóa tài khoản trên Firebase & khôi phục quyền đăng nhập.");
    } finally {
      setProcessingUserId(null);
    }
  };

  const handleSwitchUserRole = async (user, nextRole) => {
    if (!user || user.role === 'ADMIN' || user.role === nextRole || processingUserId) return;
    setProcessingUserId(user.id);
    try {
      const ok = await updateUserRoleInFirestore(user.id, nextRole);
      if (!ok) {
        showToast("❌ Không thể cập nhật vai trò người dùng lên Firebase.");
        return;
      }
      setUsers(prev => prev.map(u => u.id === user.id ? { ...u, role: nextRole } : u));
      setSelectedUserModal(prev => prev && prev.id === user.id ? { ...prev, role: nextRole } : prev);
      showToast(`🔄 Đã chuyển vai trò ${user.fullName} sang ${nextRole === 'LANDLORD' ? 'Chủ trọ cơ sở' : 'Khách thuê sinh viên'}!`);
    } finally {
      setProcessingUserId(null);
    }
  };

  const downloadCsvWithBom = (filename, headers, rows) => {
    const escapeCell = (val) => `"${String(val ?? '').replace(/"/g, '""')}"`;
    const csvLines = [
      headers.map(escapeCell).join(','),
      ...rows.map(row => row.map(escapeCell).join(','))
    ];
    const blob = new Blob(['\uFEFF' + csvLines.join('\n')], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', filename);
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    setTimeout(() => URL.revokeObjectURL(url), 1000);
  };

  const getUserActivitySummary = (user) => {
    if (!user) return null;
    const uid = user.id;
    const ownedRooms = rooms.filter(r => r.landlordId === uid);
    const approvedOwnedRooms = ownedRooms.filter(r => r.status === 'APPROVED').length;
    const rentedOwnedRooms = ownedRooms.filter(r => r.occupancyStatus === 'RENTED').length;

    const userAppointments = appointments.filter(a =>
      user.role === 'LANDLORD' ? a.landlordId === uid : (a.tenantId === uid || a.userId === uid)
    );
    const userContracts = rentalRecords.filter(c =>
      user.role === 'LANDLORD' ? c.landlordId === uid : c.tenantId === uid
    );
    const activeContracts = userContracts.filter(c =>
      ['ACTIVE', 'RENEWAL_REQUESTED', 'CHECKOUT_REQUESTED'].includes((c.status || '').toUpperCase())
    ).length;

    const userBills = monthlyBills.filter(b =>
      user.role === 'LANDLORD' ? b.landlordId === uid : b.tenantId === uid
    );
    const paidBills = userBills.filter(b => (b.status || '').toUpperCase() === 'PAID');
    const unpaidBills = userBills.filter(b => (b.status || '').toUpperCase() !== 'PAID');
    const paidBillsSum = paidBills.reduce((sum, b) => sum + (Number(b.totalAmount) || 0), 0);

    const userReports = reports.filter(r =>
      user.role === 'LANDLORD' ? r.landlordId === uid : r.reporterId === uid
    );

    return {
      ownedRoomsCount: ownedRooms.length,
      approvedOwnedRooms,
      rentedOwnedRooms,
      appointmentsCount: userAppointments.length,
      contractsCount: userContracts.length,
      activeContracts,
      billsCount: userBills.length,
      paidBillsCount: paidBills.length,
      unpaidBillsCount: unpaidBills.length,
      paidBillsSum,
      reportsCount: userReports.length
    };
  };

  // Danh sách người dùng đã lọc (Tab 3)
  const filteredUsers = useMemo(() => {
    const q = userSearch.trim().toLowerCase();
    return [...users]
      .sort((a, b) => (b.createdAtMs || 0) - (a.createdAtMs || 0))
      .filter(u => userRoleFilter === 'ALL' || u.role === userRoleFilter)
      .filter(u => userStatusFilter === 'ALL' || u.status === userStatusFilter)
      .filter(u => {
        if (!q) return true;
        const name = (u.fullName || '').toLowerCase();
        const email = (u.email || '').toLowerCase();
        const phone = (u.phoneNumber || u.phone || '').toLowerCase();
        const uid = (u.id || '').toLowerCase();
        return name.includes(q) || email.includes(q) || phone.includes(q) || uid.includes(q);
      });
  }, [users, userRoleFilter, userStatusFilter, userSearch]);

  // Tính toán thống kê Analytics thực tế 100% từ toàn bộ dữ liệu Cloud Firestore
  const analyticsStats = useMemo(() => {
    const totalRooms = rooms.length;
    const approvedRooms = rooms.filter(r => r.status === 'APPROVED').length;
    const pendingRooms = rooms.filter(r => r.status === 'PENDING_REVIEW').length;
    const hiddenRooms = rooms.filter(r => r.status === 'HIDDEN').length;
    const rejectedRooms = rooms.filter(r => r.status === 'REJECTED').length;
    const rentedRooms = rooms.filter(r => r.occupancyStatus === 'RENTED').length;
    const availableApprovedRooms = rooms.filter(r => r.status === 'APPROVED' && r.occupancyStatus !== 'RENTED').length;
    const decidedRooms = approvedRooms + rejectedRooms;
    const approvalRate = decidedRooms > 0 ? ((approvedRooms / decidedRooms) * 100).toFixed(1) : '0.0';
    const occupancyRate = totalRooms > 0 ? Math.round((rentedRooms / totalRooms) * 100) : 0;

    const validPrices = rooms.map(r => Number(r.price)).filter(p => Number.isFinite(p) && p > 0);
    const avgPriceAll = validPrices.length > 0
      ? (validPrices.reduce((s, p) => s + p, 0) / validPrices.length / 1_000_000).toFixed(2)
      : '0.00';

    const totalUsers = users.length;
    const tenantCount = users.filter(u => u.role === 'TENANT').length;
    const landlordCount = users.filter(u => u.role === 'LANDLORD').length;
    const adminCount = users.filter(u => u.role === 'ADMIN').length;
    const bannedUsersCount = users.filter(u => u.status === 'BANNED').length;
    const verifiedLandlordsCount = landlords.filter(l => l.guaranteeStatus === 'APPROVED' || l.isVerified).length;
    const kycRate = landlords.length > 0 ? Math.round((verifiedLandlordsCount / landlords.length) * 100) : 0;

    // Lịch hẹn xem phòng
    const totalAppointments = appointments.length;
    const aptPending = appointments.filter(a => ['PENDING', 'WAITING'].includes((a.status || 'PENDING').toUpperCase())).length;
    const aptConfirmed = appointments.filter(a => (a.status || '').toUpperCase() === 'CONFIRMED').length;
    const aptCompleted = appointments.filter(a => (a.status || '').toUpperCase() === 'COMPLETED').length;
    const aptCancelled = appointments.filter(a => ['CANCELLED', 'CANCELED', 'REJECTED'].includes((a.status || '').toUpperCase())).length;
    const aptConfirmRate = totalAppointments > 0 ? Math.round(((aptConfirmed + aptCompleted) / totalAppointments) * 100) : 0;

    // Hợp đồng điện tử
    const totalContracts = rentalRecords.length;
    const contractActive = rentalRecords.filter(c => ['ACTIVE', 'RENEWAL_REQUESTED', 'CHECKOUT_REQUESTED'].includes((c.status || '').toUpperCase())).length;
    const contractPending = rentalRecords.filter(c => (c.status || '').toUpperCase() === 'PENDING_CONFIRM').length;
    const contractCompleted = rentalRecords.filter(c => (c.status || '').toUpperCase() === 'COMPLETED').length;
    const contractRejected = rentalRecords.filter(c => (c.status || '').toUpperCase() === 'REJECTED').length;
    const totalMonthlyContractValue = rentalRecords
      .filter(c => ['ACTIVE', 'RENEWAL_REQUESTED', 'CHECKOUT_REQUESTED'].includes((c.status || '').toUpperCase()))
      .reduce((sum, c) => sum + (Number(c.monthlyPrice) || 0), 0);

    // Hóa đơn hàng tháng
    const totalBills = monthlyBills.length;
    const billsPaid = monthlyBills.filter(b => (b.status || '').toUpperCase() === 'PAID').length;
    const billsPendingConfirm = monthlyBills.filter(b => (b.status || '').toUpperCase() === 'PAID_PENDING_CONFIRM').length;
    const billsUnpaid = monthlyBills.filter(b => (b.status || 'UNPAID').toUpperCase() === 'UNPAID').length;
    const billsOverdue = monthlyBills.filter(b => {
      const st = (b.status || 'UNPAID').toUpperCase();
      const due = Number(b.dueTimestampMillis) || 0;
      return st === 'UNPAID' && due > 0 && currentTimeMs > due + 24 * 60 * 60 * 1000;
    }).length;
    const totalRevenueCollected = monthlyBills
      .filter(b => (b.status || '').toUpperCase() === 'PAID')
      .reduce((sum, b) => sum + (Number(b.totalAmount) || 0), 0);
    const totalRevenuePending = monthlyBills
      .filter(b => (b.status || '').toUpperCase() !== 'PAID')
      .reduce((sum, b) => sum + (Number(b.totalAmount) || 0), 0);

    // Báo cáo vi phạm
    const totalReports = reports.length;
    const pendingReports = reports.filter(r => !r.status || r.status === 'PENDING').length;
    const resolvedReports = totalReports - pendingReports;
    const reportResolveRate = totalReports > 0 ? Math.round((resolvedReports / totalReports) * 100) : 100;
    const reportCategoryMap = new Map();
    reports.forEach(r => {
      const cat = (r.reportCategory || 'Phản ánh khác').trim();
      reportCategoryMap.set(cat, (reportCategoryMap.get(cat) || 0) + 1);
    });
    const reportCategories = Array.from(reportCategoryMap.entries())
      .map(([name, count]) => ({ name, count }))
      .sort((a, b) => b.count - a.count);

    // Nhóm thống kê theo khu vực thực tế từ trường address / buildingName của từng phòng trên Firestore
    const areaMap = new Map();
    rooms.forEach(r => {
      const addr = (r.address || '').toLowerCase();
      let areaName = 'Khu vực khác';
      let areaCode = 'OTHER';
      if (addr.includes('vĩnh tuy') || addr.includes('minh khai') || addr.includes('lạc trung') || addr.includes('hai bà trưng')) {
        areaName = 'Hai Bà Trưng (HUBT / HUST / NEU)';
        areaCode = 'HBT';
      } else if (addr.includes('đống đa') || addr.includes('chùa bộc') || addr.includes('chùa láng')) {
        areaName = 'Đống Đa (FTU / DAV / BA)';
        areaCode = 'DDA';
      } else if (addr.includes('cầu giấy') || addr.includes('xuân thủy') || addr.includes('dịch vọng')) {
        areaName = 'Cầu Giấy (VNU / UTC)';
        areaCode = 'CGY';
      } else if (addr.includes('bắc từ liêm') || addr.includes('lê văn hiến') || addr.includes('cổ nhuế')) {
        areaName = 'Bắc Từ Liêm (AOF / HUMG)';
        areaCode = 'BTL';
      } else if (addr.includes('thanh xuân') || addr.includes('nguyễn trãi')) {
        areaName = 'Thanh Xuân';
        areaCode = 'TXN';
      } else if (addr.includes('hoàng mai') || addr.includes('lĩnh nam') || addr.includes('tam trinh')) {
        areaName = 'Hoàng Mai';
        areaCode = 'HMA';
      }

      const entry = areaMap.get(areaCode) || {
        name: areaName,
        code: areaCode,
        count: 0,
        priceSum: 0,
        priceCount: 0,
        minPrice: Infinity,
        maxPrice: 0,
        rentedCount: 0,
        vacantCount: 0
      };
      entry.count += 1;
      const priceNum = Number(r.price);
      if (Number.isFinite(priceNum) && priceNum > 0) {
        entry.priceSum += priceNum;
        entry.priceCount += 1;
        if (priceNum < entry.minPrice) entry.minPrice = priceNum;
        if (priceNum > entry.maxPrice) entry.maxPrice = priceNum;
      }
      if (r.occupancyStatus === 'RENTED') {
        entry.rentedCount += 1;
      } else if (r.status === 'APPROVED') {
        entry.vacantCount += 1;
      }
      areaMap.set(areaCode, entry);
    });

    const areaRows = Array.from(areaMap.values())
      .map(item => {
        const avgNum = item.priceCount > 0 ? item.priceSum / item.priceCount / 1_000_000 : 0;
        return {
          name: item.name,
          code: item.code,
          count: item.count,
          rentedCount: item.rentedCount,
          vacantCount: item.vacantCount,
          avgPriceNum: avgNum,
          avgPrice: avgNum.toFixed(2),
          minPrice: item.minPrice < Infinity ? (item.minPrice / 1_000_000).toFixed(1) : '0.0',
          maxPrice: item.maxPrice > 0 ? (item.maxPrice / 1_000_000).toFixed(1) : '0.0',
          vacancyRate: item.count > 0 ? `${Math.round((item.vacantCount / item.count) * 100)}%` : '0%',
          occupancyRate: item.count > 0 ? `${Math.round((item.rentedCount / item.count) * 100)}%` : '0%'
        };
      })
      .sort((a, b) => b.count - a.count);

    const maxAreaAvgPrice = areaRows.reduce((m, r) => Math.max(m, r.avgPriceNum), 1);
    const maxAreaCount = areaRows.reduce((m, r) => Math.max(m, r.count), 1);

    return {
      totalRooms,
      approvedRooms,
      pendingRooms,
      hiddenRooms,
      rejectedRooms,
      rentedRooms,
      availableApprovedRooms,
      approvalRate,
      occupancyRate,
      avgPriceAll,
      totalUsers,
      tenantCount,
      landlordCount,
      adminCount,
      bannedUsersCount,
      verifiedLandlordsCount,
      kycRate,
      totalAppointments,
      aptPending,
      aptConfirmed,
      aptCompleted,
      aptCancelled,
      aptConfirmRate,
      totalContracts,
      contractActive,
      contractPending,
      contractCompleted,
      contractRejected,
      totalMonthlyContractValue,
      totalBills,
      billsPaid,
      billsPendingConfirm,
      billsUnpaid,
      billsOverdue,
      totalRevenueCollected,
      totalRevenuePending,
      totalReports,
      pendingReports,
      resolvedReports,
      reportResolveRate,
      reportCategories,
      areaRows,
      maxAreaAvgPrice,
      maxAreaCount
    };
  }, [rooms, users, landlords, appointments, rentalRecords, monthlyBills, reports, currentTimeMs]);

  const formatVnd = (num) => {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(Number(num) || 0);
  };

  const getReportTimestampMs = (createdAt) => {
    if (typeof createdAt === 'number') return createdAt;
    if (createdAt && typeof createdAt === 'object' && typeof createdAt.seconds === 'number') {
      return createdAt.seconds * 1000;
    }
    if (typeof createdAt === 'string') {
      const parsed = Date.parse(createdAt);
      return Number.isNaN(parsed) ? 0 : parsed;
    }
    return 0;
  };

  // Stats Counters
  const pendingRoomsCount = rooms.filter(r => r.status === 'PENDING_REVIEW').length;
  const pendingLandlordsCount = landlords.filter(l => l.guaranteeStatus === 'PENDING' || l.kycStatus === 'PENDING').length;
  const pendingReportsCount = reports.filter(r => r.status === 'PENDING' || !r.status).length;

  return (
    <div className="w-screen h-screen flex bg-slate-50 overflow-hidden font-sans">
      
      {/* Toast Notification */}
      {toastMessage && (
        <div className="fixed top-6 right-6 z-50 flex items-center gap-3 bg-slate-900 text-white px-5 py-3.5 rounded-xl shadow-2xl border border-slate-700 animate-bounce">
          <Sparkles className="w-5 h-5 text-amber-400 shrink-0" />
          <span className="text-sm font-medium">{toastMessage}</span>
        </div>
      )}

      {/* SIDEBAR NAVIGATION (Căn chỉnh tỉ lệ chuẩn màn hình lớn) */}
      <aside className="w-64 bg-slate-900 text-slate-300 flex flex-col justify-between border-r border-slate-800 shadow-xl shrink-0 z-20">
        <div>
          {/* Brand Header */}
          <div className="p-5 border-b border-slate-800 flex items-center gap-3">
            <div className="w-10 h-10 rounded-xl bg-gradient-to-tr from-brand-700 to-brand-500 flex items-center justify-center text-white shadow-lg shadow-brand-500/20 shrink-0">
              <Building2 className="w-6 h-6" />
            </div>
            <div>
              <h1 className="text-lg font-bold text-white tracking-tight flex items-center gap-1.5">
                RentHub
                <span className="text-[10px] px-1.5 py-0.5 rounded bg-brand-500/20 text-brand-400 font-semibold uppercase tracking-wider">
                  Admin
                </span>
              </h1>
              <p className="text-xs text-slate-400">Hệ Thống Quản Trị Hệ Thống</p>
            </div>
          </div>

          {/* Nav Links */}
          <nav className="p-3 space-y-1.5">
            <button
              onClick={() => setActiveTab('moderation')}
              className={`w-full flex items-center justify-between px-3.5 py-3 rounded-xl text-xs font-semibold transition-all ${
                activeTab === 'moderation'
                  ? 'bg-brand-600 text-white shadow-md shadow-brand-600/30'
                  : 'text-slate-400 hover:bg-slate-800 hover:text-white'
              }`}
            >
              <div className="flex items-center gap-2.5">
                <ShieldCheck className="w-4 h-4" />
                <span>1. Duyệt Tin & Bảo Lãnh</span>
              </div>
              {(pendingRoomsCount > 0 || pendingLandlordsCount > 0) && (
                <span className="px-2 py-0.5 text-[10px] font-bold rounded-full bg-amber-500 text-slate-950">
                  {pendingRoomsCount + pendingLandlordsCount}
                </span>
              )}
            </button>

            <button
              onClick={() => setActiveTab('reports')}
              className={`w-full flex items-center justify-between px-3.5 py-3 rounded-xl text-xs font-semibold transition-all ${
                activeTab === 'reports'
                  ? 'bg-brand-600 text-white shadow-md shadow-brand-600/30'
                  : 'text-slate-400 hover:bg-slate-800 hover:text-white'
              }`}
            >
              <div className="flex items-center gap-2.5">
                <Flag className="w-4 h-4" />
                <span>2. Báo Cáo Tin Vi Phạm</span>
              </div>
              {pendingReportsCount > 0 && (
                <span className="px-2 py-0.5 text-[10px] font-bold rounded-full bg-rose-500 text-white">
                  {pendingReportsCount}
                </span>
              )}
            </button>

            <button
              onClick={() => setActiveTab('users')}
              className={`w-full flex items-center justify-between px-3.5 py-3 rounded-xl text-xs font-semibold transition-all ${
                activeTab === 'users'
                  ? 'bg-brand-600 text-white shadow-md shadow-brand-600/30'
                  : 'text-slate-400 hover:bg-slate-800 hover:text-white'
              }`}
            >
              <div className="flex items-center gap-2.5">
                <Users className="w-4 h-4" />
                <span>3. Quản Trị Người Dùng</span>
              </div>
              <span className="text-[10px] text-slate-500">{users.length}</span>
            </button>

            <button
              onClick={() => setActiveTab('analytics')}
              className={`w-full flex items-center justify-between px-3.5 py-3 rounded-xl text-xs font-semibold transition-all ${
                activeTab === 'analytics'
                  ? 'bg-brand-600 text-white shadow-md shadow-brand-600/30'
                  : 'text-slate-400 hover:bg-slate-800 hover:text-white'
              }`}
            >
              <div className="flex items-center gap-2.5">
                <BarChart3 className="w-4 h-4" />
                <span>4. Phân Tích & Báo Cáo</span>
              </div>
              <ArrowUpRight className="w-3.5 h-3.5 opacity-50" />
            </button>
          </nav>
        </div>

        {/* Footer Realtime Sync */}
        <div className="p-4 border-t border-slate-800">
          <div className="bg-slate-800/60 rounded-xl p-3 mb-3 border border-slate-700/60 flex items-center gap-2.5">
            <span className="w-2.5 h-2.5 rounded-full bg-emerald-400 animate-pulse shrink-0"></span>
            <div className="text-xs">
              <p className="text-slate-200 font-semibold">Firebase Live Sync</p>
              <p className="text-slate-400 text-[10px]">Đồng bộ tức thời với Mobile App</p>
            </div>
          </div>

          <div className="flex items-center justify-between pt-1">
            <div className="flex items-center gap-2">
              <div className="w-8 h-8 rounded-full bg-brand-700 flex items-center justify-center font-bold text-xs text-white">
                AD
              </div>
              <div>
                <p className="text-xs font-semibold text-white">Admin Quản Trị</p>
                <p className="text-[10px] text-slate-400">admin@renthub.com</p>
              </div>
            </div>
          </div>
        </div>
      </aside>

      {/* MAIN CONTENT AREA (Tràn viền toàn màn hình, không bị hẹp) */}
      <main className="flex-1 flex flex-col h-full overflow-hidden bg-slate-50">
        
        {/* Top Header */}
        <header className="h-16 bg-white border-b border-slate-200 px-8 flex items-center justify-between shrink-0 shadow-sm z-10">
          <div className="flex items-center gap-3">
            <h2 className="text-base font-bold text-slate-800">
              {activeTab === 'moderation' && 'Kiểm Duyệt Bài Đăng Phòng Trọ & Ký Duyệt Bảo Lãnh Cho Chủ Trọ'}
              {activeTab === 'reports' && 'Xử Lý Báo Cáo Vi Phạm Tin Đăng Phòng Trọ (Từ Sinh Viên)'}
              {activeTab === 'users' && 'Quản Trị Người Dùng & Phân Quyền Hệ Thống'}
              {activeTab === 'analytics' && 'Báo Cáo Thống Kê & Phân Tích Thị Trường Phòng Trọ'}
            </h2>
          </div>

          <div className="flex items-center gap-3">
            <div className={`flex items-center gap-2 px-3 py-1.5 rounded-lg border text-xs font-semibold ${
              isFirebaseConnected
                ? 'bg-emerald-50 border-emerald-200 text-emerald-800'
                : 'bg-amber-50 border-amber-200 text-amber-800'
            }`}>
              <span className={`w-2 h-2 rounded-full ${isFirebaseConnected ? 'bg-emerald-500 animate-pulse' : 'bg-amber-500'}`}></span>
              <span>{isFirebaseConnected ? `Firebase Live (${rooms.length} phòng • ${landlords.length} chủ trọ)` : 'Đang kết nối Firebase...'}</span>
            </div>
            <button 
              disabled={isRefreshing}
              onClick={async () => {
                setIsRefreshing(true);
                const latest = await refreshAllFromFirestore();
                if (latest) {
                  if (latest.rooms) setRooms(latest.rooms);
                  if (latest.landlords) setLandlords(latest.landlords);
                  if (latest.reports) setReports(latest.reports);
                  if (latest.users) setUsers(latest.users);
                  if (latest.appointments) setAppointments(latest.appointments);
                  if (latest.rentalRecords) setRentalRecords(latest.rentalRecords);
                  if (latest.monthlyBills) setMonthlyBills(latest.monthlyBills);
                  showToast("🔄 Đã đồng bộ lại toàn bộ dữ liệu mới nhất từ Firebase Cloud Firestore!");
                } else {
                  showToast("⚠️ Đang giữ kết nối Live Realtime với Firestore");
                }
                setTimeout(() => setIsRefreshing(false), 500);
              }}
              className="flex items-center gap-1.5 px-3 py-1.5 text-xs font-medium text-slate-600 bg-slate-100 hover:bg-slate-200 rounded-lg transition disabled:opacity-50"
              title="Đồng bộ lại dữ liệu mới nhất từ Cloud Firestore"
            >
              <RefreshCw className={`w-3.5 h-3.5 ${isRefreshing ? 'animate-spin text-brand-600' : ''}`} />
              {isRefreshing ? 'Đang đồng bộ...' : 'Đồng Bộ Lại'}
            </button>
          </div>
        </header>

        {/* SCROLLABLE BODY (Full Widescreen Responsive) */}
        <div className="flex-1 overflow-y-auto p-8 space-y-6">

          {/* VIEW 1: MODERATION & KYC / GUARANTEE */}
          {activeTab === 'moderation' && (
            <div className="space-y-6">
              
              {/* Sub Tabs */}
              <div className="flex items-center justify-between border-b border-slate-200 pb-4">
                <div className="flex gap-2">
                  <button
                    onClick={() => setModerationSubTab('rooms')}
                    className={`px-4 py-2 rounded-xl text-xs font-semibold transition flex items-center gap-2 ${
                      moderationSubTab === 'rooms'
                        ? 'bg-slate-900 text-white shadow-sm'
                        : 'bg-white text-slate-600 hover:bg-slate-100 border border-slate-200'
                    }`}
                  >
                    <Building2 className="w-4 h-4" />
                    Kiểm duyệt bài đăng phòng
                    {pendingRoomsCount > 0 && (
                      <span className="ml-1 px-2 py-0.5 text-[10px] bg-amber-500 text-slate-900 font-bold rounded-full">
                        {pendingRoomsCount}
                      </span>
                    )}
                  </button>

                  <button
                    onClick={() => setModerationSubTab('kyc_guarantee')}
                    className={`px-4 py-2 rounded-xl text-xs font-semibold transition flex items-center gap-2 ${
                      moderationSubTab === 'kyc_guarantee'
                        ? 'bg-slate-900 text-white shadow-sm'
                        : 'bg-white text-slate-600 hover:bg-slate-100 border border-slate-200'
                    }`}
                  >
                    <ShieldCheck className="w-4 h-4 text-brand-500" />
                    Ký duyệt Bảo lãnh An tâm Cư trú RentHub & KYC (Role Chủ trọ)
                    {pendingLandlordsCount > 0 && (
                      <span className="ml-1 px-2 py-0.5 text-[10px] bg-brand-500 text-white font-bold rounded-full">
                        {pendingLandlordsCount}
                      </span>
                    )}
                  </button>
                </div>

                {moderationSubTab === 'rooms' && (
                  <div className="flex items-center gap-2">
                    <span className="text-xs text-slate-500 font-medium">Lọc trạng thái:</span>
                    <select 
                      value={roomFilter} 
                      onChange={e => setRoomFilter(e.target.value)}
                      className="text-xs border border-slate-200 rounded-lg px-2.5 py-1.5 bg-white font-semibold text-slate-700 focus:outline-none"
                    >
                      <option value="ALL">Tất cả ({rooms.length})</option>
                      <option value="PENDING_REVIEW">Chờ duyệt ({pendingRoomsCount})</option>
                      <option value="APPROVED">Đã duyệt ({rooms.filter(r => r.status === 'APPROVED').length})</option>
                      <option value="HIDDEN">Đã tạm ẩn ({rooms.filter(r => r.status === 'HIDDEN').length})</option>
                      <option value="REJECTED">Bị từ chối ({rooms.filter(r => r.status === 'REJECTED').length})</option>
                    </select>
                  </div>
                )}
              </div>

              {/* SUB-VIEW 1: ROOMS GRID (Full Width Grid 3-4 cột) */}
              {moderationSubTab === 'rooms' && (
                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
                  {rooms
                    .filter(r => roomFilter === 'ALL' || r.status === roomFilter)
                    .map(room => (
                      <div 
                        key={room.id}
                        className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden flex flex-col justify-between hover:shadow-md transition"
                      >
                        <div>
                          {/* Image */}
                          <div className="relative h-44 bg-slate-100 flex items-center justify-center">
                            {room.imageUrl ? (
                              <img 
                                src={room.imageUrl} 
                                alt={room.title}
                                className="w-full h-full object-cover" 
                              />
                            ) : (
                              <div className="text-center px-4 text-slate-400">
                                <Building2 className="w-8 h-8 mx-auto mb-1 opacity-50" />
                                <p className="text-[11px] font-medium">
                                  {room.hasLocalOnlyImage ? 'Ảnh lưu nội bộ trên thiết bị Android' : 'Chưa có hình ảnh'}
                                </p>
                              </div>
                            )}
                            <div className="absolute top-3 left-3 flex gap-2">
                              {room.roomCode && (
                                <span className="px-2.5 py-1 rounded-md text-xs font-bold bg-slate-900/80 text-white backdrop-blur">
                                  {room.roomCode}
                                </span>
                              )}
                              {room.campus && (
                                <span className="px-2.5 py-1 rounded-md text-xs font-semibold bg-brand-600/90 text-white backdrop-blur">
                                  {room.campus}
                                </span>
                              )}
                            </div>

                            <div className="absolute top-3 right-3">
                              {room.status === 'PENDING_REVIEW' && (
                                <span className="px-2.5 py-1 rounded-full text-[11px] font-bold bg-amber-500 text-slate-950 flex items-center gap-1 shadow">
                                  <AlertCircle className="w-3 h-3" /> Chờ duyệt
                                </span>
                              )}
                              {room.status === 'APPROVED' && (
                                <span className="px-2.5 py-1 rounded-full text-[11px] font-bold bg-emerald-600 text-white flex items-center gap-1 shadow">
                                  <CheckCircle2 className="w-3 h-3" /> Đã duyệt (Active)
                                </span>
                              )}
                              {room.status === 'REJECTED' && (
                                <span className="px-2.5 py-1 rounded-full text-[11px] font-bold bg-rose-600 text-white flex items-center gap-1 shadow">
                                  <XCircle className="w-3 h-3" /> Bị từ chối
                                </span>
                              )}
                              {room.status === 'HIDDEN' && (
                                <span className="px-2.5 py-1 rounded-full text-[11px] font-bold bg-slate-800 text-white flex items-center gap-1 shadow">
                                  <EyeOff className="w-3 h-3" /> Đã tạm ẩn
                                </span>
                              )}
                            </div>
                          </div>

                          {/* Info */}
                          <div className="p-4 space-y-2.5">
                            <h3 className="font-bold text-slate-800 text-sm line-clamp-1" title={room.title}>
                              {room.title}
                            </h3>

                            <div className="flex items-center justify-between">
                              <span className="text-brand-700 font-extrabold text-base">
                                {formatVnd(room.price)}<span className="text-[11px] font-normal text-slate-500">/tháng</span>
                              </span>
                              <span className="text-xs text-slate-500 font-medium">{room.area}m²</span>
                            </div>

                            <p className="text-xs text-slate-600 flex items-start gap-1 line-clamp-1">
                              <MapPin className="w-3.5 h-3.5 text-slate-400 shrink-0 mt-0.5" />
                              {room.address}
                            </p>

                            <div className="bg-slate-50 rounded-xl p-2.5 text-xs space-y-1 text-slate-600 border border-slate-100">
                              <p className="font-semibold text-slate-700">Chủ trọ: {room.landlordName || 'Chưa cập nhật'}</p>
                              <p className="text-[11px] text-slate-500">SĐT: {room.landlordPhone || 'Chưa cập nhật'}</p>
                              <p className="text-[11px] text-slate-400">Điện: {room.electricityDisplay} • Nước: {room.waterDisplay}</p>
                            </div>

                            {room.status === 'REJECTED' && (
                              <div className="bg-rose-50 text-rose-700 border border-rose-200 rounded-lg p-2 text-xs">
                                <span className="font-bold">Lý do:</span> {room.rejectReason}
                              </div>
                            )}
                          </div>
                        </div>

                        {/* Actions */}
                        <div className="p-4 pt-0 border-t border-slate-100 mt-2 flex gap-2">
                          {room.status === 'PENDING_REVIEW' ? (
                            <>
                              <button
                                disabled={processingRoomId === room.id}
                                onClick={() => handleApproveRoom(room.id)}
                                className="flex-1 bg-emerald-600 hover:bg-emerald-700 disabled:opacity-50 text-white font-bold py-2 px-3 rounded-xl text-xs transition flex items-center justify-center gap-1.5 shadow-sm"
                              >
                                <Check className="w-4 h-4" /> Phê Duyệt
                              </button>
                              <button
                                disabled={processingRoomId === room.id}
                                onClick={() => handleOpenRejectModal(room)}
                                className="flex-1 bg-rose-50 hover:bg-rose-100 disabled:opacity-50 text-rose-700 font-semibold py-2 px-3 rounded-xl text-xs transition flex items-center justify-center gap-1.5 border border-rose-200"
                              >
                                <X className="w-4 h-4" /> Từ Chối
                              </button>
                            </>
                          ) : (room.status === 'HIDDEN' || room.status === 'REJECTED') ? (
                            <>
                              <button
                                disabled={processingRoomId === room.id}
                                onClick={() => handleApproveRoom(room.id)}
                                className="flex-1 bg-emerald-600 hover:bg-emerald-700 disabled:opacity-50 text-white font-bold py-2 px-3 rounded-xl text-xs transition flex items-center justify-center gap-1.5 shadow-sm"
                              >
                                <Unlock className="w-4 h-4" /> Mở Lại Tin
                              </button>
                              <button
                                onClick={() => setSelectedRoomModal(room)}
                                className="bg-slate-100 hover:bg-slate-200 text-slate-700 font-semibold py-2 px-3 rounded-xl text-xs transition flex items-center justify-center gap-1"
                              >
                                <Eye className="w-4 h-4" /> Chi Tiết
                              </button>
                            </>
                          ) : (
                            <>
                              <button
                                onClick={() => setSelectedRoomModal(room)}
                                className="flex-1 bg-slate-100 hover:bg-slate-200 text-slate-700 font-semibold py-2 px-3 rounded-xl text-xs transition flex items-center justify-center gap-1.5"
                              >
                                <Eye className="w-4 h-4" /> Chi Tiết
                              </button>
                              <button
                                disabled={processingRoomId === room.id}
                                onClick={() => handleHideRoom(room.id)}
                                className="bg-rose-50 hover:bg-rose-100 disabled:opacity-50 text-rose-700 font-semibold py-2 px-3 rounded-xl text-xs transition border border-rose-200 flex items-center justify-center gap-1"
                              >
                                <EyeOff className="w-4 h-4" /> Tạm Ẩn
                              </button>
                            </>
                          )}
                        </div>
                      </div>
                    ))}
                </div>
              )}

              {/* SUB-VIEW 2: GUARANTEE CONFIRMATION (ROLE CHỦ TRỌ) */}
              {moderationSubTab === 'kyc_guarantee' && (
                <div className="space-y-6">
                  
                  {/* Banner Hướng Dẫn Ký Kết Bảo Lãnh */}
                  <div className="bg-gradient-to-r from-brand-900 via-brand-800 to-slate-900 text-white rounded-3xl p-6 shadow-xl flex flex-col lg:flex-row items-center justify-between gap-6">
                    <div className="space-y-2">
                      <div className="flex items-center gap-2">
                        <span className="px-3 py-1 rounded-full text-xs font-bold bg-emerald-500/20 text-emerald-300 border border-emerald-500/30 flex items-center gap-1">
                          <ShieldCheck className="w-4 h-4" /> Chính sách chất lượng tin đăng
                        </span>
                      </div>
                      <h3 className="text-xl font-bold tracking-tight">
                        Xác Nhận Ký Kết "Bảo Lãnh An Tâm Cư Trú RentHub" Cho Chủ Trọ
                      </h3>
                      <p className="text-xs text-slate-300 max-w-3xl leading-relaxed">
                        Chính sách Bảo Lãnh của RentHub xác nhận: Chủ trọ cam kết thông tin phòng chính xác 100%, đúng giá đăng, đúng tiện ích thực tế và hỗ trợ hợp đồng chuẩn theo quy định. Khi Quản trị viên bấm <strong className="text-white">"Xác nhận Ký kết"</strong>, hồ sơ của Chủ trọ trên điện thoại sẽ tự động sáng thanh thông báo uy tín <strong className="text-emerald-300">"🛡️ Đã ký kết Bảo lãnh An tâm Cư trú RentHub"</strong> và huy hiệu <strong className="text-emerald-300">"Chính chủ đã xác minh ✓"</strong>.
                      </p>
                    </div>

                    <div className="bg-white/10 backdrop-blur-md rounded-2xl p-4 border border-white/20 text-center shrink-0">
                      <p className="text-xs text-slate-300">Độ Tin Cậy Định Danh Hệ Thống</p>
                      <p className="text-2xl font-black text-amber-400 mt-1">100% Chính Chủ</p>
                      <p className="text-[10px] text-slate-300 mt-1">Đã đối chiếu CCCD & Giấy phép KD</p>
                    </div>
                  </div>

                  {/* Danh sách Chủ trọ */}
                  <div className="grid grid-cols-1 lg:grid-cols-2 xl:grid-cols-3 gap-6">
                    {landlords.map(landlord => {
                      const isApproved = landlord.guaranteeStatus === 'APPROVED';
                      return (
                        <div 
                          key={landlord.id}
                          className={`bg-white rounded-2xl border transition-all p-6 space-y-5 ${
                            isApproved 
                              ? 'border-emerald-200 shadow-sm' 
                              : 'border-amber-300 shadow-md ring-2 ring-amber-100'
                          }`}
                        >
                          {/* Header */}
                          <div className="flex items-start justify-between gap-3">
                            <div className="flex items-center gap-3 min-w-0">
                              {landlord.avatar ? (
                                <img 
                                  src={landlord.avatar} 
                                  alt={landlord.fullName}
                                  className="w-12 h-12 rounded-2xl object-cover border border-slate-200 shrink-0" 
                                />
                              ) : (
                                <div className="w-12 h-12 rounded-2xl bg-brand-100 text-brand-700 font-bold text-base flex items-center justify-center border border-brand-200 shrink-0">
                                  {(landlord.fullName || 'CT').substring(0, 2).toUpperCase()}
                                </div>
                              )}
                              <div className="min-w-0">
                                <div className="flex items-center gap-1.5">
                                  <h4 className="font-bold text-slate-900 text-sm truncate">{landlord.fullName}</h4>
                                  {isApproved && (
                                    <span className="w-4 h-4 rounded-full bg-brand-500 text-white flex items-center justify-center text-[10px] shrink-0" title="Đã xác minh chính chủ">
                                      ✓
                                    </span>
                                  )}
                                </div>
                                <p className="text-xs text-slate-500 truncate mt-0.5">📞 {landlord.phone}</p>
                                <p className="text-[11px] text-slate-500 mt-0.5">
                                  {landlord.rating ? `⭐ ${landlord.rating}` : 'Chưa có đánh giá'} • {landlord.totalRooms} phòng
                                </p>
                              </div>
                            </div>

                            {isApproved ? (
                              <span className="px-2.5 py-1 rounded-full text-[11px] font-bold bg-emerald-100 text-emerald-800 border border-emerald-200 flex items-center gap-1 shrink-0">
                                <CheckCircle2 className="w-3.5 h-3.5" /> Đã Ký Bảo Lãnh
                              </span>
                            ) : (
                              <span className="px-2.5 py-1 rounded-full text-[11px] font-bold bg-amber-100 text-amber-800 border border-amber-200 flex items-center gap-1 shrink-0">
                                <AlertCircle className="w-3.5 h-3.5" /> Chờ Ký Duyệt
                              </span>
                            )}
                          </div>

                          {/* Thông tin Giấy tờ KYC */}
                          <div className="bg-slate-50 rounded-xl p-3.5 text-xs space-y-1.5 border border-slate-100">
                            <div className="flex justify-between">
                              <span className="text-slate-500">Số CCCD (12 số):</span>
                              <span className="font-mono font-bold text-slate-800">{landlord.cccd}</span>
                            </div>
                            <div className="flex justify-between">
                              <span className="text-slate-500">Giấy phép KD / MST:</span>
                              <span className="font-mono font-bold text-slate-800">{landlord.gpkd}</span>
                            </div>
                            <div className="flex justify-between">
                              <span className="text-slate-500">Cơ sở quản lý:</span>
                              <span className="font-medium text-slate-800 text-right">{landlord.facilities}</span>
                            </div>
                          </div>

                          {/* MÔ PHỎNG TRỰC TIẾP TRÊN MOBILE CỦA CHỦ TRỌ (ĐÚNG THEO ẢNH BẠN GỬI) */}
                          <div className="space-y-1.5">
                            <p className="text-[11px] font-bold text-slate-400 uppercase tracking-wider">
                              Hiển thị trên App Mobile của Chủ trọ:
                            </p>
                            
                            {isApproved ? (
                              <div className="bg-brand-50 border border-brand-200 rounded-xl p-3 flex items-center justify-between text-brand-800 shadow-sm">
                                <div className="flex items-center gap-2">
                                  <ShieldCheck className="w-4 h-4 text-brand-600" />
                                  <span className="text-xs font-bold">Đã ký kết Bảo lãnh An tâm Cư trú RentHub</span>
                                </div>
                                <ChevronRight className="w-4 h-4 text-brand-500" />
                              </div>
                            ) : (
                              <div className="bg-slate-100 border border-slate-200 rounded-xl p-3 flex items-center justify-between text-slate-500">
                                <div className="flex items-center gap-2">
                                  <ShieldCheck className="w-4 h-4 text-slate-400" />
                                  <span className="text-xs font-semibold">Chưa ký kết Bảo lãnh RentHub (Chờ duyệt)</span>
                                </div>
                                <ChevronRight className="w-4 h-4 text-slate-400" />
                              </div>
                            )}
                          </div>

                          {/* Nút Phê Duyệt */}
                          <div className="pt-2">
                            {!isApproved ? (
                              <button
                                onClick={() => handleConfirmGuarantee(landlord.id)}
                                className="w-full bg-gradient-to-r from-brand-700 to-brand-600 hover:from-brand-800 hover:to-brand-700 text-white font-bold py-3 px-4 rounded-xl text-xs transition shadow-md flex items-center justify-center gap-2"
                              >
                                <ShieldCheck className="w-4 h-4" />
                                Xác Nhận Ký Kết Bảo Lãnh & Cấp Tích Xanh Cho Chủ Trọ
                              </button>
                            ) : (
                              <div className="flex items-center justify-between text-xs text-slate-500 bg-slate-50 p-2.5 rounded-xl">
                                <span>Ngày ký: <strong className="text-slate-700">{landlord.guaranteeSignedDate}</strong></span>
                                <span className="text-emerald-600 font-bold">Mã HĐ: RH-BH-{landlord.id.toUpperCase()}</span>
                              </div>
                            )}
                          </div>

                        </div>
                      );
                    })}
                  </div>

                </div>
              )}

            </div>
          )}

          {/* VIEW 2: REPORTS & LISTING MODERATION (Xử lý Báo cáo vi phạm từ sinh viên) */}
          {activeTab === 'reports' && (
            <div className="space-y-6">
              <div className="flex flex-col md:flex-row md:justify-between md:items-center gap-3 border-b border-slate-200 pb-4">
                <div>
                  <h3 className="text-base font-bold text-slate-800">Danh Sách Báo Cáo Vi Phạm Tin Đăng (Từ Sinh Viên)</h3>
                  <p className="text-xs text-slate-500">Đối chiếu ảnh & thông tin phòng ngay trên phiếu phản ánh. Xử lý xong phiếu sẽ tự động chuyển sang Lịch sử.</p>
                </div>
                <div className="flex items-center gap-2">
                  <button
                    onClick={() => setReportFilter('PENDING')}
                    className={`px-3 py-1.5 rounded-xl text-xs font-bold transition ${
                      reportFilter === 'PENDING'
                        ? 'bg-rose-600 text-white shadow-sm'
                        : 'bg-white text-slate-600 border border-slate-200 hover:bg-slate-100'
                    }`}
                  >
                    Chờ xử lý ({pendingReportsCount})
                  </button>
                  <button
                    onClick={() => setReportFilter('PROCESSED')}
                    className={`px-3 py-1.5 rounded-xl text-xs font-bold transition ${
                      reportFilter === 'PROCESSED'
                        ? 'bg-slate-900 text-white shadow-sm'
                        : 'bg-white text-slate-600 border border-slate-200 hover:bg-slate-100'
                    }`}
                  >
                    Lịch sử đã xử lý ({reports.length - pendingReportsCount})
                  </button>
                  <button
                    onClick={() => setReportFilter('ALL')}
                    className={`px-3 py-1.5 rounded-xl text-xs font-bold transition ${
                      reportFilter === 'ALL'
                        ? 'bg-brand-600 text-white shadow-sm'
                        : 'bg-white text-slate-600 border border-slate-200 hover:bg-slate-100'
                    }`}
                  >
                    Tất cả ({reports.length})
                  </button>
                </div>
              </div>

              <div className="space-y-4">
                {[...reports]
                  .sort((a, b) => getReportTimestampMs(b.createdAt) - getReportTimestampMs(a.createdAt))
                  .filter(r => {
                    const isPending = r.status === 'PENDING' || !r.status;
                    if (reportFilter === 'PENDING') return isPending;
                    if (reportFilter === 'PROCESSED') return !isPending;
                    return true;
                  })
                  .map(report => {
                    const targetId = (report.targetRoomId || '').trim();
                    const legacyId = (report.roomId || '').trim();
                    const linkedRoom = rooms.find(r =>
                      (targetId && r.id === targetId) ||
                      (legacyId && r.id === legacyId) ||
                      (!targetId && !legacyId && report.roomTitle && r.title === report.roomTitle)
                    );
                    const isPending = report.status === 'PENDING' || !report.status;
                    const isHiddenReport = report.status === 'HIDDEN_ROOM' || report.status === 'RESOLVED_HIDDEN';
                    const isBusyReport = processingReportId === report.id;

                    return (
                      <div 
                        key={report.id}
                        className="bg-white rounded-2xl border border-slate-200 shadow-sm p-6 space-y-4 hover:shadow-md transition"
                      >
                        <div className="flex items-start justify-between gap-3">
                          <div className="space-y-1">
                            <div className="flex items-center gap-2 flex-wrap">
                              <span className="font-mono text-xs font-bold px-2 py-0.5 rounded bg-slate-100 text-slate-700">
                                {report.id}
                              </span>
                              <h4 className="font-bold text-slate-900 text-sm">
                                {report.roomTitle} {report.roomCode ? `(${report.roomCode})` : ''}
                              </h4>
                            </div>
                            <p className="text-xs text-slate-500">
                              Sinh viên phản ánh: <strong className="text-slate-800">{report.reporterName || 'Khách thuê'}</strong>
                              {report.reporterPhone ? ` (${report.reporterPhone})` : ''} • Chủ trọ: <strong className="text-slate-800">{report.landlordName || 'Chủ trọ'}</strong>
                            </p>
                          </div>

                          <div className="shrink-0">
                            {isPending && (
                              <span className="px-3 py-1 rounded-full text-xs font-bold bg-amber-100 text-amber-800 border border-amber-200 flex items-center gap-1">
                                <AlertCircle className="w-3.5 h-3.5" /> Chờ xác minh
                              </span>
                            )}
                            {report.status === 'RESOLVED_WARNED' && (
                              <span className="px-3 py-1 rounded-full text-xs font-bold bg-amber-50 text-amber-700 border border-amber-200 flex items-center gap-1">
                                <ShieldAlert className="w-3.5 h-3.5" /> Đã cảnh cáo chủ trọ
                              </span>
                            )}
                            {isHiddenReport && (
                              <span className="px-3 py-1 rounded-full text-xs font-bold bg-rose-100 text-rose-800 border border-rose-200 flex items-center gap-1">
                                <EyeOff className="w-3.5 h-3.5" /> Đã tạm ẩn tin vi phạm
                              </span>
                            )}
                            {report.status === 'LANDLORD_FIXED' && (
                              <span className="px-3 py-1 rounded-full text-xs font-bold bg-sky-100 text-sky-800 border border-sky-200 flex items-center gap-1">
                                <RefreshCw className="w-3.5 h-3.5" /> Chủ trọ đã sửa • Chờ duyệt lại
                              </span>
                            )}
                            {report.status === 'RESOLVED_CLOSED' && (
                              <span className="px-3 py-1 rounded-full text-xs font-bold bg-emerald-100 text-emerald-800 border border-emerald-200 flex items-center gap-1">
                                <CheckCircle2 className="w-3.5 h-3.5" /> Đã khắc phục xong
                              </span>
                            )}
                            {report.status === 'DISMISSED' && (
                              <span className="px-3 py-1 rounded-full text-xs font-semibold bg-slate-100 text-slate-600">
                                Đã bác bỏ
                              </span>
                            )}
                          </div>
                        </div>

                        {/* Khối xem trước ảnh & thông tin tin trọ bị báo cáo để Admin đối chiếu ngay */}
                        {linkedRoom ? (
                          <div className="flex flex-col sm:flex-row gap-4 bg-slate-50/90 rounded-xl p-3.5 border border-slate-200/80">
                            <div className="w-full sm:w-36 h-28 rounded-xl overflow-hidden bg-slate-200 shrink-0 flex items-center justify-center">
                              {linkedRoom.imageUrl ? (
                                <img
                                  src={linkedRoom.imageUrl}
                                  alt={linkedRoom.title}
                                  className="w-full h-full object-cover"
                                />
                              ) : (
                                <div className="flex flex-col items-center text-slate-400 text-[10px] text-center px-2 gap-1">
                                  <Building2 className="w-6 h-6 text-slate-300" />
                                  <span>{linkedRoom.hasLocalOnlyImage ? 'Ảnh nội bộ Android' : 'Chưa có ảnh'}</span>
                                </div>
                              )}
                            </div>

                            <div className="flex-1 min-w-0 space-y-1.5 text-xs">
                              <div className="flex items-center justify-between gap-2">
                                <p className="font-bold text-slate-900 truncate">{linkedRoom.title}</p>
                                <span className={`px-2 py-0.5 rounded-full text-[10px] font-bold shrink-0 ${
                                  linkedRoom.status === 'APPROVED'
                                    ? 'bg-emerald-100 text-emerald-700'
                                    : linkedRoom.status === 'HIDDEN'
                                      ? 'bg-slate-800 text-white'
                                      : linkedRoom.status === 'PENDING_REVIEW'
                                        ? 'bg-amber-100 text-amber-800'
                                        : 'bg-rose-100 text-rose-700'
                                }`}>
                                  {linkedRoom.status === 'APPROVED' ? 'Đang hiển thị'
                                    : linkedRoom.status === 'HIDDEN' ? 'Đang tạm ẩn'
                                    : linkedRoom.status === 'PENDING_REVIEW' ? 'Chờ duyệt'
                                    : 'Bị từ chối'}
                                </span>
                              </div>
                              <div className="flex flex-wrap items-center gap-x-4 gap-y-1">
                                <span className="font-extrabold text-brand-700 text-sm">{formatVnd(linkedRoom.price)}/tháng</span>
                                <span className="text-slate-600">Diện tích: <strong>{linkedRoom.area > 0 ? `${linkedRoom.area}m²` : 'Chưa rõ'}</strong></span>
                                <span className="text-slate-600">Điện: <strong>{linkedRoom.electricityDisplay}</strong> • Nước: <strong>{linkedRoom.waterDisplay}</strong></span>
                              </div>
                              <p className="text-slate-600 flex items-center gap-1 truncate">
                                <MapPin className="w-3.5 h-3.5 text-slate-400 shrink-0" />
                                {linkedRoom.address || 'Chưa cập nhật địa chỉ'}
                              </p>
                              <div className="pt-1 flex items-center justify-between">
                                <span className="text-[11px] text-slate-500">
                                  SĐT chủ trọ: <strong className="text-slate-700">{linkedRoom.landlordPhone || 'Chưa cập nhật'}</strong>
                                </span>
                                <button
                                  onClick={() => setSelectedRoomModal(linkedRoom)}
                                  className="text-xs font-bold text-brand-700 hover:text-brand-800 flex items-center gap-1"
                                >
                                  <Eye className="w-3.5 h-3.5" /> Xem đầy đủ thông tin phòng
                                </button>
                              </div>
                            </div>
                          </div>
                        ) : (
                          <div className="text-[11px] text-slate-400 italic bg-slate-50 px-3 py-2 rounded-lg border border-dashed border-slate-200">
                            Không tìm thấy dữ liệu phòng tương ứng trong kho phòng (tin có thể đã bị chủ trọ xóa).
                          </div>
                        )}

                        {/* Nội dung phản ánh */}
                        <div className="bg-rose-50/40 rounded-xl p-4 text-xs space-y-2 border border-rose-100">
                          <p className="text-slate-800 leading-relaxed">
                            <strong className="text-slate-900">Chi tiết phản ánh:</strong> {report.reportReason}
                          </p>
                          <div className="flex items-center gap-6 pt-1 text-slate-500 text-[11px]">
                            <span>Loại vi phạm: <strong className="text-rose-600">{report.reportCategory}</strong></span>
                            <span>Thời gian gửi: {
                              report.createdAt && typeof report.createdAt === 'object' && typeof report.createdAt.seconds === 'number'
                                ? new Date(report.createdAt.seconds * 1000).toLocaleDateString('vi-VN')
                                : (typeof report.createdAt === 'number'
                                  ? new Date(report.createdAt).toLocaleDateString('vi-VN')
                                  : (report.createdAt || 'Chưa rõ'))
                            }</span>
                          </div>
                          {report.adminNotes && (
                            <p className="text-[11px] text-brand-700 bg-brand-50 p-2 rounded-lg border border-brand-100 mt-2">
                              <strong>Kết quả xử lý của Admin:</strong> {report.adminNotes}
                            </p>
                          )}
                        </div>

                        {/* Action Buttons: Phiếu báo cáo chỉ xử lý 1 lần khi PENDING; sau đó đóng phiếu sạch sẽ */}
                        {isPending && (
                          <div className="flex flex-wrap justify-end gap-3 pt-2">
                            <button
                              disabled={isBusyReport}
                              onClick={() => handleResolveReport(report.id, 'RESOLVED_WARNED', 'Đã cảnh cáo chủ trọ, yêu cầu cập nhật lại thông tin phòng đúng thực tế.')}
                              className="bg-amber-600 hover:bg-amber-700 disabled:opacity-50 text-white font-bold py-2 px-4 rounded-xl text-xs transition shadow-sm flex items-center gap-2"
                            >
                              <ShieldAlert className="w-4 h-4" />
                              Cảnh Cáo Chủ Trọ & Buộc Sửa Tin
                            </button>
                            <button
                              disabled={isBusyReport}
                              onClick={() => handleResolveReport(report.id, 'HIDDEN_ROOM', 'Đã tạm ẩn bài đăng vi phạm khỏi danh sách hiển thị cho sinh viên.')}
                              className="bg-rose-50 hover:bg-rose-100 disabled:opacity-50 text-rose-700 font-semibold py-2 px-4 rounded-xl text-xs transition border border-rose-200 flex items-center gap-1.5"
                            >
                              <EyeOff className="w-4 h-4" />
                              Tạm Ẩn Bài Đăng
                            </button>
                            <button
                              disabled={isBusyReport}
                              onClick={() => handleResolveReport(report.id, 'DISMISSED', 'Thông tin phản ánh không có căn cứ, tin phòng vẫn chuẩn xác.')}
                              className="bg-slate-100 hover:bg-slate-200 disabled:opacity-50 text-slate-700 font-semibold py-2 px-4 rounded-xl text-xs transition"
                            >
                              Bác Bỏ Báo Cáo
                            </button>
                          </div>
                        )}
                        {report.status === 'LANDLORD_FIXED' && (
                          <div className="flex items-center justify-between pt-2 border-t border-slate-100 text-xs gap-3">
                            <span className="text-sky-700 font-semibold">
                              Chủ trọ đã chỉnh sửa lại bài đăng theo phản ánh và gửi yêu cầu duyệt lại.
                            </span>
                            {linkedRoom?.status === 'PENDING_REVIEW' && (
                              <button
                                onClick={() => {
                                  setActiveTab('moderation');
                                  setModerationSubTab('rooms');
                                  setRoomFilter('PENDING_REVIEW');
                                }}
                                className="text-brand-700 hover:text-brand-800 font-bold flex items-center gap-1 shrink-0"
                              >
                                Sang Tab Kiểm duyệt bài đăng <ChevronRight className="w-4 h-4" />
                              </button>
                            )}
                          </div>
                        )}
                      </div>
                    );
                  })}
                {reports.filter(r => {
                  const isPending = r.status === 'PENDING' || !r.status;
                  if (reportFilter === 'PENDING') return isPending;
                  if (reportFilter === 'PROCESSED') return !isPending;
                  return true;
                }).length === 0 && (
                  <div className="bg-white rounded-2xl border border-slate-200 p-10 text-center text-slate-400 text-xs">
                    {reportFilter === 'PENDING'
                      ? '🎉 Không có báo cáo vi phạm nào đang chờ xử lý!'
                      : 'Chưa có dữ liệu báo cáo trong mục này.'}
                  </div>
                )}
              </div>
            </div>
          )}

          {/* VIEW 3: USER MANAGEMENT (Hoàn thiện đầy đủ lọc, thống kê, chi tiết hoạt động, phân quyền & khóa tài khoản kèm lý do) */}
          {activeTab === 'users' && (
            <div className="space-y-6">
              
              {/* 4 Thẻ KPI lọc nhanh người dùng */}
              <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
                <button
                  onClick={() => { setUserRoleFilter('ALL'); setUserStatusFilter('ALL'); }}
                  className={`text-left bg-white rounded-2xl p-4 border transition shadow-sm ${
                    userRoleFilter === 'ALL' && userStatusFilter === 'ALL'
                      ? 'border-brand-500 ring-2 ring-brand-500/15'
                      : 'border-slate-200 hover:border-slate-300'
                  }`}
                >
                  <p className="text-xs font-semibold text-slate-400">Tổng Tài Khoản</p>
                  <div className="flex items-baseline justify-between mt-1">
                    <span className="text-2xl font-black text-slate-900">{analyticsStats.totalUsers}</span>
                    <span className="text-[11px] font-bold text-emerald-600">{analyticsStats.totalUsers - analyticsStats.bannedUsersCount} đang hoạt động</span>
                  </div>
                </button>

                <button
                  onClick={() => { setUserRoleFilter('TENANT'); setUserStatusFilter('ALL'); }}
                  className={`text-left bg-white rounded-2xl p-4 border transition shadow-sm ${
                    userRoleFilter === 'TENANT' && userStatusFilter === 'ALL'
                      ? 'border-blue-500 ring-2 ring-blue-500/15'
                      : 'border-slate-200 hover:border-slate-300'
                  }`}
                >
                  <p className="text-xs font-semibold text-slate-400">Khách Thuê / Sinh Viên</p>
                  <div className="flex items-baseline justify-between mt-1">
                    <span className="text-2xl font-black text-blue-700">{analyticsStats.tenantCount}</span>
                    <span className="text-[11px] font-semibold text-slate-500">
                      {analyticsStats.totalUsers > 0 ? Math.round((analyticsStats.tenantCount / analyticsStats.totalUsers) * 100) : 0}% hệ thống
                    </span>
                  </div>
                </button>

                <button
                  onClick={() => { setUserRoleFilter('LANDLORD'); setUserStatusFilter('ALL'); }}
                  className={`text-left bg-white rounded-2xl p-4 border transition shadow-sm ${
                    userRoleFilter === 'LANDLORD' && userStatusFilter === 'ALL'
                      ? 'border-emerald-500 ring-2 ring-emerald-500/15'
                      : 'border-slate-200 hover:border-slate-300'
                  }`}
                >
                  <p className="text-xs font-semibold text-slate-400">Chủ Trọ Cơ Sở</p>
                  <div className="flex items-baseline justify-between mt-1">
                    <span className="text-2xl font-black text-emerald-700">{analyticsStats.landlordCount}</span>
                    <span className="text-[11px] font-bold text-brand-700">✓ {analyticsStats.verifiedLandlordsCount} đã Bảo lãnh</span>
                  </div>
                </button>

                <button
                  onClick={() => { setUserRoleFilter('ALL'); setUserStatusFilter('BANNED'); }}
                  className={`text-left bg-white rounded-2xl p-4 border transition shadow-sm ${
                    userStatusFilter === 'BANNED'
                      ? 'border-rose-500 ring-2 ring-rose-500/15'
                      : 'border-slate-200 hover:border-slate-300'
                  }`}
                >
                  <p className="text-xs font-semibold text-slate-400">Tài Khoản Đang Khóa</p>
                  <div className="flex items-baseline justify-between mt-1">
                    <span className="text-2xl font-black text-rose-600">{analyticsStats.bannedUsersCount}</span>
                    <span className="text-[11px] font-semibold text-slate-500">
                      {analyticsStats.bannedUsersCount === 0 ? 'Sạch vi phạm' : 'Bấm để xem'}
                    </span>
                  </div>
                </button>
              </div>

              {/* Filter, Search & Export Bar */}
              <div className="bg-white rounded-2xl border border-slate-200 p-4 shadow-sm flex flex-col lg:flex-row items-center justify-between gap-3">
                <div className="relative flex-1 w-full">
                  <Search className="w-4 h-4 text-slate-400 absolute left-3.5 top-1/2 -translate-y-1/2" />
                  <input 
                    type="text"
                    placeholder="Tìm theo họ tên, email, số điện thoại hoặc UID..."
                    value={userSearch}
                    onChange={e => setUserSearch(e.target.value)}
                    className="w-full pl-10 pr-4 py-2 text-xs border border-slate-200 rounded-xl bg-slate-50 focus:bg-white focus:outline-none focus:ring-2 focus:ring-brand-500/20"
                  />
                </div>

                <div className="flex flex-wrap items-center gap-2.5 shrink-0 w-full lg:w-auto justify-end">
                  <select 
                    value={userRoleFilter}
                    onChange={e => setUserRoleFilter(e.target.value)}
                    className="text-xs border border-slate-200 rounded-xl px-3 py-2 bg-white font-semibold text-slate-700 focus:outline-none"
                  >
                    <option value="ALL">Tất cả vai trò ({users.length})</option>
                    <option value="TENANT">Khách thuê / Sinh viên ({analyticsStats.tenantCount})</option>
                    <option value="LANDLORD">Chủ trọ ({analyticsStats.landlordCount})</option>
                    <option value="ADMIN">Quản trị viên ({analyticsStats.adminCount})</option>
                  </select>

                  <select
                    value={userStatusFilter}
                    onChange={e => setUserStatusFilter(e.target.value)}
                    className="text-xs border border-slate-200 rounded-xl px-3 py-2 bg-white font-semibold text-slate-700 focus:outline-none"
                  >
                    <option value="ALL">Mọi trạng thái</option>
                    <option value="ACTIVE">Đang hoạt động ({analyticsStats.totalUsers - analyticsStats.bannedUsersCount})</option>
                    <option value="BANNED">Đã bị khóa ({analyticsStats.bannedUsersCount})</option>
                  </select>

                  <button
                    onClick={() => {
                      downloadCsvWithBom(
                        'RentHub_Danh_Sach_Nguoi_Dung.csv',
                        ['UID', 'Họ và tên', 'Email', 'Số điện thoại', 'Vai trò', 'Trạng thái', 'Xác minh KYC', 'Ngày tham gia', 'Lý do khóa'],
                        filteredUsers.map(u => [
                          u.id,
                          u.fullName,
                          u.email,
                          u.phoneNumber || u.phone,
                          u.role,
                          u.status,
                          u.isVerified ? 'Đã xác minh' : 'Chưa xác minh',
                          u.joinedDate,
                          u.banReason || ''
                        ])
                      );
                      showToast(`📥 Đã xuất ${filteredUsers.length} tài khoản ra file CSV (chuẩn UTF-8 Excel)!`);
                    }}
                    className="flex items-center gap-1.5 px-3.5 py-2 text-xs font-bold text-brand-700 bg-brand-50 hover:bg-brand-100 rounded-xl transition border border-brand-200"
                  >
                    <Download className="w-3.5 h-3.5" /> Xuất CSV ({filteredUsers.length})
                  </button>
                </div>
              </div>

              {/* Users Table */}
              <div className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-x-auto">
                <table className="w-full text-left text-xs text-slate-600">
                  <thead className="bg-slate-50 border-b border-slate-200 text-slate-500 uppercase tracking-wider font-bold">
                    <tr>
                      <th className="py-3.5 px-5">Người Dùng</th>
                      <th className="py-3.5 px-5">Liên Hệ</th>
                      <th className="py-3.5 px-5">Vai Trò</th>
                      <th className="py-3.5 px-5">Hoạt Động Thực Tế</th>
                      <th className="py-3.5 px-5">Trạng Thái</th>
                      <th className="py-3.5 px-5">Ngày Tham Gia</th>
                      <th className="py-3.5 px-5 text-right">Thao Tác</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100 font-medium">
                    {filteredUsers.length === 0 ? (
                      <tr>
                        <td colSpan={7} className="py-12 text-center text-slate-400">
                          Không tìm thấy tài khoản nào khớp với bộ lọc hiện tại.
                        </td>
                      </tr>
                    ) : filteredUsers.map(user => {
                      const displayName = user.fullName || user.email || 'Người dùng';
                      const displayPhone = user.phoneNumber || user.phone || 'Chưa cập nhật SĐT';
                      const initials = displayName.trim().substring(0, 2).toUpperCase() || 'RH';
                      const summary = getUserActivitySummary(user);
                      const isBusy = processingUserId === user.id;

                      return (
                        <tr key={user.id} className="hover:bg-slate-50/80 transition">
                          <td className="py-3.5 px-5">
                            <div className="flex items-center gap-3">
                              {user.avatar ? (
                                <img
                                  src={user.avatar}
                                  alt={displayName}
                                  className="w-9 h-9 rounded-xl object-cover border border-slate-200 shrink-0"
                                />
                              ) : (
                                <div className="w-9 h-9 rounded-xl bg-brand-50 border border-brand-100 font-bold flex items-center justify-center text-brand-700 uppercase shrink-0">
                                  {initials}
                                </div>
                              )}
                              <div className="min-w-0">
                                <p className="font-bold text-slate-900 text-sm flex items-center gap-1.5 truncate">
                                  {displayName}
                                  {user.isVerified && (
                                    <span className="inline-flex items-center justify-center w-4 h-4 rounded-full bg-brand-600 text-white text-[10px] shrink-0" title="Đã xác minh KYC / Bảo lãnh">✓</span>
                                  )}
                                </p>
                                <p className="text-[10px] text-slate-400 font-mono truncate max-w-[170px]" title={user.id}>{user.id}</p>
                              </div>
                            </div>
                          </td>

                          <td className="py-3.5 px-5">
                            <p className="text-slate-800 font-medium">{user.email}</p>
                            <p className="text-slate-400 text-[11px]">{displayPhone}</p>
                          </td>

                          <td className="py-3.5 px-5">
                            {user.role === 'TENANT' && (
                              <span className="px-2.5 py-1 rounded-md text-[11px] font-semibold bg-blue-50 text-blue-700 border border-blue-200">
                                Khách thuê SV
                              </span>
                            )}
                            {user.role === 'LANDLORD' && (
                              <span className="px-2.5 py-1 rounded-md text-[11px] font-semibold bg-emerald-50 text-emerald-700 border border-emerald-200">
                                Chủ trọ cơ sở
                              </span>
                            )}
                            {user.role === 'ADMIN' && (
                              <span className="px-2.5 py-1 rounded-md text-[11px] font-semibold bg-purple-50 text-purple-700 border border-purple-200">
                                Quản trị viên
                              </span>
                            )}
                          </td>

                          <td className="py-3.5 px-5 text-[11px]">
                            {user.role === 'LANDLORD' ? (
                              <div className="space-y-0.5">
                                <p className="text-slate-700 font-semibold">{summary.ownedRoomsCount} phòng ({summary.rentedOwnedRooms} đang thuê)</p>
                                <p className="text-slate-400">{summary.contractsCount} hợp đồng • {summary.billsCount} hóa đơn</p>
                              </div>
                            ) : user.role === 'TENANT' ? (
                              <div className="space-y-0.5">
                                <p className="text-slate-700 font-semibold">{summary.appointmentsCount} lịch hẹn • {summary.contractsCount} hợp đồng</p>
                                <p className="text-slate-400">{summary.billsCount} hóa đơn • {summary.reportsCount} phản ánh</p>
                              </div>
                            ) : (
                              <span className="text-slate-400 italic">Điều hành toàn hệ thống</span>
                            )}
                          </td>

                          <td className="py-3.5 px-5">
                            {user.status === 'ACTIVE' ? (
                              <span className="inline-flex items-center gap-1 px-2.5 py-1 rounded-full text-[11px] font-bold bg-emerald-100 text-emerald-800">
                                <span className="w-1.5 h-1.5 rounded-full bg-emerald-500"></span> Hoạt động
                              </span>
                            ) : (
                              <div className="space-y-1">
                                <span className="inline-flex items-center gap-1 px-2.5 py-1 rounded-full text-[11px] font-bold bg-rose-100 text-rose-800">
                                  <span className="w-1.5 h-1.5 rounded-full bg-rose-500"></span> Đã khóa
                                </span>
                                {user.banReason && (
                                  <p className="text-[10px] text-rose-600 max-w-[160px] truncate" title={user.banReason}>
                                    {user.banReason}
                                  </p>
                                )}
                              </div>
                            )}
                          </td>

                          <td className="py-3.5 px-5 text-slate-500 whitespace-nowrap">
                            {user.joinedDate}
                          </td>

                          <td className="py-3.5 px-5 text-right">
                            <div className="flex items-center justify-end gap-2">
                              <button
                                onClick={() => setSelectedUserModal(user)}
                                className="px-2.5 py-1.5 rounded-lg text-xs font-semibold text-slate-700 bg-slate-100 hover:bg-slate-200 transition flex items-center gap-1"
                              >
                                <Eye className="w-3.5 h-3.5" /> Chi Tiết
                              </button>
                              {user.role !== 'ADMIN' && (
                                <button
                                  disabled={isBusy}
                                  onClick={() => handleRequestToggleBanUser(user)}
                                  className={`px-3 py-1.5 rounded-lg text-xs font-semibold transition flex items-center gap-1 disabled:opacity-50 ${
                                    user.status === 'ACTIVE'
                                      ? 'text-rose-600 bg-rose-50 hover:bg-rose-100 border border-rose-200'
                                      : 'text-emerald-700 bg-emerald-50 hover:bg-emerald-100 border border-emerald-200'
                                  }`}
                                >
                                  {user.status === 'ACTIVE' ? (
                                    <>
                                      <Lock className="w-3.5 h-3.5" /> Khóa
                                    </>
                                  ) : (
                                    <>
                                      <Unlock className="w-3.5 h-3.5" /> Mở Khóa
                                    </>
                                  )}
                                </button>
                              )}
                            </div>
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </div>

            </div>
          )}

          {/* VIEW 4: BI & MARKET ANALYTICS DASHBOARD (100% REALTIME FROM FIREBASE — FULL METRICS & CHARTS) */}
          {activeTab === 'analytics' && (
            <div className="space-y-6">

              {/* Thanh điều khiển xuất báo cáo & in ấn */}
              <div className="bg-white rounded-2xl border border-slate-200 p-4 shadow-sm flex flex-col md:flex-row md:items-center justify-between gap-3">
                <div>
                  <h3 className="text-sm font-bold text-slate-900">Báo Cáo Điều Hành & Phân Tích Thị Trường Realtime</h3>
                  <p className="text-xs text-slate-500">
                    Tổng hợp trực tiếp 100% từ Cloud Firestore: {analyticsStats.totalRooms} phòng • {analyticsStats.totalUsers} tài khoản • {analyticsStats.totalAppointments} lịch hẹn • {analyticsStats.totalContracts} hợp đồng • {analyticsStats.totalBills} hóa đơn tháng
                  </p>
                </div>
                <div className="flex flex-wrap items-center gap-2 no-print">
                  <button
                    onClick={() => {
                      downloadCsvWithBom(
                        'RentHub_Bao_Cao_Tong_Hop_He_Thong.csv',
                        ['Nhóm chỉ số', 'Chỉ tiêu', 'Giá trị thực tế', 'Ghi chú'],
                        [
                          ['Phòng trọ', 'Tổng số phòng', analyticsStats.totalRooms, `${analyticsStats.approvedRooms} công khai, ${analyticsStats.pendingRooms} chờ duyệt, ${analyticsStats.hiddenRooms} tạm ẩn, ${analyticsStats.rejectedRooms} từ chối`],
                          ['Phòng trọ', 'Tỷ lệ duyệt tin', `${analyticsStats.approvalRate}%`, 'Tính trên tổng tin đã quyết định'],
                          ['Phòng trọ', 'Tỷ lệ lấp đầy', `${analyticsStats.occupancyRate}%`, `${analyticsStats.rentedRooms} đang thuê / ${analyticsStats.totalRooms} tổng phòng`],
                          ['Phòng trọ', 'Giá thuê trung bình toàn hệ thống', `${analyticsStats.avgPriceAll} triệu/tháng`, 'Tính trên các tin có giá hợp lệ'],
                          ['Người dùng', 'Tổng người dùng', analyticsStats.totalUsers, `${analyticsStats.tenantCount} sinh viên, ${analyticsStats.landlordCount} chủ trọ, ${analyticsStats.adminCount} admin, ${analyticsStats.bannedUsersCount} bị khóa`],
                          ['Bảo lãnh KYC', 'Chủ trọ đã cấp Bảo lãnh', analyticsStats.verifiedLandlordsCount, `${analyticsStats.kycRate}% trên ${landlords.length} chủ trọ`],
                          ['Lịch hẹn', 'Tổng lịch hẹn xem phòng', analyticsStats.totalAppointments, `${analyticsStats.aptConfirmed} đã xác nhận, ${analyticsStats.aptCompleted} hoàn thành, ${analyticsStats.aptPending} chờ duyệt, ${analyticsStats.aptCancelled} đã hủy`],
                          ['Hợp đồng', 'Tổng hợp đồng điện tử', analyticsStats.totalContracts, `${analyticsStats.contractActive} đang hiệu lực, ${analyticsStats.contractPending} chờ ký, ${analyticsStats.contractCompleted} đã thanh lý`],
                          ['Hợp đồng', 'Tổng giá trị hợp đồng đang hiệu lực/tháng', formatVnd(analyticsStats.totalMonthlyContractValue), 'Tổng tiền phòng hàng tháng các HĐ đang chạy'],
                          ['Hóa đơn tháng', 'Tổng doanh thu đã xác nhận thu (PAID)', formatVnd(analyticsStats.totalRevenueCollected), `${analyticsStats.billsPaid}/${analyticsStats.totalBills} hóa đơn đã thu`],
                          ['Hóa đơn tháng', 'Tiền đang chờ thanh toán / chờ xác nhận', formatVnd(analyticsStats.totalRevenuePending), `${analyticsStats.billsPendingConfirm} chờ chủ trọ duyệt, ${analyticsStats.billsUnpaid} chưa đóng (${analyticsStats.billsOverdue} quá hạn)`],
                          ['An toàn', 'Tổng báo cáo vi phạm', analyticsStats.totalReports, `Tỷ lệ xử lý: ${analyticsStats.reportResolveRate}% (${analyticsStats.pendingReports} đang chờ)`]
                        ]
                      );
                      showToast("📊 Đã xuất Báo cáo Tổng hợp Toàn hệ thống (CSV chuẩn UTF-8)!");
                    }}
                    className="flex items-center gap-1.5 px-3.5 py-2 text-xs font-bold text-white bg-brand-600 hover:bg-brand-700 rounded-xl transition shadow-sm"
                  >
                    <Download className="w-3.5 h-3.5" /> Xuất Báo Cáo Tổng Hợp CSV
                  </button>
                  <button
                    onClick={() => window.print()}
                    className="flex items-center gap-1.5 px-3.5 py-2 text-xs font-bold text-slate-700 bg-slate-100 hover:bg-slate-200 rounded-xl transition border border-slate-200"
                  >
                    <Printer className="w-3.5 h-3.5" /> In / Lưu PDF
                  </button>
                </div>
              </div>

              {/* 6 Thẻ KPI Chính (2 hàng x 3 cột) */}
              <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-5">
                <div className="bg-white rounded-2xl p-5 border border-slate-200 shadow-sm space-y-2">
                  <div className="flex items-center justify-between">
                    <p className="text-xs font-semibold text-slate-400">Kho Phòng & Tỷ Lệ Lấp Đầy</p>
                    <Building2 className="w-4 h-4 text-brand-600" />
                  </div>
                  <div className="flex items-baseline justify-between">
                    <h3 className="text-2xl font-black text-slate-900">{analyticsStats.totalRooms} <span className="text-xs font-semibold text-slate-400">phòng</span></h3>
                    <span className="text-xs font-bold text-emerald-600 bg-emerald-50 px-2 py-0.5 rounded-full">
                      Lấp đầy {analyticsStats.occupancyRate}%
                    </span>
                  </div>
                  <p className="text-[11px] text-slate-500">
                    {analyticsStats.rentedRooms} đang thuê • {analyticsStats.availableApprovedRooms} trống công khai • Giá TB {analyticsStats.avgPriceAll} tr
                  </p>
                </div>

                <div className="bg-white rounded-2xl p-5 border border-slate-200 shadow-sm space-y-2">
                  <div className="flex items-center justify-between">
                    <p className="text-xs font-semibold text-slate-400">Chất Lượng Kiểm Duyệt Tin</p>
                    <TrendingUp className="w-4 h-4 text-brand-600" />
                  </div>
                  <div className="flex items-baseline justify-between">
                    <h3 className="text-2xl font-black text-brand-700">{analyticsStats.approvalRate}%</h3>
                    <span className="text-xs font-bold text-amber-700 bg-amber-50 px-2 py-0.5 rounded-full">
                      {analyticsStats.pendingRooms} chờ duyệt
                    </span>
                  </div>
                  <p className="text-[11px] text-slate-500">
                    {analyticsStats.approvedRooms} đã duyệt • {analyticsStats.hiddenRooms} tạm ẩn • {analyticsStats.rejectedRooms} từ chối
                  </p>
                </div>

                <div className="bg-gradient-to-br from-brand-900 to-slate-900 text-white rounded-2xl p-5 shadow-sm space-y-2">
                  <div className="flex items-center justify-between">
                    <p className="text-xs font-semibold text-brand-300">Người Dùng & Bảo Lãnh KYC</p>
                    <ShieldCheck className="w-4 h-4 text-emerald-400" />
                  </div>
                  <div className="flex items-baseline justify-between">
                    <h3 className="text-2xl font-black text-amber-400">{analyticsStats.totalUsers} <span className="text-xs font-semibold text-slate-300">tài khoản</span></h3>
                    <span className="text-xs font-bold text-emerald-300">{analyticsStats.kycRate}% KYC</span>
                  </div>
                  <p className="text-[11px] text-slate-300">
                    {analyticsStats.tenantCount} sinh viên • {analyticsStats.landlordCount} chủ trọ ({analyticsStats.verifiedLandlordsCount} Bảo lãnh)
                  </p>
                </div>

                <div className="bg-white rounded-2xl p-5 border border-slate-200 shadow-sm space-y-2">
                  <div className="flex items-center justify-between">
                    <p className="text-xs font-semibold text-slate-400">Lịch Hẹn Xem Phòng</p>
                    <Calendar className="w-4 h-4 text-sky-600" />
                  </div>
                  <div className="flex items-baseline justify-between">
                    <h3 className="text-2xl font-black text-slate-900">{analyticsStats.totalAppointments}</h3>
                    <span className="text-xs font-bold text-sky-700 bg-sky-50 px-2 py-0.5 rounded-full">
                      {analyticsStats.aptConfirmRate}% xác nhận
                    </span>
                  </div>
                  <p className="text-[11px] text-slate-500">
                    {analyticsStats.aptConfirmed} đã duyệt • {analyticsStats.aptCompleted} hoàn thành • {analyticsStats.aptPending} chờ • {analyticsStats.aptCancelled} hủy
                  </p>
                </div>

                <div className="bg-white rounded-2xl p-5 border border-slate-200 shadow-sm space-y-2">
                  <div className="flex items-center justify-between">
                    <p className="text-xs font-semibold text-slate-400">Hợp Đồng Thuê Điện Tử</p>
                    <FileText className="w-4 h-4 text-indigo-600" />
                  </div>
                  <div className="flex items-baseline justify-between">
                    <h3 className="text-2xl font-black text-indigo-700">{analyticsStats.contractActive} <span className="text-xs font-semibold text-slate-400">đang chạy</span></h3>
                    <span className="text-xs font-bold text-slate-600">Tổng {analyticsStats.totalContracts} HĐ</span>
                  </div>
                  <p className="text-[11px] text-slate-500">
                    Giá trị thuê/tháng: <strong className="text-slate-700">{formatVnd(analyticsStats.totalMonthlyContractValue)}</strong> • {analyticsStats.contractPending} chờ ký
                  </p>
                </div>

                <div className="bg-white rounded-2xl p-5 border border-slate-200 shadow-sm space-y-2">
                  <div className="flex items-center justify-between">
                    <p className="text-xs font-semibold text-slate-400">Doanh Thu Hóa Đơn Hàng Tháng</p>
                    <Receipt className="w-4 h-4 text-emerald-600" />
                  </div>
                  <div className="flex items-baseline justify-between">
                    <h3 className="text-xl font-black text-emerald-700">{formatVnd(analyticsStats.totalRevenueCollected)}</h3>
                    <span className="text-xs font-bold text-emerald-700 bg-emerald-50 px-2 py-0.5 rounded-full">
                      {analyticsStats.billsPaid}/{analyticsStats.totalBills} đã thu
                    </span>
                  </div>
                  <p className="text-[11px] text-slate-500">
                    Chờ thu: <strong className="text-amber-700">{formatVnd(analyticsStats.totalRevenuePending)}</strong> ({analyticsStats.billsPendingConfirm} chờ xác nhận • {analyticsStats.billsOverdue} quá hạn)
                  </p>
                </div>
              </div>

              {/* 2 BIỂU ĐỒ TRỰC QUAN REALTIME */}
              <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">

                {/* Biểu đồ 1: So sánh Giá thuê TB & Số lượng tin theo Khu vực */}
                <div className="bg-white rounded-2xl border border-slate-200 shadow-sm p-6 space-y-4">
                  <div className="flex items-center justify-between">
                    <div>
                      <h4 className="font-bold text-slate-900 text-sm">Biểu Đồ Giá Thuê Trung Bình & Nguồn Cung Theo Khu Vực</h4>
                      <p className="text-[11px] text-slate-500">So sánh trực tiếp giá thuê (triệu/tháng) và mật độ phòng giữa các quận/cụm trường</p>
                    </div>
                    <BarChart3 className="w-5 h-5 text-brand-600 shrink-0" />
                  </div>

                  {analyticsStats.areaRows.length === 0 ? (
                    <div className="py-10 text-center text-xs text-slate-400">Chưa có dữ liệu phòng để vẽ biểu đồ.</div>
                  ) : (
                    <div className="space-y-3.5 pt-1">
                      {analyticsStats.areaRows.map(area => {
                        const priceWidthPct = Math.max(8, Math.round((area.avgPriceNum / analyticsStats.maxAreaAvgPrice) * 100));
                        const countWidthPct = Math.max(8, Math.round((area.count / analyticsStats.maxAreaCount) * 100));
                        return (
                          <div key={area.code} className="space-y-1.5">
                            <div className="flex items-center justify-between text-xs">
                              <span className="font-bold text-slate-800 truncate pr-2">
                                <span className="font-mono text-brand-600 mr-1.5">[{area.code}]</span>
                                {area.name}
                              </span>
                              <span className="font-bold text-slate-900 shrink-0">
                                {area.avgPrice} tr/th • <span className="text-slate-500 font-semibold">{area.count} phòng</span>
                              </span>
                            </div>
                            <div className="space-y-1">
                              <div className="w-full h-2.5 bg-slate-100 rounded-full overflow-hidden">
                                <div
                                  className="h-full bg-gradient-to-r from-brand-700 to-brand-400 rounded-full transition-all duration-500"
                                  style={{ width: `${priceWidthPct}%` }}
                                  title={`Giá TB: ${area.avgPrice} triệu/tháng`}
                                />
                              </div>
                              <div className="w-full h-1.5 bg-slate-100 rounded-full overflow-hidden">
                                <div
                                  className="h-full bg-emerald-500 rounded-full transition-all duration-500"
                                  style={{ width: `${countWidthPct}%` }}
                                  title={`Số lượng: ${area.count} phòng`}
                                />
                              </div>
                            </div>
                          </div>
                        );
                      })}
                      <div className="flex items-center gap-4 pt-2 border-t border-slate-100 text-[11px] text-slate-500">
                        <span className="flex items-center gap-1.5">
                          <span className="w-2.5 h-2.5 rounded-full bg-brand-600"></span> Thanh trên: Giá thuê TB (tr/tháng)
                        </span>
                        <span className="flex items-center gap-1.5">
                          <span className="w-2.5 h-2.5 rounded-full bg-emerald-500"></span> Thanh dưới: Số lượng tin phòng
                        </span>
                      </div>
                    </div>
                  )}
                </div>

                {/* Biểu đồ 2: Cơ cấu vận hành & An toàn hệ thống */}
                <div className="bg-white rounded-2xl border border-slate-200 shadow-sm p-6 space-y-5">
                  <div className="flex items-center justify-between">
                    <div>
                      <h4 className="font-bold text-slate-900 text-sm">Cơ Cấu Vận Hành & An Toàn Tin Đăng</h4>
                      <p className="text-[11px] text-slate-500">Phân bổ tỷ trọng trạng thái theo thời gian thực trên toàn bộ nghiệp vụ RentHub</p>
                    </div>
                    <ShieldAlert className="w-5 h-5 text-rose-500 shrink-0" />
                  </div>

                  {/* Thanh cơ cấu Phòng trọ */}
                  <div className="space-y-1.5">
                    <div className="flex justify-between text-xs">
                      <span className="font-bold text-slate-700">Trạng thái bài đăng phòng ({analyticsStats.totalRooms})</span>
                      <span className="text-slate-500">{analyticsStats.approvedRooms} duyệt • {analyticsStats.pendingRooms} chờ • {analyticsStats.hiddenRooms} ẩn • {analyticsStats.rejectedRooms} từ chối</span>
                    </div>
                    <div className="w-full h-3 bg-slate-100 rounded-full overflow-hidden flex">
                      {analyticsStats.totalRooms > 0 && (
                        <>
                          <div className="h-full bg-emerald-500" style={{ width: `${(analyticsStats.approvedRooms / analyticsStats.totalRooms) * 100}%` }} title="Đã duyệt" />
                          <div className="h-full bg-amber-400" style={{ width: `${(analyticsStats.pendingRooms / analyticsStats.totalRooms) * 100}%` }} title="Chờ duyệt" />
                          <div className="h-full bg-slate-600" style={{ width: `${(analyticsStats.hiddenRooms / analyticsStats.totalRooms) * 100}%` }} title="Tạm ẩn" />
                          <div className="h-full bg-rose-500" style={{ width: `${(analyticsStats.rejectedRooms / analyticsStats.totalRooms) * 100}%` }} title="Từ chối" />
                        </>
                      )}
                    </div>
                  </div>

                  {/* Thanh cơ cấu Lịch hẹn */}
                  <div className="space-y-1.5">
                    <div className="flex justify-between text-xs">
                      <span className="font-bold text-slate-700">Trạng thái lịch hẹn xem phòng ({analyticsStats.totalAppointments})</span>
                      <span className="text-slate-500">{analyticsStats.aptConfirmed + analyticsStats.aptCompleted} thành công • {analyticsStats.aptPending} chờ • {analyticsStats.aptCancelled} hủy</span>
                    </div>
                    <div className="w-full h-3 bg-slate-100 rounded-full overflow-hidden flex">
                      {analyticsStats.totalAppointments > 0 && (
                        <>
                          <div className="h-full bg-sky-500" style={{ width: `${((analyticsStats.aptConfirmed + analyticsStats.aptCompleted) / analyticsStats.totalAppointments) * 100}%` }} title="Xác nhận / Hoàn thành" />
                          <div className="h-full bg-amber-400" style={{ width: `${(analyticsStats.aptPending / analyticsStats.totalAppointments) * 100}%` }} title="Chờ duyệt" />
                          <div className="h-full bg-rose-400" style={{ width: `${(analyticsStats.aptCancelled / analyticsStats.totalAppointments) * 100}%` }} title="Đã hủy / Tự hủy 2h" />
                        </>
                      )}
                    </div>
                  </div>

                  {/* Thanh cơ cấu Hóa đơn tháng */}
                  <div className="space-y-1.5">
                    <div className="flex justify-between text-xs">
                      <span className="font-bold text-slate-700">Tiến độ thu hóa đơn hàng tháng ({analyticsStats.totalBills})</span>
                      <span className="text-slate-500">{analyticsStats.billsPaid} đã thu • {analyticsStats.billsPendingConfirm} chờ xác nhận • {analyticsStats.billsUnpaid} chưa đóng</span>
                    </div>
                    <div className="w-full h-3 bg-slate-100 rounded-full overflow-hidden flex">
                      {analyticsStats.totalBills > 0 && (
                        <>
                          <div className="h-full bg-emerald-500" style={{ width: `${(analyticsStats.billsPaid / analyticsStats.totalBills) * 100}%` }} title="Đã thu đủ" />
                          <div className="h-full bg-blue-500" style={{ width: `${(analyticsStats.billsPendingConfirm / analyticsStats.totalBills) * 100}%` }} title="Khách báo đã đóng" />
                          <div className="h-full bg-amber-500" style={{ width: `${(analyticsStats.billsUnpaid / analyticsStats.totalBills) * 100}%` }} title="Chưa thanh toán" />
                        </>
                      )}
                    </div>
                  </div>

                  {/* Phân tích Báo cáo Vi phạm */}
                  <div className="pt-3 border-t border-slate-100 space-y-2">
                    <div className="flex items-center justify-between text-xs">
                      <span className="font-bold text-slate-800">Phân loại báo cáo vi phạm ({analyticsStats.totalReports} phiếu)</span>
                      <span className="px-2 py-0.5 rounded-full text-[10px] font-bold bg-emerald-50 text-emerald-700">
                        Đã xử lý {analyticsStats.reportResolveRate}%
                      </span>
                    </div>
                    {analyticsStats.reportCategories.length === 0 ? (
                      <p className="text-[11px] text-slate-400 italic">Chưa ghi nhận báo cáo vi phạm nào trên hệ thống.</p>
                    ) : (
                      <div className="flex flex-wrap gap-2">
                        {analyticsStats.reportCategories.map(cat => (
                          <span key={cat.name} className="px-2.5 py-1 rounded-lg bg-rose-50 border border-rose-100 text-rose-700 text-[11px] font-semibold">
                            {cat.name}: <strong>{cat.count}</strong>
                          </span>
                        ))}
                      </div>
                    )}
                  </div>
                </div>
              </div>

              {/* Bảng Thống Kê Chi Tiết Theo Khu Vực Thực Tế Từ Firestore */}
              <div className="bg-white rounded-2xl border border-slate-200 shadow-sm p-6 space-y-4">
                <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
                  <div>
                    <h4 className="font-bold text-slate-900 text-base">Bảng Thống Kê Mặt Bằng Giá & Tỷ Lệ Lấp Đầy Theo Khu Vực</h4>
                    <p className="text-xs text-slate-500">Tổng hợp trực tiếp 100% từ {analyticsStats.totalRooms} bài đăng thực tế trên Firebase Cloud Firestore</p>
                  </div>
                  <button 
                    onClick={() => {
                      downloadCsvWithBom(
                        'RentHub_Bao_Cao_Thi_Truong_Live.csv',
                        ['Khu vực', 'Mã', 'Số bài đăng', 'Đang thuê', 'Còn trống công khai', 'Khoảng giá (tr/tháng)', 'Giá TB (triệu/tháng)', 'Tỷ lệ lấp đầy', 'Tỷ lệ còn trống'],
                        analyticsStats.areaRows.map(c => [
                          c.name,
                          c.code,
                          c.count,
                          c.rentedCount,
                          c.vacantCount,
                          `${c.minPrice} - ${c.maxPrice}`,
                          c.avgPrice,
                          c.occupancyRate,
                          c.vacancyRate
                        ])
                      );
                      showToast("📊 Đã xuất báo cáo thị trường khu vực (CSV chuẩn UTF-8 Excel) thành công!");
                    }}
                    className="no-print flex items-center gap-1.5 px-3.5 py-2 text-xs font-bold text-brand-700 bg-brand-50 hover:bg-brand-100 rounded-xl transition border border-brand-200 shrink-0"
                  >
                    <Download className="w-4 h-4" /> Xuất CSV Khu Vực
                  </button>
                </div>

                <div className="overflow-x-auto">
                  <table className="w-full text-left text-xs text-slate-600">
                    <thead className="bg-slate-50 border-b border-slate-200 text-slate-500 uppercase tracking-wider font-bold">
                      <tr>
                        <th className="py-3 px-4">Khu Vực</th>
                        <th className="py-3 px-4">Mã</th>
                        <th className="py-3 px-4">Số Tin Đăng</th>
                        <th className="py-3 px-4">Đang Thuê</th>
                        <th className="py-3 px-4">Còn Trống</th>
                        <th className="py-3 px-4">Khoảng Giá</th>
                        <th className="py-3 px-4">Giá Trung Bình</th>
                        <th className="py-3 px-4">Lấp Đầy</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-slate-100 font-medium">
                      {analyticsStats.areaRows.length === 0 ? (
                        <tr>
                          <td colSpan={8} className="py-8 text-center text-slate-400">Chưa có bài đăng phòng trọ nào trên Firebase Firestore.</td>
                        </tr>
                      ) : analyticsStats.areaRows.map(item => (
                        <tr key={item.code} className="hover:bg-slate-50">
                          <td className="py-3.5 px-4 font-bold text-slate-800">{item.name}</td>
                          <td className="py-3.5 px-4 font-mono font-bold text-brand-600">{item.code}</td>
                          <td className="py-3.5 px-4">{item.count} tin</td>
                          <td className="py-3.5 px-4 font-semibold text-indigo-700">{item.rentedCount} phòng</td>
                          <td className="py-3.5 px-4 font-semibold text-emerald-600">{item.vacantCount} phòng</td>
                          <td className="py-3.5 px-4 text-slate-500">{item.minPrice} – {item.maxPrice} tr</td>
                          <td className="py-3.5 px-4 font-bold text-slate-900">{item.avgPrice} tr/tháng</td>
                          <td className="py-3.5 px-4">
                            <span className="px-2 py-0.5 rounded-full text-[11px] font-bold bg-brand-50 text-brand-700">
                              {item.occupancyRate}
                            </span>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>

            </div>
          )}

        </div>

      </main>

      {/* MODAL TỪ CHỐI BÀI ĐĂNG */}
      {rejectModalRoom && (
        <div className="fixed inset-0 z-50 bg-slate-900/60 backdrop-blur-sm flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl max-w-md w-full p-6 shadow-2xl space-y-4 animate-in fade-in zoom-in-95">
            <div className="flex items-center justify-between border-b border-slate-100 pb-3">
              <h3 className="font-bold text-base text-slate-900 flex items-center gap-2">
                <XCircle className="w-5 h-5 text-rose-500" /> Từ Chối Bài Đăng
              </h3>
              <button onClick={() => setRejectModalRoom(null)} className="text-slate-400 hover:text-slate-600">
                <X className="w-5 h-5" />
              </button>
            </div>

            <p className="text-xs text-slate-600">
              Nhập lý do từ chối tin đăng phòng <strong className="text-slate-800">{rejectModalRoom.roomCode} - {rejectModalRoom.title}</strong> để gửi phản hồi hướng dẫn sửa đổi cho chủ trọ:
            </p>

            <textarea
              rows={4}
              value={rejectReasonInput}
              onChange={e => setRejectReasonInput(e.target.value)}
              placeholder="Ví dụ: Hình ảnh phòng bị mờ, vui lòng chụp thêm ảnh nhà vệ sinh và bổ sung giá điện nước thực tế..."
              className="w-full text-xs p-3 border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-rose-500/20"
            />

            <div className="flex justify-end gap-2.5 pt-2">
              <button
                onClick={() => setRejectModalRoom(null)}
                className="px-4 py-2 text-xs font-semibold text-slate-600 hover:bg-slate-100 rounded-xl transition"
              >
                Hủy
              </button>
              <button
                onClick={handleConfirmRejectRoom}
                className="px-4 py-2 text-xs font-bold text-white bg-rose-600 hover:bg-rose-700 rounded-xl transition shadow"
              >
                Xác Nhận Từ Chối
              </button>
            </div>
          </div>
        </div>
      )}

      {/* MODAL KHÓA TÀI KHOẢN NGƯỜI DÙNG (KÈM LÝ DO) */}
      {banModalUser && (
        <div className="fixed inset-0 z-50 bg-slate-900/60 backdrop-blur-sm flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl max-w-md w-full p-6 shadow-2xl space-y-4">
            <div className="flex items-center justify-between border-b border-slate-100 pb-3">
              <h3 className="font-bold text-base text-slate-900 flex items-center gap-2">
                <Lock className="w-5 h-5 text-rose-500" /> Khóa Tài Khoản Người Dùng
              </h3>
              <button onClick={() => setBanModalUser(null)} className="text-slate-400 hover:text-slate-600">
                <X className="w-5 h-5" />
              </button>
            </div>

            <p className="text-xs text-slate-600 leading-relaxed">
              Tài khoản <strong className="text-slate-900">{banModalUser.fullName}</strong> ({banModalUser.email}) sẽ ngay lập tức bị chặn đăng nhập trên ứng dụng RentHub Android cho đến khi Quản trị viên mở khóa lại.
            </p>

            <div className="flex flex-wrap gap-1.5">
              {[
                'Đăng tin giả mạo / sai giá thực tế nhiều lần',
                'Spam lịch hẹn xem phòng hoặc báo cáo sai sự thật',
                'Vi phạm quy định cộng đồng RentHub'
              ].map(preset => (
                <button
                  key={preset}
                  type="button"
                  onClick={() => setBanReasonInput(preset)}
                  className="text-[11px] px-2.5 py-1 rounded-lg bg-slate-100 hover:bg-rose-50 hover:text-rose-700 text-slate-600 font-medium transition"
                >
                  + {preset}
                </button>
              ))}
            </div>

            <textarea
              rows={3}
              value={banReasonInput}
              onChange={e => setBanReasonInput(e.target.value)}
              placeholder="Nhập lý do khóa tài khoản cụ thể..."
              className="w-full text-xs p-3 border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-rose-500/20"
            />

            <div className="flex justify-end gap-2.5 pt-2">
              <button
                onClick={() => setBanModalUser(null)}
                className="px-4 py-2 text-xs font-semibold text-slate-600 hover:bg-slate-100 rounded-xl transition"
              >
                Hủy
              </button>
              <button
                disabled={processingUserId === banModalUser.id}
                onClick={() => handleExecuteToggleBanUser(banModalUser.id, 'BANNED', banReasonInput)}
                className="px-4 py-2 text-xs font-bold text-white bg-rose-600 hover:bg-rose-700 disabled:opacity-50 rounded-xl transition shadow flex items-center gap-1.5"
              >
                <Lock className="w-3.5 h-3.5" /> Xác Nhận Khóa Tài Khoản
              </button>
            </div>
          </div>
        </div>
      )}

      {/* MODAL CHI TIẾT NGƯỜI DÙNG & PHÂN QUYỀN */}
      {selectedUserModal && (() => {
        const u = selectedUserModal;
        const summary = getUserActivitySummary(u);
        const isBusy = processingUserId === u.id;
        return (
          <div className="fixed inset-0 z-50 bg-slate-900/60 backdrop-blur-sm flex items-center justify-center p-4">
            <div className="bg-white rounded-3xl max-w-xl w-full p-6 shadow-2xl space-y-5 max-h-[90vh] overflow-y-auto">
              <div className="flex items-center justify-between border-b border-slate-100 pb-3">
                <h3 className="font-bold text-base text-slate-900 flex items-center gap-2">
                  <Users className="w-5 h-5 text-brand-600" /> Hồ Sơ & Hoạt Động Người Dùng
                </h3>
                <button onClick={() => setSelectedUserModal(null)} className="text-slate-400 hover:text-slate-600">
                  <X className="w-5 h-5" />
                </button>
              </div>

              <div className="flex items-center gap-4">
                {u.avatar ? (
                  <img src={u.avatar} alt={u.fullName} className="w-14 h-14 rounded-2xl object-cover border border-slate-200" />
                ) : (
                  <div className="w-14 h-14 rounded-2xl bg-brand-100 text-brand-700 font-extrabold text-lg flex items-center justify-center">
                    {(u.fullName || 'RH').substring(0, 2).toUpperCase()}
                  </div>
                )}
                <div className="min-w-0 flex-1">
                  <div className="flex items-center gap-2 flex-wrap">
                    <h4 className="font-bold text-base text-slate-900">{u.fullName}</h4>
                    <span className={`px-2 py-0.5 rounded-full text-[10px] font-bold ${
                      u.status === 'ACTIVE' ? 'bg-emerald-100 text-emerald-800' : 'bg-rose-100 text-rose-800'
                    }`}>
                      {u.status === 'ACTIVE' ? 'Đang hoạt động' : 'Đã bị khóa'}
                    </span>
                  </div>
                  <p className="text-xs text-slate-500 flex items-center gap-1.5 mt-1">
                    <Mail className="w-3.5 h-3.5 text-slate-400" /> {u.email}
                  </p>
                  <p className="text-xs text-slate-500 flex items-center gap-1.5 mt-0.5">
                    <Phone className="w-3.5 h-3.5 text-slate-400" /> {u.phoneNumber || u.phone} • Tham gia: {u.joinedDate}
                  </p>
                </div>
              </div>

              <div className="bg-slate-50 rounded-xl p-3.5 border border-slate-100 text-xs space-y-1.5">
                <div className="flex justify-between gap-2">
                  <span className="text-slate-400">Mã định danh (UID):</span>
                  <span className="font-mono font-bold text-slate-700 truncate">{u.id}</span>
                </div>
                <div className="flex justify-between gap-2">
                  <span className="text-slate-400">Vai trò hiện tại:</span>
                  <span className="font-bold text-brand-700">
                    {u.role === 'LANDLORD' ? 'Chủ trọ cơ sở (LANDLORD)' : u.role === 'ADMIN' ? 'Quản trị viên (ADMIN)' : 'Khách thuê sinh viên (TENANT)'}
                  </span>
                </div>
                {u.role === 'LANDLORD' && (
                  <>
                    <div className="flex justify-between gap-2">
                      <span className="text-slate-400">Bảo lãnh & KYC:</span>
                      <span className={`font-bold ${u.isVerified ? 'text-emerald-600' : 'text-amber-600'}`}>
                        {u.isVerified ? `Đã xác minh (${u.guaranteeSignedDate || 'Hoạt động'})` : 'Chưa xác minh Bảo lãnh'}
                      </span>
                    </div>
                    {u.cccd && (
                      <div className="flex justify-between gap-2">
                        <span className="text-slate-400">CCCD / GPKD:</span>
                        <span className="font-mono font-semibold text-slate-700">{u.cccd}{u.gpkd ? ` • ${u.gpkd}` : ''}</span>
                      </div>
                    )}
                  </>
                )}
                {u.status === 'BANNED' && u.banReason && (
                  <div className="mt-2 p-2.5 rounded-lg bg-rose-50 border border-rose-200 text-rose-700">
                    <strong>Lý do khóa ({u.bannedAtFormatted || 'Gần đây'}):</strong> {u.banReason}
                  </div>
                )}
              </div>

              {/* Thống kê hoạt động Live từ Firestore */}
              {u.role !== 'ADMIN' && summary && (
                <div className="space-y-2">
                  <p className="text-xs font-bold text-slate-700 uppercase tracking-wider">Hoạt Động Thực Tế Trên Hệ Thống</p>
                  <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 text-center">
                    {u.role === 'LANDLORD' ? (
                      <>
                        <div className="bg-brand-50/70 rounded-xl p-3 border border-brand-100">
                          <p className="text-lg font-black text-brand-700">{summary.ownedRoomsCount}</p>
                          <p className="text-[10px] font-semibold text-slate-500">Phòng đăng ({summary.rentedOwnedRooms} thuê)</p>
                        </div>
                        <div className="bg-indigo-50/70 rounded-xl p-3 border border-indigo-100">
                          <p className="text-lg font-black text-indigo-700">{summary.contractsCount}</p>
                          <p className="text-[10px] font-semibold text-slate-500">Hợp đồng ({summary.activeContracts} chạy)</p>
                        </div>
                        <div className="bg-emerald-50/70 rounded-xl p-3 border border-emerald-100">
                          <p className="text-lg font-black text-emerald-700">{summary.paidBillsCount}/{summary.billsCount}</p>
                          <p className="text-[10px] font-semibold text-slate-500">Hóa đơn đã thu</p>
                        </div>
                        <div className="bg-rose-50/70 rounded-xl p-3 border border-rose-100">
                          <p className="text-lg font-black text-rose-700">{summary.reportsCount}</p>
                          <p className="text-[10px] font-semibold text-slate-500">Báo cáo liên quan</p>
                        </div>
                      </>
                    ) : (
                      <>
                        <div className="bg-sky-50/70 rounded-xl p-3 border border-sky-100">
                          <p className="text-lg font-black text-sky-700">{summary.appointmentsCount}</p>
                          <p className="text-[10px] font-semibold text-slate-500">Lịch hẹn xem phòng</p>
                        </div>
                        <div className="bg-indigo-50/70 rounded-xl p-3 border border-indigo-100">
                          <p className="text-lg font-black text-indigo-700">{summary.contractsCount}</p>
                          <p className="text-[10px] font-semibold text-slate-500">Hợp đồng ({summary.activeContracts} chạy)</p>
                        </div>
                        <div className="bg-emerald-50/70 rounded-xl p-3 border border-emerald-100">
                          <p className="text-lg font-black text-emerald-700">{summary.paidBillsCount}/{summary.billsCount}</p>
                          <p className="text-[10px] font-semibold text-slate-500">Hóa đơn đã đóng</p>
                        </div>
                        <div className="bg-amber-50/70 rounded-xl p-3 border border-amber-100">
                          <p className="text-lg font-black text-amber-700">{summary.reportsCount}</p>
                          <p className="text-[10px] font-semibold text-slate-500">Phản ánh đã gửi</p>
                        </div>
                      </>
                    )}
                  </div>
                  {summary.paidBillsSum > 0 && (
                    <p className="text-[11px] text-emerald-700 bg-emerald-50 border border-emerald-100 rounded-xl px-3 py-2 font-semibold">
                      💵 Tổng tiền hóa đơn đã thanh toán xác nhận: {formatVnd(summary.paidBillsSum)}
                    </p>
                  )}
                </div>
              )}

              {/* Hành động phân quyền & khóa tài khoản */}
              <div className="flex flex-wrap items-center justify-between gap-2.5 pt-3 border-t border-slate-100">
                {u.role !== 'ADMIN' ? (
                  <div className="flex flex-wrap gap-2">
                    <button
                      disabled={isBusy}
                      onClick={() => handleSwitchUserRole(u, u.role === 'LANDLORD' ? 'TENANT' : 'LANDLORD')}
                      className="px-3.5 py-2 text-xs font-bold text-brand-700 bg-brand-50 hover:bg-brand-100 disabled:opacity-50 border border-brand-200 rounded-xl transition flex items-center gap-1.5"
                    >
                      <ArrowLeftRight className="w-3.5 h-3.5" />
                      Chuyển sang {u.role === 'LANDLORD' ? 'Khách thuê' : 'Chủ trọ'}
                    </button>
                    <button
                      disabled={isBusy}
                      onClick={() => handleRequestToggleBanUser(u)}
                      className={`px-3.5 py-2 text-xs font-bold disabled:opacity-50 rounded-xl transition flex items-center gap-1.5 ${
                        u.status === 'ACTIVE'
                          ? 'text-rose-700 bg-rose-50 hover:bg-rose-100 border border-rose-200'
                          : 'text-white bg-emerald-600 hover:bg-emerald-700'
                      }`}
                    >
                      {u.status === 'ACTIVE' ? (
                        <>
                          <Lock className="w-3.5 h-3.5" /> Khóa Tài Khoản
                        </>
                      ) : (
                        <>
                          <Unlock className="w-3.5 h-3.5" /> Mở Khóa Tài Khoản
                        </>
                      )}
                    </button>
                  </div>
                ) : (
                  <span className="text-xs text-slate-400 italic">Tài khoản Quản trị viên được bảo vệ hệ thống</span>
                )}

                <button
                  onClick={() => setSelectedUserModal(null)}
                  className="px-4 py-2 text-xs font-bold text-slate-700 bg-slate-100 hover:bg-slate-200 rounded-xl transition ml-auto"
                >
                  Đóng
                </button>
              </div>
            </div>
          </div>
        );
      })()}

      {/* MODAL CHI TIẾT PHÒNG */}
      {selectedRoomModal && (
        <div className="fixed inset-0 z-50 bg-slate-900/60 backdrop-blur-sm flex items-center justify-center p-4">
          <div className="bg-white rounded-3xl max-w-2xl w-full p-6 shadow-2xl space-y-4 max-h-[90vh] overflow-y-auto">
            <div className="flex items-center justify-between border-b border-slate-100 pb-3">
              <h3 className="font-bold text-base text-slate-900">Chi Tiết Kiểm Định Tin Đăng</h3>
              <button onClick={() => setSelectedRoomModal(null)} className="text-slate-400 hover:text-slate-600">
                <X className="w-5 h-5" />
              </button>
            </div>

            {selectedRoomModal.imageUrl ? (
              <img 
                src={selectedRoomModal.imageUrl} 
                alt={selectedRoomModal.title}
                className="w-full h-56 object-cover rounded-2xl" 
              />
            ) : (
              <div className="w-full h-44 rounded-2xl bg-slate-100 border border-slate-200 flex flex-col items-center justify-center text-slate-400 text-xs gap-1.5">
                <Building2 className="w-8 h-8 text-slate-300" />
                <span>Chưa có ảnh URL công khai trên Cloud</span>
              </div>
            )}

            <div className="space-y-2">
              <div className="flex justify-between items-baseline">
                <h4 className="font-bold text-lg text-slate-900">{selectedRoomModal.title}</h4>
                <span className="text-brand-700 font-extrabold text-lg">{formatVnd(selectedRoomModal.price)}</span>
              </div>
              <p className="text-xs text-slate-600 flex items-center gap-1">
                <MapPin className="w-3.5 h-3.5 text-slate-400" /> {selectedRoomModal.address} {selectedRoomModal.distanceDisplay ? `(${selectedRoomModal.distanceDisplay})` : ''}
              </p>
            </div>

            <div className="grid grid-cols-2 gap-3 text-xs bg-slate-50 p-3.5 rounded-xl border border-slate-100">
              <div><span className="text-slate-400">Mã phòng:</span> <strong>{selectedRoomModal.roomCode || 'Chưa đặt'}</strong></div>
              <div><span className="text-slate-400">Diện tích:</span> <strong>{selectedRoomModal.area > 0 ? `${selectedRoomModal.area} m²` : 'Chưa cập nhật'}</strong></div>
              <div><span className="text-slate-400">Chủ cơ sở:</span> <strong>{selectedRoomModal.landlordName}</strong></div>
              <div><span className="text-slate-400">SĐT:</span> <strong>{selectedRoomModal.landlordPhone}</strong></div>
              <div><span className="text-slate-400">Tiền điện:</span> <strong>{selectedRoomModal.electricityDisplay}</strong></div>
              <div><span className="text-slate-400">Tiền nước:</span> <strong>{selectedRoomModal.waterDisplay}</strong></div>
            </div>

            <div className="space-y-1">
              <p className="text-xs font-semibold text-slate-700">Tiện ích đăng ký:</p>
              <div className="flex flex-wrap gap-1.5">
                {selectedRoomModal.amenities?.map((amenity, idx) => (
                  <span key={idx} className="px-2.5 py-1 text-xs bg-slate-100 rounded-lg text-slate-600 font-medium">
                    {amenity}
                  </span>
                ))}
              </div>
            </div>

            <div className="flex justify-end gap-2.5 pt-3 border-t border-slate-100">
              {(selectedRoomModal.status === 'HIDDEN' || selectedRoomModal.status === 'REJECTED') && (
                <button
                  disabled={processingRoomId === selectedRoomModal.id}
                  onClick={() => handleApproveRoom(selectedRoomModal.id)}
                  className="px-4 py-2 text-xs font-bold text-white bg-emerald-600 hover:bg-emerald-700 disabled:opacity-50 rounded-xl transition flex items-center gap-1.5 shadow-sm"
                >
                  <Unlock className="w-4 h-4" /> Mở Lại Bài Đăng
                </button>
              )}
              {selectedRoomModal.status === 'APPROVED' && (
                <button
                  disabled={processingRoomId === selectedRoomModal.id}
                  onClick={() => handleHideRoom(selectedRoomModal.id)}
                  className="px-4 py-2 text-xs font-bold text-rose-700 bg-rose-50 hover:bg-rose-100 disabled:opacity-50 border border-rose-200 rounded-xl transition flex items-center gap-1.5"
                >
                  <EyeOff className="w-4 h-4" /> Tạm Ẩn Bài Đăng
                </button>
              )}
              <button
                onClick={() => setSelectedRoomModal(null)}
                className="px-5 py-2 text-xs font-bold text-slate-700 bg-slate-100 hover:bg-slate-200 rounded-xl transition"
              >
                Đóng
              </button>
            </div>
          </div>
        </div>
      )}

    </div>
  );
}
