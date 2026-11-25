// Dịch vụ tích hợp kết nối 100% trực tiếp với Firebase Cloud Firestore (Live Realtime Sync - Không dùng Mock Data)
import {
  collection,
  doc,
  getDoc,
  getDocs,
  setDoc,
  updateDoc,
  onSnapshot,
  query,
  where,
  writeBatch
} from 'firebase/firestore';
import { db } from './firebase.js';

const COLLECTION_ROOMS = 'rooms';
const COLLECTION_USERS = 'users';
const COLLECTION_LANDLORDS = 'landlords';
const COLLECTION_REPORTS = 'reports';
const COLLECTION_NOTIFICATIONS = 'notifications';
const COLLECTION_APPOINTMENTS = 'appointments';
const COLLECTION_RENTAL_RECORDS = 'rental_records';
const COLLECTION_MONTHLY_BILLS = 'monthly_bills';

function toTimestampMs(val) {
  if (!val) return 0;
  if (typeof val === 'number') return Number.isFinite(val) ? val : 0;
  if (typeof val === 'object' && typeof val.seconds === 'number') {
    return val.seconds * 1000;
  }
  if (typeof val === 'string') {
    const parsed = Date.parse(val);
    return Number.isNaN(parsed) ? 0 : parsed;
  }
  return 0;
}

function isValidWebImageUrl(url) {
  if (!url || typeof url !== 'string') return false;
  const trimmed = url.trim();
  return trimmed.startsWith('https://') || trimmed.startsWith('http://') || trimmed.startsWith('data:image/');
}

function formatFirestoreDate(createdAt) {
  if (!createdAt) return 'Chưa rõ';
  if (createdAt.seconds) {
    return new Date(createdAt.seconds * 1000).toLocaleDateString('vi-VN');
  }
  if (typeof createdAt === 'number' && createdAt > 0) {
    return new Date(createdAt).toLocaleDateString('vi-VN');
  }
  if (typeof createdAt === 'string' && createdAt.trim() !== '') {
    const parsed = new Date(createdAt);
    if (!Number.isNaN(parsed.getTime())) {
      return parsed.toLocaleDateString('vi-VN');
    }
    return createdAt;
  }
  return 'Chưa rõ';
}

function mapRoomDoc(docSnap) {
  const data = docSnap.data() || {};
  let resolvedStatus = 'PENDING_REVIEW';
  if (data.moderationStatus === 'REJECTED' || data.status === 'REJECTED') {
    resolvedStatus = 'REJECTED';
  } else if (data.moderationStatus === 'HIDDEN' || data.status === 'HIDDEN') {
    resolvedStatus = 'HIDDEN';
  } else if (
    data.moderationStatus === 'APPROVED' ||
    data.status === 'APPROVED' ||
    data.isVerified === true
  ) {
    resolvedStatus = 'APPROVED';
  } else {
    resolvedStatus = 'PENDING_REVIEW';
  }

  const firstValidArrayImage = Array.isArray(data.images)
    ? data.images.find(u => isValidWebImageUrl(u))
    : null;
  const resolvedImageUrl = isValidWebImageUrl(data.imageUrl)
    ? data.imageUrl.trim()
    : (firstValidArrayImage ? firstValidArrayImage.trim() : null);

  return {
    id: docSnap.id,
    ...data,
    status: resolvedStatus,
    occupancyStatus: data.status || 'AVAILABLE',
    imageUrl: resolvedImageUrl,
    hasLocalOnlyImage: Boolean(
      !resolvedImageUrl &&
      data.imageUrl &&
      typeof data.imageUrl === 'string' &&
      (data.imageUrl.startsWith('file://') || data.imageUrl.startsWith('content://'))
    ),
    distanceDisplay: data.distanceInfo || data.distance || 'Chưa cập nhật',
    electricityDisplay: data.electricityPrice || 'Chưa cập nhật',
    waterDisplay: data.waterPrice || 'Chưa cập nhật',
    createdAtFormatted: formatFirestoreDate(data.createdAt)
  };
}

