import React, { useState, useEffect, useMemo } from 'react';
import { 
  Building2, ShieldCheck, Users, BarChart3, 
  CheckCircle2, XCircle, Search, RefreshCw, Eye, 
  ArrowUpRight, Lock, Unlock, 
  MapPin, ChevronRight, Check, X,
  TrendingUp, Download, Sparkles, AlertCircle,
  Flag, EyeOff, ShieldAlert
} from 'lucide-react';
import { 
  refreshAllFromFirestore,
  subscribeRooms,
  subscribeLandlords,
  subscribeReports,
  subscribeUsers,
  approveRoomInFirestore,
  rejectRoomInFirestore,
  confirmLandlordGuaranteeInFirestore,
  resolveReportInFirestore,
  toggleBanUserInFirestore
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

  // Filter & Search States
  const [roomFilter, setRoomFilter] = useState('ALL');
  const [userRoleFilter, setUserRoleFilter] = useState('ALL');
  const [userSearch, setUserSearch] = useState('');
  const [selectedRoomModal, setSelectedRoomModal] = useState(null);
  const [rejectModalRoom, setRejectModalRoom] = useState(null);
  const [rejectReasonInput, setRejectReasonInput] = useState('');
  const [toastMessage, setToastMessage] = useState(null);

  // 1. KẾT NỐI REALTIME FIREBASE FIRESTORE (ZERO MOCK FALLBACK)
  useEffect(() => {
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
      setReports(Array.isArray(data) ? data : []);
    });

    const unsubUsers = subscribeUsers(data => {
      setUsers(Array.isArray(data) ? data : []);
    });

    return () => {
      unsubRooms();
      unsubLandlords();
      unsubReports();
      unsubUsers();
    };
  }, []);

  const showToast = (msg) => {
    setToastMessage(msg);
    setTimeout(() => setToastMessage(null), 3500);
  };

  // 1. MODERATION ACTIONS
  const handleApproveRoom = async (roomId) => {
    const ok = await approveRoomInFirestore(roomId);
    if (!ok) {
      showToast("❌ Không thể cập nhật trạng thái phê duyệt lên Firebase Firestore.");
      return;
    }
    setRooms(prev => prev.map(r => r.id === roomId ? { ...r, status: 'APPROVED', rejectReason: '' } : r));
    showToast("✅ Đã phê duyệt phòng trên Firebase! Tin đã hiển thị công khai trên App Mobile.");
    if (selectedRoomModal?.id === roomId) setSelectedRoomModal(null);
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
    const ok = await resolveReportInFirestore(reportId, actionType, note);
    if (!ok) {
      showToast("❌ Lỗi cập nhật xử lý báo cáo lên Firebase Firestore.");
      return;
    }
    setReports(prev => prev.map(r => r.id === reportId ? { ...r, status: actionType, adminNotes: note } : r));
    showToast(actionType === 'HIDDEN_ROOM'
      ? "🚫 Đã tạm ẩn bài đăng vi phạm trên Firebase."
      : "✅ Đã xử lý báo cáo vi phạm trên Firebase.");
  };

  // 4. USER BAN / UNBAN
  const handleToggleBanUser = async (userId) => {
    const targetUser = users.find(u => u.id === userId);
    const newStatus = targetUser?.status === 'ACTIVE' ? 'BANNED' : 'ACTIVE';
    const ok = await toggleBanUserInFirestore(userId, newStatus);
    if (!ok) {
      showToast("❌ Không thể cập nhật trạng thái tài khoản lên Firebase.");
      return;
    }
    setUsers(prev => prev.map(u => u.id === userId ? { ...u, status: newStatus } : u));
    showToast(newStatus === 'BANNED' ? `⛔ Đã khóa tài khoản trên Firebase` : `✅ Đã mở khóa tài khoản trên Firebase`);
  };

  // Tính toán thống kê Analytics thực tế 100% từ dữ liệu Cloud Firestore
  const analyticsStats = useMemo(() => {
    const totalRooms = rooms.length;
    const approvedRooms = rooms.filter(r => r.status === 'APPROVED').length;
    const rejectedRooms = rooms.filter(r => r.status === 'REJECTED').length;
    const decidedRooms = approvedRooms + rejectedRooms;
    const approvalRate = decidedRooms > 0 ? ((approvedRooms / decidedRooms) * 100).toFixed(1) : '0.0';

    const totalUsers = users.length;
    const tenantCount = users.filter(u => u.role === 'TENANT').length;
    const landlordCount = users.filter(u => u.role === 'LANDLORD').length;
    const verifiedLandlordsCount = landlords.filter(l => l.guaranteeStatus === 'APPROVED' || l.isVerified).length;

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
      } else if (addr.includes('hoàng mai') || addr.includes('lĩnh nam')) {
        areaName = 'Hoàng Mai';
        areaCode = 'HMA';
      }

      const entry = areaMap.get(areaCode) || { name: areaName, code: areaCode, count: 0, priceSum: 0, priceCount: 0, vacantCount: 0 };
      entry.count += 1;
      if (Number(r.price) > 0) {
        entry.priceSum += Number(r.price);
        entry.priceCount += 1;
      }
      if (r.occupancyStatus !== 'RENTED' && r.status === 'APPROVED') {
        entry.vacantCount += 1;
      }
      areaMap.set(areaCode, entry);
    });

    const areaRows = Array.from(areaMap.values())
      .map(item => ({
        name: item.name,
        code: item.code,
        count: item.count,
        avgPrice: item.priceCount > 0 ? (item.priceSum / item.priceCount / 1_000_000).toFixed(2) : '0.00',
        vacancyRate: item.count > 0 ? `${Math.round((item.vacantCount / item.count) * 100)}%` : '0%'
      }))
      .sort((a, b) => b.count - a.count);

    return {
      totalRooms,
      approvedRooms,
      rejectedRooms,
      approvalRate,
      totalUsers,
      tenantCount,
      landlordCount,
      verifiedLandlordsCount,
      areaRows
    };
  }, [rooms, users, landlords]);

  const formatVnd = (num) => {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(num);
  };

  // Stats Counters
  const pendingRoomsCount = rooms.filter(r => r.status === 'PENDING_REVIEW').length;
  const pendingLandlordsCount = landlords.filter(l => l.guaranteeStatus === 'PENDING' || l.kycStatus === 'PENDING').length;
  const pendingReportsCount = reports.filter(r => r.status === 'PENDING').length;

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
                  showToast("🔄 Đã đồng bộ lại dữ liệu mới nhất từ Firebase Cloud Firestore!");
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
                                onClick={() => handleApproveRoom(room.id)}
                                className="flex-1 bg-emerald-600 hover:bg-emerald-700 text-white font-bold py-2 px-3 rounded-xl text-xs transition flex items-center justify-center gap-1.5 shadow-sm"
                              >
                                <Check className="w-4 h-4" /> Phê Duyệt
                              </button>
                              <button
                                onClick={() => handleOpenRejectModal(room)}
                                className="flex-1 bg-rose-50 hover:bg-rose-100 text-rose-700 font-semibold py-2 px-3 rounded-xl text-xs transition flex items-center justify-center gap-1.5 border border-rose-200"
                              >
                                <X className="w-4 h-4" /> Từ Chối
                              </button>
                            </>
                          ) : (
                            <button
                              onClick={() => setSelectedRoomModal(room)}
                              className="w-full bg-slate-100 hover:bg-slate-200 text-slate-700 font-semibold py-2 rounded-xl text-xs transition flex items-center justify-center gap-1.5"
                            >
                              <Eye className="w-4 h-4" /> Xem Chi Tiết
                            </button>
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
              <div className="flex justify-between items-center border-b border-slate-200 pb-4">
                <div>
                  <h3 className="text-base font-bold text-slate-800">Danh Sách Báo Cáo Vi Phạm Tin Đăng (Từ Sinh Viên)</h3>
                  <p className="text-xs text-slate-500">Tiếp nhận và xử lý phản ánh về phòng trọ sai lệch ảnh, tin ảo câu view hoặc báo sai giá</p>
                </div>
                <div className="flex items-center gap-2">
                  <span className="text-xs px-3 py-1 rounded-full bg-rose-100 text-rose-800 font-bold">
                    {pendingReportsCount} báo cáo đang chờ xử lý
                  </span>
                </div>
              </div>

              <div className="space-y-4">
                {reports.map(report => (
                  <div 
                    key={report.id}
                    className="bg-white rounded-2xl border border-slate-200 shadow-sm p-6 space-y-4 hover:shadow-md transition"
                  >
                    <div className="flex items-start justify-between">
                      <div className="space-y-1">
                        <div className="flex items-center gap-2">
                          <span className="font-mono text-xs font-bold px-2 py-0.5 rounded bg-slate-100 text-slate-700">
                            {report.id}
                          </span>
                          <h4 className="font-bold text-slate-900 text-sm">{report.roomTitle} ({report.roomCode})</h4>
                        </div>
                        <p className="text-xs text-slate-500">
                          Sinh viên phản ánh: <strong className="text-slate-800">{report.reporterName}</strong> ({report.reporterPhone}) • Chủ trọ: <strong className="text-slate-800">{report.landlordName}</strong>
                        </p>
                      </div>

                      <div>
                        {report.status === 'PENDING' && (
                          <span className="px-3 py-1 rounded-full text-xs font-bold bg-amber-100 text-amber-800 border border-amber-200 flex items-center gap-1">
                            <AlertCircle className="w-3.5 h-3.5" /> Chờ xem xét
                          </span>
                        )}
                        {report.status === 'RESOLVED_WARNED' && (
                          <span className="px-3 py-1 rounded-full text-xs font-bold bg-emerald-100 text-emerald-800 border border-emerald-200 flex items-center gap-1">
                            <CheckCircle2 className="w-3.5 h-3.5" /> Đã cảnh cáo & sửa đổi
                          </span>
                        )}
                        {report.status === 'HIDDEN_ROOM' && (
                          <span className="px-3 py-1 rounded-full text-xs font-bold bg-rose-100 text-rose-800 border border-rose-200 flex items-center gap-1">
                            <ShieldAlert className="w-3.5 h-3.5" /> Đã ẩn tin vi phạm
                          </span>
                        )}
                        {report.status === 'DISMISSED' && (
                          <span className="px-3 py-1 rounded-full text-xs font-semibold bg-slate-100 text-slate-600">
                            Đã bác bỏ
                          </span>
                        )}
                      </div>
                    </div>

                    {/* Nội dung phản ánh */}
                    <div className="bg-slate-50 rounded-xl p-4 text-xs space-y-2 border border-slate-100">
                      <p className="text-slate-700 leading-relaxed">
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
                          <strong>Ghi chú xử lý của Admin:</strong> {report.adminNotes}
                        </p>
                      )}
                    </div>

                    {/* Action Buttons */}
                    {report.status === 'PENDING' && (
                      <div className="flex justify-end gap-3 pt-2">
                        <button
                          onClick={() => handleResolveReport(report.id, 'RESOLVED_WARNED', 'Đã cảnh cáo chủ trọ, yêu cầu cập nhật lại thông tin phòng đúng thực tế.')}
                          className="bg-amber-600 hover:bg-amber-700 text-white font-bold py-2 px-4 rounded-xl text-xs transition shadow-sm flex items-center gap-2"
                        >
                          <ShieldAlert className="w-4 h-4" />
                          Cảnh Cáo Chủ Trọ & Buộc Sửa Tin
                        </button>
                        <button
                          onClick={() => handleResolveReport(report.id, 'HIDDEN_ROOM', 'Đã tạm ẩn bài đăng vi phạm khỏi danh sách hiển thị cho sinh viên.')}
                          className="bg-rose-50 hover:bg-rose-100 text-rose-700 font-semibold py-2 px-4 rounded-xl text-xs transition border border-rose-200 flex items-center gap-1.5"
                        >
                          <EyeOff className="w-4 h-4" />
                          Tạm Ẩn Bài Đăng
                        </button>
                        <button
                          onClick={() => handleResolveReport(report.id, 'DISMISSED', 'Thông tin phản ánh không có căn cứ, tin phòng vẫn chuẩn xác.')}
                          className="bg-slate-100 hover:bg-slate-200 text-slate-700 font-semibold py-2 px-4 rounded-xl text-xs transition"
                        >
                          Bác Bỏ Báo Cáo
                        </button>
                      </div>
                    )}
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* VIEW 3: USER MANAGEMENT */}
          {activeTab === 'users' && (
            <div className="space-y-6">
              
              {/* Filter & Search Bar */}
              <div className="bg-white rounded-2xl border border-slate-200 p-4 shadow-sm flex flex-col md:flex-row items-center justify-between gap-4">
                <div className="relative flex-1 w-full">
                  <Search className="w-4 h-4 text-slate-400 absolute left-3.5 top-1/2 -translate-y-1/2" />
                  <input 
                    type="text"
                    placeholder="Tìm kiếm người dùng theo tên, email hoặc số điện thoại..."
                    value={userSearch}
                    onChange={e => setUserSearch(e.target.value)}
                    className="w-full pl-10 pr-4 py-2 text-xs border border-slate-200 rounded-xl bg-slate-50 focus:bg-white focus:outline-none focus:ring-2 focus:ring-brand-500/20"
                  />
                </div>

                <div className="flex items-center gap-2 shrink-0">
                  <span className="text-xs text-slate-500 font-medium">Vai trò:</span>
                  <select 
                    value={userRoleFilter}
                    onChange={e => setUserRoleFilter(e.target.value)}
                    className="text-xs border border-slate-200 rounded-xl px-3 py-2 bg-white font-semibold text-slate-700 focus:outline-none"
                  >
                    <option value="ALL">Tất cả ({users.length})</option>
                    <option value="TENANT">Khách thuê / Sinh viên</option>
                    <option value="LANDLORD">Chủ trọ</option>
                    <option value="ADMIN">Quản trị viên</option>
                  </select>
                </div>
              </div>

              {/* Users Table */}
              <div className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden">
                <table className="w-full text-left text-xs text-slate-600">
                  <thead className="bg-slate-50 border-b border-slate-200 text-slate-500 uppercase tracking-wider font-bold">
                    <tr>
                      <th className="py-3.5 px-6">Người Dùng</th>
                      <th className="py-3.5 px-6">Liên Hệ</th>
                      <th className="py-3.5 px-6">Vai Trò</th>
                      <th className="py-3.5 px-6">Trạng Thái</th>
                      <th className="py-3.5 px-6">Ngày Tham Gia</th>
                      <th className="py-3.5 px-6 text-right">Thao Tác</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100 font-medium">
                    {users
                      .filter(u => userRoleFilter === 'ALL' || u.role === userRoleFilter)
                      .filter(u => {
                        if (!userSearch) return true;
                        const q = userSearch.toLowerCase();
                        const name = (u.fullName || '').toLowerCase();
                        const email = (u.email || '').toLowerCase();
                        const phone = (u.phoneNumber || u.phone || '').toLowerCase();
                        return name.includes(q) || email.includes(q) || phone.includes(q);
                      })
                      .map(user => {
                        const displayName = user.fullName || user.email || 'Người dùng';
                        const displayPhone = user.phoneNumber || user.phone || 'Chưa cập nhật SĐT';
                        const initials = displayName.trim().substring(0, 2).toUpperCase() || 'RH';

                        return (
                          <tr key={user.id} className="hover:bg-slate-50/80 transition">
                            <td className="py-4 px-6">
                              <div className="flex items-center gap-3">
                                <div className="w-9 h-9 rounded-xl bg-slate-100 font-bold flex items-center justify-center text-slate-700 uppercase">
                                  {initials}
                                </div>
                                <div>
                                  <p className="font-bold text-slate-900 text-sm flex items-center gap-1.5">
                                    {displayName}
                                    {user.isVerified && (
                                      <span className="text-brand-600 font-bold text-xs" title="Đã xác minh KYC">✓</span>
                                    )}
                                  </p>
                                  <p className="text-[11px] text-slate-400 font-mono">{user.id}</p>
                                </div>
                              </div>
                            </td>

                            <td className="py-4 px-6">
                              <p className="text-slate-800">{user.email}</p>
                              <p className="text-slate-400">{displayPhone}</p>
                            </td>

                          <td className="py-4 px-6">
                            {user.role === 'TENANT' && (
                              <span className="px-2.5 py-1 rounded-md text-xs font-semibold bg-blue-50 text-blue-700 border border-blue-200">
                                Khách thuê sinh viên
                              </span>
                            )}
                            {user.role === 'LANDLORD' && (
                              <span className="px-2.5 py-1 rounded-md text-xs font-semibold bg-emerald-50 text-emerald-700 border border-emerald-200">
                                Chủ trọ cơ sở
                              </span>
                            )}
                            {user.role === 'ADMIN' && (
                              <span className="px-2.5 py-1 rounded-md text-xs font-semibold bg-purple-50 text-purple-700 border border-purple-200">
                                Quản trị viên
                              </span>
                            )}
                          </td>

                          <td className="py-4 px-6">
                            {user.status === 'ACTIVE' ? (
                              <span className="inline-flex items-center gap-1 px-2.5 py-1 rounded-full text-[11px] font-bold bg-emerald-100 text-emerald-800">
                                <span className="w-1.5 h-1.5 rounded-full bg-emerald-500"></span> Hoạt động
                              </span>
                            ) : (
                              <span className="inline-flex items-center gap-1 px-2.5 py-1 rounded-full text-[11px] font-bold bg-rose-100 text-rose-800">
                                <span className="w-1.5 h-1.5 rounded-full bg-rose-500"></span> Đã khóa
                              </span>
                            )}
                          </td>

                          <td className="py-4 px-6 text-slate-500">
                            {user.joinedDate}
                          </td>

                          <td className="py-4 px-6 text-right">
                            {user.role !== 'ADMIN' && (
                              <button
                                onClick={() => handleToggleBanUser(user.id)}
                                className={`px-3 py-1.5 rounded-lg text-xs font-semibold transition flex items-center gap-1.5 ml-auto ${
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
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </div>

            </div>
          )}

          {/* VIEW 4: BI & MARKET ANALYTICS DASHBOARD (100% REALTIME FROM FIREBASE) */}
          {activeTab === 'analytics' && (
            <div className="space-y-6">
              
              {/* KPI Cards */}
              <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
                <div className="bg-white rounded-2xl p-5 border border-slate-200 shadow-sm space-y-1">
                  <p className="text-xs font-semibold text-slate-400">Tổng Phòng Trên Hệ Thống</p>
                  <div className="flex items-baseline justify-between">
                    <h3 className="text-2xl font-black text-slate-900">{analyticsStats.totalRooms}</h3>
                    <span className="text-xs font-bold text-emerald-600 flex items-center">
                      <TrendingUp className="w-3.5 h-3.5 mr-0.5" /> Live
                    </span>
                  </div>
                  <p className="text-[11px] text-slate-500">{analyticsStats.approvedRooms} phòng đang hiển thị công khai</p>
                </div>

                <div className="bg-white rounded-2xl p-5 border border-slate-200 shadow-sm space-y-1">
                  <p className="text-xs font-semibold text-slate-400">Tỷ Lệ Duyệt Tin Thành Công</p>
                  <div className="flex items-baseline justify-between">
                    <h3 className="text-2xl font-black text-brand-700">{analyticsStats.approvalRate}%</h3>
                    <span className="text-xs font-bold text-slate-500">{analyticsStats.rejectedRooms} tin bị từ chối</span>
                  </div>
                  <p className="text-[11px] text-slate-500">{pendingRoomsCount} tin đang chờ kiểm duyệt</p>
                </div>

                <div className="bg-white rounded-2xl p-5 border border-slate-200 shadow-sm space-y-1">
                  <p className="text-xs font-semibold text-slate-400">Người Dùng Hệ Thống</p>
                  <div className="flex items-baseline justify-between">
                    <h3 className="text-2xl font-black text-slate-900">{analyticsStats.totalUsers}</h3>
                    <span className="text-xs font-bold text-emerald-600 flex items-center">
                      Firebase
                    </span>
                  </div>
                  <p className="text-[11px] text-slate-500">{analyticsStats.tenantCount} khách thuê • {analyticsStats.landlordCount} chủ trọ</p>
                </div>

                <div className="bg-gradient-to-br from-brand-900 to-slate-900 text-white rounded-2xl p-5 shadow-sm space-y-1">
                  <p className="text-xs font-semibold text-brand-300">Chủ Trọ Được Cấp Bảo Lãnh</p>
                  <div className="flex items-baseline justify-between">
                    <h3 className="text-2xl font-black text-amber-400">{analyticsStats.verifiedLandlordsCount} Chủ trọ</h3>
                    <ShieldCheck className="w-5 h-5 text-emerald-400" />
                  </div>
                  <p className="text-[11px] text-slate-300">Trên tổng số {landlords.length} tài khoản chủ trọ</p>
                </div>
              </div>

              {/* Bảng Thống Kê Theo Khu Vực Thực Tế Từ Firestore */}
              <div className="bg-white rounded-2xl border border-slate-200 shadow-sm p-6 space-y-4">
                <div className="flex items-center justify-between">
                  <div>
                    <h4 className="font-bold text-slate-900 text-base">Thống Kê Mặt Bằng Giá Thực Tế Theo Khu Vực</h4>
                    <p className="text-xs text-slate-500">Tổng hợp trực tiếp 100% từ {analyticsStats.totalRooms} bài đăng thực tế trên Firebase Cloud Firestore</p>
                  </div>
                  <button 
                    onClick={() => {
                      const csvContent = "data:text/csv;charset=utf-8," 
                        + "Khu vực,Mã,Số bài đăng,Giá TB (triệu/tháng),Tỷ lệ còn trống\n"
                        + analyticsStats.areaRows.map(c => `"${c.name}",${c.code},${c.count},${c.avgPrice},${c.vacancyRate}`).join("\n");
                      const encodedUri = encodeURI(csvContent);
                      const link = document.createElement("a");
                      link.setAttribute("href", encodedUri);
                      link.setAttribute("download", "RentHub_Bao_Cao_Thi_Truong_Live.csv");
                      document.body.appendChild(link);
                      link.click();
                      document.body.removeChild(link);
                      showToast("📊 Đã xuất báo cáo dữ liệu thực tế từ Firebase (CSV) thành công!");
                    }}
                    className="flex items-center gap-1.5 px-3.5 py-2 text-xs font-bold text-brand-700 bg-brand-50 hover:bg-brand-100 rounded-xl transition border border-brand-200"
                  >
                    <Download className="w-4 h-4" /> Xuất Báo Cáo CSV
                  </button>
                </div>

                <div className="overflow-x-auto">
                  <table className="w-full text-left text-xs text-slate-600">
                    <thead className="bg-slate-50 border-b border-slate-200 text-slate-500 uppercase tracking-wider font-bold">
                      <tr>
                        <th className="py-3 px-4">Khu Vực</th>
                        <th className="py-3 px-4">Mã Khu Vực</th>
                        <th className="py-3 px-4">Số Tin Đăng</th>
                        <th className="py-3 px-4">Giá Thuê Trung Bình</th>
                        <th className="py-3 px-4">Tỷ Lệ Còn Trống (Đã duyệt)</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-slate-100 font-medium">
                      {analyticsStats.areaRows.length === 0 ? (
                        <tr>
                          <td colSpan={5} className="py-8 text-center text-slate-400">Chưa có bài đăng phòng trọ nào trên Firebase Firestore.</td>
                        </tr>
                      ) : analyticsStats.areaRows.map(item => (
                        <tr key={item.code} className="hover:bg-slate-50">
                          <td className="py-3.5 px-4 font-bold text-slate-800">{item.name}</td>
                          <td className="py-3.5 px-4 font-mono font-bold text-brand-600">{item.code}</td>
                          <td className="py-3.5 px-4">{item.count} tin đăng</td>
                          <td className="py-3.5 px-4 font-bold text-slate-900">{item.avgPrice} triệu/tháng</td>
                          <td className="py-3.5 px-4 text-emerald-600 font-semibold">{item.vacancyRate}</td>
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

            <div className="flex justify-end pt-3 border-t border-slate-100">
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
