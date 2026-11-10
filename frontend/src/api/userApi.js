const USERS_STORAGE_KEY = "webgym_users_list";

const INITIAL_USERS = [
  {
    id: "US_ADMIN",
    username: "admin",
    fullName: "Quản Trị Viên Hệ Thống",
    email: "admin@doan.vn",
    role: "ADMIN",
    status: "ACTIVE",
    createdAt: "2026-01-01T08:00:00"
  },
  {
    id: "US_STAFF01",
    username: "pt_hung",
    fullName: "Nguyễn Tuấn Hùng (HLV)",
    email: "hung.pt@doan.vn",
    role: "STAFF",
    status: "ACTIVE",
    createdAt: "2026-02-15T09:30:00"
  },
  {
    id: "US_USER01",
    username: "nguyenvana",
    fullName: "Nguyễn Văn A",
    email: "vana@gmail.com",
    role: "CUSTOMER",
    status: "ACTIVE",
    createdAt: "2026-03-10T14:20:00"
  },
  {
    id: "US_USER02",
    username: "tranthib",
    fullName: "Trần Thị B",
    email: "thib@gmail.com",
    role: "CUSTOMER",
    status: "ACTIVE",
    createdAt: "2026-03-12T16:45:00"
  }
];

export class UserApi {
  getAllUsers() {
    try {
      const saved = localStorage.getItem(USERS_STORAGE_KEY);
      if (!saved) {
        localStorage.setItem(USERS_STORAGE_KEY, JSON.stringify(INITIAL_USERS));
        return INITIAL_USERS;
      }
      return JSON.parse(saved);
    } catch {
      return INITIAL_USERS;
    }
  }

  saveUsers(list) {
    try {
      localStorage.setItem(USERS_STORAGE_KEY, JSON.stringify(list));
    } catch (err) {
      console.error("Không thể lưu danh sách tài khoản:", err);
    }
  }

  createUser(userData) {
    const list = this.getAllUsers();
    if (list.some(u => u.username.toLowerCase() === userData.username.trim().toLowerCase())) {
      throw new Error("Tên đăng nhập đã tồn tại trong hệ thống");
    }

    const newUser = {
      id: "US_" + Date.now().toString().slice(-6),
      username: userData.username.trim(),
      password: userData.password || "password",
      fullName: userData.fullName || userData.username,
      email: userData.email || "",
      phone: userData.phone || "",
      address: userData.address || "",
      gender: userData.gender !== undefined ? userData.gender : true,
      dateOfBirth: userData.dateOfBirth || "",
      role: userData.role || "CUSTOMER",
      status: "ACTIVE",
      createdAt: new Date().toISOString()
    };

    list.unshift(newUser);
    this.saveUsers(list);
    return newUser;
  }

  toggleLock(userId) {
    const list = this.getAllUsers();
    const user = list.find(u => u.id === userId);
    if (user) {
      if (user.username === "admin") {
        throw new Error("Không thể khóa tài khoản Quản trị viên tối cao!");
      }
      user.status = user.status === "ACTIVE" ? "LOCKED" : "ACTIVE";
      this.saveUsers(list);
      return user;
    }
    throw new Error("Không tìm thấy người dùng");
  }

  deleteUser(userId) {
    const list = this.getAllUsers();
    const user = list.find(u => u.id === userId);
    if (user && user.username === "admin") {
      throw new Error("Không thể xóa tài khoản Quản trị viên tối cao!");
    }
    const filtered = list.filter(u => u.id !== userId);
    this.saveUsers(filtered);
    return { success: true };
  }
}

export const userApi = new UserApi();