function mapUserDoc(docSnap) {
  const data = docSnap.data() || {};
  return {
    id: docSnap.id,
    userId: data.userId || docSnap.id,
    fullName: data.fullName || data.name || 'Người dùng',
    email: data.email || 'Chưa có email',
    phone: data.phoneNumber || data.phone || 'Chưa cập nhật',
    phoneNumber: data.phoneNumber || data.phone || 'Chưa cập nhật',
    role: (data.role || 'TENANT').toUpperCase(),
    status: (data.status || 'ACTIVE').toUpperCase(),
    isVerified: Boolean(data.isVerified || data.kycVerified || data.guaranteeStatus === 'APPROVED'),
    isGuaranteeSigned: Boolean(data.isGuaranteeSigned || data.guaranteeStatus === 'APPROVED'),
    guaranteeStatus: data.guaranteeStatus || null,
    guaranteeSignedDate: data.guaranteeSignedDate || null,
    cccd: data.cccd || null,
    gpkd: data.gpkd || null,
    facilities: data.facilities || null,
    avatar: isValidWebImageUrl(data.avatarUrl || data.avatar) ? (data.avatarUrl || data.avatar) : null,
    banReason: data.banReason || '',
    bannedAt: toTimestampMs(data.bannedAt) || null,
    bannedAtFormatted: data.bannedAt ? formatFirestoreDate(data.bannedAt) : null,
    createdAtMs: toTimestampMs(data.createdAt),
    joinedDate: formatFirestoreDate(data.createdAt)
  };
}

function buildLandlordsList(rawUserLandlords, rawLandlords, rawRooms) {
  // Tính số phòng thực tế và điểm đánh giá trung bình thực tế từ collection 'rooms'
  const roomStatsByLandlord = new Map();
  (rawRooms || []).forEach(r => {
    const lid = r.landlordId;
    if (!lid) return;
    const prev = roomStatsByLandlord.get(lid) || { count: 0, weightedRating: 0, reviewCount: 0, facilities: new Set() };
    prev.count += 1;
    if (r.reviewCount > 0 && r.rating > 0) {
      prev.weightedRating += Number(r.rating) * Number(r.reviewCount);
      prev.reviewCount += Number(r.reviewCount);
    }
    if (r.buildingName && r.buildingName.trim()) {
      prev.facilities.add(r.buildingName.trim());
    }
    roomStatsByLandlord.set(lid, prev);
  });

  const landlordDocMap = new Map();
  (rawLandlords || []).forEach(l => {
    landlordDocMap.set(l.id, l);
  });

  const mergedMap = new Map();

  // Nguồn chính xác nhất là các tài khoản có role LANDLORD trong collection 'users'
  (rawUserLandlords || []).forEach(u => {
    const lDoc = landlordDocMap.get(u.id) || {};
    const stats = roomStatsByLandlord.get(u.id) || { count: 0, weightedRating: 0, reviewCount: 0, facilities: new Set() };

    const isApproved = Boolean(
      u.isGuaranteeSigned ||
      u.isVerified ||
      u.kycVerified ||
      u.guaranteeStatus === 'APPROVED' ||
      lDoc.guaranteeStatus === 'APPROVED'
    );
    const isPending = !isApproved && (
      u.guaranteeStatus === 'PENDING' ||
      lDoc.guaranteeStatus === 'PENDING' ||
      Boolean(u.cccd || lDoc.cccd)
    );

    const avgRating = stats.reviewCount > 0
      ? (stats.weightedRating / stats.reviewCount).toFixed(1)
      : null;

    const derivedFacilities = u.facilities || lDoc.facilities || (stats.facilities.size > 0 ? Array.from(stats.facilities).join(', ') : 'Chưa đăng ký cơ sở');

    mergedMap.set(u.id, {
      id: u.id,
      fullName: u.fullName || lDoc.fullName || 'Chủ trọ',
      phone: u.phoneNumber || u.phone || lDoc.phone || 'Chưa cập nhật',
      email: u.email || lDoc.email || '',
      avatar: isValidWebImageUrl(u.avatarUrl || u.avatar || lDoc.avatar) ? (u.avatarUrl || u.avatar || lDoc.avatar) : null,
      totalRooms: stats.count,
      rating: avgRating,
      reviewCount: stats.reviewCount,
      cccd: u.cccd || lDoc.cccd || 'Chưa nộp CCCD',
      gpkd: u.gpkd || lDoc.gpkd || 'Chưa nộp GPKD',
      facilities: derivedFacilities,
      guaranteeStatus: isApproved ? 'APPROVED' : (isPending ? 'PENDING' : 'NONE'),
      kycStatus: isApproved ? 'VERIFIED' : (isPending ? 'PENDING' : 'UNVERIFIED'),
      guaranteeSignedDate: u.guaranteeSignedDate || lDoc.guaranteeSignedDate || null,
      isVerified: isApproved
    });
  });

  return Array.from(mergedMap.values()).sort((a, b) => {
    const aPending = a.guaranteeStatus === 'PENDING' ? 1 : 0;
    const bPending = b.guaranteeStatus === 'PENDING' ? 1 : 0;
    return bPending - aPending;
  });
}

