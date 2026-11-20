// Dịch vụ tích hợp kết nối 100% trực tiếp với Firebase Cloud Firestore (Live Realtime Sync - Không dùng Mock Data)
import {
  collection,
  doc,
  getDoc,
  getDocs,
  setDoc,
  updateDoc,
  onSnapshot
} from 'firebase/firestore';
import { db } from './firebase.js';

const COLLECTION_ROOMS = 'rooms';
const COLLECTION_USERS = 'users';
const COLLECTION_LANDLORDS = 'landlords';
const COLLECTION_REPORTS = 'reports';
const COLLECTION_NOTIFICATIONS = 'notifications';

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

  return {
    id: docSnap.id,
    ...data,
    status: resolvedStatus,
    occupancyStatus: data.status || 'AVAILABLE',
    imageUrl: isValidWebImageUrl(data.imageUrl) ? data.imageUrl.trim() : null,
    hasLocalOnlyImage: Boolean(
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
    const [roomsSnap, usersSnap, landlordsSnap, reportsSnap] = await Promise.all([
      getDocs(collection(db, COLLECTION_ROOMS)),
      getDocs(collection(db, COLLECTION_USERS)),
      getDocs(collection(db, COLLECTION_LANDLORDS)),
      getDocs(collection(db, COLLECTION_REPORTS))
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

    return { rooms, landlords, reports, users };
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

// 6. THAO TÁC DUYỆT BÀI ĐĂNG PHÒNG TRÊN FIRESTORE
export async function approveRoomInFirestore(roomId) {
  if (!db || !roomId) return false;
  try {
    const roomRef = doc(db, COLLECTION_ROOMS, roomId);
    const snap = await getDoc(roomRef);
    const existing = snap.exists() ? snap.data() : {};
    const nextOccupancyStatus = existing.status === 'RENTED' ? 'RENTED' : 'AVAILABLE';

    await updateDoc(roomRef, {
      status: nextOccupancyStatus,
      listingActive: true,
      isVerified: true,
      moderationStatus: 'APPROVED',
      rejectReason: '',
      approvedAt: Date.now()
    });

    if (existing.landlordId) {
      await setDoc(doc(collection(db, COLLECTION_NOTIFICATIONS)), {
        title: 'Tin đăng phòng đã được kích hoạt',
        message: `Phòng '${existing.title || roomId}' đã được kiểm duyệt và hiển thị công khai trên RentHub.`,
        content: `Phòng '${existing.title || roomId}' đã được kiểm duyệt và hiển thị công khai trên RentHub.`,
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

    await updateDoc(reportRef, {
      status: actionType,
      resolvedAt: Date.now(),
      adminNotes: note
    });

    if (actionType === 'HIDDEN_ROOM' || actionType === 'RESOLVED_HIDDEN') {
      const roomId = reportSnap.data()?.targetRoomId;
      if (roomId) {
        await updateDoc(doc(db, COLLECTION_ROOMS, roomId), {
          status: 'HIDDEN',
          moderationStatus: 'HIDDEN',
          listingActive: false
        }).catch(() => {});
      }
    }

    return true;
  } catch (e) {
    console.warn('⚠️ Không thể cập nhật báo cáo lên Firestore:', e.message);
    return false;
  }
}

// 10. THAO TÁC KHÓA (BAN) HOẶC MỞ KHÓA TÀI KHOẢN NGƯỜI DÙNG
export async function toggleBanUserInFirestore(userId, newStatus) {
  if (!db || !userId) return false;
  try {
    const userRef = doc(db, COLLECTION_USERS, userId);
    await updateDoc(userRef, {
      status: newStatus,
      updatedAt: Date.now()
    });
    return true;
  } catch (e) {
    console.warn('⚠️ Lỗi khóa người dùng trên Firestore:', e.message);
    return false;
  }
}
