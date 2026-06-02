import React, { useEffect, useMemo, useState } from "react";
import { createRoot } from "react-dom/client";
import {
  CalendarCheck,
  CheckCircle2,
  LogIn,
  Plus,
  Search,
  Settings,
  Stethoscope,
  UserRound,
  XCircle,
} from "lucide-react";
import { api } from "./api";
import type {
  AdminStats,
  Appointment,
  Department,
  Doctor,
  Patient,
  Schedule,
  User,
} from "./types";
import "./styles.css";

const periodLabel = { MORNING: "上午", AFTERNOON: "下午" };
const statusLabel = { AVAILABLE: "可预约", FULL: "已约满", CLOSED: "停诊" };
const appointmentStatusLabel = {
  PENDING: "待就诊",
  CANCELLED: "已取消",
  COMPLETED: "已完成",
};

function tomorrow() {
  const date = new Date();
  date.setDate(date.getDate() + 1);
  return date.toISOString().slice(0, 10);
}

function App() {
  const [user, setUser] = useState<User | null>(null);
  const [account, setAccount] = useState("");
  const [password, setPassword] = useState("");
  const [patients, setPatients] = useState<Patient[]>([]);
  const [patientForm, setPatientForm] = useState({
    name: "",
    idCard: "",
    phone: "",
  });
  const [selectedPatientId, setSelectedPatientId] = useState<number | null>(
    null,
  );
  const [departments, setDepartments] = useState<Department[]>([]);
  const [doctors, setDoctors] = useState<Doctor[]>([]);
  const [schedules, setSchedules] = useState<Schedule[]>([]);
  const [appointments, setAppointments] = useState<Appointment[]>([]);
  const [adminStats, setAdminStats] = useState<AdminStats | null>(null);
  const [latestAppointment, setLatestAppointment] =
    useState<Appointment | null>(null);
  const [selectedDepartment, setSelectedDepartment] =
    useState<Department | null>(null);
  const [selectedDoctor, setSelectedDoctor] = useState<Doctor | null>(null);
  const [keyword, setKeyword] = useState("");
  const [message, setMessage] = useState("请先登录，默认测试账号可直接使用。");
  const [scheduleForm, setScheduleForm] = useState({
    scheduleDate: tomorrow(),
    period: "MORNING" as "MORNING" | "AFTERNOON",
    totalCount: 15,
    status: "AVAILABLE" as "AVAILABLE" | "FULL" | "CLOSED",
  });

  const isAdmin = user?.role === "ADMIN";
  const selectedPatient = useMemo(
    () => patients.find((patient) => patient.id === selectedPatientId) ?? null,
    [patients, selectedPatientId],
  );

  useEffect(() => {
    api
      .listDepartments()
      .then(setDepartments)
      .catch((error) => setMessage(error.message));
  }, []);

  async function afterLogin(nextUser: User) {
    setUser(nextUser);
    setLatestAppointment(null);
    // 登录后按角色加载数据，避免患者流程和管理员流程混在一起。
    if (nextUser.role === "ADMIN") {
      setPatients([]);
      setAppointments([]);
      setSelectedPatientId(null);
      setAdminStats(await api.adminStats(nextUser.id));
      setMessage(`管理员已登录：${nextUser.account}`);
      return;
    }
    const [nextPatients, nextAppointments] = await Promise.all([
      api.listPatients(nextUser.id),
      api.listAppointments(nextUser.id),
    ]);
    setPatients(nextPatients);
    setSelectedPatientId(nextPatients[0]?.id ?? null);
    setAppointments(nextAppointments);
    setMessage(`患者已登录：${nextUser.account}`);
  }

  async function submitAuth(mode: "login" | "register") {
    try {
      const nextUser =
        mode === "login"
          ? await api.login(account, password)
          : await api.register(account, password);
      await afterLogin(nextUser);
    } catch (error) {
      setMessage((error as Error).message);
    }
  }

  async function addPatient() {
    if (!user) return setMessage("请先登录");
    if (isAdmin) return setMessage("管理员账号不维护就诊人信息");
    try {
      const created = await api.createPatient(user.id, patientForm);
      const nextPatients = [created, ...patients];
      setPatients(nextPatients);
      setSelectedPatientId(created.id);
      setPatientForm({ name: "", idCard: "", phone: "" });
      setMessage("就诊人已添加");
    } catch (error) {
      setMessage((error as Error).message);
    }
  }

  async function searchCatalog() {
    try {
      // 科室和医生并行搜索，支持输入医生姓名时直接展示医生结果。
      const [nextDepartments, nextDoctors] = await Promise.all([
        api.listDepartments(keyword),
        api.searchDoctors(keyword),
      ]);
      setDepartments(nextDepartments);
      setDoctors(nextDoctors);
      setSelectedDepartment(null);
      setSelectedDoctor(null);
      setSchedules([]);
    } catch (error) {
      setMessage((error as Error).message);
    }
  }

  async function chooseDepartment(department: Department) {
    setSelectedDepartment(department);
    setSelectedDoctor(null);
    setSchedules([]);
    setDoctors(await api.listDoctors(department.id, keyword));
  }

  async function chooseDoctor(doctor: Doctor) {
    setSelectedDoctor(doctor);
    setSchedules(await api.listSchedules(doctor.id));
  }

  async function book(schedule: Schedule) {
    if (!user) return setMessage("请先登录");
    if (isAdmin) return setMessage("管理员只能维护排班，不能代替患者预约");
    if (!selectedPatient) return setMessage("请先选择就诊人");
    try {
      // 前端负责提交选择结果；是否可预约、是否重复预约由后端再次校验。
      const appointment = await api.createAppointment(
        user.id,
        selectedPatient.id,
        schedule.id,
      );
      setAppointments([appointment, ...appointments]);
      setLatestAppointment(appointment);
      if (selectedDoctor)
        setSchedules(await api.listSchedules(selectedDoctor.id));
      setMessage(`预约成功，预约号：${appointment.appointmentNo}`);
    } catch (error) {
      setMessage((error as Error).message);
    }
  }

  async function saveSchedule() {
    if (!user || !isAdmin) return setMessage("只有管理员可以维护医生排班");
    if (!selectedDoctor) return setMessage("请先选择医生");
    try {
      // 前端只控制入口显示；后端会根据 adminUserId 再次确认管理员权限。
      await api.manageSchedule({
        adminUserId: user.id,
        doctorId: selectedDoctor.id,
        scheduleDate: scheduleForm.scheduleDate,
        period: scheduleForm.period,
        totalCount: scheduleForm.totalCount,
        status: scheduleForm.status,
      });
      setSchedules(await api.listSchedules(selectedDoctor.id));
      setAdminStats(await api.adminStats(user.id));
      setMessage("医生排班已保存");
    } catch (error) {
      setMessage((error as Error).message);
    }
  }

  async function cancel(appointmentId: number) {
    if (!user || isAdmin) return;
    try {
      // 取消成功后重新拉取预约和号源，保证页面展示与后端状态一致。
      await api.cancelAppointment(user.id, appointmentId);
      const nextAppointments = await api.listAppointments(user.id);
      setAppointments(nextAppointments);
      if (latestAppointment?.id === appointmentId) {
        setLatestAppointment(null);
      }
      if (selectedDoctor)
        setSchedules(await api.listSchedules(selectedDoctor.id));
      setMessage("预约已取消，号源已恢复");
    } catch (error) {
      setMessage((error as Error).message);
    }
  }

  return (
    <main className="shell">
      <aside className="sidebar">
        <div className="brand">
          <Stethoscope size={28} />
          <div>
            <h1>在线挂号系统</h1>
            <span>{isAdmin ? "管理员排班工作台" : "患者端预约工作台"}</span>
          </div>
        </div>

        <section className="panel">
          <div className="panel-title">
            <LogIn size={18} /> 登录 / 注册
          </div>
          <input
            value={account}
            onChange={(event) => setAccount(event.target.value)}
            placeholder="手机号或邮箱"
          />
          <input
            value={password}
            onChange={(event) => setPassword(event.target.value)}
            placeholder="密码"
            type="password"
          />
          <div className="button-row">
            <button onClick={() => submitAuth("login")}>登录</button>
            <button
              className="secondary"
              onClick={() => submitAuth("register")}
            >
              注册
            </button>
          </div>
        </section>

        {!isAdmin && (
          <section className="panel">
            <div className="panel-title">
              <UserRound size={18} /> 就诊人管理
            </div>
            <div className="patient-list">
              {patients.map((patient) => (
                <button
                  key={patient.id}
                  className={
                    patient.id === selectedPatientId ? "selected item" : "item"
                  }
                  onClick={() => setSelectedPatientId(patient.id)}
                >
                  <strong>{patient.name}</strong>
                  <span>{patient.phone}</span>
                </button>
              ))}
            </div>
            <input
              value={patientForm.name}
              onChange={(event) =>
                setPatientForm({ ...patientForm, name: event.target.value })
              }
              placeholder="姓名"
            />
            <input
              value={patientForm.idCard}
              onChange={(event) =>
                setPatientForm({ ...patientForm, idCard: event.target.value })
              }
              placeholder="身份证号"
            />
            <input
              value={patientForm.phone}
              onChange={(event) =>
                setPatientForm({ ...patientForm, phone: event.target.value })
              }
              placeholder="手机号"
            />
            <button onClick={addPatient}>
              <Plus size={16} /> 添加就诊人
            </button>
          </section>
        )}
      </aside>

      <section className="content">
        <div className="topbar">
          <div className="search">
            <Search size={18} />
            <input
              value={keyword}
              onChange={(event) => setKeyword(event.target.value)}
              placeholder="搜索科室或医生"
            />
            <button onClick={searchCatalog}>搜索</button>
          </div>
          <div className="notice">{message}</div>
        </div>

        {latestAppointment && !isAdmin && (
          <section className="success-panel">
            <div className="success-title">
              <CheckCircle2 size={22} />
              <h2>预约成功</h2>
            </div>
            <div className="success-grid">
              <div>
                <span>预约号</span>
                <strong>{latestAppointment.appointmentNo}</strong>
              </div>
              <div>
                <span>就诊人</span>
                <strong>{latestAppointment.patientName}</strong>
              </div>
              <div>
                <span>科室医生</span>
                <strong>
                  {latestAppointment.departmentName} ·{" "}
                  {latestAppointment.doctorName}
                </strong>
              </div>
              <div>
                <span>就诊时间</span>
                <strong>
                  {latestAppointment.appointmentDate}{" "}
                  {periodLabel[latestAppointment.period]}
                </strong>
              </div>
            </div>
            <div className="tips">
              <strong>注意事项</strong>
              <ul>
                <li>请提前 15 分钟到院取号，并携带身份证或医保卡。</li>
                <li>如需取消预约，请在预约生成后 30 分钟内完成取消。</li>
                <li>同一就诊人同一科室同一天只能保留一条有效预约。</li>
              </ul>
            </div>
          </section>
        )}

        {isAdmin && adminStats && (
          <section className="stats-panel">
            <div className="stat-card">
              <span>总预约量</span>
              <strong>{adminStats.totalAppointments}</strong>
            </div>
            <div className="stat-card">
              <span>待就诊</span>
              <strong>{adminStats.pendingAppointments}</strong>
            </div>
            <div className="stat-list">
              <h2>每日预约量</h2>
              {adminStats.dailyAppointments.length === 0 && <p>暂无预约数据</p>}
              {adminStats.dailyAppointments.map((item) => (
                <div key={item.date}>
                  <span>{item.date}</span>
                  <strong>{item.count}</strong>
                </div>
              ))}
            </div>
            <div className="stat-list">
              <h2>热门科室</h2>
              {adminStats.hotDepartments.length === 0 && <p>暂无预约数据</p>}
              {adminStats.hotDepartments.map((item) => (
                <div key={item.departmentId}>
                  <span>{item.departmentName}</span>
                  <strong>{item.count}</strong>
                </div>
              ))}
            </div>
          </section>
        )}

        <div className="grid three">
          <section className="panel">
            <h2>科室</h2>
            <div className="list">
              {departments.map((department) => (
                <button
                  key={department.id}
                  className={
                    selectedDepartment?.id === department.id
                      ? "selected item"
                      : "item"
                  }
                  onClick={() => chooseDepartment(department)}
                >
                  <strong>{department.name}</strong>
                  <span>{department.description}</span>
                </button>
              ))}
            </div>
          </section>

          <section className="panel">
            <h2>医生</h2>
            <div className="list">
              {doctors.map((doctor) => (
                <button
                  key={doctor.id}
                  className={
                    selectedDoctor?.id === doctor.id ? "selected item" : "item"
                  }
                  onClick={() => chooseDoctor(doctor)}
                >
                  <strong>
                    {doctor.name} · {doctor.title}
                  </strong>
                  <span>{doctor.specialty}</span>
                </button>
              ))}
            </div>
          </section>

          <section className="panel">
            <h2>未来 7 天号源</h2>
            <div className="schedule-list">
              {schedules.map((schedule) => {
                const disabled =
                  isAdmin ||
                  schedule.status !== "AVAILABLE" ||
                  schedule.availableCount <= 0;
                return (
                  <div key={schedule.id} className="schedule-row">
                    <div>
                      <strong>{schedule.scheduleDate}</strong>
                      <span>
                        {periodLabel[schedule.period]} ·{" "}
                        {statusLabel[schedule.status]}
                      </span>
                    </div>
                    <div className="quota">
                      {schedule.availableCount}/{schedule.totalCount}
                    </div>
                    <button disabled={disabled} onClick={() => book(schedule)}>
                      <CalendarCheck size={16} /> 预约
                    </button>
                  </div>
                );
              })}
            </div>
          </section>
        </div>

        {isAdmin && (
          <section className="panel admin-panel">
            <div className="panel-title">
              <Settings size={18} /> 医生排班管理
            </div>
            <div className="admin-form">
              <label>
                当前医生
                <input
                  value={
                    selectedDoctor
                      ? `${selectedDoctor.name} · ${selectedDoctor.departmentName}`
                      : "请先选择医生"
                  }
                  readOnly
                />
              </label>
              <label>
                日期
                <input
                  type="date"
                  value={scheduleForm.scheduleDate}
                  onChange={(event) =>
                    setScheduleForm({
                      ...scheduleForm,
                      scheduleDate: event.target.value,
                    })
                  }
                />
              </label>
              <label>
                时段
                <select
                  value={scheduleForm.period}
                  onChange={(event) =>
                    setScheduleForm({
                      ...scheduleForm,
                      period: event.target.value as "MORNING" | "AFTERNOON",
                    })
                  }
                >
                  <option value="MORNING">上午</option>
                  <option value="AFTERNOON">下午</option>
                </select>
              </label>
              <label>
                号源数量
                <input
                  type="number"
                  min="0"
                  value={scheduleForm.totalCount}
                  onChange={(event) =>
                    setScheduleForm({
                      ...scheduleForm,
                      totalCount: Number(event.target.value),
                    })
                  }
                />
              </label>
              <label>
                状态
                <select
                  value={scheduleForm.status}
                  onChange={(event) =>
                    setScheduleForm({
                      ...scheduleForm,
                      status: event.target.value as
                        | "AVAILABLE"
                        | "FULL"
                        | "CLOSED",
                    })
                  }
                >
                  <option value="AVAILABLE">可预约</option>
                  <option value="FULL">已约满</option>
                  <option value="CLOSED">停诊</option>
                </select>
              </label>
              <button onClick={saveSchedule}>
                <Settings size={16} /> 保存排班
              </button>
            </div>
          </section>
        )}

        {!isAdmin && (
          <section className="panel appointments">
            <h2>我的预约记录</h2>
            <div className="table">
              <div className="table-head">预约号</div>
              <div className="table-head">就诊信息</div>
              <div className="table-head">状态</div>
              <div className="table-head">操作</div>
              {appointments.map((appointment) => (
                <React.Fragment key={appointment.id}>
                  <div>{appointment.appointmentNo}</div>
                  <div>
                    {appointment.patientName} · {appointment.departmentName} ·{" "}
                    {appointment.doctorName}
                    <br />
                    {appointment.appointmentDate}{" "}
                    {periodLabel[appointment.period]}
                  </div>
                  <div>
                    {appointmentStatusLabel[appointment.status]} ·{" "}
                    {appointment.notificationSent ? "已通知" : "未通知"}
                  </div>
                  <div>
                    <button
                      className="danger"
                      disabled={!appointment.cancellable}
                      onClick={() => cancel(appointment.id)}
                    >
                      <XCircle size={16} /> 取消
                    </button>
                  </div>
                </React.Fragment>
              ))}
            </div>
          </section>
        )}
      </section>
    </main>
  );
}

createRoot(document.getElementById("root")!).render(<App />);