// 1. LÀM MỚI TOÀN BỘ DỮ LIỆU THỰC TẾ TỪ CLOUD FIRESTORE (100% LIVE, ZERO MOCK)
export async function refreshAllFromFirestore() {
  if (!db) return null;

  try {
    const [
      roomsSnap,
      usersSnap,
      landlordsSnap,
      reportsSnap,
      appointmentsSnap,
      contractsSnap,
      billsSnap
    ] = await Promise.all([
      getDocs(collection(db, COLLECTION_ROOMS)),
      getDocs(collection(db, COLLECTION_USERS)),
      getDocs(collection(db, COLLECTION_LANDLORDS)),
      getDocs(collection(db, COLLECTION_REPORTS)),
      getDocs(collection(db, COLLECTION_APPOINTMENTS)),
      getDocs(collection(db, COLLECTION_RENTAL_RECORDS)),
      getDocs(collection(db, COLLECTION_MONTHLY_BILLS))
    ]);

    const rooms = [];
    roomsSnap.forEach(docSnap => rooms.push(mapRoomDoc(docSnap)));

    const users = [];
    const rawUserLandlords = [];
    usersSnap.forEach(docSnap => {
      const data = docSnap.data() || {};
      users.push(mapUserDoc(docSnap));
      if ((data.role || '').toUpperCase() === 'LANDLORD') {
        rawUserLandlords.push({ id: docSnap.id, ...data });
      }
    });

    const rawLandlords = [];
    landlordsSnap.forEach(docSnap => rawLandlords.push({ id: docSnap.id, ...docSnap.data() }));

    const landlords = buildLandlordsList(rawUserLandlords, rawLandlords, rooms);

    const reports = [];
    reportsSnap.forEach(docSnap => reports.push({ id: docSnap.id, ...docSnap.data() }));

    const appointments = [];
    appointmentsSnap.forEach(docSnap => appointments.push({ id: docSnap.id, ...docSnap.data() }));

    const rentalRecords = [];
    contractsSnap.forEach(docSnap => rentalRecords.push({ id: docSnap.id, ...docSnap.data() }));

    const monthlyBills = [];
    billsSnap.forEach(docSnap => monthlyBills.push({ id: docSnap.id, ...docSnap.data() }));

    return { rooms, landlords, reports, users, appointments, rentalRecords, monthlyBills };
  } catch (err) {
    console.warn('⚠️ Lỗi đồng bộ từ Firestore:', err);
    return null;
  }
}

// 2. LẮNG NGHE REALTIME COLLECTION 'rooms'
export function subscribeRooms(callback, onStatusChange) {
  if (!db) {
    if (onStatusChange) onStatusChange(false);
    callback([]);
    return () => {};
  }

  try {
    return onSnapshot(collection(db, COLLECTION_ROOMS), (snapshot) => {
      if (onStatusChange) onStatusChange(true);
      const rooms = [];
      snapshot.forEach(docSnap => rooms.push(mapRoomDoc(docSnap)));
      callback(rooms);
    }, (error) => {
      console.warn("⚠️ Lỗi realtime listener 'rooms':", error.message);
      if (onStatusChange) onStatusChange(false);
    });
  } catch {
    if (onStatusChange) onStatusChange(false);
    return () => {};
  }
}

// 3. LẮNG NGHE REALTIME CHỦ TRỌ (TỔNG HỢP REALTIME TỪ 'users', 'landlords' VÀ 'rooms')
export function subscribeLandlords(callback) {
  if (!db) {
    callback([]);
    return () => {};
  }

  let rawLandlords = [];
  let rawUserLandlords = [];
  let rawRooms = [];

  const emitMergedList = () => {
    callback(buildLandlordsList(rawUserLandlords, rawLandlords, rawRooms));
  };

  try {
    const unsubLandlords = onSnapshot(collection(db, COLLECTION_LANDLORDS), (snapshot) => {
      rawLandlords = [];
      snapshot.forEach(docSnap => rawLandlords.push({ id: docSnap.id, ...docSnap.data() }));
      emitMergedList();
    }, (error) => console.warn("⚠️ Lỗi listener 'landlords':", error.message));

    const unsubUsers = onSnapshot(collection(db, COLLECTION_USERS), (snapshot) => {
      rawUserLandlords = [];
      snapshot.forEach(docSnap => {
        const d = docSnap.data() || {};
        if ((d.role || '').toUpperCase() === 'LANDLORD') {
          rawUserLandlords.push({ id: docSnap.id, ...d });
        }
      });
      emitMergedList();
    }, (error) => console.warn("⚠️ Lỗi listener 'users' (landlords):", error.message));

    const unsubRooms = onSnapshot(collection(db, COLLECTION_ROOMS), (snapshot) => {
      rawRooms = [];
      snapshot.forEach(docSnap => rawRooms.push({ id: docSnap.id, ...docSnap.data() }));
      emitMergedList();
    }, (error) => console.warn("⚠️ Lỗi listener 'rooms' (landlord stats):", error.message));

    return () => {
      unsubLandlords();
      unsubUsers();
      unsubRooms();
    };
  } catch {
    callback([]);
    return () => {};
  }
}

