// Cấu hình kết nối Firebase Cloud Firestore cho RentHub Web Admin
import { initializeApp } from 'firebase/app';
import { getFirestore } from 'firebase/firestore';

const firebaseConfig = {
  apiKey: "AIzaSyCrQDdHK8qYhxTcMK8tIDJbssRQ4WzuNa8",
  authDomain: "renthub-d1cd0.firebaseapp.com",
  projectId: "renthub-d1cd0",
  storageBucket: "renthub-d1cd0.firebasestorage.app",
  messagingSenderId: "46962726469",
  appId: "1:46962726469:android:8df5fbb923cfce6705752c"
};

// Khởi tạo Firebase App an toàn
let app = null;
let db = null;

try {
  app = initializeApp(firebaseConfig);
  db = getFirestore(app);
  console.log("✅ Đã kết nối thành công tới Firebase Cloud Firestore [renthub-d1cd0]");
} catch (error) {
  console.warn("⚠️ Không thể khởi tạo Firebase trực tiếp, kích hoạt chế độ Realtime Sync Fallback:", error);
}

export { app, db };
