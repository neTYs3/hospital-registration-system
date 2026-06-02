export type User = { id: number; account: string; role: string };
export type Patient = {
  id: number;
  name: string;
  idCard: string;
  phone: string;
};
export type Department = { id: number; name: string; description: string };
export type Doctor = {
  id: number;
  departmentId: number;
  departmentName: string;
  name: string;
  title: string;
  specialty: string;
  introduction: string;
};
export type Schedule = {
  id: number;
  doctorId: number;
  scheduleDate: string;
  period: "MORNING" | "AFTERNOON";
  totalCount: number;
  availableCount: number;
  status: "AVAILABLE" | "FULL" | "CLOSED";
};
export type Appointment = {
  id: number;
  appointmentNo: string;
  patientId: number;
  patientName: string;
  departmentId: number;
  departmentName: string;
  doctorId: number;
  doctorName: string;
  appointmentDate: string;
  period: "MORNING" | "AFTERNOON";
  status: "PENDING" | "CANCELLED" | "COMPLETED";
  notificationSent: boolean;
  createdAt: string;
  cancellable: boolean;
};

export type AdminStats = {
  totalAppointments: number;
  pendingAppointments: number;
  dailyAppointments: Array<{ date: string; count: number }>;
  hotDepartments: Array<{
    departmentId: number;
    departmentName: string;
    count: number;
  }>;
};