// 4. LẮNG NGHE REALTIME COLLECTION 'reports'
export function subscribeReports(callback) {
  if (!db) {
    callback([]);
    return () => {};
  }

  try {
    return onSnapshot(collection(db, COLLECTION_REPORTS), (snapshot) => {
      const list = [];
      snapshot.forEach(docSnap => list.push({ id: docSnap.id, ...docSnap.data() }));
      callback(list);
    }, (error) => console.warn("⚠️ Lỗi realtime listener 'reports':", error.message));
  } catch {
    callback([]);
    return () => {};
  }
}

// 5. LẮNG NGHE REALTIME COLLECTION 'users'
export function subscribeUsers(callback) {
  if (!db) {
    callback([]);
    return () => {};
  }

  try {
    return onSnapshot(collection(db, COLLECTION_USERS), (snapshot) => {
      const list = [];
      snapshot.forEach(docSnap => list.push(mapUserDoc(docSnap)));
      callback(list);
    }, (error) => console.warn("⚠️ Lỗi realtime listener 'users':", error.message));
  } catch {
    callback([]);
    return () => {};
  }
}

// 5B. LẮNG NGHE REALTIME COLLECTION 'appointments' (Phục vụ Tab 3 & Tab 4)
export function subscribeAppointments(callback) {
  if (!db) {
    callback([]);
    return () => {};
  }
  try {
    return onSnapshot(collection(db, COLLECTION_APPOINTMENTS), (snapshot) => {
      const list = [];
      snapshot.forEach(docSnap => list.push({ id: docSnap.id, ...docSnap.data() }));
      callback(list);
    }, (error) => console.warn("⚠️ Lỗi realtime listener 'appointments':", error.message));
  } catch {
    callback([]);
    return () => {};
  }
}

// 5C. LẮNG NGHE REALTIME COLLECTION 'rental_records' (Hợp đồng điện tử)
export function subscribeRentalRecords(callback) {
  if (!db) {
    callback([]);
    return () => {};
  }
  try {
    return onSnapshot(collection(db, COLLECTION_RENTAL_RECORDS), (snapshot) => {
      const list = [];
      snapshot.forEach(docSnap => list.push({ id: docSnap.id, ...docSnap.data() }));
      callback(list);
    }, (error) => console.warn("⚠️ Lỗi realtime listener 'rental_records':", error.message));
  } catch {
    callback([]);
    return () => {};
  }
}

// 5D. LẮNG NGHE REALTIME COLLECTION 'monthly_bills' (Hóa đơn tiền phòng hàng tháng)
export function subscribeMonthlyBills(callback) {
  if (!db) {
    callback([]);
    return () => {};
  }
  try {
    return onSnapshot(collection(db, COLLECTION_MONTHLY_BILLS), (snapshot) => {
      const list = [];
      snapshot.forEach(docSnap => list.push({ id: docSnap.id, ...docSnap.data() }));
      callback(list);
    }, (error) => console.warn("⚠️ Lỗi realtime listener 'monthly_bills':", error.message));
  } catch {
    callback([]);
    return () => {};
  }
}

