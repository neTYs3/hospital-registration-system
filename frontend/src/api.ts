import type {
  AdminStats,
  Appointment,
  Department,
  Doctor,
  Patient,
  Schedule,
  User,
} from "./types";

const API_BASE = import.meta.env.VITE_API_BASE ?? "http://localhost:8080/api";

// 统一封装 fetch：处理 JSON 解析和后端错误信息，页面层只关心业务结果。
async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const response = await fetch(`${API_BASE}${path}`, {
    headers: { "Content-Type": "application/json", ...(options.headers ?? {}) },
    ...options,
  });
  const text = await response.text();
  const data = text ? JSON.parse(text) : null;
  if (!response.ok) {
    throw new Error(data?.message ?? "请求失败");
  }
  return data as T;
}

export const api = {
  register: (account: string, password: string) =>
    request<User>("/auth/register", {
      method: "POST",
      body: JSON.stringify({ account, password }),
    }),
  login: (account: string, password: string) =>
    request<User>("/auth/login", {
      method: "POST",
      body: JSON.stringify({ account, password }),
    }),
  listPatients: (userId: number) =>
    request<Patient[]>(`/users/${userId}/patients`),
  createPatient: (userId: number, payload: Omit<Patient, "id">) =>
    request<Patient>(`/users/${userId}/patients`, {
      method: "POST",
      body: JSON.stringify(payload),
    }),
  listDepartments: (keyword = "") =>
    request<Department[]>(
      `/departments${keyword ? `?keyword=${encodeURIComponent(keyword)}` : ""}`,
    ),
  listDoctors: (departmentId: number, keyword = "") =>
    request<Doctor[]>(
      `/departments/${departmentId}/doctors${keyword ? `?keyword=${encodeURIComponent(keyword)}` : ""}`,
    ),
  searchDoctors: (keyword = "") =>
    request<Doctor[]>(
      `/doctors${keyword ? `?keyword=${encodeURIComponent(keyword)}` : ""}`,
    ),
  listSchedules: (doctorId: number) =>
    request<Schedule[]>(`/doctors/${doctorId}/schedules`),
  // 管理员排班接口会在后端再次校验 ADMIN 角色。
  manageSchedule: (payload: {
    adminUserId: number;
    doctorId: number;
    scheduleDate: string;
    period: "MORNING" | "AFTERNOON";
    totalCount: number;
    status: "AVAILABLE" | "FULL" | "CLOSED";
  }) =>
    request<Schedule>("/admin/schedules", {
      method: "PUT",
      body: JSON.stringify(payload),
    }),
  adminStats: (adminUserId: number) =>
    request<AdminStats>(`/admin/stats?adminUserId=${adminUserId}`),
  // 预约时同时提交 userId、patientId 和 scheduleId，后端会校验就诊人归属与号源状态。
  createAppointment: (userId: number, patientId: number, scheduleId: number) =>
    request<Appointment>("/appointments", {
      method: "POST",
      body: JSON.stringify({ userId, patientId, scheduleId }),
    }),
  listAppointments: (userId: number) =>
    request<Appointment[]>(`/users/${userId}/appointments`),
  cancelAppointment: (userId: number, appointmentId: number) =>
    request<Appointment>(
      `/users/${userId}/appointments/${appointmentId}/cancel`,
      { method: "POST" },
    ),
};