// 6. THAO TÁC DUYỆT BÀI ĐĂNG PHÒNG TRÊN FIRESTORE
export async function approveRoomInFirestore(roomId) {
  if (!db || !roomId) return false;
  try {
    const roomRef = doc(db, COLLECTION_ROOMS, roomId);
    const snap = await getDoc(roomRef);
    const existing = snap.exists() ? snap.data() : {};
    const wasHidden = existing.moderationStatus === 'HIDDEN' || existing.status === 'HIDDEN';
    const nextOccupancyStatus = existing.status === 'RENTED' ? 'RENTED' : 'AVAILABLE';

    await updateDoc(roomRef, {
      status: nextOccupancyStatus,
      listingActive: true,
      isVerified: true,
      moderationStatus: 'APPROVED',
      rejectReason: '',
      approvedAt: Date.now()
    });

    // Tự động đóng các báo cáo đang mở / chờ duyệt lại của phòng này sang RESOLVED_CLOSED
    // để phía Chủ trọ tự biến mất khỏi danh sách cần xử lý theo thời gian thực
    try {
      const [byTargetSnap, byLegacySnap] = await Promise.all([
        getDocs(query(collection(db, COLLECTION_REPORTS), where('targetRoomId', '==', roomId))),
        getDocs(query(collection(db, COLLECTION_REPORTS), where('roomId', '==', roomId)))
      ]);
      const docsToClose = new Map();
      const collect = (snapDocs) => {
        snapDocs.forEach(rptDoc => {
          const rData = rptDoc.data() || {};
          const st = (rData.status || '').toUpperCase();
          if (st === 'HIDDEN_ROOM' || st === 'RESOLVED_HIDDEN' || st === 'RESOLVED_WARNED' || st === 'LANDLORD_FIXED') {
            docsToClose.set(rptDoc.id, { ref: rptDoc.ref, data: rData });
          }
        });
      };
      collect(byTargetSnap);
      collect(byLegacySnap);

      if (docsToClose.size > 0) {
        const now = Date.now();
        const entries = Array.from(docsToClose.values());
        for (let i = 0; i < entries.length; i += 450) {
          const chunk = entries.slice(i, i + 450);
          const batch = writeBatch(db);
          chunk.forEach(({ ref, data: rData }) => {
            batch.update(ref, {
              status: 'RESOLVED_CLOSED',
              closedAt: now,
              adminNotes: rData.adminNotes
                ? `${rData.adminNotes} • Admin đã duyệt mở lại bài đăng.`
                : 'Chủ trọ đã khắc phục và Admin đã duyệt mở lại bài đăng.'
            });
          });
          await batch.commit();
        }
      }
    } catch (closeErr) {
      console.warn('⚠️ Không thể tự động đóng báo cáo liên quan:', closeErr.message);
    }

    if (existing.landlordId) {
      const notifTitle = wasHidden
        ? '🔓 Tin đăng phòng đã được mở lại'
        : 'Tin đăng phòng đã được kích hoạt';
      const notifMsg = wasHidden
        ? `Quản trị viên đã mở lại bài đăng '${existing.title || roomId}'. Tin đã hiển thị công khai trở lại trên RentHub.`
        : `Phòng '${existing.title || roomId}' đã được kiểm duyệt và hiển thị công khai trên RentHub.`;
      await setDoc(doc(collection(db, COLLECTION_NOTIFICATIONS)), {
        title: notifTitle,
        message: notifMsg,
        content: notifMsg,
        type: 'ROOM_APPROVED',
        recipientRole: 'LANDLORD',
        recipientUserId: existing.landlordId,
        roomId,
        createdAt: Date.now(),
        isRead: false
      });
    }
    return true;
  } catch (e) {
    console.warn('⚠️ Không thể phê duyệt phòng trên Firestore:', e.message);
    return false;
  }
}

// 7. THAO TÁC TỪ CHỐI BÀI ĐĂNG PHÒNG TRÊN FIRESTORE
export async function rejectRoomInFirestore(roomId, reason) {
  if (!db || !roomId) return false;
  try {
    const roomRef = doc(db, COLLECTION_ROOMS, roomId);
    const snap = await getDoc(roomRef);
    const existing = snap.exists() ? snap.data() : {};

    await updateDoc(roomRef, {
      status: 'REJECTED',
      listingActive: false,
      isVerified: false,
      moderationStatus: 'REJECTED',
      rejectReason: reason,
      rejectedAt: Date.now()
    });

    // Nếu phòng đang có phiếu báo cáo trạng thái LANDLORD_FIXED (chủ trọ đã sửa và xin duyệt lại)
    // nhưng Admin vẫn từ chối -> chuyển ngược về HIDDEN_ROOM kèm lý do để Chủ trọ tiếp tục khắc phục, tránh treo trạng thái
    try {
      const [byTargetSnap, byLegacySnap] = await Promise.all([
        getDocs(query(collection(db, COLLECTION_REPORTS), where('targetRoomId', '==', roomId))),
        getDocs(query(collection(db, COLLECTION_REPORTS), where('roomId', '==', roomId)))
      ]);
      const docsToReopen = new Map();
      const collectFixed = (snapDocs) => {
        snapDocs.forEach(rptDoc => {
          const rData = rptDoc.data() || {};
          if ((rData.status || '').toUpperCase() === 'LANDLORD_FIXED') {
            docsToReopen.set(rptDoc.id, { ref: rptDoc.ref, data: rData });
          }
        });
      };
      collectFixed(byTargetSnap);
      collectFixed(byLegacySnap);

      if (docsToReopen.size > 0) {
        const entries = Array.from(docsToReopen.values());
        for (let i = 0; i < entries.length; i += 450) {
          const chunk = entries.slice(i, i + 450);
          const batch = writeBatch(db);
          chunk.forEach(({ ref, data: rData }) => {
            const suffix = `Admin từ chối duyệt lại: ${reason}`;
            batch.update(ref, {
              status: 'HIDDEN_ROOM',
              adminNotes: rData.adminNotes ? `${rData.adminNotes} • ${suffix}` : suffix
            });
          });
          await batch.commit();
        }
      }
    } catch (reopenErr) {
      console.warn('⚠️ Không thể cập nhật lại báo cáo LANDLORD_FIXED khi từ chối phòng:', reopenErr.message);
    }

    if (existing.landlordId) {
      await setDoc(doc(collection(db, COLLECTION_NOTIFICATIONS)), {
        title: 'Tin đăng phòng bị từ chối',
        message: `Tin đăng '${existing.title || roomId}' bị từ chối. Lý do: ${reason}`,
        content: `Tin đăng '${existing.title || roomId}' bị từ chối. Lý do: ${reason}`,
        type: 'ROOM_REJECTED',
        recipientRole: 'LANDLORD',
        recipientUserId: existing.landlordId,
        roomId,
        createdAt: Date.now(),
        isRead: false
      });
    }
    return true;
  } catch (e) {
    console.warn('⚠️ Không thể từ chối phòng trên Firestore:', e.message);
    return false;
  }
}

// 7B. THAO TÁC TẠM ẨN TRỰC TIẾP BÀI ĐĂNG PHÒNG TRÊN FIRESTORE (TỪ TAB KIỂM DUYỆT)
export async function hideRoomInFirestore(roomId, reason = 'Quản trị viên tạm ẩn bài đăng để kiểm tra lại thông tin.') {
  if (!db || !roomId) return false;
  try {
    const roomRef = doc(db, COLLECTION_ROOMS, roomId);
    const snap = await getDoc(roomRef);
    const existing = snap.exists() ? snap.data() : {};

    await updateDoc(roomRef, {
      status: 'HIDDEN',
      moderationStatus: 'HIDDEN',
      listingActive: false,
      rejectReason: reason,
      hiddenAt: Date.now()
    });

    if (existing.landlordId) {
      const msg = `Tin đăng '${existing.title || roomId}' đã bị Quản trị viên tạm ẩn. Lý do: ${reason}`;
      await setDoc(doc(collection(db, COLLECTION_NOTIFICATIONS)), {
        title: '🚫 Tin đăng phòng đã bị tạm ẩn',
        message: msg,
        content: msg,
        type: 'report',
        recipientRole: 'LANDLORD',
        recipientUserId: existing.landlordId,
        roomId,
        createdAt: Date.now(),
        isRead: false
      });
    }
    return true;
  } catch (e) {
    console.warn('⚠️ Không thể tạm ẩn phòng trên Firestore:', e.message);
    return false;
  }
}

// 8. THAO TÁC XÁC NHẬN KÝ KẾT BẢO LÃNH AN TÂM CƯ TRÚ & DUYỆT KYC (CHỈ CẬP NHẬT USER TỒN TẠI)
export async function confirmLandlordGuaranteeInFirestore(landlordId) {
  const today = new Date().toLocaleDateString('vi-VN');
  if (!db || !landlordId) return false;
  try {
    const userRef = doc(db, COLLECTION_USERS, landlordId);
    const userSnap = await getDoc(userRef);
    if (!userSnap.exists()) {
      console.warn('⚠️ Không tìm thấy tài khoản chủ trọ trên Firestore:', landlordId);
      return false;
    }

    await updateDoc(userRef, {
      isGuaranteeSigned: true,
      guaranteeSignedDate: today,
      guaranteeStatus: 'APPROVED',
      isVerified: true,
      kycVerified: true
    });

    const landlordRef = doc(db, COLLECTION_LANDLORDS, landlordId);
    await setDoc(landlordRef, {
      guaranteeStatus: 'APPROVED',
      kycStatus: 'VERIFIED',
      guaranteeSignedDate: today,
      isVerified: true
    }, { merge: true });

    await setDoc(doc(collection(db, COLLECTION_NOTIFICATIONS)), {
      title: '🛡️ Đã ký kết Bảo lãnh An tâm Cư trú RentHub',
      message: 'Quản trị viên đã phê duyệt hồ sơ Bảo lãnh & KYC. Huy hiệu Chính chủ đã xác minh đã được kích hoạt trên tài khoản của bạn.',
      content: 'Quản trị viên đã phê duyệt hồ sơ Bảo lãnh & KYC. Huy hiệu Chính chủ đã xác minh đã được kích hoạt trên tài khoản của bạn.',
      type: 'GUARANTEE_APPROVED',
      recipientRole: 'LANDLORD',
      recipientUserId: landlordId,
      landlordId,
      createdAt: Date.now(),
      isRead: false
    });

    return true;
  } catch (e) {
    console.warn('⚠️ Không thể cập nhật bảo lãnh trên Firestore:', e.message);
    return false;
  }
}

// 9. THAO TÁC XỬ LÝ BÁO CÁO VI PHẠM TIN ĐĂNG TRÊN FIRESTORE
export async function resolveReportInFirestore(reportId, actionType, note) {
  if (!db || !reportId) return false;
  try {
    const reportRef = doc(db, COLLECTION_REPORTS, reportId);
    const reportSnap = await getDoc(reportRef);
    if (!reportSnap.exists()) return false;

    const reportData = reportSnap.data() || {};

    await updateDoc(reportRef, {
      status: actionType,
      resolvedAt: Date.now(),
      adminNotes: note
    });

    if (actionType === 'HIDDEN_ROOM' || actionType === 'RESOLVED_HIDDEN') {
      const roomId = reportData.targetRoomId || reportData.roomId;
      if (roomId) {
        await updateDoc(doc(db, COLLECTION_ROOMS, roomId), {
          status: 'HIDDEN',
          moderationStatus: 'HIDDEN',
          listingActive: false
        }).catch(() => {});
      }
    }

    // Gửi thông báo Realtime tới Chủ trọ về kết quả xác minh báo cáo vi phạm
    const landlordId = reportData.landlordId;
    const roomLabel = reportData.roomTitle || reportData.roomCode || 'Phòng trọ';
    if (landlordId) {
      let notifTitle = '🛡️ Cập nhật xử lý báo cáo vi phạm';
      let notifMsg = `Quản trị viên đã xác minh báo cáo về '${roomLabel}'. ${note || ''}`.trim();
      if (actionType === 'RESOLVED_WARNED') {
        notifTitle = '⚠️ Cảnh cáo vi phạm tin đăng phòng trọ';
        notifMsg = `Tin đăng '${roomLabel}' bị khách phản ánh (${reportData.reportCategory || 'Vi phạm'}). ${note || 'Vui lòng chỉnh sửa lại thông tin phòng cho chính xác.'}`;
      } else if (actionType === 'HIDDEN_ROOM' || actionType === 'RESOLVED_HIDDEN') {
        notifTitle = '🚫 Tin đăng phòng đã bị tạm ẩn do vi phạm';
        notifMsg = `Tin đăng '${roomLabel}' đã bị Quản trị viên tạm ẩn sau khi xác minh báo cáo vi phạm. ${note || ''}`.trim();
      } else if (actionType === 'DISMISSED') {
        notifTitle = '✅ Báo cáo về phòng của bạn đã được bác bỏ';
        notifMsg = `Quản trị viên đã xác minh tin đăng '${roomLabel}' vẫn chính xác và bác bỏ báo cáo vi phạm.`;
      }

      await setDoc(doc(collection(db, COLLECTION_NOTIFICATIONS)), {
        title: notifTitle,
        message: notifMsg,
        content: notifMsg,
        type: 'report',
        recipientRole: 'LANDLORD',
        recipientUserId: landlordId,
        roomId: reportData.targetRoomId || reportData.roomId || '',
        createdAt: Date.now(),
        isRead: false
      }).catch(() => {});
    }

    // Gửi thông báo Realtime phản hồi tới Khách thuê đã gửi báo cáo
    if (reportData.reporterId) {
      await setDoc(doc(collection(db, COLLECTION_NOTIFICATIONS)), {
        title: '🛡️ Báo cáo vi phạm của bạn đã được xử lý',
        message: `Quản trị viên đã xác minh phản ánh của bạn về '${roomLabel}'. Ghi chú: ${note || 'Đã hoàn tất xử lý.'}`,
        content: `Quản trị viên đã xác minh phản ánh của bạn về '${roomLabel}'. Ghi chú: ${note || 'Đã hoàn tất xử lý.'}`,
        type: 'report',
        recipientRole: 'TENANT',
        recipientUserId: reportData.reporterId,
        roomId: reportData.targetRoomId || reportData.roomId || '',
        createdAt: Date.now(),
        isRead: false
      }).catch(() => {});
    }

    return true;
  } catch (e) {
    console.warn('⚠️ Không thể cập nhật báo cáo lên Firestore:', e.message);
    return false;
  }
}

// 10. THAO TÁC KHÓA (BAN) HOẶC MỞ KHÓA TÀI KHOẢN NGƯỜI DÙNG (KÈM LÝ DO & THÔNG BÁO REALTIME)
export async function toggleBanUserInFirestore(userId, newStatus, reason = '') {
  if (!db || !userId) return false;
  try {
    const userRef = doc(db, COLLECTION_USERS, userId);
    const snap = await getDoc(userRef);
    if (!snap.exists()) return false;
    const existing = snap.data() || {};
    if ((existing.role || '').toUpperCase() === 'ADMIN') {
      console.warn('⚠️ Không được phép khóa tài khoản Quản trị viên.');
      return false;
    }

    const isBan = newStatus === 'BANNED';
    const trimmedReason = typeof reason === 'string' ? reason.trim() : '';
    const now = Date.now();

    await updateDoc(userRef, {
      status: isBan ? 'BANNED' : 'ACTIVE',
      banReason: isBan ? (trimmedReason || 'Vi phạm chính sách cộng đồng RentHub.') : '',
      bannedAt: isBan ? now : null,
      updatedAt: now
    });

    const recipientRole = (existing.role || 'TENANT').toUpperCase();
    const notifTitle = isBan ? '⛔ Tài khoản của bạn đã bị tạm khóa' : '✅ Tài khoản của bạn đã được mở khóa';
    const notifMsg = isBan
      ? `Quản trị viên đã tạm khóa tài khoản của bạn. Lý do: ${trimmedReason || 'Vi phạm quy định sử dụng RentHub.'}`
      : 'Quản trị viên đã mở khóa tài khoản của bạn. Bạn có thể đăng nhập và sử dụng RentHub bình thường trở lại.';

    await setDoc(doc(collection(db, COLLECTION_NOTIFICATIONS)), {
      title: notifTitle,
      message: notifMsg,
      content: notifMsg,
      type: isBan ? 'ACCOUNT_BANNED' : 'ACCOUNT_UNBANNED',
      recipientRole,
      recipientUserId: userId,
      createdAt: now,
      isRead: false
    }).catch(() => {});

    return true;
  } catch (e) {
    console.warn('⚠️ Lỗi khóa người dùng trên Firestore:', e.message);
    return false;
  }
}

// 11. THAO TÁC PHÂN QUYỀN / CHUYỂN ĐỔI VAI TRÒ NGƯỜI DÙNG (TENANT <-> LANDLORD)
export async function updateUserRoleInFirestore(userId, newRole) {
  if (!db || !userId) return false;
  const normalizedRole = (newRole || '').toUpperCase();
  if (normalizedRole !== 'TENANT' && normalizedRole !== 'LANDLORD') {
    return false;
  }
  try {
    const userRef = doc(db, COLLECTION_USERS, userId);
    const snap = await getDoc(userRef);
    if (!snap.exists()) return false;
    const existing = snap.data() || {};
    if ((existing.role || '').toUpperCase() === 'ADMIN') {
      console.warn('⚠️ Không thể thay đổi vai trò của tài khoản Quản trị viên.');
      return false;
    }

    const now = Date.now();
    await updateDoc(userRef, {
      role: normalizedRole,
      updatedAt: now
    });

    const roleLabel = normalizedRole === 'LANDLORD' ? 'Chủ trọ cơ sở (LANDLORD)' : 'Khách thuê sinh viên (TENANT)';
    const msg = `Quản trị viên đã cập nhật phân quyền tài khoản của bạn sang vai trò ${roleLabel}. Vui lòng mở lại ứng dụng để áp dụng giao diện tương ứng.`;
    await setDoc(doc(collection(db, COLLECTION_NOTIFICATIONS)), {
      title: '🔄 Cập nhật phân quyền tài khoản RentHub',
      message: msg,
      content: msg,
      type: 'ROLE_UPDATED',
      recipientRole: normalizedRole,
      recipientUserId: userId,
      createdAt: now,
      isRead: false
    }).catch(() => {});

    return true;
  } catch (e) {
    console.warn('⚠️ Lỗi cập nhật vai trò người dùng trên Firestore:', e.message);
    return false;
  }
}
